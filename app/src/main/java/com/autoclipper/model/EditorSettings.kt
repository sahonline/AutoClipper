package com.autoclipper.model

/** Layout streamer, dipakai ulang dari spek render Cheat Clip PRO. */
enum class StreamerLayout(val label: String) {
    NONE("Tanpa facecam"),
    SPLIT_TOP_CAM("Facecam Atas / Gameplay Bawah"),
    PIP_CORNER("Facecam pojok"),
    DUAL_FACE("Dua facecam"),
}

/** Gaya subtitle per kata, dipakai ulang dari spek render. */
enum class SubtitleStyle(val label: String) {
    VIRAL_POP("Viral Pop"),
    BEAST_PUNCH("Beast Punch"),
    CYBER_VIOLET("Cyber Violet"),
    FIRE_RED("Fire Red"),
    ELECTRIC_CYAN("Electric Cyan"),
    GOLDEN_AURA("Golden Aura"),
    CLEAN_MINIMAL("Clean Minimal"),
    NONE("Tanpa subtitle"),
}

/**
 * Setting editor Step 3, disimpan per job dan dikirim ke backend
 * saat render. Default mengikuti keputusan Ruang Cheat Clip:
 * layout Facecam Atas / Gameplay Bawah, watermark aktif.
 */
data class EditorSettings(
    val hookTitle: String = "",
    val subtitleStyle: SubtitleStyle = SubtitleStyle.VIRAL_POP,
    val streamerLayout: StreamerLayout = StreamerLayout.SPLIT_TOP_CAM,
    val watermarkEnabled: Boolean = true,
    val titleFontSize: String = "medium",
)
