package dev.androidbridge.core

import org.junit.Assert.assertEquals
import org.junit.Test

class BridgeSecurityPolicyTest {
    private val policy = BridgeSecurityPolicy()

    @Test
    fun uiControlActionsRequireExplicitConfirmation() {
        val actions = listOf(
            BridgeAction.CONTROL_TAP,
            BridgeAction.CONTROL_SWIPE,
            BridgeAction.CONTROL_BACK
        )

        actions.forEach { action ->
            assertEquals(
                AuthorizationDecision.REQUIRE_USER_CONFIRMATION,
                policy.evaluate(BridgeRequest("req-1", action, "local-agent"))
            )
        }
    }

    @Test
    fun blankRequestIdentityIsDenied() {
        assertEquals(
            AuthorizationDecision.DENY,
            policy.evaluate(BridgeRequest("", BridgeAction.CONTROL_TAP, "local-agent"))
        )
        assertEquals(
            AuthorizationDecision.DENY,
            policy.evaluate(BridgeRequest("req-2", BridgeAction.CONTROL_TAP, " "))
        )
    }

    @Test
    fun readOnlyDeviceInformationDoesNotRequireConfirmation() {
        assertEquals(
            AuthorizationDecision.ALLOW_WITHOUT_PROMPT,
            policy.evaluate(BridgeRequest("req-3", BridgeAction.READ_DEVICE_INFO, "local-agent"))
        )
    }
}
