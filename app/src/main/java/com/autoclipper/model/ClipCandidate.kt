package com.autoclipper.model

/**
 * Satu kandidat klip dari backend.
 * Score 1-100 dari LLM (lihat spek §2.5 — bukan rumus numerik),
 * lalu penalti deterministik di backend. APK hanya menampilkan.
 *
 * Pure Kotlin, tanpa Android / jaringan, supaya bisa di-unit-test.
 */
data class ClipCandidate(
    val id: String,
    val title: String,
    val startSeconds: Int,
    val endSeconds: Int,
    val score: Int,
    val quote: String,
    val selected: Boolean = false,
) {
    val durationSeconds: Int get() = endSeconds - startSeconds
}

fun toggleCandidate(candidates: List<ClipCandidate>, id: String): List<ClipCandidate> =
    candidates.map { if (it.id == id) it.copy(selected = !it.selected) else it }

fun selectedCandidates(candidates: List<ClipCandidate>): List<ClipCandidate> =
    candidates.filter { it.selected }
