package dev.androidbridge.core

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BridgeCoordinatorTest {
    private val request = BridgeRequest(
        requestId = "test-tap",
        action = BridgeAction.CONTROL_TAP,
        requester = "unit-test",
        payload = BridgePayload.Point(20f, 30f)
    )

    @Test
    fun deniedConsentNeverCallsExecutor() = runBlocking {
        var executed = false
        val coordinator = BridgeCoordinator(
            policy = BridgeSecurityPolicy(),
            consentProvider = ConsentProvider { false },
            executor = object : BridgeExecutor {
                override suspend fun execute(request: BridgeRequest): BridgeResult {
                    executed = true
                    return BridgeResult.Success("unexpected")
                }
            },
            audit = BridgeAudit { }
        )

        val result = coordinator.submit(request)

        assertTrue(result is BridgeResult.Rejected)
        assertFalse(executed)
    }

    @Test
    fun approvedConsentAllowsExecutorToRun() = runBlocking {
        var executed = false
        val coordinator = BridgeCoordinator(
            policy = BridgeSecurityPolicy(),
            consentProvider = ConsentProvider { true },
            executor = object : BridgeExecutor {
                override suspend fun execute(request: BridgeRequest): BridgeResult {
                    executed = true
                    return BridgeResult.Success("completed")
                }
            },
            audit = BridgeAudit { }
        )

        val result = coordinator.submit(request)

        assertTrue(executed)
        assertEquals(BridgeResult.Success("completed"), result)
    }
}
