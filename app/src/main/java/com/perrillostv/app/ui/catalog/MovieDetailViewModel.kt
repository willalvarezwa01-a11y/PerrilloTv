package com.perrillostv.app.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.perrillostv.app.data.model.Profile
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

data class MovieDetailUiState(
    val loading: Boolean = true,
    val error: Boolean = false,
    val title: String = "",
    val poster: String? = null,
    val backdrop: String? = null,
    val rating: String? = null,
    val year: String? = null,
    val duration: String? = null,
    val genre: String? = null,
    val cast: String? = null,
    val plot: String? = null,
    val extension: String? = null,
    val resumeMs: Long = 0L,
    val isFavorite: Boolean = false
)

class MovieDetailViewModel(
    private val session: Session,
    private val profile: Profile,
    private val movieId: String,
    private val xtream: XtreamRepository,
    private val library: LibraryRepository
) : ViewModel() {

    private val contentId = "movie:$movieId"

    private val _state = MutableStateFlow(MovieDetailUiState())
    val state = _state.asStateFlow()

    init {
        load()
        viewModelScope.launch {
            library.isFavorite(profile.id, contentId).collect { favorite ->
                _state.update { it.copy(isFavorite = favorite) }
            }
        }
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = false) }
            val info = runCatching { xtream.vodInfo(session, movieId) }.getOrNull()
            val meta = info?.info
            val movie = info?.movieData
            val fallback = if (meta == null) {
                runCatching { xtream.vodStreams(session).firstOrNull { it.streamId == movieId } }
                    .getOrNull()
            } else {
                null
            }
            val title = meta?.name ?: movie?.name ?: fallback?.displayName.orEmpty()
            if (title.isBlank()) {
                _state.update { it.copy(loading = false, error = true) }
                return@launch
            }
            val resume = library.getHistoryEntry(profile.id, contentId)
                ?.takeIf { it.durationMs > 0 && it.positionMs < it.durationMs * 0.97 }
                ?.positionMs ?: 0L

            _state.update {
                it.copy(
                    loading = false,
                    error = false,
                    title = title,
                    poster = meta?.movieImage ?: fallback?.streamIcon,
                    backdrop = meta?.backdropPath?.firstOrNull() ?: meta?.movieImage ?: fallback?.streamIcon,
                    rating = ratingText(meta?.rating ?: fallback?.rating),
                    year = yearOf(meta?.releaseDate ?: meta?.releaseDateAlt),
                    duration = durationText(meta?.duration ?: meta?.durationSecs),
                    genre = meta?.genre,
                    cast = meta?.cast,
                    plot = meta?.plot,
                    extension = movie?.containerExtension ?: fallback?.containerExtension,
                    resumeMs = resume
                )
            }
        }
    }

    fun toggleFavorite() {
        val current = _state.value
        if (current.title.isBlank()) return
        viewModelScope.launch {
            library.toggleFavorite(
                profileId = profile.id,
                contentId = contentId,
                type = "movie",
                name = current.title,
                image = current.poster
            )
        }
    }

    fun playRequest(): PlayRequest {
        val current = _state.value
        return PlayRequest(
            url = XtreamUrls.movie(session, movieId, current.extension),
            title = current.title,
            contentId = contentId,
            type = "movie",
            startMs = current.resumeMs,
            image = current.poster
        )
    }
}
