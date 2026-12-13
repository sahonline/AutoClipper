package com.autoclipper.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test chunk 2 — pure JVM, tanpa Android, tanpa jaringan,
 * tanpa API key. Dijalankan CI dengan
 * `./gradlew :app:testDebugUnitTest` sebelum APK di-build.
 */
class DurationPresetTest {

    @Test
    fun fifteenSecondsRangeMatchesSpec() {
        val range = clipDurationRange(DurationPreset.FIFTEEN)
        assertEquals(12, range.minSeconds)
        assertEquals(25, range.maxSeconds)
        assertEquals(14, range.targetMinSeconds)
        assertEquals(22, range.targetMaxSeconds)
    }

    @Test
    fun thirtySecondsRangeMatchesSpec() {
        val range = clipDurationRange(DurationPreset.THIRTY)
        assertEquals(20, range.minSeconds)
        assertEquals(48, range.maxSeconds)
    }

    @Test
    fun sixtySecondsRangeMatchesSpec() {
        val range = clipDurationRange(DurationPreset.SIXTY)
        assertEquals(40, range.minSeconds)
        assertEquals(85, range.maxSeconds)
    }

    @Test
    fun autoRangeMatchesSpec() {
        val range = clipDurationRange(DurationPreset.AUTO)
        assertEquals(18, range.minSeconds)
        assertEquals(90, range.maxSeconds)
    }

    @Test
    fun validAndInvalidDurations() {
        assertTrue(isValidClipDuration(DurationPreset.THIRTY, 30))
        assertFalse(isValidClipDuration(DurationPreset.THIRTY, 10))
        assertFalse(isValidClipDuration(DurationPreset.THIRTY, 60))
    }

    @Test
    fun fromLabelParsesKnownLabelsOnly() {
        assertEquals(DurationPreset.AUTO, DurationPreset.fromLabel("auto"))
        assertEquals(DurationPreset.SIXTY, DurationPreset.fromLabel("60s"))
        assertNull(DurationPreset.fromLabel("90s"))
    }
}
