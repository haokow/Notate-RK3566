package com.alexdremov.notate.rk

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.Rect
import android.util.Log
import android.view.View
import com.alexdremov.notate.config.CanvasConfig
import com.alexdremov.notate.model.StrokeType
import com.alexdremov.notate.model.ToolType
import com.alexdremov.notate.ui.input.PenInputHandler
import com.onyx.android.sdk.data.note.TouchPoint
import com.yitoa.rk.handwriting3.HandWritingEvent
import com.yitoa.rk.handwriting3.RKHandWritingListener
import com.yitoa.rk.handwriting3.RKHandWritingManager
import kotlin.math.ceil
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * Bridges Yunsi Zhixue / Rockchip RK3566 hardware direct-drawing driver (RKHandWritingManager)
 * directly into Notate's PenInputHandler (RawInputCallback).
 *
 * - Provides 0-latency under-the-pen preview via a dedicated 1:1 viewport bitmap + renderRect.
 * - Forwards stylus down/move/up and eraser tip (toolType == 4) to Notate's vector engine.
 * - Clears preview overlay on pen-up so Notate's crisp vector tiles take over seamlessly.
 */
class RkStylusBridge(
    private val context: Context,
    private val hostView: View,
    private val penInputHandler: PenInputHandler,
    private val scaleProvider: () -> Float = { penInputHandler.getCurrentScale() },
) {
    companion object {
        private const val TAG = "RkStylusBridge"
        private const val TOOL_TYPE_STYLUS = 2
        private const val TOOL_TYPE_ERASER = 4
    }

    private var manager: RKHandWritingManager? = null
    private var previewBitmap: Bitmap? = null
    private var previewCanvas: Canvas? = null
    private var isInitialized = false
    private var isEnabled = true
    private var isDrawingStroke = false
    private var curX = 0f
    private var curY = 0f
    private var lastEventTimeMs = 0L
    private var smoothedPressure = 0.5f
    private var maxObservedPressure = 1.0f

    private val previewPath = Path()
    private val dirtyRect = Rect()
    private val previewPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        strokeWidth = 4f
    }

    private val listener = object : RKHandWritingListener {
        override fun onRKHandWritingInitializing() {
            Log.d(TAG, "onRKHandWritingInitializing")
        }

        override fun onRKHandWritingInitState(initialized: Boolean) {
            Log.d(TAG, "onRKHandWritingInitState: $initialized")
            isInitialized = initialized
            hostView.post {
                if (initialized) {
                    ensurePreviewBitmap(hostView.width, hostView.height)
                    previewBitmap?.let { bmp ->
                        manager?.setBitmapSource(bmp)
                    }
                    manager?.setEnabled(isEnabled)
                }
            }
        }

        override fun onRKHandWritingSetBitmapSourceState(state: Boolean) {
            Log.d(TAG, "onRKHandWritingSetBitmapSourceState: $state")
        }

        override fun onRKHandWritingStartState(started: Boolean) {
            Log.d(TAG, "onRKHandWritingStartState: $started")
        }

        override fun onRKHandWritingCanvasViewInvalidate() {
            hostView.postInvalidate()
        }

        override fun onRKHandWritingEvent(event: HandWritingEvent) {
            if (!isEnabled) return
            handleEvent(event)
        }
    }

    fun start() {
        if (manager != null) return
        try {
            val mgr = RKHandWritingManager.getInstance(context)
            mgr.setDebug(false)
            mgr.init(hostView, listener)
            manager = mgr
            Log.i(TAG, "RKHandWritingManager initialized for Notate")
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to initialize RKHandWritingManager", t)
        }
    }

    fun onSizeChanged(w: Int, h: Int) {
        if (w <= 0 || h <= 0) return
        ensurePreviewBitmap(w, h)
        if (isInitialized) {
            previewBitmap?.let { bmp ->
                manager?.setBitmapSource(bmp)
            }
        }
    }

    fun setRawDrawingEnabled(enabled: Boolean) {
        isEnabled = enabled
        try {
            manager?.setEnabled(enabled)
        } catch (_: Throwable) {}
    }

    fun clearPreviewOverlayIfIdle() {
        if (!isDrawingStroke) {
            clearPreviewOverlay()
        }
    }

    fun clearPreviewOverlay() {
        val canvas = previewCanvas ?: return
        val bmp = previewBitmap ?: return
        if (bmp.isRecycled) return
        synchronized(this) {
            canvas.drawColor(0, PorterDuff.Mode.CLEAR)
        }
    }

    fun refreshOverlayFullScreen() {
        clearPreviewOverlay()
        val w = hostView.width
        val h = hostView.height
        if (w > 0 && h > 0 && isInitialized) {
            try {
                manager?.renderRect(Rect(0, 0, w, h), Color.BLACK)
            } catch (_: Throwable) {}
        }
    }

    fun destroy() {
        try {
            manager?.destroy()
        } catch (_: Throwable) {}
        manager = null
        isInitialized = false
        previewCanvas = null
        previewBitmap?.let {
            if (!it.isRecycled) it.recycle()
        }
        previewBitmap = null
    }

    private fun ensurePreviewBitmap(w: Int, h: Int) {
        if (w <= 0 || h <= 0) return
        synchronized(this) {
            val existing = previewBitmap
            if (existing == null || existing.isRecycled || existing.width != w || existing.height != h) {
                existing?.let {
                    if (!it.isRecycled) it.recycle()
                }
                val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                bmp.eraseColor(0)
                previewBitmap = bmp
                previewCanvas = Canvas(bmp)
            }
        }
    }

    private fun normalizePressure(raw: Float): Float {
        if (raw <= 0.001f) return 0.5f
        if (raw > maxObservedPressure) {
            maxObservedPressure = raw
        }
        return if (maxObservedPressure > 1.05f) {
            (raw / maxObservedPressure).coerceIn(0.05f, 1.0f)
        } else {
            raw.coerceIn(0.05f, 1.0f)
        }
    }

    private fun handleEvent(event: HandWritingEvent) {
        val toolType = event.toolType
        if (toolType != TOOL_TYPE_STYLUS && toolType != TOOL_TYPE_ERASER) {
            return
        }
        val isEraser = (toolType == TOOL_TYPE_ERASER) || (event.buttonState == 2)
        val action = event.action
        val x = event.x
        val y = event.y
        val normP = normalizePressure(event.pressure)
        val now = System.currentTimeMillis()

        val tp = TouchPoint(x, y, normP, 1.0f, 0, 0, now)

        when (action) {
            HandWritingEvent.ACTION_DOWN -> {
                isDrawingStroke = true
                curX = x
                curY = y
                lastEventTimeMs = now
                smoothedPressure = normP
                val tool = penInputHandler.getCurrentTool()
                val liveScale = scaleProvider()
                Log.d(TAG, "StrokeDOWN style=${tool.strokeType} toolW=${tool.width} scale=$liveScale rawP=${event.pressure} normP=$normP")
                try {
                    penInputHandler.onBeginRawDrawing(isEraser, tp)
                } catch (t: Throwable) {
                    Log.e(TAG, "onBeginRawDrawing error", t)
                }
            }

            HandWritingEvent.ACTION_MOVE -> {
                if (!isDrawingStroke) {
                    // Ignore stray move events without an active ACTION_DOWN
                    return
                }
                // 1. Hardware 0-latency live preview (matching Notate's exact per-brush width & live viewport scale)
                val tool = penInputHandler.getCurrentTool()
                if (!isEraser && tool.type != ToolType.ERASER && tool.type != ToolType.SELECT) {
                    val scale = scaleProvider().coerceAtLeast(0.01f)
                    val dt = (now - lastEventTimeMs).coerceAtLeast(1L)
                    val worldDist = hypot(x - curX, y - curY) / scale
                    val normVelocity = ((worldDist / dt) / 2.0f).coerceIn(0f, 1f)
                    smoothedPressure =
                        smoothedPressure * (1f - CanvasConfig.FOUNTAIN_PRESSURE_SMOOTHING_FACTOR) +
                            normP * CanvasConfig.FOUNTAIN_PRESSURE_SMOOTHING_FACTOR

                    val worldWidth =
                        when (tool.strokeType) {
                            StrokeType.FOUNTAIN -> {
                                val base = tool.width * CanvasConfig.FOUNTAIN_BASE_WIDTH_MULTIPLIER
                                val pFactor = smoothedPressure.pow(CanvasConfig.FOUNTAIN_PRESSURE_POWER_EXPONENT)
                                val vFactor = (1.0f - (normVelocity * CanvasConfig.FOUNTAIN_VELOCITY_INFLUENCE)).coerceIn(0.2f, 1.0f)
                                (base * pFactor * vFactor).coerceAtLeast(CanvasConfig.FOUNTAIN_MIN_WIDTH)
                            }
                            StrokeType.BALLPOINT -> {
                                tool.width * (0.8f + 0.2f * normP)
                            }
                            StrokeType.FINELINER, StrokeType.HIGHLIGHTER, StrokeType.DASH -> {
                                tool.width
                            }
                            StrokeType.BRUSH, StrokeType.CHARCOAL -> {
                                tool.width * (0.5f + 0.7f * smoothedPressure)
                            }
                        }
                    val screenStrokeW = (worldWidth * scale).coerceAtLeast(1.0f)
                    drawPreviewSegment(x, y, screenStrokeW, tool.color)
                }
                // 2. Forward to Notate vector stroke builder
                try {
                    penInputHandler.onRawDrawingTouchPointMoveReceived(tp)
                } catch (t: Throwable) {
                    Log.e(TAG, "onRawDrawingTouchPointMoveReceived error", t)
                }
                curX = x
                curY = y
                lastEventTimeMs = now
            }

            HandWritingEvent.ACTION_UP -> {
                if (!isDrawingStroke) {
                    // CRITICAL: RKHandWritingManager's d.java converts stray hover/stopped events into ACTION_UP (1)!
                    // Ignoring ACTION_UP when no stroke is active prevents an infinite 100%-CPU drawContent() loop.
                    return
                }
                isDrawingStroke = false
                curX = x
                curY = y
                // Keep previewBitmap intact so ink stays instantly visible until Notate's vector layer finishes rendering!
                try {
                    penInputHandler.onEndRawDrawing(isEraser, tp)
                } catch (t: Throwable) {
                    Log.e(TAG, "onEndRawDrawing error", t)
                }
            }
        }
    }

    private fun drawPreviewSegment(x: Float, y: Float, strokeWidth: Float, color: Int) {
        val canvas = previewCanvas ?: return
        val mgr = manager ?: return
        val w = hostView.width
        val h = hostView.height
        if (w <= 0 || h <= 0) return

        synchronized(this) {
            previewPaint.color = color
            previewPaint.strokeWidth = strokeWidth
            previewPath.reset()
            previewPath.moveTo(curX, curY)
            previewPath.lineTo(x, y)
            canvas.drawPath(previewPath, previewPaint)
        }

        val pad = ceil(strokeWidth + 2f).toInt()
        dirtyRect.left = max(0, min(curX, x).toInt() - pad)
        dirtyRect.top = max(0, min(curY, y).toInt() - pad)
        dirtyRect.right = min(w, max(curX, x).toInt() + pad)
        dirtyRect.bottom = min(h, max(curY, y).toInt() + pad)

        if (dirtyRect.width() > 0 && dirtyRect.height() > 0) {
            try {
                mgr.renderRect(dirtyRect, color)
            } catch (_: Throwable) {}
        }
    }
}
