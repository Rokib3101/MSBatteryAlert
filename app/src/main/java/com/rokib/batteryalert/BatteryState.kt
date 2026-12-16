package com.rokib.batteryalert

import android.content.Intent
import android.os.BatteryManager

/** Immutable snapshot of the device battery. Pure logic lives here so it can be unit tested. */
data class BatteryState(val percentage: Int, val charging: Boolean) {

    /** True when the low-battery overlay should be visible. */
    val isLow: Boolean
        get() = !charging && percentage <= LOW_BATTERY_THRESHOLD

    companion object {
        const val LOW_BATTERY_THRESHOLD = 20

        /** Builds a state from raw battery values, or null if the values are invalid. */
        fun from(level: Int, scale: Int, status: Int, plugged: Int): BatteryState? {
            if (level < 0 || scale <= 0) return null
            val percentage = (level * 100 / scale).coerceIn(0, 100)
            val charging = plugged != 0 ||
                status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
            return BatteryState(percentage, charging)
        }

        /** Parses an ACTION_BATTERY_CHANGED intent. */
        fun from(intent: Intent): BatteryState? = from(
            level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1),
            scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100),
            status = intent.getIntExtra(
                BatteryManager.EXTRA_STATUS,
                BatteryManager.BATTERY_STATUS_UNKNOWN
            ),
            plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
        )
    }
}
