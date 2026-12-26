package dev.androidbridge.core

/** Conservative policy: review this mapping whenever an action is added. */
class BridgeSecurityPolicy {
    fun evaluate(request: BridgeRequest): AuthorizationDecision {
        if (request.requestId.isBlank() || request.requester.isBlank()) {
            return AuthorizationDecision.DENY
        }
        return when (request.action) {
            BridgeAction.READ_DEVICE_INFO,
            BridgeAction.READ_STORAGE_SUMMARY -> AuthorizationDecision.ALLOW_WITHOUT_PROMPT
            BridgeAction.LIST_INSTALLED_PACKAGES,
            BridgeAction.OPEN_APP_SETTINGS,
            BridgeAction.CONTROL_TAP,
            BridgeAction.CONTROL_SWIPE,
            BridgeAction.CONTROL_BACK -> AuthorizationDecision.REQUIRE_USER_CONFIRMATION
        }
    }
}
