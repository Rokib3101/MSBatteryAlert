package com.rokib.batteryalert

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Settings

/** Restarts monitoring after a reboot or app update if the user had it enabled. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != Intent.ACTION_MY_PACKAGE_REPLACED
        ) return

        if (Prefs.isEnabled(context) && Settings.canDrawOverlays(context)) {
            try {
                context.startForegroundService(Intent(context, BatteryOverlayService::class.java))
            } catch (_: Exception) {
                // Background start can be refused on some devices; the user can reopen the app.
            }
        }
    }
}
