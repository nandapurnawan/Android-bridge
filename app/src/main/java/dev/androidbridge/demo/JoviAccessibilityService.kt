package dev.androidbridge.demo

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import dev.androidbridge.core.BridgeAction
import dev.androidbridge.core.BridgeExecutor
import dev.androidbridge.core.BridgeRequest
import dev.androidbridge.core.BridgeResult

/**
 * User-enabled UI capability. Android only binds this service after the user
 * explicitly enables it in system Accessibility settings.
 *
 * No global coordinate injection, lock-screen interaction, or permission-dialog
 * handling is implemented. Targets must be unique view IDs in the active window.
 */
class JoviAccessibilityService : AccessibilityService(), BridgeExecutor {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = Unit

    override fun onServiceConnected() {
        super.onServiceConnected()
        activeService = this
    }

    override fun onDestroy() {
        if (activeService === this) activeService = null
        super.onDestroy()
    }

    override suspend fun execute(request: BridgeRequest): BridgeResult {
        val targetId = request.targetViewId?.trim().orEmpty()
        if (targetId.isBlank() || targetId.length > MAX_VIEW_ID_LENGTH) {
            return BridgeResult.Rejected("A valid view resource ID is required")
        }
        val root = rootInActiveWindow
            ?: return BridgeResult.Rejected("No active app window is available")
        val matches = try {
            root.findAccessibilityNodeInfosByViewId(targetId)
        } catch (_: RuntimeException) {
            null
        } ?: return BridgeResult.Rejected("Target view could not be inspected")

        if (matches.size != 1) {
            matches.forEach { it.recycle() }
            return BridgeResult.Rejected("Target must match exactly one visible view")
        }

        val node = matches.single()
        return try {
            when (request.action) {
                BridgeAction.ACCESSIBILITY_CLICK -> clickNode(node)
                BridgeAction.ACCESSIBILITY_SCROLL_FORWARD -> scrollNode(node, forward = true)
                BridgeAction.ACCESSIBILITY_SCROLL_BACKWARD -> scrollNode(node, forward = false)
                BridgeAction.ACCESSIBILITY_SET_TEXT -> setNodeText(node, request.textValue)
                else -> BridgeResult.Rejected("Action is not supported by Accessibility")
            }
        } finally {
            node.recycle()
        }
    }

    private fun clickNode(target: AccessibilityNodeInfo): BridgeResult {
        var node: AccessibilityNodeInfo? = AccessibilityNodeInfo.obtain(target)
        return try {
            while (node != null) {
                if (node.isClickable && node.isEnabled) {
                    val ok = node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    return if (ok) BridgeResult.Success("Tap action sent to the selected view")
                    else BridgeResult.Rejected("Android declined the tap action")
                }
                val parent = node.parent
                node.recycle()
                node = parent
            }
            BridgeResult.Rejected("No clickable target or parent was found")
        } finally {
            node?.recycle()
        }
    }

    private fun scrollNode(target: AccessibilityNodeInfo, forward: Boolean): BridgeResult {
        if (!target.isScrollable || !target.isEnabled) {
            return BridgeResult.Rejected("Selected view is not scrollable")
        }
        val action = if (forward) AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
        else AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD
        return if (target.performAction(action)) BridgeResult.Success("Scroll action sent")
        else BridgeResult.Rejected("Android declined the scroll action")
    }

    private fun setNodeText(target: AccessibilityNodeInfo, value: String?): BridgeResult {
        val text = value ?: return BridgeResult.Rejected("Text value is required")
        if (text.length > MAX_TEXT_LENGTH) {
            return BridgeResult.Rejected("Text exceeds the 500 character safety limit")
        }
        if (!target.isEditable || !target.isEnabled || target.isPassword) {
            return BridgeResult.Rejected("Target is not an eligible non-password text field")
        }
        val args = android.os.Bundle().apply {
            putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
        }
        return if (target.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)) {
            BridgeResult.Success("Text entered into the selected field")
        } else {
            BridgeResult.Rejected("Android declined the text action")
        }
    }

    companion object {
        private const val MAX_VIEW_ID_LENGTH = 240
        private const val MAX_TEXT_LENGTH = 500

        @Volatile
        private var activeService: JoviAccessibilityService? = null

        fun isEnabledAndConnected(): Boolean = activeService != null

        fun executorOrNull(): BridgeExecutor? = activeService
    }
}
