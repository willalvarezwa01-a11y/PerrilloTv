package com.perrillostv.app.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.perrillostv.app.data.model.CategoryDto
import com.perrillostv.app.data.model.Profile
import com.perrillostv.app.data.model.SeriesDto
import com.perrillostv.app.data.model.Session
import com.perrillostv.app.data.model.VodStreamDto
import com.perrillostv.app.data.remote.XtreamUrls
import com.perrillostv.app.data.repository.XtreamRepository
import com.perrillostv.app.domain.model.HeroUi
import com.perrillostv.app.domain.model.MediaCard
import com.perrillostv.app.domain.model.MediaKind
import com.perrillostv.app.domain.model.MediaRowUi
import com.perrillostv.app.domain.toCard
import com.perrillostv.app.util.ContentFilters
import com.perrillostv.app.util.addedEpoch
import com.perrillostv.app.util.ratingText
import com.perrillostv.app.util.yearOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class CatalogUiState(
    val loading: Boolean = true,
    val error: Boolean = false,
    val hero: HeroUi? = null,
    val platformRows: List<MediaRowUi> = emptyList(),
    val categoryRows: List<MediaRowUi> = emptyList()
)

class CatalogViewModel(
    private val kind: MediaKind,
    private val session: Session,
    private val profile: Profile,
    private val xtream: XtreamRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CatalogUiState())
    val state = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = false) }
            try {
                when (kind) {
                    MediaKind.MOVIE -> loadMovies()
                    MediaKind.SERIES -> loadSeries()
                }
            } catch (t: Throwable) {
                _state.update { it.copy(loading = false, error = true) }
            }
        }
    }

    private suspend fun loadMovies() {
        val data = coroutineScope {
            val categories = async { xtream.vodCategories(session) }
            val streams = async { xtream.vodStreams(session) }
            categories.await() to streams.await()
        }
        val rawCategories = data.first
        val rawStreams = data.second

        val cards = withContext(Dispatchers.Default) {
            val filtered = ContentFilters.filterVod(rawStreams, rawCategories, profile.kids)
            filtered.mapNotNull { it.toCard() }
        }
        val visibleCategories = ContentFilters.allowedCategories(rawCategories, profile.kids)

        val rows = withContext(Dispatchers.Default) {
            buildRows(cards, visibleCategories)
        }

        val hero = withContext(Dispatchers.Default) { buildMovieHero(rawStreams, visibleCategories) }

        _state.update {
            it.copy(
                loading = false,
                error = false,
                hero = hero,
                platformRows = rows.first,
                categoryRows = rows.second
            )
        }
    }

    private suspend fun loadSeries() {
        val data = coroutineScope {
            val categories = async { xtream.seriesCategories(session) }
            val series = async { xtream.seriesList(session) }
            categories.await() to series.await()
        }
        val rawCategories = data.first
        val rawSeries = data.second

        val cards = withContext(Dispatchers.Default) {
            val filtered = ContentFilters.filterSeries(rawSeries, rawCategories, profile.kids)
            filtered.mapNotNull { it.toCard() }
        }
        val visibleCategories = ContentFilters.allowedCategories(rawCategories, profile.kids)

        val rows = withContext(Dispatchers.Default) {
            buildRows(cards, visibleCategories)
        }

        val hero = withContext(Dispatchers.Default) { buildSeriesHero(rawSeries, rawCategories) }

        _state.update {
            it.copy(
                loading = false,
                error = false,
                hero = hero,
                platformRows = rows.first,
                categoryRows = rows.second
            )
        }
    }

    private suspend fun buildMovieHero(
        streams: List<VodStreamDto>,
        categories: List<CategoryDto>
    ): HeroUi? {
        val filtered = ContentFilters.filterVod(streams, categories, profile.kids)
        val newest = filtered.maxByOrNull { addedEpoch(it.added) } ?: filtered.firstOrNull()
            ?: return null
        val streamId = newest.streamId ?: return null
        val info = runCatching { xtream.vodInfo(session, streamId) }.getOrNull()
        val meta = info?.info
        return HeroUi(
            id = streamId,
            kind = MediaKind.MOVIE,
            title = newest.displayName,
            image = newest.streamIcon,
            backdrop = meta?.backdropPath?.firstOrNull() ?: meta?.movieImage ?: newest.streamIcon,
            rating = ratingText(newest.rating),
            year = yearOf(meta?.releaseDate ?: meta?.releaseDateAlt),
            plot = meta?.plot,
            playableUrl = XtreamUrls.movie(session, streamId, newest.containerExtension)
        )
    }

    private fun buildSeriesHero(
        series: List<SeriesDto>,
        categories: List<CategoryDto>
    ): HeroUi? {
        val filtered = ContentFilters.filterSeries(series, categories, profile.kids)
        val featured = filtered.firstOrNull() ?: return null
        val id = featured.seriesId ?: return null
        return HeroUi(
            id = id,
            kind = MediaKind.SERIES,
            title = featured.displayName,
            image = featured.cover,
            backdrop = featured.backdropPath?.firstOrNull() ?: featured.cover,
            rating = ratingText(featured.rating),
            year = yearOf(featured.releaseDate),
            plot = featured.plot,
            playableUrl = null
        )
    }

    private fun buildRows(
        cards: List<MediaCard>,
        categories: List<CategoryDto>
    ): Pair<List<MediaRowUi>, List<MediaRowUi>> {
        val categoryNames = categories.associate { it.categoryId.orEmpty() to it.displayName }

        val platformRows = ContentFilters.platforms.mapNotNull { platform ->
            val matches = cards
                .filter {
                    ContentFilters.detectPlatform(it.title, categoryNames[it.categoryId])?.label ==
                        platform.label
                }
                .sortedByDescending { it.added }
                .take(30)
            if (matches.isEmpty()) null else MediaRowUi(platform.label, matches)
        }

        val grouped = cards.groupBy { it.categoryId }
        val categoryRows = categories.mapNotNull { category ->
            val items = grouped[category.categoryId.orEmpty()]
                .orEmpty()
                .sortedByDescending { it.added }
                .take(30)
            if (items.isEmpty()) null
            else MediaRowUi(category.displayName.ifBlank { "—" }, items)
        }

        return platformRows to categoryRows
    }
}
