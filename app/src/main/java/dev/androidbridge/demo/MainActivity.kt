package dev.androidbridge.demo

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import dev.androidbridge.android.AndroidCapabilityExecutor
import dev.androidbridge.core.BridgeAction
import dev.androidbridge.core.BridgeAudit
import dev.androidbridge.core.BridgeCoordinator
import dev.androidbridge.core.BridgeExecutor
import dev.androidbridge.core.BridgeRequest
import dev.androidbridge.core.BridgeResult
import dev.androidbridge.core.BridgeSecurityPolicy
import dev.androidbridge.core.ConsentProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.UUID
import kotlin.coroutines.resume

class MainActivity : Activity() {
    private val screenScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var output: TextView
    private lateinit var accessibilityStatus: TextView
    private lateinit var targetId: EditText
    private lateinit var textValue: EditText
    private lateinit var coordinator: BridgeCoordinator

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val androidExecutor = AndroidCapabilityExecutor(applicationContext)
        val routedExecutor = object : BridgeExecutor {
            override suspend fun execute(request: BridgeRequest): BridgeResult {
                return when (request.action) {
                    BridgeAction.ACCESSIBILITY_CLICK,
                    BridgeAction.ACCESSIBILITY_SCROLL_FORWARD,
                    BridgeAction.ACCESSIBILITY_SCROLL_BACKWARD,
                    BridgeAction.ACCESSIBILITY_SET_TEXT ->
                        JoviAccessibilityService.executorOrNull()?.execute(request)
                            ?: BridgeResult.Rejected("Aktifkan Jovi Agent Accessibility di Pengaturan Android terlebih dahulu")
                    else -> androidExecutor.execute(request)
                }
            }
        }
        coordinator = BridgeCoordinator(
            policy = BridgeSecurityPolicy(),
            consentProvider = ConsentProvider { request -> confirmAction(request) },
            executor = routedExecutor,
            audit = BridgeAudit { event -> android.util.Log.i("JoviBridgeAudit", event.toString()) }
        )

        output = TextView(this).apply {
            text = "Jovi Agent — Android Bridge\nPilih diagnostik untuk membaca data perangkat."
            textSize = 16f
            setPadding(0, 12, 0, 12)
        }
        accessibilityStatus = TextView(this).apply { textSize = 14f }
        targetId = EditText(this).apply {
            hint = "ID elemen UI (contoh: com.app:id/button)"
            singleLine = true
        }
        textValue = EditText(this).apply {
            hint = "Teks untuk kolom yang dipilih (maks. 500 karakter)"
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
            addView(output, matchWrap())
            addView(actionButton("Informasi perangkat", BridgeAction.READ_DEVICE_INFO))
            addView(actionButton("Status baterai", BridgeAction.READ_BATTERY_STATUS))
            addView(actionButton("Penyimpanan", BridgeAction.READ_STORAGE_SUMMARY))
            addView(TextView(this@MainActivity).apply {
                text = "\nKontrol layar (opsional)"
                textSize = 18f
            })
            addView(accessibilityStatus, matchWrap())
            addView(Button(this@MainActivity).apply {
                text = "Buka Pengaturan Aksesibilitas"
                setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
            })
            addView(targetId, matchWrap())
            addView(textValue, matchWrap())
            addView(accessibilityButton("Klik elemen", BridgeAction.ACCESSIBILITY_CLICK))
            addView(accessibilityButton("Scroll ke bawah", BridgeAction.ACCESSIBILITY_SCROLL_FORWARD))
            addView(accessibilityButton("Scroll ke atas", BridgeAction.ACCESSIBILITY_SCROLL_BACKWARD))
            addView(accessibilityButton("Masukkan teks", BridgeAction.ACCESSIBILITY_SET_TEXT))
        }
        setContentView(root)
        refreshAccessibilityStatus()
    }

    override fun onResume() {
        super.onResume()
        if (::accessibilityStatus.isInitialized) refreshAccessibilityStatus()
    }

    private fun refreshAccessibilityStatus() {
        accessibilityStatus.text = if (JoviAccessibilityService.isEnabledAndConnected()) {
            "Status: Terhubung"
        } else {
            "Status: Belum aktif — layanan hanya berjalan setelah kamu mengaktifkannya di Pengaturan Android."
        }
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun actionButton(label: String, action: BridgeAction) = Button(this).apply {
        text = label
        setOnClickListener { submit(action) }
    }

    private fun accessibilityButton(label: String, action: BridgeAction) = Button(this).apply {
        text = label
        setOnClickListener {
            val id = targetId.text.toString().trim()
            if (id.isBlank()) {
                output.text = "Isi ID elemen UI terlebih dahulu."
                return@setOnClickListener
            }
            submit(action, id, if (action == BridgeAction.ACCESSIBILITY_SET_TEXT) textValue.text.toString() else null)
        }
    }

    private fun submit(action: BridgeAction, viewId: String? = null, value: String? = null) {
        screenScope.launch {
            val request = BridgeRequest(
                requestId = UUID.randomUUID().toString(),
                action = action,
                requester = "jovi-agent-demo",
                targetViewId = viewId,
                textValue = value
            )
            output.text = "Memproses: $action ..."
            output.text = when (val result = coordinator.submit(request)) {
                is BridgeResult.Success -> result.summary
                is BridgeResult.Rejected -> "Ditolak: ${result.reason}"
                is BridgeResult.Failure -> "Gagal: ${result.safeMessage}"
            }
            refreshAccessibilityStatus()
        }
    }

    private suspend fun confirmAction(request: BridgeRequest): Boolean =
        suspendCancellableCoroutine { continuation ->
            val details = buildString {
                append("Tindakan: ${request.action}\n")
                request.targetViewId?.let { append("Elemen: $it\n") }
                if (request.action == BridgeAction.ACCESSIBILITY_SET_TEXT) {
                    append("Isi teks: ${request.textValue.orEmpty().take(80)}")
                }
                append("\n\nIzinkan tindakan ini satu kali?")
            }
            val dialog = AlertDialog.Builder(this)
                .setTitle("Konfirmasi Jovi Agent")
                .setMessage(details)
                .setNegativeButton("Tolak") { _, _ ->
                    if (continuation.isActive) continuation.resume(false)
                }
                .setPositiveButton("Izinkan sekali") { _, _ ->
                    if (continuation.isActive) continuation.resume(true)
                }
                .setOnCancelListener {
                    if (continuation.isActive) continuation.resume(false)
                }
                .create()
            continuation.invokeOnCancellation { dialog.dismiss() }
            dialog.show()
        }

    override fun onDestroy() {
        screenScope.cancel()
        super.onDestroy()
    }
}
