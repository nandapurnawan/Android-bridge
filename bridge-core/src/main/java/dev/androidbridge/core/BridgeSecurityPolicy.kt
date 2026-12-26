package dev.androidbridge.core

/** Conservative policy: review this mapping whenever an action is added. */
class BridgeSecurityPolicy {
    fun evaluate(request: BridgeRequest): AuthorizationDecision {
        if (request.requestId.isBlank() || request.requester.isBlank()) {
            return AuthorizationDecision.DENY
        }
        return when (request.action) {
            BridgeAction.READ_DEVICE_INFO,
            BridgeAction.READ_BATTERY_STATUS,
            BridgeAction.READ_STORAGE_SUMMARY -> AuthorizationDecision.ALLOW_WITHOUT_PROMPT
            BridgeAction.LIST_INSTALLED_PACKAGES,
            BridgeAction.OPEN_APP_SETTINGS,
            BridgeAction.ACCESSIBILITY_CLICK,
            BridgeAction.ACCESSIBILITY_SCROLL_FORWARD,
            BridgeAction.ACCESSIBILITY_SCROLL_BACKWARD,
            BridgeAction.ACCESSIBILITY_SET_TEXT -> AuthorizationDecision.REQUIRE_USER_CONFIRMATION
        }
    }
}
