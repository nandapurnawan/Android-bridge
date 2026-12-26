package dev.androidbridge.android

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import dev.androidbridge.core.BridgeAction
import dev.androidbridge.core.BridgeExecutor
import dev.androidbridge.core.BridgeRequest
import dev.androidbridge.core.BridgeResult

/**
 * Narrow Android-native provider for read-only device capabilities.
 *
 * This provider intentionally does not execute shell commands, launch arbitrary
 * activities, enumerate installed apps, or change system settings.
 */
class AndroidCapabilityExecutor(context: Context) : BridgeExecutor {
    private val appContext = context.applicationContext

    override suspend fun execute(request: BridgeRequest): BridgeResult {
        return when (request.action) {
            BridgeAction.READ_DEVICE_INFO -> readDeviceInfo()
            BridgeAction.READ_STORAGE_SUMMARY -> readStorageSummary()
            BridgeAction.READ_BATTERY_STATUS -> readBatteryStatus()
            else -> BridgeResult.Rejected("This Android provider does not support the requested action")
        }
    }

    private fun readDeviceInfo(): BridgeResult {
        val supportedAbi = Build.SUPPORTED_ABIS.firstOrNull() ?: "unknown"
        val summary = listOf(
            "Manufacturer: ${Build.MANUFACTURER}",
            "Model: ${Build.MODEL}",
            "Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            "ABI: $supportedAbi"
        ).joinToString("\n")
        return BridgeResult.Success(summary)
    }

    private fun readStorageSummary(): BridgeResult {
        val stats = StatFs(Environment.getDataDirectory().absolutePath)
        val total = stats.totalBytes
        val available = stats.availableBytes
        val used = (total - available).coerceAtLeast(0L)
        val summary = "Internal storage — total: ${formatBytes(total)}, used: ${formatBytes(used)}, available: ${formatBytes(available)}"
        return BridgeResult.Success(summary)
    }

    private fun readBatteryStatus(): BridgeResult {
        val manager = appContext.getSystemService(BatteryManager::class.java)
            ?: return BridgeResult.Failure("Battery service is unavailable")
        val level = manager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        if (level !in 0..100) {
            return BridgeResult.Failure("Battery level is unavailable on this device")
        }

        @Suppress("DEPRECATION")
        val intent = appContext.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val state = if (charging) "charging" else "not charging"
        return BridgeResult.Success("Battery: $level% ($state)")
    }

    private fun formatBytes(bytes: Long): String {
        val gib = bytes / (1024.0 * 1024.0 * 1024.0)
        return String.format(java.util.Locale.US, "%.2f GiB", gib)
    }
}
