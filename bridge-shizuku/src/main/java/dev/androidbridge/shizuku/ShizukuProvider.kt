package dev.androidbridge.shizuku

/** Provider boundary only; official SDK binding is a later milestone. */
data class ProviderStatus(
    val installed: Boolean,
    val serviceRunning: Boolean,
    val permissionGranted: Boolean,
    val detail: String
) {
    val usable: Boolean get() = installed && serviceRunning && permissionGranted
}

interface ShizukuProvider {
    fun status(): ProviderStatus
}
