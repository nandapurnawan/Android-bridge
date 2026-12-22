package dev.androidbridge.core

class BridgeCoordinator(
    private val policy: BridgeSecurityPolicy,
    private val consentProvider: ConsentProvider,
    private val executor: BridgeExecutor,
    private val audit: BridgeAudit
) {
    suspend fun submit(request: BridgeRequest): BridgeResult {
        val decision = policy.evaluate(request)
        audit.record(BridgeAuditEvent.Decision(request.requestId, request.action, decision))
        if (decision == AuthorizationDecision.DENY) {
            return BridgeResult.Rejected("Request rejected by security policy")
        }
        if (decision == AuthorizationDecision.REQUIRE_USER_CONFIRMATION) {
            val approved = consentProvider.confirm(request)
            audit.record(BridgeAuditEvent.Consent(request.requestId, approved))
            if (!approved) return BridgeResult.Rejected("User did not approve this action")
        }
        return try {
            executor.execute(request).also {
                audit.record(BridgeAuditEvent.Completed(request.requestId, it::class.simpleName ?: "Unknown"))
            }
        } catch (_: SecurityException) {
            audit.record(BridgeAuditEvent.Failed(request.requestId, "security"))
            BridgeResult.Rejected("Required Android permission was not granted")
        } catch (_: Exception) {
            audit.record(BridgeAuditEvent.Failed(request.requestId, "execution"))
            BridgeResult.Failure("The action could not be completed")
        }
    }
}
