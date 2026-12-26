package dev.androidbridge.demo.control

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import kotlin.math.max
import kotlin.math.min

/**
 * Opt-in, bounded UI gesture provider.
 * Inactive by default; no screen text inspection, text entry, or screen capture.
 */
class AgentAccessibilityService : AccessibilityService() {
    @Volatile
    private var sessionActive = false

    val isControlSessionActive: Boolean
        get() = sessionActive

    private var windowManager: WindowManager? = null
    private var cursorView: View? = null
    private var cursorParams: WindowManager.LayoutParams? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        current = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = stopControlSession()

    override fun onDestroy() {
        stopControlSession()
        if (current === this) current = null
        super.onDestroy()
    }

    /** Called only after an explicit in-app Start Control action. */
    fun startControlSession(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N || windowManager == null) return false
        sessionActive = true
        if (!showCursor()) {
            sessionActive = false
            return false
        }
        return true
    }

    /** Immediately disables gesture dispatch and removes the cursor. */
    fun stopControlSession() {
        sessionActive = false
        removeCursor()
    }

    fun tap(x: Float, y: Float, onResult: ((Boolean) -> Unit)? = null): Boolean {
        if (!sessionActive || !isInsideScreen(x, y)) return false
        moveCursor(x, y)
        val path = Path().apply { moveTo(x, y) }
        return dispatchBoundedGesture(path, 90L, onResult)
    }

    fun swipe(
        startX: Float,
        startY: Float,
        endX: Float,
        endY: Float,
        durationMs: Long = 350L,
        onResult: ((Boolean) -> Unit)? = null
    ): Boolean {
        if (!sessionActive ||
            !isInsideScreen(startX, startY) ||
            !isInsideScreen(endX, endY)
        ) return false

        moveCursor(endX, endY)
        val path = Path().apply {
            moveTo(startX, startY)
            lineTo(endX, endY)
        }
        return dispatchBoundedGesture(
            path,
            durationMs.coerceIn(MIN_GESTURE_MS, MAX_GESTURE_MS),
            onResult
        )
    }

    fun scroll(
        x: Float,
        y: Float,
        distanceY: Int,
        durationMs: Long = 350L,
        onResult: ((Boolean) -> Unit)? = null
    ): Boolean {
        val maxDistance = resources.displayMetrics.heightPixels / 2
        if (!sessionActive || !isInsideScreen(x, y) ||
            distanceY == 0 || kotlin.math.abs(distanceY.toLong()) > maxDistance.toLong()
        ) return false

        val endY = (y + distanceY).coerceIn(0f, (resources.displayMetrics.heightPixels - 1).toFloat())
        if (endY == y) return false
        moveCursor(x, endY)
        val path = Path().apply {
            moveTo(x, y)
            lineTo(x, endY)
        }
        return dispatchBoundedGesture(
            path,
            durationMs.coerceIn(MIN_GESTURE_MS, MAX_GESTURE_MS),
            onResult
        )
    }

    fun back(): Boolean {
        if (!sessionActive) return false
        return performGlobalAction(GLOBAL_ACTION_BACK)
    }

    private fun dispatchBoundedGesture(
        path: Path,
        durationMs: Long,
        onResult: ((Boolean) -> Unit)?
    ): Boolean {
        if (!sessionActive || Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return false
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0L, durationMs))
            .build()
        return dispatchGesture(
            gesture,
            object : GestureResultCallback() {
                override fun onCompleted(gestureDescription: GestureDescription?) {
                    onResult?.invoke(true)
                }

                override fun onCancelled(gestureDescription: GestureDescription?) {
                    onResult?.invoke(false)
                }
            },
            null
        )
    }

    private fun isInsideScreen(x: Float, y: Float): Boolean {
        val metrics = resources.displayMetrics
        return x.isFinite() && y.isFinite() &&
            x >= 0f && y >= 0f &&
            x < metrics.widthPixels && y < metrics.heightPixels
    }

    private fun showCursor(): Boolean {
        if (cursorView != null) return true
        val size = (24f * resources.displayMetrics.density).toInt().coerceAtLeast(1)
        val dot = CursorDot(this)
        val params = WindowManager.LayoutParams(
            size,
            size,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = 0
        }
        return try {
            windowManager?.addView(dot, params)
            cursorView = dot
            cursorParams = params
            cursorView != null
        } catch (_: RuntimeException) {
            cursorView = null
            cursorParams = null
            false
        }
    }

    /** Moves only the visible marker; it does not touch or activate anything on screen. */
    fun movePointer(x: Float, y: Float): Boolean {
        if (!sessionActive || !isInsideScreen(x, y)) return false
        moveCursor(x, y)
        return sessionActive && cursorView != null
    }

    private fun moveCursor(x: Float, y: Float) {
        val view = cursorView ?: return
        val params = cursorParams ?: return
        val size = view.layoutParams.width
        val metrics = resources.displayMetrics
        params.x = min(max(0, x.toInt() - size / 2), max(0, metrics.widthPixels - size))
        params.y = min(max(0, y.toInt() - size / 2), max(0, metrics.heightPixels - size))
        try {
            windowManager?.updateViewLayout(view, params)
        } catch (_: RuntimeException) {
            stopControlSession()
        }
    }

    private fun removeCursor() {
        val view = cursorView ?: return
        try {
            windowManager?.removeView(view)
        } catch (_: RuntimeException) {
            // Android may already have removed the overlay.
        } finally {
            cursorView = null
            cursorParams = null
        }
    }

    private class CursorDot(context: android.content.Context) : View(context) {
        private val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(124, 92, 255)
            style = android.graphics.Paint.Style.FILL
        }

        override fun onDraw(canvas: android.graphics.Canvas) {
            super.onDraw(canvas)
            val radius = min(width, height) / 2f
            canvas.drawCircle(width / 2f, height / 2f, radius, paint)
        }
    }

    companion object {
        @Volatile
        var current: AgentAccessibilityService? = null
            private set

        private const val MIN_GESTURE_MS = 100L
        private const val MAX_GESTURE_MS = 1_500L
    }
}
