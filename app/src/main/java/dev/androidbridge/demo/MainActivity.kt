package dev.androidbridge.demo

import android.app.Activity
import android.os.Bundle
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val message = """
            Android Bridge V3
            Foundation build: 0.1.0

            Security-first bridge core is present.
            Provider execution is not enabled yet.

            Next: integrate Shizuku permission lifecycle,
            then add the explicit consent screen.
        """.trimIndent()
        setContentView(TextView(this).apply {
            text = message
            textSize = 16f
            setPadding(32, 48, 32, 32)
        })
    }
}
