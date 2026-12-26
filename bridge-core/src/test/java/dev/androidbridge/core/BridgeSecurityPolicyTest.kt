package dev.androidbridge.core

import org.junit.Assert.assertEquals
import org.junit.Test

class BridgeSecurityPolicyTest {
    private val policy = BridgeSecurityPolicy()

    @Test
    fun uiControlActionsRequireExplicitConfirmation() {
        val requests = listOf(
            BridgeRequest("tap", BridgeAction.CONTROL_TAP, "local-agent", BridgePayload.Point(10f, 20f)),
            BridgeRequest("swipe", BridgeAction.CONTROL_SWIPE, "local-agent", BridgePayload.Swipe(1f, 2f, 3f, 4f)),
            BridgeRequest("scroll", BridgeAction.CONTROL_SCROLL, "local-agent", BridgePayload.Scroll(10f, 20f, 100)),
            BridgeRequest("back", BridgeAction.CONTROL_BACK, "local-agent")
        )

        requests.forEach { request ->
            assertEquals(AuthorizationDecision.REQUIRE_USER_CONFIRMATION, policy.evaluate(request))
        }
    }

    @Test
    fun blankRequestIdentityIsDenied() {
        assertEquals(
            AuthorizationDecision.DENY,
            policy.evaluate(BridgeRequest("", BridgeAction.CONTROL_BACK, "local-agent"))
        )
        assertEquals(
            AuthorizationDecision.DENY,
            policy.evaluate(BridgeRequest("req-2", BridgeAction.CONTROL_BACK, " "))
        )
    }

    @Test
    fun mismatchedOrUnsafeGesturePayloadIsDenied() {
        assertEquals(
            AuthorizationDecision.DENY,
            policy.evaluate(BridgeRequest("req-3", BridgeAction.CONTROL_TAP, "agent"))
        )
        assertEquals(
            AuthorizationDecision.DENY,
            policy.evaluate(
                BridgeRequest("req-4", BridgeAction.CONTROL_TAP, "agent", BridgePayload.Point(Float.NaN, 10f))
            )
        )
        assertEquals(
            AuthorizationDecision.DENY,
            policy.evaluate(
                BridgeRequest("req-5", BridgeAction.CONTROL_SCROLL, "agent", BridgePayload.Scroll(5f, 5f, 9_000))
            )
        )
    }

    @Test
    fun visiblePointerMovementDoesNotRequireConfirmation() {
        assertEquals(
            AuthorizationDecision.ALLOW_WITHOUT_PROMPT,
            policy.evaluate(
                BridgeRequest("move", BridgeAction.CONTROL_MOVE, "local-agent", BridgePayload.Point(10f, 20f))
            )
        )
    }

    @Test
    fun readOnlyDeviceInformationDoesNotRequireConfirmation() {
        assertEquals(
            AuthorizationDecision.ALLOW_WITHOUT_PROMPT,
            policy.evaluate(BridgeRequest("req-6", BridgeAction.READ_DEVICE_INFO, "local-agent"))
        )
    }
}
