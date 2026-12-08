package com.perrillostv.app.ui.catalog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.perrillostv.app.R
import com.perrillostv.app.core.ServiceLocator
import com.perrillostv.app.data.model.Profile
import com.perrillostv.app.data.model.Session
import com.perrillostv.app.domain.model.PlayRequest
import com.perrillostv.app.ui.components.DetailHero
import com.perrillostv.app.ui.components.ErrorPane
import com.perrillostv.app.ui.components.LoadingPane

@Composable
fun MovieDetailScreen(
    session: Session,
    profile: Profile,
    movieId: String,
    onBack: () -> Unit,
    onPlay: (PlayRequest) -> Unit
) {
    val viewModel: MovieDetailViewModel = viewModel(
        key = "movie_${profile.id}_$movieId",
        factory = viewModelFactory {
            initializer {
                MovieDetailViewModel(
                    session = session,
                    profile = profile,
                    movieId = movieId,
                    xtream = ServiceLocator.xtream,
                    library = ServiceLocator.library
                )
            }
        }
    )
    val state by viewModel.state.collectAsStateWithLifecycle()

    when {
        state.loading -> LoadingPane()
        state.error -> ErrorPane(
            message = stringResource(R.string.error_generic),
            onRetry = viewModel::load
        )
        else -> {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                DetailHero(
                    title = state.title,
                    backdrop = state.backdrop,
                    poster = state.poster,
                    rating = state.rating,
                    year = state.year,
                    duration = state.duration,
                    extraInfo = state.genre,
                    plot = state.plot ?: stringResource(R.string.detail_no_plot),
                    playLabel = stringResource(
                        if (state.resumeMs > 0L) R.string.action_continue else R.string.detail_play
                    ),
                    isFavorite = state.isFavorite,
                    onBack = onBack,
                    onPlay = { onPlay(viewModel.playRequest()) },
                    onToggleFavorite = viewModel::toggleFavorite
                )

                Column(Modifier.padding(horizontal = 40.dp, vertical = 8.dp)) {
                    if (!state.cast.isNullOrBlank()) {
                        InfoBlock(
                            label = stringResource(R.string.detail_cast),
                            value = state.cast.orEmpty()
                        )
                    }
                    if (!state.genre.isNullOrBlank()) {
                        InfoBlock(
                            label = stringResource(R.string.detail_genre),
                            value = state.genre.orEmpty()
                        )
                    }
                    Spacer(Modifier.height(28.dp))
                }
            }
        }
    }
}

@Composable
private fun InfoBlock(label: String, value: String) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
    )
    Text(
        text = value,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface
    )
}
