package com.autoclipper.api

import com.autoclipper.model.AgentCard
import com.autoclipper.model.AgentState
import com.autoclipper.model.ClipCandidate
import com.autoclipper.model.DurationPreset
import com.autoclipper.model.EditorSettings
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Klien API backend /api/v1 — Chunk 4, sambung APK ke backend.
 *
 * Sengaja pakai HttpURLConnection + org.json bawaan Android, tanpa
 * library tambahan, supaya CI tidak perlu download dependency baru.
 * Semua fungsi ini blocking (I/O jaringan) — panggil dari
 * Dispatchers.IO, jangan dari thread UI.
 *
 * Alamat backend diisi user di layar Home. Contoh:
 * - Emulator: http://10.0.2.2:27890
 * - HP + backend di LAN yang sama: http://192.168.1.100:27890
 * - Server: https://alamat-server-kamu
 */
data class JobStatus(
    val jobId: String,
    val status: String,
    val stage: String,
    val progress: Int,
    val message: String,
    val videoTitle: String?,
    val agents: List<AgentCard>,
)

data class ResultClip(
    val clipId: String,
    val file: String,
    val downloadUrl: String,
)

data class ThumbnailVariant(
    val variant: String,
    val file: String,
    val score: Float,
    val withText: Boolean,
    val url: String,
)

class JobsApi(private val baseUrl: String) {

    private fun cleanBase(): String = baseUrl.trim().trimEnd('/')

    private fun request(method: String, path: String, body: String? = null): JSONObject {
        val url = URL(cleanBase() + path)
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 15_000
            readTimeout = 30_000
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "application/json")
            if (body != null) {
                doOutput = true
                outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            }
        }
        val code = conn.responseCode
        val text = try {
            conn.inputStream.bufferedReader().readText()
        } catch (_: Exception) {
            conn.errorStream?.bufferedReader()?.readText().orEmpty()
        } finally {
            conn.disconnect()
        }
        if (code !in 200..299) {
            throw ApiException("Backend menjawab $code: ${text.take(200)}")
        }
        return if (text.isBlank()) JSONObject() else JSONObject(text)
    }

    private fun requestArray(method: String, path: String, body: String? = null): JSONArray {
        val url = URL(cleanBase() + path)
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 15_000
            readTimeout = 30_000
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "application/json")
            if (body != null) {
                doOutput = true
                outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            }
        }
        val code = conn.responseCode
        val text = try {
            conn.inputStream.bufferedReader().readText()
        } catch (_: Exception) {
            conn.errorStream?.bufferedReader()?.readText().orEmpty()
        } finally {
            conn.disconnect()
        }
        if (code !in 200..299) {
            throw ApiException("Backend menjawab $code: ${text.take(200)}")
        }
        return JSONArray(text)
    }

    fun health(): Boolean {
        return try {
            request("GET", "/api/health").optString("status") == "ok"
        } catch (_: Exception) {
            false
        }
    }

    fun createJob(link: String, preset: DurationPreset): JobStatus {
        val body = JSONObject().apply {
            put("source_url", link)
            put("duration_pref", preset.label)
        }.toString()
        return parseJob(request("POST", "/api/v1/jobs", body))
    }

    fun getJob(jobId: String): JobStatus = parseJob(request("GET", "/api/v1/jobs/$jobId"))

    fun getCandidates(jobId: String): List<ClipCandidate> {
        val arr = requestArray("GET", "/api/v1/jobs/$jobId/candidates")
        val out = mutableListOf<ClipCandidate>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            out += ClipCandidate(
                id = o.getString("id"),
                title = o.getString("title"),
                startSeconds = o.getInt("start_seconds"),
                endSeconds = o.getInt("end_seconds"),
                score = o.getInt("score"),
                quote = o.optString("quote", ""),
            )
        }
        return out
    }

    fun selectClips(jobId: String, selectedIds: List<String>, settings: EditorSettings): JobStatus {
        val body = JSONObject().apply {
            put("selected_clip_ids", JSONArray(selectedIds))
            put("editor_settings", JSONObject().apply {
                put("hook_title", settings.hookTitle)
                put("subtitle_style", settings.subtitleStyle.name.lowercase())
                put("streamer_layout", settings.streamerLayout.name.lowercase())
                put("watermark_enabled", settings.watermarkEnabled)
                put("title_font_size", settings.titleFontSize)
            })
        }.toString()
        return parseJob(request("POST", "/api/v1/jobs/$jobId/select", body))
    }

    fun startRender(jobId: String): JobStatus =
        parseJob(request("POST", "/api/v1/jobs/$jobId/render"))

    fun getResults(jobId: String): List<ResultClip> {
        val obj = request("GET", "/api/v1/jobs/$jobId/results")
        val arr = obj.optJSONArray("clips") ?: return emptyList()
        val out = mutableListOf<ResultClip>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            out += ResultClip(
                clipId = o.getString("clip_id"),
                file = o.getString("file"),
                downloadUrl = o.optString("download_url", ""),
            )
        }
        return out
    }

    fun cancelJob(jobId: String): JobStatus =
        parseJob(request("POST", "/api/v1/jobs/$jobId/cancel"))

    /** Tahap 4 — geser start/end kandidat (Step 2). */
    fun trimCandidate(jobId: String, candidateId: String, startSeconds: Int, endSeconds: Int): ClipCandidate {
        val body = JSONObject().apply {
            put("start_seconds", startSeconds)
            put("end_seconds", endSeconds)
        }.toString()
        val o = request("POST", "/api/v1/jobs/$jobId/candidates/$candidateId/trim", body)
        return ClipCandidate(
            id = o.getString("id"),
            title = o.getString("title"),
            startSeconds = o.getInt("start_seconds"),
            endSeconds = o.getInt("end_seconds"),
            score = o.getInt("score"),
            quote = o.optString("quote", ""),
            selected = o.optBoolean("selected", true),
        )
    }

    /** Tahap 4 — buat 3 varian thumbnail dari MP4 hasil render. */
    fun generateThumbnails(jobId: String, clipId: String, title: String?): List<ThumbnailVariant> {
        val body = JSONObject().apply {
            put("clip_id", clipId)
            if (title != null) put("title", title)
        }.toString()
        val arr = requestArray("POST", "/api/v1/jobs/$jobId/thumbnails", body)
        return parseThumbnails(arr)
    }

    fun getThumbnails(jobId: String): List<ThumbnailVariant> =
        parseThumbnails(requestArray("GET", "/api/v1/jobs/$jobId/thumbnails"))

    /** Tahap 5 — buat ZIP hasil, kembalikan ukuran + URL unduh. */
    /** Tahap 6 — buat rencana publish, kembalikan info per platform. */
    fun publishJob(jobId: String, platforms: List<String>, thumbnailVariant: Int?): List<String> {
        val body = JSONObject().apply {
            put("platforms", JSONArray(platforms))
            if (thumbnailVariant != null) put("thumbnail_variant", thumbnailVariant)
        }.toString()
        val o = request("POST", "/api/v1/jobs/$jobId/publish", body)
        val plan = o.getJSONArray("plan")
        val out = mutableListOf<String>()
        for (i in 0 until plan.length()) {
            val p = plan.getJSONObject(i)
            out += "${p.getString("label")}: ${p.getString("status")} — ${p.getString("instruction")}"
        }
        return out
    }

    fun getPublishStatus(jobId: String): List<String> {
        val o = request("GET", "/api/v1/jobs/$jobId/publish")
        val arr = o.getJSONArray("platforms")
        val out = mutableListOf<String>()
        for (i in 0 until arr.length()) {
            val p = arr.getJSONObject(i)
            val url = p.optString("result_url", "")
            out += "${p.getString("platform")}: ${p.getString("status")}" +
                if (url.isNotBlank()) " — $url" else ""
        }
        return out
    }

    fun exportJob(jobId: String): Pair<String, Long> {
        val o = request("POST", "/api/v1/jobs/$jobId/export")
        return o.getString("zip_url") to o.getLong("size_bytes")
    }

    fun exportDownloadUrl(jobId: String, zipUrl: String): String = cleanBase() + zipUrl

    fun selectThumbnail(jobId: String, variant: String) {
        val body = JSONObject().apply { put("variant", variant) }.toString()
        request("POST", "/api/v1/jobs/$jobId/thumbnails/select", body)
    }

    private fun parseThumbnails(arr: JSONArray): List<ThumbnailVariant> {
        val out = mutableListOf<ThumbnailVariant>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            out += ThumbnailVariant(
                variant = o.getString("variant"),
                file = o.getString("file"),
                score = o.getDouble("score").toFloat(),
                withText = o.getBoolean("with_text"),
                url = o.getString("url"),
            )
        }
        return out
    }

    companion object {
        fun parseJob(obj: JSONObject): JobStatus {
            val agents = mutableListOf<AgentCard>()
            val arr = obj.optJSONArray("agents")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val state = when (o.optString("status")) {
                        "running" -> AgentState.RUNNING
                        "done" -> AgentState.DONE
                        "failed" -> AgentState.FAILED
                        else -> AgentState.WAITING
                    }
                    agents += AgentCard(
                        name = o.getString("name"),
                        role = o.optString("role", ""),
                        state = state,
                        summary = o.optString("summary", ""),
                    )
                }
            }
            return JobStatus(
                jobId = obj.getString("job_id"),
                status = obj.getString("status"),
                stage = obj.optString("stage", ""),
                progress = obj.optInt("progress", 0),
                message = obj.optString("message", ""),
                videoTitle = if (obj.isNull("video_title")) null else obj.optString("video_title"),
                agents = agents,
            )
        }
    }
}

class ApiException(message: String) : Exception(message)
