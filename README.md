# Auto Clipper — APK khusus (bukan AgentKantor umum)

APK Android di HP cuma remote + monitor. Kotlin + Jetpack Compose,
build lewat GitHub Actions.

## Status: Tahap 1 selesai, CI hijau; Chunk 3 UI remote selesai di workspace (belum di-push)

Tahap 1: scaffolding + CI selesai, run GitHub Actions #1 **SUKSES**
(2m57s, 13 Des 2026 17:05 WITA): unit test BUILD SUCCESSFUL, build
debug APK selesai, artefak AutoClipper-debug 16,5 MB di
https://github.com/sahonline/AutoClipper/actions/runs/49090630019
— download artefak lewat browser perangkat belum terkonfirmasi.

Chunk 3: UI remote APK — 5 layar (Home → Kandidat → Editor →
Progres → Hasil) dengan data contoh, belum ada koneksi backend.
Navigasi di `MainActivity`, model di `model/` (`ClipCandidate`,
`AgentStatus`, `EditorSettings`, `SampleData`), layar di `ui/`.
Test baru: `ClipCandidateTest` (6 test: toggle, pilihan, sample,
durasi, default editor, 5 kartu agent).

**Tidak termasuk (Tahap 2+):**
- Koneksi ke backend / API `/api/v1`
- 5 agent Gemini (agent di backend/VM, bukan di APK)
- API key Gemini (di backend, bukan di APK)
- Download video, Whisper, render FFmpeg di HP
- Upload ke YouTube Shorts / TikTok / Facebook (Tahap 6)

**Termasuk chunk 1:**
- `settings.gradle.kts` dengan perbaikan filter repo `google()` —
  `includeGroup("com.android")` eksplisit (pelajaran AgentKantor CI run #24)
- Gradle 8.13, AGP 8.13.2, Kotlin 2.2.10, JDK 17, compile/target SDK 36, minSdk 23
- Package `com.autoclipper`

## Proyek ini berbeda dari Ruang Cheat Clip v2

Ruang v2 adalah Space web. APK ini proyek Android terpisah yang
memakai ulang spek, aturan score, pipeline, dan skema data dari
Cheat Clip PRO / Ruang — bukan copy mentah kode Python/JS ke Kotlin.

Spesifikasi lengkap: `~/workspace/goals/cheat-clip-pro/files/Analisis-Auto-Clipper-Pro-Spesifikasi-APK.md`
