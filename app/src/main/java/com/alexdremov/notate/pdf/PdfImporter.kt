package com.alexdremov.notate.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.RectF
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.provider.OpenableColumns
import com.alexdremov.notate.config.CanvasConfig
import com.alexdremov.notate.data.CanvasRepository
import com.alexdremov.notate.data.CanvasType
import com.alexdremov.notate.data.ProjectRepository
import com.alexdremov.notate.model.CanvasImage
import com.alexdremov.notate.util.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Imports a multi-page PDF document as a new Notate FIXED_PAGES notebook where each page
 * is placed as a locked, crisp background CanvasImage (zIndex = -1000f) so all vector pens,
 * highlighters, shape perfection, lasso, eraser, and Vector PDF export work natively on top.
 */
object PdfImporter {
    private const val TAG = "PdfImporter"

    // Sentinel zIndex below which CanvasImage items are treated as locked PDF backgrounds
    const val LOCKED_BG_Z_INDEX = -1000f
    const val LOCKED_BG_Z_THRESHOLD = -500f

    // Crisp e-ink background raster width (keeps text razor-sharp while staying light on RK3566 RAM)
    private const val RENDER_TARGET_WIDTH = 1654
    private const val RENDER_MAX_HEIGHT = 2600

    /**
     * Extracts a clean notebook name (without .pdf extension) from a content/file Uri.
     */
    fun getDisplayName(context: Context, uri: Uri): String {
        var name: String? = null
        if (uri.scheme == "content") {
            try {
                context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                    if (c.moveToFirst()) {
                        val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) name = c.getString(idx)
                    }
                }
            } catch (e: Exception) {
                Logger.w(TAG, "Failed to query PDF display name", e)
            }
        }
        if (name.isNullOrBlank()) {
            name = uri.lastPathSegment?.substringAfterLast('/')
        }
        val clean = (name ?: "导入的PDF")
            .removeSuffix(".pdf")
            .removeSuffix(".PDF")
            .trim()
        return clean.ifBlank { "导入的PDF" }
    }

    /**
     * Imports [pdfUri] into [currentFolderPath] inside the active project repository.
     * Returns the created `.notate` file path on success, or null on failure.
     */
    suspend fun importPdfToCanvas(
        context: Context,
        pdfUri: Uri,
        projectRepository: ProjectRepository,
        canvasRepository: CanvasRepository,
        currentFolderPath: String?,
        onProgress: (current: Int, total: Int) -> Unit = { _, _ -> },
    ): String? = withContext(Dispatchers.IO) {
        val pfd = try {
            context.contentResolver.openFileDescriptor(pdfUri, "r")
        } catch (e: Exception) {
            Logger.e(TAG, "Failed to open PDF descriptor: $pdfUri", e)
            return@withContext null
        } ?: return@withContext null

        val renderer = try {
            PdfRenderer(pfd)
        } catch (e: Exception) {
            Logger.e(TAG, "Failed to open PdfRenderer", e)
            try { pfd.close() } catch (_: Exception) {}
            return@withContext null
        }

        try {
            val pageCount = renderer.pageCount
            if (pageCount <= 0) {
                Logger.w(TAG, "PDF has 0 pages")
                return@withContext null
            }

            // Use the first page's aspect ratio to define the fixed page dimensions
            val firstPage = renderer.openPage(0)
            val firstW = max(1, firstPage.width)
            val firstH = max(1, firstPage.height)
            firstPage.close()

            val pageWidth = CanvasConfig.PAGE_A4_WIDTH
            val pageHeight = (pageWidth * (firstH.toFloat() / firstW.toFloat())).coerceAtLeast(400f)
            val pageFullHeight = pageHeight + CanvasConfig.PAGE_SPACING

            val baseName = getDisplayName(context, pdfUri)
            val canvasPath = projectRepository.createCanvas(
                baseName,
                currentFolderPath,
                CanvasType.FIXED_PAGES,
                pageWidth,
                pageHeight,
            ) ?: run {
                Logger.e(TAG, "projectRepository.createCanvas returned null")
                return@withContext null
            }

            val session = canvasRepository.openCanvasSession(canvasPath) ?: run {
                Logger.e(TAG, "Failed to open newly created session: $canvasPath")
                return@withContext null
            }

            try {
                session.waitForInitialization()
                val imagesDir = File(session.sessionDir, "images").apply { mkdirs() }

                var orderCounter = max(1L, session.metadata.nextStrokeOrder)

                for (i in 0 until pageCount) {
                    withContext(Dispatchers.Main) {
                        onProgress(i + 1, pageCount)
                    }

                    val page = renderer.openPage(i)
                    try {
                        val origW = max(1, page.width)
                        val origH = max(1, page.height)

                        var renderW = RENDER_TARGET_WIDTH
                        var renderH = max(1, (origH.toFloat() * renderW / origW).roundToInt())
                        if (renderH > RENDER_MAX_HEIGHT) {
                            val s = RENDER_MAX_HEIGHT.toFloat() / renderH.toFloat()
                            renderH = RENDER_MAX_HEIGHT
                            renderW = max(1, (renderW * s).roundToInt())
                        }

                        val bmp = Bitmap.createBitmap(renderW, renderH, Bitmap.Config.ARGB_8888)
                        try {
                            val canvas = Canvas(bmp)
                            canvas.drawColor(Color.WHITE)
                            page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

                            val fileName = "pdf_page_${i}_${UUID.randomUUID().toString().take(8)}.png"
                            val outFile = File(imagesDir, fileName)
                            FileOutputStream(outFile).use { fos ->
                                bmp.compress(Bitmap.CompressFormat.PNG, 100, fos)
                                fos.flush()
                            }

                            // Fit page image cleanly inside fixed page rect (preserving aspect ratio)
                            val pageTop = i * pageFullHeight
                            val fitScale = min(pageWidth / origW.toFloat(), pageHeight / origH.toFloat())
                            val drawW = origW * fitScale
                            val drawH = origH * fitScale
                            val left = (pageWidth - drawW) / 2f
                            val top = pageTop + (pageHeight - drawH) / 2f
                            val logical = RectF(left, top, left + drawW, top + drawH)

                            val bgImage = CanvasImage(
                                uri = outFile.absolutePath,
                                logicalBounds = logical,
                                bounds = RectF(logical),
                                zIndex = LOCKED_BG_Z_INDEX,
                                order = orderCounter++,
                                rotation = 0f,
                                opacity = 1.0f,
                            )
                            session.regionManager.addItem(bgImage)
                        } finally {
                            if (!bmp.isRecycled) bmp.recycle()
                        }
                    } finally {
                        try { page.close() } catch (_: Exception) {}
                    }
                }

                // Update metadata to ensure FIXED_PAGES sizing & order counter persist
                val updatedMeta = session.metadata.copy(
                    canvasType = CanvasType.FIXED_PAGES,
                    pageWidth = pageWidth,
                    pageHeight = pageHeight,
                    nextStrokeOrder = orderCounter,
                )
                session.updateMetadata(updatedMeta)

                // Pack session (images + regions + manifest) into final .notate file
                canvasRepository.saveCanvasSession(canvasPath, session, commitToZip = true)
            } finally {
                try { session.close() } catch (_: Exception) {}
            }

            Logger.i(TAG, "Successfully imported PDF ($pageCount pages) to $canvasPath")
            canvasPath
        } catch (e: Throwable) {
            Logger.e(TAG, "Failed to import PDF", e)
            null
        } finally {
            try { renderer.close() } catch (_: Exception) {}
            try { pfd.close() } catch (_: Exception) {}
        }
    }
}
