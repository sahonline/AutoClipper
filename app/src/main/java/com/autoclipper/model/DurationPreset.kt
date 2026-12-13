package com.autoclipper.model

/**
 * Aturan durasi klip per preset, dipakai ulang dari Cheat Clip PRO.
 * Sumber spek: Analisis-Auto-Clipper-Pro-Spesifikasi-APK.md §2.5
 * (routers/analyze.py:1613-1650).
 *
 * Pure Kotlin, tanpa Android / jaringan / API key, supaya bisa
 * di-unit-test di CI tanpa HP dan tanpa backend.
 */
enum class DurationPreset(val label: String) {
    FIFTEEN("15s"),
    THIRTY("30s"),
    SIXTY("60s"),
    AUTO("auto");

    companion object {
        fun fromLabel(label: String): DurationPreset? =
            entries.firstOrNull { it.label == label }
    }
}

data class ClipDurationRange(
    val minSeconds: Int,
    val maxSeconds: Int,
    val targetMinSeconds: Int,
    val targetMaxSeconds: Int,
)

fun clipDurationRange(preset: DurationPreset): ClipDurationRange =
    when (preset) {
        DurationPreset.FIFTEEN -> ClipDurationRange(12, 25, 14, 22)
        DurationPreset.THIRTY -> ClipDurationRange(20, 48, 25, 42)
        DurationPreset.SIXTY -> ClipDurationRange(40, 85, 48, 75)
        DurationPreset.AUTO -> ClipDurationRange(18, 90, 18, 90)
    }

fun isValidClipDuration(preset: DurationPreset, seconds: Int): Boolean {
    val range = clipDurationRange(preset)
    return seconds in range.minSeconds..range.maxSeconds
}
