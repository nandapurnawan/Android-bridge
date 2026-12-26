package dev.androidbridge.demo

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import dev.androidbridge.core.BridgeAction
import dev.androidbridge.core.BridgeAuditEvent
import dev.androidbridge.core.BridgeCoordinator
import dev.androidbridge.core.BridgeRequest
import dev.androidbridge.core.BridgeResult
import dev.androidbridge.core.BridgeSecurityPolicy
import dev.androidbridge.core.BridgePayload
import dev.androidbridge.demo.control.ActivityConsentProvider
import dev.androidbridge.demo.control.AgentAccessibilityExecutor
import dev.androidbridge.demo.control.AgentAccessibilityService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class MainActivity : Activity() {
    private lateinit var status: TextView
    private val activityScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var coordinator: BridgeCoordinator
    private var pointerX = 0f
    private var pointerY = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        coordinator = BridgeCoordinator(
            policy = BridgeSecurityPolicy(),
            consentProvider = ActivityConsentProvider(this),
            executor = AgentAccessibilityExecutor(),
            audit = { event ->
                runOnUiThread {
                    status.text = when (event) {
                        is BridgeAuditEvent.Decision -> "Pemeriksaan keamanan: ${event.decision.name}"
                        is BridgeAuditEvent.Consent -> if (event.approved) {
                            "Persetujuan diberikan. Menjalankan aksi…"
                        } else {
                            "Aksi ditolak oleh pengguna."
                        }
                        is BridgeAuditEvent.Completed -> "Aksi selesai: ${event.resultType}"
                        is BridgeAuditEvent.Failed -> "Aksi gagal (kategori: ${event.category})."
                    }
                }
            }
        )

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 32)
        }

        val title = TextView(this).apply {
            text = "Agent HP Control"
            textSize = 24f
        }
        status = TextView(this).apply {
            textSize = 16f
            text = "Sesi belum dimulai. Kontrol visual nonaktif."
            setPadding(0, 24, 0, 24)
        }

        val settingsButton = Button(this).apply {
            text = "Buka pengaturan Accessibility"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }
        val startButton = Button(this).apply {
            text = "Mulai sesi kontrol"
            setOnClickListener {
                val service = AgentAccessibilityService.current
                val started = service?.startControlSession() == true
                if (started) {
                    pointerX = resources.displayMetrics.widthPixels / 2f
                    pointerY = resources.displayMetrics.heightPixels / 2f
                    service?.movePointer(pointerX, pointerY)
                }
                status.text = if (started) {
                    "SESI AKTIF — kursor terlihat. Hentikan sesi setelah selesai."
                } else {
                    "Layanan belum aktif. Aktifkan Agent HP Control di pengaturan Accessibility."
                }
            }
        }
        val stopButton = Button(this).apply {
            text = "Hentikan sesi"
            setOnClickListener {
                AgentAccessibilityService.current?.stopControlSession()
                status.text = "Sesi dihentikan. Kontrol visual nonaktif."
            }
        }
        val testTapButton = Button(this).apply {
            text = "Uji ketuk tengah layar (minta izin)"
            setOnClickListener {
                if (AgentAccessibilityService.current?.isControlSessionActive != true) {
                    status.text = "Mulai sesi kontrol terlebih dahulu."
                    return@setOnClickListener
                }
                val metrics = resources.displayMetrics
                val request = BridgeRequest(
                    requestId = "local-${System.currentTimeMillis()}",
                    action = BridgeAction.CONTROL_TAP,
                    requester = "Pengguna di aplikasi",
                    payload = BridgePayload.Point(
                        x = metrics.widthPixels / 2f,
                        y = metrics.heightPixels / 2f
                    )
                )
                activityScope.launch {
                    status.text = "Meminta persetujuan…"
                    status.text = when (val result = coordinator.submit(request)) {
                        is BridgeResult.Success -> result.summary
                        is BridgeResult.Rejected -> "Ditolak: ${result.reason}"
                        is BridgeResult.Failure -> result.safeMessage
                    }
                }
            }
        }

        val movePointerButton = Button(this).apply {
            text = "Pusatkan penunjuk"
            setOnClickListener {
                val metrics = resources.displayMetrics
                submitPointerMove(metrics.widthPixels / 2f, metrics.heightPixels / 2f)
            }
        }
        val pointerPad = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        fun directionButton(label: String, dx: Float, dy: Float): Button =
            Button(this).apply {
                text = label
                setOnClickListener {
                    val metrics = resources.displayMetrics
                    submitPointerMove(
                        (pointerX + dx).coerceIn(0f, (metrics.widthPixels - 1).toFloat()),
                        (pointerY + dy).coerceIn(0f, (metrics.heightPixels - 1).toFloat())
                    )
                }
            }
        pointerPad.addView(directionButton("←", -64f, 0f), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        pointerPad.addView(directionButton("↑", 0f, -64f), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        pointerPad.addView(directionButton("↓", 0f, 64f), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        pointerPad.addView(directionButton("→", 64f, 0f), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))

        layout.addView(title)
        layout.addView(status)
        layout.addView(settingsButton, matchWidth())
        layout.addView(startButton, matchWidth())
        layout.addView(stopButton, matchWidth())
        layout.addView(movePointerButton, matchWidth())
        layout.addView(pointerPad, matchWidth())
        layout.addView(testTapButton, matchWidth())
        setContentView(layout)
    }

    override fun onResume() {
        super.onResume()
        if (!::status.isInitialized) return
        if (AgentAccessibilityService.current == null) {
            status.text = "Layanan belum aktif. Aktifkan hanya jika kamu ingin menggunakan Agent Control."
        }
    }

    override fun onDestroy() {
        activityScope.cancel()
        super.onDestroy()
    }

    private fun submitPointerMove(x: Float, y: Float) {
        if (AgentAccessibilityService.current?.isControlSessionActive != true) {
            status.text = "Mulai sesi kontrol terlebih dahulu."
            return
        }
        pointerX = x
        pointerY = y
        val request = BridgeRequest(
            requestId = "pointer-${System.currentTimeMillis()}",
            action = BridgeAction.CONTROL_MOVE,
            requester = "Pengguna di aplikasi",
            payload = BridgePayload.Point(x, y)
        )
        activityScope.launch {
            status.text = when (val result = coordinator.submit(request)) {
                is BridgeResult.Success -> "Penunjuk dipindahkan."
                is BridgeResult.Rejected -> "Ditolak: ${result.reason}"
                is BridgeResult.Failure -> result.safeMessage
            }
        }
    }

    private fun matchWidth(): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
}
