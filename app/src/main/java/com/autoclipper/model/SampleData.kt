package com.autoclipper.model

/**
 * Data contoh HANYA untuk melihat UI Chunk 3 di HP.
 * Bukan data nyata — belum ada backend, belum ada job sungguhan.
 * Dihapus/diganti saat Tahap 2 (API /api/v1) tersambung.
 */
fun sampleCandidates(): List<ClipCandidate> = listOf(
    ClipCandidate("1", "WINDAH JUAL MOBIL EMAS?! LANGSUNG TAJIR?!", 125, 155, 92, "Ini mobil emas, langsung laku!"),
    ClipCandidate("2", "RITUAL SATANISME DI GTA?! WINDAH KAGET!", 340, 372, 88, "Eh, ini tempat apa sih?"),
    ClipCandidate("3", "BRANDO BALIK! GTA 6 KEMBALI KE VICE CITY?!", 610, 638, 85, "Vice City, kita pulang!"),
    ClipCandidate("4", "MOMEN PALING LUCU STREAM KEMARIN", 820, 848, 79, "Nggak nyangka bisa gitu"),
    ClipCandidate("5", "REACTION WINDAH LIHAT UPDATE BARU", 1040, 1072, 74, "Wah, ini sih gila"),
    ClipCandidate("6", "KALAH TIPIS, TAPI MOMENNYA EPIC", 1290, 1318, 68, "Dikit lagi padahal"),
)

fun sampleAgentsRunning(): List<AgentCard> = listOf(
    AgentCard("Koordinator", "Terima job, bagi tugas", AgentState.DONE, "Job #42 diterima"),
    AgentCard("Analis Momen", "Cari 6 klip + score", AgentState.DONE, "6 klip ditemukan, score tertinggi 92"),
    AgentCard("Penulis Hook", "Judul, deskripsi, tag", AgentState.DONE, "Judul + tag gaya FRUNSKY GG siap"),
    AgentCard("Editor", "Render + thumbnail", AgentState.RUNNING, "Render klip 2 dari 3"),
    AgentCard("QC / Uploader", "Cek hasil, upload", AgentState.WAITING, ""),
)
