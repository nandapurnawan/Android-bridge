package dev.androidbridge.core

/** Typed capabilities only. Never add an arbitrary-shell action. */
enum class BridgeAction {
    READ_DEVICE_INFO,
    LIST_INSTALLED_PACKAGES,
    READ_STORAGE_SUMMARY,
    OPEN_APP_SETTINGS,
    CONTROL_TAP,
    CONTROL_SWIPE,
    CONTROL_BACK
}

data class BridgeRequest(
    val requestId: String,
    val action: BridgeAction,
    val requester: String
)

enum class AuthorizationDecision {
    ALLOW_WITHOUT_PROMPT,
    REQUIRE_USER_CONFIRMATION,
    DENY
}

fun interface ConsentProvider {
    suspend fun confirm(request: BridgeRequest): Boolean
}

interface BridgeExecutor {
    suspend fun execute(request: BridgeRequest): BridgeResult
}

sealed interface BridgeResult {
    data class Success(val summary: String) : BridgeResult
    data class Rejected(val reason: String) : BridgeResult
    data class Failure(val safeMessage: String) : BridgeResult
}
