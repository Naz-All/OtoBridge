package dev.caraalink.usb

import android.os.BatteryManager.BATTERY_PLUGGED_AC
import android.os.BatteryManager.BATTERY_PLUGGED_USB
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UsbPowerTest {
    // From a real drive: the phone charged in the car for 15 minutes as AC, and its USB data never came up once.
    @Test
    fun powerWithoutDataIsAChargeOnlyCable() {
        assertTrue(isChargeOnly(BATTERY_PLUGGED_AC, usbData = false))
        assertTrue(isChargeOnly(BATTERY_PLUGGED_USB, usbData = false))
        assertFalse(isChargeOnly(BATTERY_PLUGGED_USB, usbData = true))
        assertFalse(isChargeOnly(plugged = 0, usbData = false))
    }
}
