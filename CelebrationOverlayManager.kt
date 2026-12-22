package com.siuuunotifier.app

import android.content.Context
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager

class CelebrationOverlayManager(private val context: Context) {

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val mainHandler = Handler(Looper.getMainLooper())
    private val soundManager = CelebrationSoundManager(context)
    private var currentOverlay: PixelRonaldoView? = null
    private val removeRunnable = Runnable { removeOverlay() }

    fun showCelebration() {
        if (!PreferencesStore.isOverlayEnabled(context)) return
        if (!Settings.canDrawOverlays(context)) return

        mainHandler.post {
            removeOverlay()

            val density = context.resources.displayMetrics.density
            val sizePx = (78 * density).toInt()
            val rightOffsetPx = (44 * density).toInt() // Right beside the battery icon!

            val params = WindowManager.LayoutParams(
                sizePx,
                sizePx,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.TOP or Gravity.END
                x = rightOffsetPx
                y = 0
            }

            val view = PixelRonaldoView(
                context = context,
                kitKey = PreferencesStore.getKit(context),
                showLabel = true
            )
            try {
                windowManager.addView(view, params)
                currentOverlay = view
                soundManager.playCelebrationSound()
                mainHandler.postDelayed(removeRunnable, 2400L)
            } catch (_: Exception) {
            }
        }
    }

    private fun removeOverlay() {
        mainHandler.removeCallbacks(removeRunnable)
        currentOverlay?.let {
            try {
                windowManager.removeView(it)
            } catch (_: Exception) {
            }
        }
        currentOverlay = null
    }
}
