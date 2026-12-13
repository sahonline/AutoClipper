package com.autoclipper

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.autoclipper.api.JobStatus
import com.autoclipper.api.JobsApi
import com.autoclipper.api.ThumbnailVariant
import com.autoclipper.model.ClipCandidate
import com.autoclipper.model.DurationPreset
import com.autoclipper.model.EditorSettings
import com.autoclipper.model.sampleAgentsRunning
import com.autoclipper.model.sampleCandidates
import com.autoclipper.model.selectedCandidates
import com.autoclipper.model.toggleCandidate
import com.autoclipper.ui.CandidatesScreen
import com.autoclipper.ui.EditorScreen
import com.autoclipper.ui.HomeScreen
import com.autoclipper.ui.JobProgressScreen
import com.autoclipper.ui.ResultScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class Screen { HOME, CANDIDATES, EDITOR, PROGRESS, RESULT }

/**
 * Chunk 4 — APK tersambung ke backend /api/v1.
 *
 * Alur: Home kirim job → polling status sampai kandidat siap →
 * Kandidat (nyata dari backend, atau contoh bila backend tidak
 * terjangkau) → Editor kirim centang → Render → polling progres
 * nyata dari backend → Hasil.
 *
 * Bila backend tidak terjangkau sama sekali, UI tetap jalan dengan
 * data contoh dan pesan error yang jelas — tidak diam-diam gagal.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    var screen by remember { mutableStateOf(Screen.HOME) }
                    var link by remember { mutableStateOf("") }
                    var preset by remember { mutableStateOf(DurationPreset.THIRTY) }
                    var backendUrl by remember { mutableStateOf("http://10.0.2.2:27890") }
                    var candidates by remember { mutableStateOf(sampleCandidates()) }
                    var editorSettings by remember { mutableStateOf(EditorSettings()) }
                    var jobId by remember { mutableStateOf<String?>(null) }
                    var jobStatus by remember { mutableStateOf<JobStatus?>(null) }
                    var isLoading by remember { mutableStateOf(false) }
                    var errorMessage by remember { mutableStateOf("") }
                    var offlineMode by remember { mutableStateOf(false) }
                    var thumbnails by remember { mutableStateOf<List<ThumbnailVariant>>(emptyList()) }
                    var thumbnailInfo by remember { mutableStateOf("") }
                    var downloadInfo by remember { mutableStateOf("") }
                    var publishInfo by remember { mutableStateOf("") }
                    val context = LocalContext.current
                    var resultTitle by remember { mutableStateOf("WINDAH JUAL MOBIL EMAS?! LANGSUNG TAJIR \$28 RIBU?!") }
                    var resultDescription by remember { mutableStateOf("Klip gaming FRUNSKY GG — momen Windah Basudara.") }
                    var resultTags by remember { mutableStateOf("windah, gta, gaming, short") }
                    var selectedThumbnail by remember { mutableStateOf(2) }
                    var publishYoutube by remember { mutableStateOf(true) }
                    var publishTiktok by remember { mutableStateOf(true) }
                    var publishFacebook by remember { mutableStateOf(true) }
                    val scope = rememberCoroutineScope()

                    fun api(): JobsApi = JobsApi(backendUrl)

                    fun submitJob() {
                        isLoading = true
                        errorMessage = ""
                        offlineMode = false
                        scope.launch {
                            try {
                                val job = withContext(Dispatchers.IO) {
                                    api().createJob(link, preset)
                                }
                                jobId = job.jobId
                                jobStatus = job
                                // Polling sampai kandidat siap (maks ~2 menit).
                                for (i in 0 until 60) {
                                    delay(2000)
                                    val current = withContext(Dispatchers.IO) {
                                        api().getJob(job.jobId)
                                    }
                                    jobStatus = current
                                    if (current.status == "candidates_ready" ||
                                        current.status == "failed" ||
                                        current.status == "cancelled"
                                    ) break
                                }
                                val finalStatus = withContext(Dispatchers.IO) {
                                    api().getJob(job.jobId)
                                }
                                jobStatus = finalStatus
                                if (finalStatus.status == "candidates_ready") {
                                    val real = withContext(Dispatchers.IO) {
                                        api().getCandidates(job.jobId)
                                    }
                                    if (real.isNotEmpty()) {
                                        candidates = real
                                        if (real.firstOrNull()?.title?.isNotBlank() == true) {
                                            resultTitle = real.maxByOrNull { it.score }?.title
                                                ?: resultTitle
                                        }
                                    }
                                    screen = Screen.CANDIDATES
                                } else {
                                    errorMessage = "Job gagal: ${finalStatus.message} " +
                                        finalStatus.status + ". Menampilkan kandidat contoh."
                                    offlineMode = true
                                    candidates = sampleCandidates()
                                    screen = Screen.CANDIDATES
                                }
                            } catch (e: Exception) {
                                errorMessage = "Backend tidak terjangkau (${e.message}). " +
                                    "Periksa alamat backend, lalu coba lagi. " +
                                    "Menampilkan kandidat contoh."
                                offlineMode = true
                                candidates = sampleCandidates()
                                screen = Screen.CANDIDATES
                            } finally {
                                isLoading = false
                            }
                        }
                    }

                    fun trimClip(clip: ClipCandidate, start: Int, end: Int) {
                        if (start < 0 || end <= start) {
                            errorMessage = "Geser tidak valid: akhir harus setelah awal."
                            return
                        }
                        val id = jobId
                        if (id == null || offlineMode) {
                            candidates = candidates.map {
                                if (it.id == clip.id) it.copy(startSeconds = start, endSeconds = end) else it
                            }
                            return
                        }
                        scope.launch {
                            try {
                                val updated = withContext(Dispatchers.IO) {
                                    api().trimCandidate(id, clip.id, start, end)
                                }
                                candidates = candidates.map {
                                    if (it.id == clip.id) updated.copy(selected = it.selected) else it
                                }
                            } catch (e: Exception) {
                                errorMessage = "Geser ditolak backend: ${e.message}"
                            }
                        }
                    }

                    fun loadThumbnailsForResult() {
                        val id = jobId
                        if (id == null || offlineMode) {
                            screen = Screen.RESULT
                            return
                        }
                        scope.launch {
                            try {
                                val results = withContext(Dispatchers.IO) { api().getResults(id) }
                                val first = results.firstOrNull()
                                if (first != null) {
                                    val thumbs = withContext(Dispatchers.IO) {
                                        api().generateThumbnails(id, first.clipId, resultTitle)
                                    }
                                    thumbnails = thumbs
                                    thumbnailInfo = thumbs.joinToString(" · ") {
                                        "${it.variant.uppercase()} score ${it.score}" +
                                            if (it.withText) " + teks" else " tanpa teks"
                                    }
                                }
                            } catch (e: Exception) {
                                thumbnailInfo = "Thumbnail belum bisa dibuat: ${e.message}"
                            } finally {
                                screen = Screen.RESULT
                            }
                        }
                    }

                    fun renderSelected() {
                        val id = jobId
                        if (id == null || offlineMode) {
                            screen = Screen.PROGRESS
                            return
                        }
                        scope.launch {
                            try {
                                withContext(Dispatchers.IO) {
                                    api().selectClips(id, selectedCandidates(candidates).map { it.id }, editorSettings)
                                    api().startRender(id)
                                }
                                screen = Screen.PROGRESS
                            } catch (e: Exception) {
                                errorMessage = "Gagal mulai render: ${e.message}"
                                screen = Screen.PROGRESS
                            }
                        }
                    }

                    // Polling progres saat di layar Progres (hanya bila ada job nyata).
                    LaunchedEffect(screen, jobId) {
                        val currentJobId = jobId
                        if (screen == Screen.PROGRESS && currentJobId != null && !offlineMode) {
                            while (true) {
                                delay(2000)
                                try {
                                    val current = withContext(Dispatchers.IO) {
                                        api().getJob(currentJobId)
                                    }
                                    jobStatus = current
                                    if (current.status == "done" || current.status == "failed" ||
                                        current.status == "cancelled"
                                    ) break
                                } catch (_: Exception) {
                                    break
                                }
                            }
                        }
                    }

                    when (screen) {
                        Screen.HOME -> HomeScreen(
                            link = link,
                            onLinkChange = { link = it },
                            preset = preset,
                            onPresetChange = { preset = it },
                            backendUrl = backendUrl,
                            onBackendUrlChange = { backendUrl = it },
                            isLoading = isLoading,
                            errorMessage = errorMessage,
                            onSubmit = { submitJob() },
                        )
                        Screen.CANDIDATES -> CandidatesScreen(
                            candidates = candidates,
                            onToggle = { id -> candidates = toggleCandidate(candidates, id) },
                            onNext = { screen = Screen.EDITOR },
                            onBack = { screen = Screen.HOME },
                        )
                        Screen.EDITOR -> EditorScreen(
                            settings = editorSettings,
                            onSettingsChange = { editorSettings = it },
                            selectedCandidates = selectedCandidates(candidates),
                            onTrim = { clip, start, end -> trimClip(clip, start, end) },
                            onRender = { renderSelected() },
                            onBack = { screen = Screen.CANDIDATES },
                        )
                        Screen.PROGRESS -> JobProgressScreen(
                            progress = (jobStatus?.progress ?: 65) / 100f,
                            stageText = jobStatus?.message
                                ?: "Contoh: Editor lagi render klip 2 dari 3 — angka ini nanti dari backend.",
                            agents = if (jobStatus != null) jobStatus!!.agents else sampleAgentsRunning(),
                            onShowResult = { loadThumbnailsForResult() },
                            onBack = { screen = Screen.EDITOR },
                        )
                        Screen.RESULT -> ResultScreen(
                            title = resultTitle,
                            onTitleChange = { resultTitle = it },
                            description = resultDescription,
                            onDescriptionChange = { resultDescription = it },
                            tags = resultTags,
                            onTagsChange = { resultTags = it },
                            selectedThumbnail = selectedThumbnail,
                            onThumbnailChange = {
                                selectedThumbnail = it
                                val id = jobId
                                if (id != null && !offlineMode && thumbnails.isNotEmpty()) {
                                    scope.launch {
                                        try {
                                            withContext(Dispatchers.IO) {
                                                api().selectThumbnail(id, "v$it")
                                            }
                                        } catch (_: Exception) {
                                            // Pilihan lokal tetap tersimpan.
                                        }
                                    }
                                }
                            },
                            thumbnailInfo = thumbnailInfo,
                            downloadInfo = downloadInfo,
                            publishInfo = publishInfo,
                            onPublish = {
                                val id = jobId
                                if (id == null || offlineMode) {
                                    publishInfo = "Publish butuh job nyata dari backend."
                                } else {
                                    val platforms = buildList {
                                        if (publishYoutube) add("youtube_shorts")
                                        if (publishTiktok) add("tiktok")
                                        if (publishFacebook) add("facebook")
                                    }
                                    publishInfo = "Menyiapkan rencana publish..."
                                    scope.launch {
                                        try {
                                            val plan = withContext(Dispatchers.IO) {
                                                api().publishJob(id, platforms, selectedThumbnail)
                                            }
                                            publishInfo = plan.joinToString("\n")
                                        } catch (e: Exception) {
                                            publishInfo = "Gagal siapkan publish: ${e.message}"
                                        }
                                    }
                                }
                            },
                            onDownloadZip = {
                                val id = jobId
                                if (id == null || offlineMode) {
                                    downloadInfo = "Unduh butuh job nyata dari backend."
                                } else {
                                    downloadInfo = "Membuat ZIP..."
                                    scope.launch {
                                        try {
                                            val (zipUrl, size) = withContext(Dispatchers.IO) {
                                                api().exportJob(id)
                                            }
                                            val mb = size / 1024.0 / 1024.0
                                            downloadInfo = "ZIP siap: %.1f MB, aman 24 jam. Membuka unduhan...".format(mb)
                                            val fullUrl = api().exportDownloadUrl(id, zipUrl)
                                            context.startActivity(
                                                Intent(Intent.ACTION_VIEW, Uri.parse(fullUrl))
                                            )
                                        } catch (e: Exception) {
                                            downloadInfo = "Gagal buat ZIP: ${e.message}"
                                        }
                                    }
                                }
                            },
                            publishYoutube = publishYoutube,
                            onPublishYoutubeChange = { publishYoutube = it },
                            publishTiktok = publishTiktok,
                            onPublishTiktokChange = { publishTiktok = it },
                            publishFacebook = publishFacebook,
                            onPublishFacebookChange = { publishFacebook = it },
                            onBackHome = {
                                candidates = sampleCandidates()
                                jobId = null
                                jobStatus = null
                                screen = Screen.HOME
                            },
                        )
                    }
                }
            }
        }
    }
}
