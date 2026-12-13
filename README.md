# Auto Clipper — APK khusus (bukan AgentKantor umum)

APK Android di HP cuma remote + monitor. Kotlin + Jetpack Compose,
build lewat GitHub Actions.

## Status: Tahap 1 scaffolding, chunk 2 selesai (belum CI hijau)

Chunk 2: CI + unit test ditambahkan dan terverifikasi ada di workspace
(18 file total). Test belum dijalankan di VM ini karena tidak ada
Android SDK di VM — CI GitHub yang menjalankannya, sama seperti
AgentKantor.

Kerangka proyek kosong yang bisa di-install, layar utama placeholder
(tempel link, belum dikirim ke mana-mana).

**Termasuk chunk 1:**
- `settings.gradle.kts` dengan perbaikan filter repo `google()` —
  `includeGroup("com.android")` eksplisit (pelajaran AgentKantor CI run #24)
- Gradle 8.13, AGP 8.13.2, Kotlin 2.2.10, JDK 17, compile/target SDK 36, minSdk 23
- Package `com.autoclipper`
- `MainActivity` placeholder + tema + ikon sederhana

**Tidak termasuk (Tahap 2+):**
- Koneksi ke backend / API `/api/v1`
- 5 agent Gemini (agent di backend/VM, bukan di APK)
- API key Gemini (di backend, bukan di APK)
- Download video, Whisper, render FFmpeg di HP
- Upload ke YouTube Shorts / TikTok / Facebook

## Proyek ini berbeda dari Ruang Cheat Clip v2

Ruang v2 adalah Space web. APK ini proyek Android terpisah yang
memakai ulang spek, aturan score, pipeline, dan skema data dari
Cheat Clip PRO / Ruang — bukan copy mentah kode Python/JS ke Kotlin.

Spesifikasi lengkap: `~/workspace/goals/cheat-clip-pro/files/Analisis-Auto-Clipper-Pro-Spesifikasi-APK.md`
