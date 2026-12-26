package dev.androidbridge.demo

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import dev.androidbridge.demo.control.AgentAccessibilityService

class MainActivity : Activity() {
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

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

        layout.addView(title)
        layout.addView(status)
        layout.addView(settingsButton, matchWidth())
        layout.addView(startButton, matchWidth())
        layout.addView(stopButton, matchWidth())
        setContentView(layout)
    }

    override fun onResume() {
        super.onResume()
        if (!::status.isInitialized) return
        if (AgentAccessibilityService.current == null) {
            status.text = "Layanan belum aktif. Aktifkan hanya jika kamu ingin menggunakan Agent Control."
        }
    }

    private fun matchWidth(): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
}
