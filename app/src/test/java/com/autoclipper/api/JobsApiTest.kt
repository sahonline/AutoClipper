package com.autoclipper.api

import com.autoclipper.model.AgentState
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class JobsApiTest {

    @Test
    fun `parseJob membaca status progres dan 5 agent`() {
        val json = JSONObject(
            """{
              "job_id": "job_abc123",
              "source_url": "https://www.youtube.com/watch?v=x",
              "duration_pref": "30s",
              "status": "candidates_ready",
              "stage": "candidates",
              "progress": 50,
              "message": "6 kandidat siap",
              "video_title": "Judul Video",
              "agents": [
                {"name": "Koordinator", "role": "Terima job", "status": "done", "summary": "ok"},
                {"name": "Analis Momen", "role": "Cari klip", "status": "done", "summary": "6 klip"},
                {"name": "Penulis Hook", "role": "Judul", "status": "waiting", "summary": ""},
                {"name": "Editor", "role": "Render", "status": "waiting", "summary": ""},
                {"name": "QC / Uploader", "role": "Cek", "status": "waiting", "summary": ""}
              ],
              "created_at": "2026-12-13T00:00:00",
              "updated_at": "2026-12-13T00:00:00"
            }""",
        )
        val job = JobsApi.parseJob(json)
        assertEquals("job_abc123", job.jobId)
        assertEquals("candidates_ready", job.status)
        assertEquals(50, job.progress)
        assertEquals("Judul Video", job.videoTitle)
        assertEquals(5, job.agents.size)
        assertEquals(AgentState.DONE, job.agents[0].state)
        assertEquals(AgentState.WAITING, job.agents[2].state)
    }

    @Test
    fun `parseJob tanpa video_title jadi null`() {
        val json = JSONObject(
            """{"job_id": "job_x", "source_url": "u", "duration_pref": "30s",
                "status": "queued", "stage": "queued", "progress": 0,
                "video_title": null, "agents": [],
                "created_at": "t", "updated_at": "t"}""",
        )
        assertNull(JobsApi.parseJob(json).videoTitle)
    }
}
