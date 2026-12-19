package dev.caraalink.aa

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import android.os.SystemClock
import dev.caraalink.diagnostics.DiagnosticLogger

/**
 * Parked or not, from the phone's GPS speed. Android Auto shows its keyboard on the car screen only
 * while the head unit reports the car unrestricted, and Android lets a head unit report that only
 * when the car is stopped. CarbitLink tells the phone nothing about the car's speed or gear, so the
 * phone's own GPS stands in for it. Without a recent fix the car counts as moving.
 */
class ParkedSensor(private val context: Context) {

    private val logger = DiagnosticLogger(context, "parked")
    private val state = ParkedState()
    private var manager: LocationManager? = null

    private var fixes = 0

    private val listener = object : LocationListener {
        override fun onLocationChanged(fix: Location) {
            // The first fix and then one a minute, so a drive log shows whether GPS reached the app at all.
            if (fixes++ % 60 == 0) logger.log("GPS fix #$fixes speed=${if (fix.hasSpeed()) "%.1f km/h".format(fix.speed * 3.6f) else "none"} accuracy=${fix.accuracy.toInt()}m")
            if (!fix.hasSpeed()) return
            val before = state.isParked(SystemClock.elapsedRealtime())
            state.onFix(fix.speed, SystemClock.elapsedRealtime())
            val after = state.isParked(SystemClock.elapsedRealtime())
            if (before != after) logger.log("parked=$after speed=${"%.1f".format(fix.speed * 3.6f)} km/h")
        }

        override fun onProviderEnabled(provider: String) = logger.log("GPS turned on")

        override fun onProviderDisabled(provider: String) = logger.log("GPS turned off -- keyboard stays locked")
    }

    /** Listens to GPS; without the location permission or with GPS off the car stays "moving". */
    fun start() {
        if (context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            logger.log("no fine location permission -- keyboard stays locked")
            return
        }
        val lm = context.getSystemService(LocationManager::class.java) ?: return
        try {
            lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, FIX_INTERVAL_MS, 0f, listener, Looper.getMainLooper())
            manager = lm
            logger.log("listening to GPS (gps on=${lm.isProviderEnabled(LocationManager.GPS_PROVIDER)})")
        } catch (e: Exception) {
            logger.log("GPS unavailable: ${e.javaClass.simpleName} -- keyboard stays locked")
        }
    }

    fun stop() {
        runCatching { manager?.removeUpdates(listener) }
        manager = null
    }

    fun isParked(): Boolean = state.isParked(SystemClock.elapsedRealtime())

    private companion object {
        const val FIX_INTERVAL_MS = 1_000L
    }
}

/**
 * The decision itself, kept free of Android so it can be tested. Parked takes a few seconds of
 * near-zero speed; any real speed ends it at once, and so does losing the fix.
 */
internal class ParkedState {
    @Volatile private var parked = false
    // Null until the first fix, and while the speed isn't near zero.
    @Volatile private var lastFixAt: Long? = null
    private var slowSince: Long? = null

    fun onFix(speedMps: Float, at: Long) {
        lastFixAt = at
        when {
            speedMps <= STOPPED_MPS -> {
                val since = slowSince ?: at.also { slowSince = it }
                if (at - since >= PARK_AFTER_MS) parked = true
            }
            speedMps >= MOVING_MPS -> { slowSince = null; parked = false }
            // In between: GPS jitter or creeping in traffic. Keep the current state, but don't count it as stopped.
            else -> slowSince = null
        }
    }

    fun isParked(now: Long): Boolean {
        val fixAt = lastFixAt ?: return false
        return parked && now - fixAt <= FIX_STALE_MS
    }

    companion object {
        /** 3.6 km/h: a parked phone's GPS speed jitters below this. */
        const val STOPPED_MPS = 1.0f
        /** 9 km/h: clearly moving. */
        const val MOVING_MPS = 2.5f
        const val PARK_AFTER_MS = 3_000L
        /** No fix for this long (a tunnel, a garage) counts as moving. */
        const val FIX_STALE_MS = 15_000L
    }
}
