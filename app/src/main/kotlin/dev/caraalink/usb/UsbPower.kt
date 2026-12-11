package dev.caraalink.usb

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.usb.UsbAccessory
import android.os.BatteryManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import dev.caraalink.diagnostics.DiagnosticLogger
import kotlinx.coroutines.delay

/** Sticky system broadcast with the USB data state; UsbManager hides the name. */
private const val ACTION_USB_STATE = "android.hardware.usb.action.USB_STATE"

/** A data link takes a moment to come up after the power does. */
private const val SETTLE_MS = 3_000L

/** The makers in res/xml/accessory_filter.xml: the cars this app can talk to over a cable. */
fun isCarAccessory(accessory: UsbAccessory): Boolean = accessory.manufacturer == "Carbit" || accessory.manufacturer == "Neusoft"

/** Power but no USB data: such a cable or port charges the phone and can never reach the car. */
internal fun isChargeOnly(plugged: Int, usbData: Boolean): Boolean =
    !usbData && (plugged == BatteryManager.BATTERY_PLUGGED_AC || plugged == BatteryManager.BATTERY_PLUGGED_USB)

/** True once the phone has been on a charge-only cable or port for a few seconds. */
@Composable
fun rememberChargeOnly(): Boolean {
    val context = LocalContext.current
    var plugged by remember { mutableStateOf(0) }
    var usbData by remember { mutableStateOf(false) }
    var settled by remember { mutableStateOf(false) }
    DisposableEffect(Unit) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                when (intent.action) {
                    Intent.ACTION_BATTERY_CHANGED -> plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
                    ACTION_USB_STATE -> usbData = intent.getBooleanExtra("connected", false)
                }
            }
        }
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED).apply { addAction(ACTION_USB_STATE) }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        onDispose { context.unregisterReceiver(receiver) }
    }
    val chargeOnly = isChargeOnly(plugged, usbData)
    LaunchedEffect(plugged, usbData) {
        settled = false
        delay(SETTLE_MS)
        settled = true
        DiagnosticLogger(context, "usb").log("plugged=$plugged data=$usbData chargeOnly=$chargeOnly")
    }
    return chargeOnly && settled
}
