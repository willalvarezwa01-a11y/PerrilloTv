package com.perrillostv.app.ui.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import com.perrillostv.app.ui.components.FocusChip
import com.perrillostv.app.ui.components.FocusableCard
import com.perrillostv.app.ui.components.LoadingPane
import com.perrillostv.app.ui.components.RemoteImage
import com.perrillostv.app.ui.theme.Coral

@Composable
fun SeriesDetailScreen(
    session: Session,
    profile: Profile,
    seriesId: String,
    onBack: () -> Unit,
    onPlay: (PlayRequest) -> Unit
) {
    val viewModel: SeriesDetailViewModel = viewModel(
        key = "series_${profile.id}_$seriesId",
        factory = viewModelFactory {
            initializer {
                SeriesDetailViewModel(
                    session = session,
                    profile = profile,
                    seriesId = seriesId,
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
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                item(key = "hero") {
                    DetailHero(
                        title = state.title,
                        backdrop = state.backdrop,
                        poster = state.cover,
                        rating = state.rating,
                        year = state.year,
                        duration = null,
                        extraInfo = state.genre,
                        plot = state.plot ?: stringResource(R.string.detail_no_plot),
                        playLabel = stringResource(
                            if (state.resumeEpisode != null) R.string.action_continue
                            else R.string.detail_watch_now
                        ),
                        isFavorite = state.isFavorite,
                        onBack = onBack,
                        onPlay = {
                            viewModel.featuredEpisode()?.let { onPlay(viewModel.playRequest(it)) }
                        },
                        onToggleFavorite = viewModel::toggleFavorite
                    )
                }

                if (state.seasons.isNotEmpty()) {
                    item(key = "season_selector") {
                        SeasonSelector(
                            seasons = state.seasons,
                            selected = state.selectedSeason,
                            onSelect = viewModel::selectSeason
                        )
                    }
                    val episodes = state.selected?.episodes.orEmpty()
                    items(episodes, key = { "ep_${it.id}" }) { episode ->
                        EpisodeRow(
                            episode = episode,
                            onClick = { onPlay(viewModel.playRequest(episode)) }
                        )
                    }
                }

                if (!state.cast.isNullOrBlank() || !state.genre.isNullOrBlank()) {
                    item(key = "info") {
                        Column(Modifier.padding(horizontal = 40.dp, vertical = 8.dp)) {
                            if (!state.cast.isNullOrBlank()) {
                                Text(
                                    text = stringResource(R.string.detail_cast),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                                )
                                Text(
                                    text = state.cast.orEmpty(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SeasonSelector(
    seasons: List<SeasonUi>,
    selected: Int,
    onSelect: (Int) -> Unit
) {
    Column(Modifier.padding(top = 20.dp)) {
        Text(
            text = stringResource(R.string.detail_seasons).uppercase(),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 40.dp, bottom = 8.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 40.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(seasons, key = { "season_${it.number}" }) { season ->
                val label = season.title?.takeIf { it.isNotBlank() }
                    ?: stringResource(R.string.detail_season, season.number)
                FocusChip(
                    label = label,
                    selected = season.number == selected,
                    onClick = { onSelect(season.number) }
                )
            }
        }
    }
}

@Composable
private fun EpisodeRow(episode: EpisodeUi, onClick: () -> Unit) {
    FocusableCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 40.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        focusedScale = 1.02f
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .width(168.dp)
                    .height(95.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                RemoteImage(episode.image, episode.title, Modifier.fillMaxSize())
                if (episode.progress > 0f) {
                    Box(
                        Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(4.dp)
                            .background(MaterialTheme.colorScheme.surface)
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(episode.progress.coerceIn(0f, 1f))
                                .height(4.dp)
                                .background(Coral)
                        )
                    }
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.detail_episode, episode.number),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = episode.title.ifBlank {
                        stringResource(R.string.detail_season, episode.season)
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!episode.duration.isNullOrBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = episode.duration,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = stringResource(R.string.action_play),
                tint = Coral,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.width(8.dp))
        }
    }
}
