package dev.androidbridge.core

sealed interface BridgeAuditEvent {
    val requestId: String
    data class Decision(
        override val requestId: String,
        val action: BridgeAction,
        val decision: AuthorizationDecision
    ) : BridgeAuditEvent
    data class Consent(override val requestId: String, val approved: Boolean) : BridgeAuditEvent
    data class Completed(override val requestId: String, val resultType: String) : BridgeAuditEvent
    data class Failed(override val requestId: String, val category: String) : BridgeAuditEvent
}

fun interface BridgeAudit {
    fun record(event: BridgeAuditEvent)
}
