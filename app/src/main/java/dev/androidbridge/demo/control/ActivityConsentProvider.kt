package dev.androidbridge.demo.control

import android.app.Activity
import android.app.AlertDialog
import dev.androidbridge.core.BridgePayload
import dev.androidbridge.core.BridgeRequest
import dev.androidbridge.core.ConsentProvider
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/** Explicit local confirmation; never approves an action automatically. */
class ActivityConsentProvider(
    private val activity: Activity
) : ConsentProvider {
    override suspend fun confirm(request: BridgeRequest): Boolean =
        suspendCancellableCoroutine { continuation ->
            var dialog: AlertDialog? = null

            activity.runOnUiThread {
                if (activity.isFinishing || activity.isDestroyed || !continuation.isActive) {
                    if (continuation.isActive) continuation.resume(false)
                    return@runOnUiThread
                }

                val detail = when (val payload = request.payload) {
                    is BridgePayload.Point -> if (request.action.name == "CONTROL_MOVE") {
                        "Pindahkan penunjuk ke koordinat (${payload.x.toInt()}, ${payload.y.toInt()}); tidak ada sentuhan yang dijalankan."
                    } else {
                        "Ketuk pada koordinat (${payload.x.toInt()}, ${payload.y.toInt()})."
                    }
                    is BridgePayload.Swipe ->
                        "Geser dari (${payload.startX.toInt()}, ${payload.startY.toInt()}) " +
                            "ke (${payload.endX.toInt()}, ${payload.endY.toInt()}) selama ${payload.durationMs} ms."
                    is BridgePayload.Scroll ->
                        "Gulir pada (${payload.x.toInt()}, ${payload.y.toInt()}) dengan jarak ${payload.distanceY} px."
                    BridgePayload.Empty -> "Aksi ini tidak membawa parameter tambahan."
                }
                val message = "Peminta: ${request.requester}\nAksi: ${request.action.name}\n\n" +
                    detail + "\n\nHanya setujui jika kamu memang ingin menjalankan aksi ini."

                dialog = AlertDialog.Builder(activity)
                    .setTitle("Izinkan kontrol Agent HP?")
                    .setMessage(message)
                    .setNegativeButton("Tolak") { _, _ ->
                        if (continuation.isActive) continuation.resume(false)
                    }
                    .setPositiveButton("Setujui") { _, _ ->
                        if (continuation.isActive) continuation.resume(true)
                    }
                    .setOnCancelListener {
                        if (continuation.isActive) continuation.resume(false)
                    }
                    .create()
                    .also { it.show() }
            }

            continuation.invokeOnCancellation {
                activity.runOnUiThread { dialog?.dismiss() }
            }
        }
}
