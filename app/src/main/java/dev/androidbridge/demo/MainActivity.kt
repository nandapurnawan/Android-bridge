package dev.androidbridge.demo

import android.app.Activity
import android.os.Bundle
import android.widget.TextView
import dev.androidbridge.core.BridgeAction
import dev.androidbridge.core.BridgeRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class MainActivity : Activity() {
    private val activityScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var statusView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        statusView = TextView(this).apply {
            textSize = 16f
            setPadding(32, 48, 32, 32)
            text = "Agent Android\nNative Android API foundation\nChecking device..."
        }
        setContentView(statusView)

        activityScope.launch {
            val executor = NativeAndroidExecutor()
            val request = BridgeRequest(
                requestId = "local-device-info",
                action = BridgeAction.READ_DEVICE_INFO,
                requester = "android-demo"
            )
            val result = executor.execute(request)
            statusView.text = "Agent Android\n\n$result\n\n" +
                "Read-only native provider is active.\n" +
                "MCP transport and consent UI are not implemented yet."
        }
    }

    override fun onDestroy() {
        activityScope.cancel()
        super.onDestroy()
    }
}
