package com.autoclipper.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.autoclipper.model.ClipCandidate

/**
 * Step 2 — daftar 6 kandidat + score, centang yang mau di-render.
 */
@Composable
fun CandidatesScreen(
    candidates: List<ClipCandidate>,
    onToggle: (String) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedCount = candidates.count { it.selected }
    Column(modifier = modifier.padding(16.dp)) {
        Text(
            text = "Kandidat Klip",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = "$selectedCount dari ${candidates.size} klip dipilih",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
        )
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(candidates, key = { it.id }) { clip ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp),
                    ) {
                        Checkbox(
                            checked = clip.selected,
                            onCheckedChange = { onToggle(clip.id) },
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = clip.title,
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = "Score ${clip.score} • ${clip.durationSeconds} detik • ${clip.startSeconds}s–${clip.endSeconds}s",
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Text(
                                text = "\"${clip.quote}\"",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }
        }
        Button(
            onClick = onNext,
            enabled = selectedCount > 0,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Lanjut ke Editor ($selectedCount klip)")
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
