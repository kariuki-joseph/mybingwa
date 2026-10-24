package com.onebingwa.app.overlay.infrastructure

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageView
import com.onebingwa.app.MainActivity
import com.onebingwa.app.R
import com.onebingwa.app.domain.utils.PermissionHelper
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Uber-style floating bubble that draws over other apps while the worker is Running.
 * Tap opens [MainActivity]; drag to reposition (snaps to nearest horizontal edge).
 */
class FloatingBubbleService : Service() {

    private var windowManager: WindowManager? = null
    private var bubbleView: View? = null
    private var layoutParams: WindowManager.LayoutParams? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        if (!PermissionHelper.canDrawOverlays(this)) {
            stopSelf()
            return
        }
        showBubble()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!PermissionHelper.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (bubbleView == null) {
            showBubble()
        }
        return START_STICKY
    }

    override fun onDestroy() {
        removeBubble()
        super.onDestroy()
    }

    private fun showBubble() {
        if (bubbleView != null) return

        val wm = getSystemService(WINDOW_SERVICE) as WindowManager
        windowManager = wm

        val sizePx = (56 * resources.displayMetrics.density).roundToInt()
        val paddingPx = (8 * resources.displayMetrics.density).roundToInt()

        val container = FrameLayout(this).apply {
            setBackgroundResource(R.drawable.floating_bubble_background)
            elevation = 8 * resources.displayMetrics.density
        }
        val icon = ImageView(this).apply {
            setImageResource(R.drawable.ic_launcher)
            scaleType = ImageView.ScaleType.CENTER_CROP
            setPadding(paddingPx, paddingPx, paddingPx, paddingPx)
            contentDescription = getString(R.string.app_name)
        }
        container.addView(
            icon,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT,
            ),
        )

        val params = WindowManager.LayoutParams(
            sizePx,
            sizePx,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                    WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x =
                resources.displayMetrics.widthPixels - sizePx - (16 * resources.displayMetrics.density).roundToInt()
            y = (resources.displayMetrics.heightPixels * 0.35f).roundToInt()
        }

        container.setOnTouchListener(BubbleTouchListener(params))
        wm.addView(container, params)
        bubbleView = container
        layoutParams = params
    }

    private fun removeBubble() {
        val view = bubbleView ?: return
        runCatching { windowManager?.removeView(view) }
        bubbleView = null
        layoutParams = null
        windowManager = null
    }

    private fun openApp() {
        val launch = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
        }
        startActivity(launch)
    }

    private inner class BubbleTouchListener(
        private val params: WindowManager.LayoutParams,
    ) : View.OnTouchListener {
        private var initialX = 0
        private var initialY = 0
        private var touchX = 0f
        private var touchY = 0f
        private var moved = false

        override fun onTouch(v: View, event: MotionEvent): Boolean {
            val wm = windowManager ?: return false
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    touchX = event.rawX
                    touchY = event.rawY
                    moved = false
                    return true
                }

                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - touchX).roundToInt()
                    val dy = (event.rawY - touchY).roundToInt()
                    if (abs(dx) > CLICK_SLOP_PX || abs(dy) > CLICK_SLOP_PX) {
                        moved = true
                    }
                    params.x = initialX + dx
                    params.y = initialY + dy
                    wm.updateViewLayout(v, params)
                    return true
                }

                MotionEvent.ACTION_UP -> {
                    if (!moved) {
                        openApp()
                    } else {
                        snapToNearestEdge(v, params)
                    }
                    return true
                }
            }
            return false
        }

        private fun snapToNearestEdge(v: View, params: WindowManager.LayoutParams) {
            val wm = windowManager ?: return
            val screenWidth = resources.displayMetrics.widthPixels
            val bubbleWidth = params.width
            val margin = (12 * resources.displayMetrics.density).roundToInt()
            val centerX = params.x + bubbleWidth / 2
            params.x = if (centerX < screenWidth / 2) {
                margin
            } else {
                screenWidth - bubbleWidth - margin
            }
            val maxY = resources.displayMetrics.heightPixels - params.height - margin
            params.y = params.y.coerceIn(margin, maxY.coerceAtLeast(margin))
            wm.updateViewLayout(v, params)
        }
    }

    companion object {
        private const val CLICK_SLOP_PX = 12

        fun start(context: Context) {
            if (!PermissionHelper.canDrawOverlays(context)) return
            val appContext = context.applicationContext
            appContext.startService(Intent(appContext, FloatingBubbleService::class.java))
        }

        fun stop(context: Context) {
            context.applicationContext.stopService(
                Intent(context.applicationContext, FloatingBubbleService::class.java),
            )
        }
    }
}
