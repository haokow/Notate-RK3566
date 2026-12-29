package com.alexdremov.notate.rk

import android.os.Build
import android.view.View
import com.onyx.android.sdk.api.device.EpdDeviceManager
import com.onyx.android.sdk.api.device.epd.EpdController
import com.onyx.android.sdk.api.device.epd.UpdateMode

/**
 * Runtime compatibility guard for non-Onyx E-Ink devices (e.g., Yunsi Zhixue / Rockchip RK3566).
 * All Onyx SDK hardware calls are skipped safely on non-Onyx hardware so the app never crashes.
 */
object OnyxCompat {
    val isOnyxDevice: Boolean by lazy {
        Build.MANUFACTURER.equals("ONYX", ignoreCase = true) ||
            Build.BRAND.equals("ONYX", ignoreCase = true)
    }

    fun enterAnimationUpdate(clear: Boolean = true) {
        if (!isOnyxDevice) return
        try {
            EpdDeviceManager.enterAnimationUpdate(clear)
        } catch (_: Throwable) {}
    }

    fun exitAnimationUpdate(clear: Boolean = true) {
        if (!isOnyxDevice) return
        try {
            EpdDeviceManager.exitAnimationUpdate(clear)
        } catch (_: Throwable) {}
    }

    fun invalidate(view: View, mode: UpdateMode) {
        if (!isOnyxDevice) {
            view.postInvalidate()
            return
        }
        try {
            EpdController.invalidate(view, mode)
        } catch (_: Throwable) {
            view.postInvalidate()
        }
    }

    fun invalidate(view: View, left: Int, top: Int, right: Int, bottom: Int, mode: UpdateMode) {
        if (!isOnyxDevice) {
            view.postInvalidate(left, top, right, bottom)
            return
        }
        try {
            EpdController.invalidate(view, left, top, right, bottom, mode)
        } catch (_: Throwable) {
            view.postInvalidate(left, top, right, bottom)
        }
    }

    fun setViewDefaultUpdateMode(view: View, mode: UpdateMode) {
        if (!isOnyxDevice) return
        try {
            EpdController.setViewDefaultUpdateMode(view, mode)
        } catch (_: Throwable) {}
    }

    fun setDisplayScheme(scheme: Int) {
        if (!isOnyxDevice) return
        try {
            EpdController.setDisplayScheme(scheme)
        } catch (_: Throwable) {}
    }

    fun enterScribbleMode(view: View) {
        if (!isOnyxDevice) return
        try {
            EpdController.enterScribbleMode(view)
        } catch (_: Throwable) {}
    }

    fun leaveScribbleMode(view: View) {
        if (!isOnyxDevice) return
        try {
            EpdController.leaveScribbleMode(view)
        } catch (_: Throwable) {}
    }

    fun setScreenHandWritingPenState(view: View, state: Int) {
        if (!isOnyxDevice) return
        try {
            EpdController.setScreenHandWritingPenState(view, state)
        } catch (_: Throwable) {}
    }

    fun getMaxTouchPressure(): Float {
        if (!isOnyxDevice) return 1.0f
        return try {
            val v = EpdController.getMaxTouchPressure()
            if (v > 0f) v else 4096f
        } catch (_: Throwable) {
            4096f
        }
    }
}
