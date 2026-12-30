package dev.androidbridge.demo

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** First native Jovi Agent UI. Features that need remote services or Android permissions stay clearly marked as unavailable. */
class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("jovi_local", MODE_PRIVATE) }
    private lateinit var page: LinearLayout
    private var activeTab = "Beranda"

    private val bg = Color.rgb(10, 10, 10)
    private val surface = Color.rgb(26, 26, 30)
    private val border = Color.rgb(42, 42, 48)
    private val accent = Color.rgb(124, 92, 255)
    private val ink = Color.rgb(245, 245, 248)
    private val muted = Color.rgb(160, 160, 172)
    private val green = Color.rgb(82, 190, 130)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        buildShell()
        showTab(savedInstanceState?.getString("active_tab") ?: "Beranda")
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("active_tab", activeTab)
        super.onSaveInstanceState(outState)
    }

    private fun buildShell() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(12))
        }
        header.addView(label("Jovi Agent", 23, ink, true))
        header.addView(label("●  Fondasi lokal aktif", 12, green, false).apply {
            setPadding(0, dp(5), 0, 0)
        })
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            overScrollMode = View.OVER_SCROLL_NEVER
        }
        page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(8), dp(16), dp(20))
        }
        scroll.addView(page)
        root.addView(header)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(buildNavigation())
        setContentView(root)
    }

    private fun buildNavigation(): View {
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(5), dp(8), dp(5), dp(10))
            background = shape(surface, 0, border)
        }
        listOf("Beranda", "Asisten", "Vision", "Security", "Setelan").forEach { tab ->
            val icon = when (tab) {
                "Beranda" -> "⌂"
                "Asisten" -> "✦"
                "Vision" -> "◉"
                "Security" -> "◇"
                else -> "⚙"
            }
            nav.addView(TextView(this).apply {
                text = icon + "\n" + tab
                gravity = Gravity.CENTER
                textSize = 10f
                setTextColor(if (tab == activeTab) accent else muted)
                setPadding(dp(2), dp(4), dp(2), dp(4))
                setOnClickListener { showTab(tab) }
            }, LinearLayout.LayoutParams(0, dp(48), 1f))
        }
        return nav
    }

    private fun showTab(tab: String) {
        activeTab = tab
        page.removeAllViews()
        when (tab) {
            "Beranda" -> showHome()
            "Asisten" -> showAssistant()
            "Vision" -> showVision()
            "Security" -> showSecurity()
            else -> showSettings()
        }
        val root = findViewById<LinearLayout>(android.R.id.content).getChildAt(0) as? LinearLayout
        if (root != null && root.childCount >= 3) {
            root.removeViewAt(2)
            root.addView(buildNavigation())
        }
    }

    private fun showHome() {
        val hour = SimpleDateFormat("H", Locale.getDefault()).format(Date()).toIntOrNull() ?: 12
        val greeting = when (hour) {
            in 5..11 -> "Selamat pagi"
            in 12..14 -> "Selamat siang"
            in 15..18 -> "Selamat sore"
            else -> "Selamat malam"
        }
        page.addView(label(greeting + " 👋", 21, ink, true))
        page.addView(label("Ada yang bisa kubantu hari ini?", 14, muted, false).apply {
            setPadding(0, dp(5), 0, dp(16))
        })
        page.addView(actionButton("✦   Mulai percakapan", true) { showTab("Asisten") }, matchWrap(dp(50)))
        gap(16)

        sectionTitle("Smart Scenes")
        val tasks = taskLines()
        card {
            addView(label("Agenda & tugas", 16, ink, true))
            addView(label(if (tasks.isEmpty()) "Belum ada tugas. Tambahkan tugas pertamamu." else tasks.size.toString() + " tugas tersimpan di perangkat.", 13, muted, false).apply {
                setPadding(0, dp(7), 0, dp(12))
            })
            addView(actionButton("＋   Tambah tugas", false) { addTaskDialog() }, matchWrap(dp(42)))
            tasks.take(3).forEach { task ->
                addView(label("•  " + task, 13, ink, false).apply { setPadding(0, dp(9), 0, 0) })
            }
        }
        gap(12)

        sectionTitle("Pelacak air")
        card {
            val water = prefs.getInt("water_ml", 300)
            addView(label("💧  " + (water / 1000.0) + " L  /  2.0 L", 18, ink, true))
            addView(label("Catatan tersimpan hanya di perangkat ini.", 12, muted, false).apply {
                setPadding(0, dp(5), 0, dp(12))
            })
            addView(actionButton("+250 ml", true) {
                prefs.edit().putInt("water_ml", water + 250).apply()
                showTab("Beranda")
            }, matchWrap(dp(42)))
        }
        gap(12)

        sectionTitle("Aktivitas perangkat")
        card {
            addView(label("Langkah", 15, ink, true))
            addView(label("Izin data belum dihubungkan.", 12, muted, false).apply {
                setPadding(0, dp(5), 0, dp(12))
            })
            addView(label("Notifikasi", 15, ink, true))
            addView(label("Ringkasan notifikasi belum tersedia.", 12, muted, false).apply {
                setPadding(0, dp(5), 0, 0)
            })
        }
    }

    private fun showAssistant() {
        page.addView(label("Asisten Jovi", 21, ink, true))
        page.addView(label("Ruang percakapan lokal. Koneksi AI belum dipasang.", 13, muted, false).apply {
            setPadding(0, dp(5), 0, dp(14))
        })
        card {
            val history = prefs.getString("chat_history", "").orEmpty()
            if (history.isBlank()) {
                addView(label("Jovi siap menerima pesan.", 14, ink, false))
                addView(label("Mode demo: pesan disimpan di perangkat; belum dikirim ke layanan AI.", 12, muted, false).apply {
                    setPadding(0, dp(6), 0, 0)
                })
            } else {
                history.split("\n").takeLast(30).forEach { line ->
                    addView(label(line, 13, if (line.startsWith("Jovi:")) accent else ink, false).apply {
                        setPadding(0, 0, 0, dp(10))
                    })
                }
            }
        }
        gap(12)
        val input = EditText(this).apply {
            hint = "Tulis pesan..."
            setHintTextColor(muted)
            setTextColor(ink)
            textSize = 14f
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
            minLines = 2
            maxLines = 4
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = shape(surface, dp(12), border)
        }
        page.addView(input, matchWrap())
        gap(8)
        page.addView(actionButton("Kirim pesan", true) {
            val message = input.text.toString().trim()
            if (message.isNotEmpty()) {
                val old = prefs.getString("chat_history", "").orEmpty()
                val updated = (old + "\nKamu: " + message +
                    "\nJovi: Mode demo aktif. Sambungan AI belum tersedia.").trim()
                prefs.edit().putString("chat_history", updated).apply()
                showTab("Asisten")
            }
        }, matchWrap(dp(46)))
    }

    private fun showVision() {
        page.addView(label("Vision", 21, ink, true))
        page.addView(label("Pusat fitur visual Jovi", 13, muted, false).apply {
            setPadding(0, dp(5), 0, dp(16))
        })
        card {
            addView(label("◉  Kamera & analisis visual", 16, ink, true))
            addView(label("Belum diaktifkan. Akses kamera akan meminta izin Android secara jelas sebelum digunakan.", 13, muted, false).apply {
                setPadding(0, dp(8), 0, 0)
            })
        }
        gap(12)
        card {
            addView(label("Pembaca halaman web", 16, ink, true))
            addView(label("Rencana integrasi Firefox dan pemrosesan teks pilihan. Belum ada akses halaman yang berjalan.", 13, muted, false).apply {
                setPadding(0, dp(8), 0, 0)
            })
        }
    }

    private fun showSecurity() {
        page.addView(label("Security Center", 21, ink, true))
        page.addView(label("Ringkasan keamanan lokal", 13, muted, false).apply {
            setPadding(0, dp(5), 0, dp(16))
        })
        card {
            addView(label("Status privasi", 14, muted, false))
            addView(label("Local-first", 22, green, true).apply { setPadding(0, dp(4), 0, dp(5)) })
            addView(label("Data demo disimpan di penyimpanan aplikasi. Tidak ada server eksternal yang dihubungkan.", 12, muted, false))
        }
        gap(12)
        sectionTitle("Catatan aktivitas")
        card {
            addView(label("Aplikasi dibuka", 14, ink, true))
            addView(label("Sesi lokal • " + SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date()), 12, muted, false).apply {
                setPadding(0, dp(5), 0, dp(12))
            })
            addView(label("Audit bridge", 14, ink, true))
            addView(label("Eksekusi perintah perangkat belum diaktifkan. Semua aksi sensitif tetap membutuhkan persetujuan.", 12, muted, false).apply {
                setPadding(0, dp(5), 0, 0)
            })
        }
    }

    private fun showSettings() {
        page.addView(label("Setelan", 21, ink, true))
        page.addView(label("Preferensi dan privasi Jovi Agent", 13, muted, false).apply {
            setPadding(0, dp(5), 0, dp(16))
        })
        card {
            addView(label("Tampilan", 15, ink, true))
            addView(label("Tema gelap • Aktif", 13, muted, false).apply { setPadding(0, dp(5), 0, dp(14)) })
            addView(label("Penyimpanan", 15, ink, true))
            addView(label("Lokal di perangkat • Tidak ada sinkronisasi cloud", 13, muted, false).apply { setPadding(0, dp(5), 0, dp(14)) })
            addView(label("Koneksi AI", 15, ink, true))
            addView(label("Belum dikonfigurasi. Tidak ada API key yang disimpan.", 13, muted, false).apply { setPadding(0, dp(5), 0, 0) })
        }
        gap(12)
        page.addView(actionButton("Hapus riwayat percakapan lokal", false) {
            AlertDialog.Builder(this)
                .setTitle("Hapus riwayat?")
                .setMessage("Riwayat percakapan demo di perangkat ini akan dihapus.")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Hapus") { _, _ ->
                    prefs.edit().remove("chat_history").apply()
                    showTab("Setelan")
                }
                .show()
        }, matchWrap(dp(46)))
    }

    private fun addTaskDialog() {
        val input = EditText(this).apply {
            hint = "Contoh: Selesaikan tugas hari ini"
            setTextColor(ink)
            setHintTextColor(muted)
        }
        AlertDialog.Builder(this)
            .setTitle("Tambah tugas")
            .setView(input)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan") { _, _ ->
                val task = input.text.toString().trim()
                if (task.isNotEmpty()) {
                    val tasks = taskLines().toMutableList()
                    tasks.add(task)
                    prefs.edit().putString("tasks", tasks.joinToString("\n")).apply()
                    showTab("Beranda")
                }
            }
            .show()
    }

    private fun taskLines(): List<String> =
        prefs.getString("tasks", "").orEmpty().lines().filter { it.isNotBlank() }

    private fun sectionTitle(value: String) {
        page.addView(label(value, 15, ink, true).apply { setPadding(0, dp(2), 0, dp(9)) })
    }

    private fun card(content: LinearLayout.() -> Unit) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(15), dp(16), dp(15))
            background = shape(surface, dp(20), border)
            content()
        }
        page.addView(box, matchWrap())
    }

    private fun label(value: String, size: Int, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
            includeFontPadding = true
        }

    private fun actionButton(value: String, primary: Boolean, action: () -> Unit): TextView =
        TextView(this).apply {
            text = value
            gravity = Gravity.CENTER
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(if (primary) Color.WHITE else ink)
            background = shape(if (primary) accent else surface, dp(12), if (primary) accent else border)
            setOnClickListener { action() }
        }

    private fun shape(color: Int, radius: Int, stroke: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius.toFloat()
            setStroke(dp(1), stroke)
        }

    private fun matchWrap(height: Int = -2) = LinearLayout.LayoutParams(-1, height)

    private fun gap(height: Int) {
        page.addView(View(this), LinearLayout.LayoutParams(1, dp(height)))
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
