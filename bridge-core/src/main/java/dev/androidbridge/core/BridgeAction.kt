package dev.androidbridge.core

/** Typed capabilities only. Never add an arbitrary-shell action. */
enum class BridgeAction {
    READ_DEVICE_INFO,
    READ_BATTERY_STATUS,
    LIST_INSTALLED_PACKAGES,
    READ_STORAGE_SUMMARY,
    OPEN_APP_SETTINGS,
    ACCESSIBILITY_CLICK,
    ACCESSIBILITY_SCROLL_FORWARD,
    ACCESSIBILITY_SCROLL_BACKWARD,
    ACCESSIBILITY_SET_TEXT
}

data class BridgeRequest(
    val requestId: String,
    val action: BridgeAction,
    val requester: String,
    /** Android resource ID of exactly one target view; never a free-form selector. */
    val targetViewId: String? = null,
    /** Used only by ACCESSIBILITY_SET_TEXT and limited by the provider. */
    val textValue: String? = null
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
