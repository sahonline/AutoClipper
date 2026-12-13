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
 * Step 1 — tempel link + pilih durasi + alamat backend.
 * Tombol kirim job ke backend /api/v1 (Chunk 4). Bila backend
 * tidak terjangkau, MainActivity menampilkan pesan error dan
 * memakai data contoh supaya UI tetap bisa dilihat.
 */
@Composable
fun HomeScreen(
    link: String,
    onLinkChange: (String) -> Unit,
    preset: DurationPreset,
    onPresetChange: (DurationPreset) -> Unit,
    backendUrl: String,
    onBackendUrlChange: (String) -> Unit,
    isLoading: Boolean,
    errorMessage: String,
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
        OutlinedTextField(
            value = backendUrl,
            onValueChange = onBackendUrlChange,
            label = { Text("Alamat backend (contoh: http://192.168.1.100:27890)") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
        )
        Button(
            onClick = onSubmit,
            enabled = link.isNotBlank() && !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
        ) {
            Text(if (isLoading) "Mengirim job..." else "Minta Buatkan Klip")
        }
        if (errorMessage.isNotBlank()) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 12.dp),
            )
        }
        Text(
            text = "Backend di server/VM, bukan di HP. Bila backend tidak terjangkau, kandidat contoh ditampilkan supaya UI tetap bisa dilihat.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 12.dp),
        )
    }
}
