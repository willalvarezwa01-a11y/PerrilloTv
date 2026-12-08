package com.perrillostv.app.ui.player

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

// Placeholder de etapa 1B: se sustituye por el reproductor Media3 con progreso.
@Composable
fun PlayerScreen(
    url: String,
    title: String,
    contentId: String,
    contentType: String,
    startMs: Long,
    image: String?,
    parentId: String?,
    season: Int?,
    episode: Int?,
    onBack: () -> Unit
) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Perrillos TV", style = MaterialTheme.typography.headlineMedium)
    }
}
