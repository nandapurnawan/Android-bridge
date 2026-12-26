package dev.androidbridge.core

import org.junit.Assert.assertEquals
import org.junit.Test

class BridgeSecurityPolicyTest {
    private val policy = BridgeSecurityPolicy()

    @Test
    fun blankRequestIdIsDenied() {
        val request = BridgeRequest("", BridgeAction.READ_DEVICE_INFO, "test")
        assertEquals(AuthorizationDecision.DENY, policy.evaluate(request))
    }

    @Test
    fun blankRequesterIsDenied() {
        val request = BridgeRequest("request-1", BridgeAction.READ_DEVICE_INFO, " ")
        assertEquals(AuthorizationDecision.DENY, policy.evaluate(request))
    }

    @Test
    fun readOnlyDiagnosticsDoNotRequirePrompt() {
        val actions = listOf(
            BridgeAction.READ_DEVICE_INFO,
            BridgeAction.READ_BATTERY_STATUS,
            BridgeAction.READ_STORAGE_SUMMARY
        )
        actions.forEach { action ->
            val request = BridgeRequest("request-${action.name}", action, "test")
            assertEquals(
                "Unexpected policy for $action",
                AuthorizationDecision.ALLOW_WITHOUT_PROMPT,
                policy.evaluate(request)
            )
        }
    }

    @Test
    fun sensitiveAndAccessibilityActionsRequireConfirmation() {
        val actions = listOf(
            BridgeAction.LIST_INSTALLED_PACKAGES,
            BridgeAction.OPEN_APP_SETTINGS,
            BridgeAction.ACCESSIBILITY_CLICK,
            BridgeAction.ACCESSIBILITY_SCROLL_FORWARD,
            BridgeAction.ACCESSIBILITY_SCROLL_BACKWARD,
            BridgeAction.ACCESSIBILITY_SET_TEXT
        )
        actions.forEach { action ->
            val request = BridgeRequest("request-${action.name}", action, "test")
            assertEquals(
                "Unexpected policy for $action",
                AuthorizationDecision.REQUIRE_USER_CONFIRMATION,
                policy.evaluate(request)
            )
        }
    }
}
