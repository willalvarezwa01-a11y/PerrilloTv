package com.perrillostv.app.ui.catalog

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.perrillostv.app.domain.model.HeroUi
import com.perrillostv.app.domain.model.MediaKind
import com.perrillostv.app.domain.model.PlayRequest
import com.perrillostv.app.ui.components.EmptyPane
import com.perrillostv.app.ui.components.ErrorPane
import com.perrillostv.app.ui.components.HeroBanner
import com.perrillostv.app.ui.components.LoadingPane
import com.perrillostv.app.ui.components.PosterRow

@Composable
fun CatalogScreen(
    kind: MediaKind,
    session: Session,
    profile: Profile,
    onOpen: (MediaKind, String) -> Unit,
    onPlay: (PlayRequest) -> Unit
) {
    val viewModel: CatalogViewModel = viewModel(
        key = "catalog_${kind}_${profile.id}",
        factory = viewModelFactory {
            initializer {
                CatalogViewModel(kind, session, profile, ServiceLocator.xtream)
            }
        }
    )
    val state by viewModel.state.collectAsStateWithLifecycle()

    fun playHero(hero: HeroUi) {
        val url = hero.playableUrl
        if (url != null) {
            onPlay(
                PlayRequest(
                    url = url,
                    title = hero.title,
                    contentId = "movie:${hero.id}",
                    type = "movie",
                    image = hero.image
                )
            )
        } else {
            onOpen(hero.kind, hero.id)
        }
    }

    when {
        state.loading -> LoadingPane()
        state.error -> ErrorPane(
            message = stringResource(R.string.error_generic),
            onRetry = viewModel::load
        )
        state.hero == null && state.platformRows.isEmpty() && state.categoryRows.isEmpty() ->
            EmptyPane(stringResource(R.string.catalog_empty))
        else -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                state.hero?.let { hero ->
                    item(key = "hero") {
                        HeroBanner(
                            hero = hero,
                            onPlay = { playHero(hero) },
                            onInfo = { onOpen(hero.kind, hero.id) }
                        )
                    }
                }

                if (state.platformRows.isNotEmpty()) {
                    item(key = "platforms_label") {
                        GroupLabel(stringResource(R.string.catalog_platforms))
                    }
                    items(state.platformRows, key = { "platform_${it.title}" }) { row ->
                        PosterRow(
                            title = row.title,
                            items = row.items,
                            onClick = { onOpen(it.kind, it.id) }
                        )
                    }
                }

                if (state.categoryRows.isNotEmpty()) {
                    item(key = "categories_label") {
                        GroupLabel(stringResource(R.string.catalog_categories))
                    }
                    items(state.categoryRows, key = { "category_${it.title}" }) { row ->
                        PosterRow(
                            title = row.title,
                            items = row.items,
                            onClick = { onOpen(it.kind, it.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GroupLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 32.dp, top = 22.dp, bottom = 2.dp)
    )
}
