package com.autoclipper.model

/** Status satu agent di backend. APK hanya menampilkan, tidak menghitung. */
enum class AgentState(val label: String) {
    WAITING("Menunggu"),
    RUNNING("Lagi jalan"),
    DONE("Selesai"),
    FAILED("Gagal"),
}

data class AgentCard(
    val name: String,
    val role: String,
    val state: AgentState,
    val summary: String,
)

/** Urutan pipeline 5 agent, sesuai spek arsitektur 3 lapis. */
fun defaultAgentCards(): List<AgentCard> = listOf(
    AgentCard("Koordinator", "Terima job, bagi tugas", AgentState.WAITING, ""),
    AgentCard("Analis Momen", "Cari 6 klip + score", AgentState.WAITING, ""),
    AgentCard("Penulis Hook", "Judul, deskripsi, tag", AgentState.WAITING, ""),
    AgentCard("Editor", "Render + thumbnail", AgentState.WAITING, ""),
    AgentCard("QC / Uploader", "Cek hasil, upload", AgentState.WAITING, ""),
)
