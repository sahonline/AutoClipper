package com.autoclipper.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClipCandidateTest {

    @Test
    fun `toggle memilih dan membatalkan kandidat`() {
        val list = sampleCandidates()
        assertFalse(list[0].selected)
        val chosen = toggleCandidate(list, "1")
        assertTrue(chosen[0].selected)
        assertFalse(chosen[1].selected)
        val undone = toggleCandidate(chosen, "1")
        assertFalse(undone[0].selected)
    }

    @Test
    fun `selectedCandidates hanya yang dicentang`() {
        val list = toggleCandidate(toggleCandidate(sampleCandidates(), "1"), "3")
        val selected = selectedCandidates(list)
        assertEquals(2, selected.size)
        assertEquals(listOf("1", "3"), selected.map { it.id })
    }

    @Test
    fun `sample punya 6 kandidat dengan score tertinggi 92`() {
        val list = sampleCandidates()
        assertEquals(6, list.size)
        assertEquals(92, list.maxOf { it.score })
    }

    @Test
    fun `durasi kandidat dihitung dari end minus start`() {
        val clip = ClipCandidate("x", "Tes", 100, 130, 80, "kutipan")
        assertEquals(30, clip.durationSeconds)
    }

    @Test
    fun `editor default layout split dan watermark aktif`() {
        val settings = EditorSettings()
        assertEquals(com.autoclipper.model.StreamerLayout.SPLIT_TOP_CAM, settings.streamerLayout)
        assertTrue(settings.watermarkEnabled)
    }

    @Test
    fun `lima kartu agent berurutan`() {
        val agents = defaultAgentCards()
        assertEquals(5, agents.size)
        assertEquals("Koordinator", agents[0].name)
        assertEquals("QC / Uploader", agents[4].name)
    }
}
