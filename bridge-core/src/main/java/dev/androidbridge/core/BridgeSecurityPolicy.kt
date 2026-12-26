package dev.androidbridge.core

/** Conservative policy: review this mapping whenever an action is added. */
class BridgeSecurityPolicy {
    fun evaluate(request: BridgeRequest): AuthorizationDecision {
        if (request.requestId.isBlank() || request.requester.isBlank()) {
            return AuthorizationDecision.DENY
        }

        val payloadValid = when (request.action) {
            BridgeAction.CONTROL_MOVE,
            BridgeAction.CONTROL_TAP -> (request.payload as? BridgePayload.Point)
                ?.let { it.x.isFinite() && it.y.isFinite() && it.x >= 0f && it.y >= 0f } == true
            BridgeAction.CONTROL_SWIPE -> (request.payload as? BridgePayload.Swipe)
                ?.let {
                    it.startX.isFinite() && it.startY.isFinite() &&
                        it.endX.isFinite() && it.endY.isFinite() &&
                        it.startX >= 0f && it.startY >= 0f &&
                        it.endX >= 0f && it.endY >= 0f &&
                        it.durationMs in 100L..1_500L
                } == true
            BridgeAction.CONTROL_SCROLL -> (request.payload as? BridgePayload.Scroll)
                ?.let {
                    it.x.isFinite() && it.y.isFinite() &&
                        it.x >= 0f && it.y >= 0f &&
                        it.distanceY != 0 &&
                        kotlin.math.abs(it.distanceY.toLong()) <= 2_000L &&
                        it.durationMs in 100L..1_500L
                } == true
            BridgeAction.CONTROL_BACK -> request.payload == BridgePayload.Empty
            else -> request.payload == BridgePayload.Empty
        }
        if (!payloadValid) return AuthorizationDecision.DENY

        return when (request.action) {
            BridgeAction.READ_DEVICE_INFO,
            BridgeAction.READ_STORAGE_SUMMARY,
            BridgeAction.CONTROL_MOVE -> AuthorizationDecision.ALLOW_WITHOUT_PROMPT
            BridgeAction.LIST_INSTALLED_PACKAGES,
            BridgeAction.OPEN_APP_SETTINGS,
            BridgeAction.CONTROL_MOVE,
            BridgeAction.CONTROL_TAP,
            BridgeAction.CONTROL_SWIPE,
            BridgeAction.CONTROL_SCROLL,
            BridgeAction.CONTROL_BACK -> AuthorizationDecision.REQUIRE_USER_CONFIRMATION
        }
    }
}
