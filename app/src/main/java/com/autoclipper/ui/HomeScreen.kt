package com.autoclipper.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.autoclipper.model.DurationPreset

/**
 * Step 1 — tempel link + pilih durasi.
 * Tombol hanya pindah ke layar kandidat (data contoh).
 * Belum kirim ke backend.
 */
@Composable
fun HomeScreen(
    link: String,
    onLinkChange: (String) -> Unit,
    preset: DurationPreset,
    onPresetChange: (DurationPreset) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(16.dp)) {
        Text(
            text = "Auto Clipper",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = "Tempel link, pilih durasi, nanti backend yang kerja. HP cuma remote + monitor.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 8.dp),
        )
        OutlinedTextField(
            value = link,
            onValueChange = onLinkChange,
            label = { Text("Tempel link YouTube") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
        )
        Text(
            text = "Durasi klip",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 16.dp),
        )
        Row(modifier = Modifier.padding(top = 8.dp)) {
            DurationPreset.entries.forEach { item ->
                FilterChip(
                    selected = preset == item,
                    onClick = { onPresetChange(item) },
                    label = { Text(item.label) },
                    modifier = Modifier.padding(end = 8.dp),
                )
            }
        }
        Button(
            onClick = onSubmit,
            enabled = link.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
        ) {
            Text("Minta Buatkan Klip")
        }
        Text(
            text = "Contoh Chunk 3: tombol ini menampilkan 6 kandidat contoh, belum job sungguhan.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 12.dp),
        )
    }
}
