package dev.androidbridge.demo.control

import dev.androidbridge.core.BridgeAction
import dev.androidbridge.core.BridgeExecutor
import dev.androidbridge.core.BridgePayload
import dev.androidbridge.core.BridgeRequest
import dev.androidbridge.core.BridgeResult
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

/**
 * Maps typed, already-authorized BridgeRequests to the local AccessibilityService.
 * Consent is handled by BridgeCoordinator before this executor is called.
 */
class AgentAccessibilityExecutor : BridgeExecutor {
    override suspend fun execute(request: BridgeRequest): BridgeResult {
        val service = AgentAccessibilityService.current
            ?: return BridgeResult.Rejected("Accessibility service is not connected")

        if (!service.isControlSessionActive) {
            return BridgeResult.Rejected("Agent Control session is not active")
        }

        return when (request.action) {
            BridgeAction.CONTROL_MOVE -> {
                val point = request.payload as? BridgePayload.Point
                    ?: return BridgeResult.Rejected("Pointer coordinates are missing")
                if (service.movePointer(point.x, point.y)) {
                    BridgeResult.Success("Visible pointer moved")
                } else {
                    BridgeResult.Rejected("Pointer coordinates are outside the active screen")
                }
            }
            BridgeAction.CONTROL_TAP -> {
                val point = request.payload as? BridgePayload.Point
                    ?: return BridgeResult.Rejected("Tap coordinates are missing")
                awaitGesture { callback ->
                    service.tap(point.x, point.y, callback)
                }
            }
            BridgeAction.CONTROL_SWIPE -> {
                val swipe = request.payload as? BridgePayload.Swipe
                    ?: return BridgeResult.Rejected("Swipe coordinates are missing")
                awaitGesture { callback ->
                    service.swipe(
                        swipe.startX, swipe.startY, swipe.endX, swipe.endY,
                        swipe.durationMs, callback
                    )
                }
            }
            BridgeAction.CONTROL_SCROLL -> {
                val scroll = request.payload as? BridgePayload.Scroll
                    ?: return BridgeResult.Rejected("Scroll parameters are missing")
                awaitGesture { callback ->
                    service.scroll(
                        scroll.x, scroll.y, scroll.distanceY,
                        scroll.durationMs, callback
                    )
                }
            }
            BridgeAction.CONTROL_BACK -> {
                if (service.back()) BridgeResult.Success("Back action dispatched")
                else BridgeResult.Failure("Android did not accept the Back action")
            }
            else -> BridgeResult.Rejected("This provider only executes Agent Control actions")
        }
    }

    private suspend fun awaitGesture(
        dispatch: (((Boolean) -> Unit) -> Boolean)
    ): BridgeResult = suspendCancellableCoroutine { continuation ->
        val accepted = dispatch { completed ->
            if (continuation.isActive) {
                continuation.resume(
                    if (completed) BridgeResult.Success("Gesture completed by Android")
                    else BridgeResult.Failure("Android cancelled the gesture")
                )
            }
        }
        if (!accepted && continuation.isActive) {
            continuation.resume(BridgeResult.Failure("Android rejected the gesture"))
        }
    }
}
