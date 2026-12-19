package dev.caraalink.aa

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ParkedStateTest {

    @Test
    fun parkedOnlyAfterAFewSecondsStopped() {
        val s = ParkedState()
        s.onFix(0.2f, 1_000)
        s.onFix(0.4f, 2_000)
        assertFalse(s.isParked(2_000))
        s.onFix(0.1f, 4_000)
        assertTrue(s.isParked(4_000))
    }

    @Test
    fun drivingOffEndsParkedAtOnce() {
        val s = ParkedState()
        s.onFix(0f, 0); s.onFix(0f, 3_000)
        assertTrue(s.isParked(3_000))
        s.onFix(3f, 4_000)
        assertFalse(s.isParked(4_000))
    }

    @Test
    fun creepingSpeedNeitherParksNorUnparks() {
        val parked = ParkedState().apply { onFix(0f, 0); onFix(0f, 3_000); onFix(1.8f, 4_000) }
        assertTrue(parked.isParked(4_000))
        val moving = ParkedState().apply { onFix(1.8f, 0); onFix(1.8f, 5_000) }
        assertFalse(moving.isParked(5_000))
        // A creeping fix restarts the stopped count.
        val restarted = ParkedState().apply { onFix(0f, 0); onFix(1.8f, 2_000); onFix(0f, 3_000) }
        assertFalse(restarted.isParked(3_000))
    }

    @Test
    fun losingTheFixCountsAsMoving() {
        val s = ParkedState()
        s.onFix(0f, 0); s.onFix(0f, 3_000)
        assertTrue(s.isParked(18_000))
        assertFalse(s.isParked(18_001))
        assertFalse(ParkedState().isParked(0))
    }

    // Field 13 is driving_status; its status is required, so a 0 must still be written.
    @Test
    fun drivingStatusOnTheWire() {
        assertArrayEquals(byteArrayOf(0x6A, 0x02, 0x08, 0x00), AaSessionProbe.drivingStatus(parked = true))
        assertArrayEquals(byteArrayOf(0x6A, 0x02, 0x08, 27), AaSessionProbe.drivingStatus(parked = false))
    }
}
