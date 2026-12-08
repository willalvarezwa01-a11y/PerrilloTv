package com.perrillostv.app.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.perrillostv.app.data.local.HistoryEntity
import com.perrillostv.app.data.model.EpisodeDto
import com.perrillostv.app.data.model.Profile
import com.perrillostv.app.data.model.SeasonDto
import com.perrillostv.app.data.model.Session
import com.perrillostv.app.data.remote.XtreamUrls
import com.perrillostv.app.data.repository.LibraryRepository
import com.perrillostv.app.data.repository.XtreamRepository
import com.perrillostv.app.domain.model.PlayRequest
import com.perrillostv.app.util.durationText
import com.perrillostv.app.util.ratingText
import com.perrillostv.app.util.yearOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EpisodeUi(
    val id: String,
    val season: Int,
    val number: Int,
    val title: String,
    val image: String?,
    val duration: String?,
    val progress: Float,
    val positionMs: Long,
    val url: String
)

data class SeasonUi(
    val number: Int,
    val title: String?,
    val episodes: List<EpisodeUi>
)

data class SeriesDetailUiState(
    val loading: Boolean = true,
    val error: Boolean = false,
    val title: String = "",
    val cover: String? = null,
    val backdrop: String? = null,
    val rating: String? = null,
    val year: String? = null,
    val genre: String? = null,
    val cast: String? = null,
    val plot: String? = null,
    val seasons: List<SeasonUi> = emptyList(),
    val selectedSeason: Int = 1,
    val isFavorite: Boolean = false,
    val resumeEpisodeId: String? = null
) {
    val selected: SeasonUi? get() = seasons.firstOrNull { it.number == selectedSeason }
    val resumeEpisode: EpisodeUi?
        get() = resumeEpisodeId?.let { id ->
            seasons.asSequence().flatMap { it.episodes }.firstOrNull { it.id == id }
        }
}

class SeriesDetailViewModel(
    private val session: Session,
    private val profile: Profile,
    private val seriesId: String,
    private val xtream: XtreamRepository,
    private val library: LibraryRepository
) : ViewModel() {

    private val contentId = "series:$seriesId"

    private val _state = MutableStateFlow(SeriesDetailUiState())
    val state = _state.asStateFlow()

    private var seasonPairs: List<Pair<Int, String?>> = emptyList()
    private var rawEpisodes: List<RawEpisode> = emptyList()
    private var seriesCover: String? = null
    private var historyById: Map<String, HistoryEntity> = emptyMap()

    init {
        load()
        viewModelScope.launch {
            library.isFavorite(profile.id, contentId).collect { favorite ->
                _state.update { it.copy(isFavorite = favorite) }
            }
        }
        viewModelScope.launch {
            library.history(profile.id).collect { entries ->
                historyById = entries.associateBy { it.contentId }
                applyEpisodes()
            }
        }
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = false) }
            val info = runCatching { xtream.seriesInfo(session, seriesId) }.getOrNull()
            val meta = info?.info
            val fallback = if (meta == null) {
                runCatching { xtream.seriesList(session).firstOrNull { it.seriesId == seriesId } }
                    .getOrNull()
            } else {
                null
            }
            val title = meta?.name ?: fallback?.displayName.orEmpty()
            if (title.isBlank()) {
                _state.update { it.copy(loading = false, error = true) }
                return@launch
            }

            seriesCover = meta?.cover ?: fallback?.cover
            seasonPairs = buildSeasonPairs(info?.seasons, info?.episodes)
            rawEpisodes = buildRawEpisodes(info?.episodes.orEmpty())

            _state.update {
                it.copy(
                    loading = false,
                    error = false,
                    title = title,
                    cover = seriesCover,
                    backdrop = meta?.backdropPath?.firstOrNull()
                        ?: fallback?.backdropPath?.firstOrNull()
                        ?: seriesCover,
                    rating = ratingText(meta?.rating ?: fallback?.rating),
                    year = yearOf(meta?.releaseDate ?: fallback?.releaseDate),
                    genre = meta?.genre ?: fallback?.genre,
                    cast = meta?.cast ?: fallback?.cast,
                    plot = meta?.plot ?: fallback?.plot
                )
            }
            applyEpisodes()
        }
    }

    fun selectSeason(number: Int) {
        _state.update { it.copy(selectedSeason = number) }
    }

    fun toggleFavorite() {
        val current = _state.value
        if (current.title.isBlank()) return
        viewModelScope.launch {
            library.toggleFavorite(
                profileId = profile.id,
                contentId = contentId,
                type = "series",
                name = current.title,
                image = seriesCover
            )
        }
    }

    /** Episodio a reproducir desde el botón principal: el de continuar o el primero visible. */
    fun featuredEpisode(): EpisodeUi? {
        val current = _state.value
        return current.resumeEpisode
            ?: current.selected?.episodes?.firstOrNull()
            ?: current.seasons.firstOrNull()?.episodes?.firstOrNull()
    }

    fun playRequest(episode: EpisodeUi): PlayRequest {
        val seriesTitle = _state.value.title
        val label = episode.title.ifBlank { "$seriesTitle · T${episode.season} E${episode.number}" }
        return PlayRequest(
            url = episode.url,
            title = label,
            contentId = "ep:${episode.id}",
            type = "episode",
            startMs = episode.positionMs,
            image = episode.image,
            parentId = seriesId,
            season = episode.season,
            episode = episode.number
        )
    }

    private fun buildSeasonPairs(
        seasons: List<SeasonDto>?,
        episodes: Map<String, List<EpisodeDto>>?
    ): List<Pair<Int, String?>> {
        val fromSeasons = xtream.orderedSeasons(seasons)
            .map { it.number to it.name?.trim()?.takeIf(String::isNotBlank) }
        val fromEpisodes = episodes.orEmpty().keys
            .mapNotNull { it.toIntOrNull() }
            .sorted()
            .map { it to null }
        val merged = (fromSeasons + fromEpisodes).distinctBy { it.first }
        return merged.sortedBy { it.first }
    }

    private fun buildRawEpisodes(episodes: Map<String, List<EpisodeDto>>): List<RawEpisode> {
        val normalized = episodes.entries.mapNotNull { (key, list) ->
            key.toIntOrNull()?.let { season -> season to list }
        }.toMap()
        return normalized.flatMap { (season, list) ->
            list.map { episode ->
                val id = episode.id.orEmpty()
                RawEpisode(
                    id = id,
                    season = episode.season?.toIntOrNull() ?: season,
                    number = episode.number,
                    title = episode.displayName,
                    image = episode.info?.image ?: seriesCover,
                    duration = durationText(episode.info?.duration ?: episode.info?.durationSecs),
                    url = XtreamUrls.episode(session, id, episode.containerExtension)
                )
            }
        }.filter { it.id.isNotBlank() }
    }

    private fun applyEpisodes() {
        val raw = rawEpisodes
        if (raw.isEmpty()) {
            _state.update { it.copy(seasons = emptyList()) }
            return
        }

        val progressById = raw.associate { ep ->
            val entry = historyById["ep:${ep.id}"]
            ep.id to entry
        }

        val seasons = seasonPairs.map { (number, name) ->
            val episodes = raw
                .filter { it.season == number }
                .sortedBy { it.number }
                .map { ep ->
                    val entry = progressById[ep.id]
                    val duration = entry?.durationMs ?: 0L
                    val position = entry?.positionMs ?: 0L
                    val progress = if (duration > 0L && position > 0L) {
                        (position.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                    EpisodeUi(
                        id = ep.id,
                        season = ep.season,
                        number = ep.number,
                        title = ep.title,
                        image = ep.image,
                        duration = ep.duration,
                        progress = if (progress >= 0.97f) 0f else progress,
                        positionMs = if (progress >= 0.97f) 0L else position,
                        url = ep.url
                    )
                }
            SeasonUi(number = number, title = name, episodes = episodes)
        }.filter { it.episodes.isNotEmpty() }

        val latest = historyById.values
            .filter { it.parentId == seriesId && it.updatedAt > 0L }
            .maxByOrNull { it.updatedAt }
        val resumeEntry = latest?.takeIf {
            it.durationMs > 0L && it.positionMs > 0L && it.positionMs < it.durationMs * 0.97
        }

        val current = _state.value
        val selected = when {
            current.selectedSeason in seasons.map { it.number } -> current.selectedSeason
            resumeEntry != null -> resumeEntry.season ?: seasons.lastOrNull()?.number ?: 1
            else -> seasons.lastOrNull()?.number ?: 1
        }

        _state.update {
            it.copy(
                seasons = seasons,
                selectedSeason = selected,
                resumeEpisodeId = resumeEntry?.contentId?.removePrefix("ep:")
            )
        }
    }

    private data class RawEpisode(
        val id: String,
        val season: Int,
        val number: Int,
        val title: String,
        val image: String?,
        val duration: String?,
        val url: String
    )
}
