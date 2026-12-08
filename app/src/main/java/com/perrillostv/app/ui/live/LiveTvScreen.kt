package com.perrillostv.app.ui.live

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.perrillostv.app.data.model.Profile
import com.perrillostv.app.data.model.Session

// Placeholder de etapa 1B: se sustituye por la pantalla completa de TV en vivo.
@Composable
fun LiveTvScreen(
    session: Session,
    profile: Profile,
    onExit: () -> Unit
) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Perrillos TV", style = MaterialTheme.typography.headlineMedium)
    }
}
