package com.perrillostv.app.ui.home

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import com.perrillostv.app.data.local.HistoryEntity
import com.perrillostv.app.data.model.Profile
import com.perrillostv.app.data.model.Session
import com.perrillostv.app.domain.model.MediaCard
import com.perrillostv.app.domain.model.MediaKind
import com.perrillostv.app.domain.model.PlayRequest
import com.perrillostv.app.ui.components.EmptyPane
import com.perrillostv.app.ui.components.ErrorPane
import com.perrillostv.app.ui.components.HeroBanner
import com.perrillostv.app.ui.components.LoadingPane
import com.perrillostv.app.ui.components.PosterCard
import com.perrillostv.app.ui.components.PosterRow
import com.perrillostv.app.ui.components.SectionHeader

@Composable
fun HomeScreen(
    session: Session,
    profile: Profile,
    onOpenMovie: (String) -> Unit,
    onOpenSeries: (String) -> Unit,
    onPlay: (PlayRequest) -> Unit
) {
    val viewModel: HomeViewModel = viewModel(
        key = "home_${profile.id}",
        factory = viewModelFactory {
            initializer {
                HomeViewModel(
                    session = session,
                    profile = profile,
                    xtream = ServiceLocator.xtream,
                    library = ServiceLocator.library
                )
            }
        }
    )
    val state by viewModel.state.collectAsStateWithLifecycle()

    fun openCard(card: MediaCard) {
        if (card.kind == MediaKind.MOVIE) onOpenMovie(card.id) else onOpenSeries(card.id)
    }

    when {
        state.loading -> LoadingPane()
        state.error -> ErrorPane(
            message = stringResource(R.string.error_generic),
            onRetry = viewModel::load
        )
        state.hero == null && state.recent.isEmpty() ->
            EmptyPane(stringResource(R.string.home_empty))
        else -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                state.hero?.let { hero ->
                    item(key = "hero") {
                        HeroBanner(
                            hero = hero,
                            onPlay = {
                                val url = hero.playableUrl
                                if (url != null) {
                                    onPlay(
                                        PlayRequest(
                                            url = url,
                                            title = hero.title,
                                            contentId = if (hero.kind == MediaKind.MOVIE) {
                                                "movie:${hero.id}"
                                            } else {
                                                "series:${hero.id}"
                                            },
                                            type = if (hero.kind == MediaKind.MOVIE) "movie" else "episode",
                                            image = hero.image
                                        )
                                    )
                                } else if (hero.kind == MediaKind.MOVIE) {
                                    onOpenMovie(hero.id)
                                } else {
                                    onOpenSeries(hero.id)
                                }
                            },
                            onInfo = {
                                if (hero.kind == MediaKind.MOVIE) onOpenMovie(hero.id)
                                else onOpenSeries(hero.id)
                            }
                        )
                    }
                }

                if (state.continueWatching.isNotEmpty()) {
                    item(key = "continue") {
                        ContinueWatchingRow(
                            items = state.continueWatching,
                            onClick = { history ->
                                if (history.type == "episode") {
                                    history.parentId?.let(onOpenSeries)
                                } else {
                                    onOpenMovie(history.contentId.removePrefix("movie:"))
                                }
                            }
                        )
                    }
                }

                if (state.recent.isNotEmpty()) {
                    item(key = "recent") {
                        PosterRow(
                            title = stringResource(R.string.home_new),
                            items = state.recent,
                            onClick = { openCard(it) }
                        )
                    }
                }

                if (state.topMovies.isNotEmpty()) {
                    item(key = "top_movies") {
                        PosterRow(
                            title = stringResource(R.string.home_top_movies),
                            items = state.topMovies,
                            onClick = { openCard(it) }
                        )
                    }
                }

                if (state.topSeries.isNotEmpty()) {
                    item(key = "top_series") {
                        PosterRow(
                            title = stringResource(R.string.home_top_series),
                            items = state.topSeries,
                            onClick = { openCard(it) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ContinueWatchingRow(
    items: List<HistoryEntity>,
    onClick: (HistoryEntity) -> Unit
) {
    SectionHeader(
        title = stringResource(R.string.home_continue),
        modifier = Modifier.padding(top = 8.dp)
    )
    LazyRow(
        contentPadding = PaddingValues(horizontal = 28.dp, vertical = 10.dp),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
    ) {
        items(items, key = { "${it.type}_${it.contentId}" }) { entry ->
            val subtitle = if (entry.type == "episode" && entry.season != null && entry.episode != null) {
                "T${entry.season} E${entry.episode}"
            } else {
                null
            }
            PosterCard(
                title = entry.name,
                image = entry.image,
                subtitle = subtitle,
                progress = entry.progress,
                modifier = Modifier
                    .width(248.dp)
                    .aspectRatio(16f / 9f),
                onClick = { onClick(entry) }
            )
        }
    }
}
