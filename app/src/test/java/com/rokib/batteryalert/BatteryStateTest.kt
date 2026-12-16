package com.rokib.batteryalert

import android.os.BatteryManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BatteryStateTest {

    private val discharging = BatteryManager.BATTERY_STATUS_DISCHARGING
    private val charging = BatteryManager.BATTERY_STATUS_CHARGING

    @Test
    fun invalidValuesReturnNull() {
        assertNull(BatteryState.from(-1, 100, discharging, 0))
        assertNull(BatteryState.from(50, 0, discharging, 0))
    }

    @Test
    fun percentageIsScaled() {
        assertEquals(50, BatteryState.from(25, 50, discharging, 0)?.percentage)
    }

    @Test
    fun lowWhenDischargingAtOrBelowThreshold() {
        assertTrue(BatteryState.from(20, 100, discharging, 0)!!.isLow)
        assertTrue(BatteryState.from(5, 100, discharging, 0)!!.isLow)
    }

    @Test
    fun notLowAboveThreshold() {
        assertFalse(BatteryState.from(21, 100, discharging, 0)!!.isLow)
    }

    @Test
    fun notLowWhileCharging() {
        assertFalse(BatteryState.from(10, 100, charging, 0)!!.isLow)
        assertFalse(BatteryState.from(10, 100, discharging, BatteryManager.BATTERY_PLUGGED_AC)!!.isLow)
    }
}
