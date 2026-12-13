package com.autoclipper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.autoclipper.model.DurationPreset
import com.autoclipper.model.EditorSettings
import com.autoclipper.model.sampleAgentsRunning
import com.autoclipper.model.sampleCandidates
import com.autoclipper.model.toggleCandidate
import com.autoclipper.ui.CandidatesScreen
import com.autoclipper.ui.EditorScreen
import com.autoclipper.ui.HomeScreen
import com.autoclipper.ui.JobProgressScreen
import com.autoclipper.ui.ResultScreen

private enum class Screen { HOME, CANDIDATES, EDITOR, PROGRESS, RESULT }

/**
 * Chunk 3 — UI remote APK, navigasi 5 layar dengan data contoh.
 * Belum ada koneksi backend / API /api/v1, belum ada job sungguhan.
 * Layar: Home → Kandidat → Editor → Progres → Hasil.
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
                    var candidates by remember { mutableStateOf(sampleCandidates()) }
                    var editorSettings by remember { mutableStateOf(EditorSettings()) }
                    var resultTitle by remember { mutableStateOf("WINDAH JUAL MOBIL EMAS?! LANGSUNG TAJIR \$28 RIBU?!") }
                    var resultDescription by remember { mutableStateOf("Klip gaming FRUNSKY GG — momen Windah Basudara.") }
                    var resultTags by remember { mutableStateOf("windah, gta, gaming, short") }
                    var selectedThumbnail by remember { mutableStateOf(2) }
                    var publishYoutube by remember { mutableStateOf(true) }
                    var publishTiktok by remember { mutableStateOf(true) }
                    var publishFacebook by remember { mutableStateOf(true) }

                    when (screen) {
                        Screen.HOME -> HomeScreen(
                            link = link,
                            onLinkChange = { link = it },
                            preset = preset,
                            onPresetChange = { preset = it },
                            onSubmit = { screen = Screen.CANDIDATES },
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
                            onRender = { screen = Screen.PROGRESS },
                            onBack = { screen = Screen.CANDIDATES },
                        )
                        Screen.PROGRESS -> JobProgressScreen(
                            progress = 0.65f,
                            stageText = "Contoh: Editor lagi render klip 2 dari 3 — angka ini nanti dari backend.",
                            agents = sampleAgentsRunning(),
                            onShowResult = { screen = Screen.RESULT },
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
                            onThumbnailChange = { selectedThumbnail = it },
                            publishYoutube = publishYoutube,
                            onPublishYoutubeChange = { publishYoutube = it },
                            publishTiktok = publishTiktok,
                            onPublishTiktokChange = { publishTiktok = it },
                            publishFacebook = publishFacebook,
                            onPublishFacebookChange = { publishFacebook = it },
                            onBackHome = {
                                candidates = sampleCandidates()
                                screen = Screen.HOME
                            },
                        )
                    }
                }
            }
        }
    }
}
