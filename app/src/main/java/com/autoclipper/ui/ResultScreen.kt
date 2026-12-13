package com.autoclipper.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Layar hasil: judul/deskripsi/tag bisa diedit,
 * pilih 1 dari 3 varian thumbnail, pilih platform publish.
 * Publish sungguhan di Tahap 6 — di sini tombol hanya contoh.
 */
@Composable
fun ResultScreen(
    title: String,
    onTitleChange: (String) -> Unit,
    description: String,
    onDescriptionChange: (String) -> Unit,
    tags: String,
    onTagsChange: (String) -> Unit,
    selectedThumbnail: Int,
    onThumbnailChange: (Int) -> Unit,
    thumbnailInfo: String = "",
    publishYoutube: Boolean,
    onPublishYoutubeChange: (Boolean) -> Unit,
    publishTiktok: Boolean,
    onPublishTiktokChange: (Boolean) -> Unit,
    publishFacebook: Boolean,
    onPublishFacebookChange: (Boolean) -> Unit,
    onBackHome: () -> Unit,
    downloadInfo: String = "",
    onDownloadZip: () -> Unit = {},
    publishInfo: String = "",
    onPublish: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(16.dp)) {
        Text(
            text = "Hasil Klip",
            style = MaterialTheme.typography.headlineMedium,
        )
        OutlinedTextField(
            value = title,
            onValueChange = onTitleChange,
            label = { Text("Judul final") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
        )
        OutlinedTextField(
            value = description,
            onValueChange = onDescriptionChange,
            label = { Text("Deskripsi") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        )
        OutlinedTextField(
            value = tags,
            onValueChange = onTagsChange,
            label = { Text("Tag") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        )
        Text(
            text = "Pilih thumbnail (1 dari 3)",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 16.dp),
        )
        Row(modifier = Modifier.padding(top = 8.dp)) {
            (1..3).forEach { variant ->
                FilterChip(
                    selected = selectedThumbnail == variant,
                    onClick = { onThumbnailChange(variant) },
                    label = { Text("Varian $variant") },
                    modifier = Modifier.padding(end = 8.dp),
                )
            }
        }
        Text(
            text = if (thumbnailInfo.isNotBlank()) thumbnailInfo
                else "Thumbnail: frame asli hasil render, hanya teks komik/panah/garis kecepatan ditambah.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 4.dp),
        )
        Text(
            text = "Publish ke",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 16.dp),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = publishYoutube, onCheckedChange = onPublishYoutubeChange)
            Text("YouTube Shorts")
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = publishTiktok, onCheckedChange = onPublishTiktokChange)
            Text("TikTok")
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = publishFacebook, onCheckedChange = onPublishFacebookChange)
            Text("Facebook")
        }
        Button(
            onClick = onDownloadZip,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
        ) {
            Text("Unduh Hasil (ZIP)")
        }
        if (downloadInfo.isNotBlank()) {
            Text(
                text = downloadInfo,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
        Button(
            onClick = onPublish,
            enabled = publishYoutube || publishTiktok || publishFacebook,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
        ) {
            Text("Siapkan Publish")
        }
        if (publishInfo.isNotBlank()) {
            Text(
                text = publishInfo,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
        Text(
            text = "Publish utama lewat jalur tiap platform (YouTube Studio / TikTok / Facebook Page). " +
                "Backend menyiapkan file + metadata + jadwal; upload-nya dari jalur itu, Buffer hanya cadangan.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp),
        )
        Button(
            onClick = onBackHome,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        ) {
            Text("Job Baru")
        }
    }
}
