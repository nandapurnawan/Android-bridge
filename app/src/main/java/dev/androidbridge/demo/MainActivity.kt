package dev.androidbridge.demo

import android.app.Activity
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import dev.androidbridge.android.AndroidCapabilityExecutor
import dev.androidbridge.core.BridgeAction
import dev.androidbridge.core.BridgeAudit
import dev.androidbridge.core.BridgeCoordinator
import dev.androidbridge.core.BridgeRequest
import dev.androidbridge.core.BridgeResult
import dev.androidbridge.core.BridgeSecurityPolicy
import dev.androidbridge.core.ConsentProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.UUID

class MainActivity : Activity() {
    private val screenScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var output: TextView
    private lateinit var coordinator: BridgeCoordinator

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val executor = AndroidCapabilityExecutor(applicationContext)
        coordinator = BridgeCoordinator(
            policy = BridgeSecurityPolicy(),
            // This demo refuses every action that requires confirmation.
            consentProvider = ConsentProvider { false },
            executor = executor,
            audit = BridgeAudit { event -> android.util.Log.i("JoviBridgeAudit", event.toString()) }
        )

        output = TextView(this).apply {
            text = "Jovi Agent — Android Bridge\nPilih diagnostik untuk membaca data perangkat."
            textSize = 16f
            setPadding(24, 24, 24, 24)
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 32, 24, 24)
            addView(output, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ))
            addView(actionButton("Informasi perangkat", BridgeAction.READ_DEVICE_INFO))
            addView(actionButton("Status baterai", BridgeAction.READ_BATTERY_STATUS))
            addView(actionButton("Penyimpanan", BridgeAction.READ_STORAGE_SUMMARY))
        }
        setContentView(root)
    }

    private fun actionButton(label: String, action: BridgeAction) = Button(this).apply {
        text = label
        setOnClickListener {
            isEnabled = false
            output.text = "Memproses: $label ..."
            screenScope.launch {
                try {
                    val request = BridgeRequest(
                        requestId = UUID.randomUUID().toString(),
                        action = action,
                        requester = "jovi-agent-demo"
                    )
                    output.text = when (val result = coordinator.submit(request)) {
                        is BridgeResult.Success -> result.summary
                        is BridgeResult.Rejected -> "Ditolak: ${result.reason}"
                        is BridgeResult.Failure -> "Gagal: ${result.safeMessage}"
                    }
                } finally {
                    isEnabled = true
                }
            }
        }
    }

    override fun onDestroy() {
        screenScope.cancel()
        super.onDestroy()
    }
}
