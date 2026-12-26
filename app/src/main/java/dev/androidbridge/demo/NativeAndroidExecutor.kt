package dev.androidbridge.demo

import android.content.Context
import android.os.Build
import android.os.Environment
import android.os.StatFs
import dev.androidbridge.core.BridgeAction
import dev.androidbridge.core.BridgeExecutor
import dev.androidbridge.core.BridgeRequest
import dev.androidbridge.core.BridgeResult

/**
 * Executes the first read-only capabilities using public Android APIs.
 *
 * No shell, Termux, Shizuku, root, or broad storage permission is used.
 */
class NativeAndroidExecutor(
    context: Context
) : BridgeExecutor {
    private val appContext = context.applicationContext

    override suspend fun execute(request: BridgeRequest): BridgeResult {
        return when (request.action) {
            BridgeAction.READ_DEVICE_INFO -> readDeviceInfo()
            BridgeAction.READ_STORAGE_SUMMARY -> readStorageSummary()
            else -> BridgeResult.Rejected(
                "This action is not implemented by the native Android provider"
            )
        }
    }

    private fun readDeviceInfo(): BridgeResult.Success {
        val manufacturer = Build.MANUFACTURER.orEmpty()
        val model = Build.MODEL.orEmpty()
        val androidRelease = Build.VERSION.RELEASE.orEmpty()
        val sdk = Build.VERSION.SDK_INT

        return BridgeResult.Success(
            summary = "Manufacturer: $manufacturer; Model: $model; " +
                "Android: $androidRelease (API $sdk)"
        )
    }

    private fun readStorageSummary(): BridgeResult {
        return try {
            val stats = StatFs(Environment.getDataDirectory().absolutePath)
            val totalBytes = stats.totalBytes
            val availableBytes = stats.availableBytes
            val usedBytes = (totalBytes - availableBytes).coerceAtLeast(0L)

            BridgeResult.Success(
                summary = "Internal storage — total: ${formatBytes(totalBytes)}, " +
                    "used: ${formatBytes(usedBytes)}, " +
                    "available: ${formatBytes(availableBytes)}"
            )
        } catch (_: SecurityException) {
            BridgeResult.Rejected("Android denied access to storage statistics")
        } catch (_: Exception) {
            BridgeResult.Failure("Storage statistics are currently unavailable")
        }
    }

    private fun formatBytes(bytes: Long): String {
        val gib = bytes.toDouble() / (1024.0 * 1024.0 * 1024.0)
        return String.format(java.util.Locale.ROOT, "%.2f GiB", gib)
    }
}
