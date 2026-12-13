package com.autoclipper.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.autoclipper.model.ClipCandidate
import com.autoclipper.model.EditorSettings
import com.autoclipper.model.StreamerLayout
import com.autoclipper.model.SubtitleStyle

/**
 * Step 2 + 3 — editor: geser start/end klip terpilih (Step 2, Tahap 4),
 * lalu judul hook, gaya subtitle, layout streamer, watermark (Step 3).
 * Setting disimpan per job dan dikirim ke backend saat render.
 */
@Composable
fun EditorScreen(
    settings: EditorSettings,
    onSettingsChange: (EditorSettings) -> Unit,
    selectedCandidates: List<ClipCandidate>,
    onTrim: (ClipCandidate, Int, Int) -> Unit,
    onRender: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(16.dp)) {
        Text(
            text = "Editor Klip",
            style = MaterialTheme.typography.headlineMedium,
        )
        if (selectedCandidates.isNotEmpty()) {
            Text(
                text = "Geser klip (Step 2)",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 16.dp),
            )
            selectedCandidates.forEach { clip ->
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    Text(
                        text = "${clip.title} — ${clip.startSeconds}s sampai ${clip.endSeconds}s " +
                            "(${clip.durationSeconds} detik, score ${clip.score})",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Row(modifier = Modifier.padding(top = 4.dp)) {
                        Button(
                            onClick = { onTrim(clip, clip.startSeconds - 5, clip.endSeconds) },
                            modifier = Modifier.padding(end = 8.dp),
                        ) { Text("Mulai -5s") }
                        Button(
                            onClick = { onTrim(clip, clip.startSeconds + 5, clip.endSeconds) },
                            modifier = Modifier.padding(end = 8.dp),
                        ) { Text("Mulai +5s") }
                        Button(
                            onClick = { onTrim(clip, clip.startSeconds, clip.endSeconds - 5) },
                            modifier = Modifier.padding(end = 8.dp),
                        ) { Text("Akhir -5s") }
                        Button(
                            onClick = { onTrim(clip, clip.startSeconds, clip.endSeconds + 5) },
                        ) { Text("Akhir +5s") }
                    }
                }
            }
        }
        OutlinedTextField(
            value = settings.hookTitle,
            onValueChange = { onSettingsChange(settings.copy(hookTitle = it)) },
            label = { Text("Judul hook") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
        )
        Text(
            text = "Gaya subtitle",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 16.dp),
        )
        LazyRow(modifier = Modifier.padding(top = 8.dp)) {
            items(SubtitleStyle.entries) { style ->
                FilterChip(
                    selected = settings.subtitleStyle == style,
                    onClick = { onSettingsChange(settings.copy(subtitleStyle = style)) },
                    label = { Text(style.label) },
                    modifier = Modifier.padding(end = 8.dp),
                )
            }
        }
        Text(
            text = "Layout streamer",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 16.dp),
        )
        Column(modifier = Modifier.padding(top = 8.dp)) {
            StreamerLayout.entries.forEach { layout ->
                FilterChip(
                    selected = settings.streamerLayout == layout,
                    onClick = { onSettingsChange(settings.copy(streamerLayout = layout)) },
                    label = { Text(layout.label) },
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        ) {
            Text(
                text = "Watermark",
                modifier = Modifier.weight(1f),
            )
            Switch(
                checked = settings.watermarkEnabled,
                onCheckedChange = { onSettingsChange(settings.copy(watermarkEnabled = it)) },
            )
        }
        Button(
            onClick = onRender,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
        ) {
            Text("Render Klip Terpilih")
        }
        Button(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        ) {
            Text("Kembali")
        }
    }
}
