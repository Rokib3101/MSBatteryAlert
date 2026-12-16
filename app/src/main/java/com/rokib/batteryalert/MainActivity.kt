package com.rokib.batteryalert

import android.Manifest
import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var batteryText: TextView
    private lateinit var permissionText: TextView
    private lateinit var statusText: TextView
    private lateinit var startButton: Button
    private lateinit var stopButton: Button

    private var receiverRegistered = false
    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            BatteryState.from(intent)?.let(::showBattery)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        batteryText = findViewById(R.id.batteryText)
        permissionText = findViewById(R.id.permissionText)
        statusText = findViewById(R.id.statusText)
        startButton = findViewById(R.id.startButton)
        stopButton = findViewById(R.id.stopButton)

        findViewById<Button>(R.id.permissionButton).setOnClickListener {
            startActivity(
                Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
            )
        }
        startButton.setOnClickListener { startMonitoring() }
        stopButton.setOnClickListener { stopMonitoring() }
    }

    private fun startMonitoring() {
        if (!Settings.canDrawOverlays(this)) {
            statusText.setText(R.string.grant_overlay_first)
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            // Monitoring works without it, but the status notification would be hidden.
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), REQUEST_NOTIF)
        }
        Prefs.setEnabled(this, true)
        startForegroundService(Intent(this, BatteryOverlayService::class.java))
        updateScreen()
    }

    private fun stopMonitoring() {
        Prefs.setEnabled(this, false)
        stopService(Intent(this, BatteryOverlayService::class.java))
        updateScreen()
    }

    private fun updateScreen() {
        val enabled = Prefs.isEnabled(this)
        val permitted = Settings.canDrawOverlays(this)

        permissionText.setText(
            if (permitted) R.string.overlay_granted else R.string.overlay_not_granted
        )
        statusText.setText(if (enabled) R.string.status_running else R.string.status_stopped)
        startButton.isEnabled = !enabled
        stopButton.isEnabled = enabled
    }

    private fun showBattery(state: BatteryState) {
        batteryText.setText(
            getString(
                R.string.current_battery,
                state.percentage,
                getString(if (state.charging) R.string.charging else R.string.discharging)
            )
        )
    }

    override fun onResume() {
        super.onResume()
        updateScreen()
        val sticky = registerReceiver(batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        receiverRegistered = true
        sticky?.let { BatteryState.from(it) }?.let(::showBattery)
    }

    override fun onPause() {
        super.onPause()
        if (receiverRegistered) {
            unregisterReceiver(batteryReceiver)
            receiverRegistered = false
        }
    }

    private companion object {
        const val REQUEST_NOTIF = 42
    }
}
