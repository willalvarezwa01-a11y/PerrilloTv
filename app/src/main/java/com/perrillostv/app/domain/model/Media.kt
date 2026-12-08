package com.perrillostv.app.domain.model

enum class MediaKind { MOVIE, SERIES }

data class MediaCard(
    val id: String,
    val title: String,
    val image: String?,
    val rating: String?,
    val added: Long,
    val categoryId: String,
    val kind: MediaKind,
    val extension: String? = null
)

data class MediaRowUi(
    val title: String,
    val items: List<MediaCard>
)

data class HeroUi(
    val id: String,
    val kind: MediaKind,
    val title: String,
    val image: String?,
    val backdrop: String?,
    val rating: String?,
    val year: String?,
    val plot: String?,
    val playableUrl: String? = null
)

data class PlayRequest(
    val url: String,
    val title: String,
    val contentId: String,
    val type: String,
    val startMs: Long = 0L,
    val image: String? = null,
    val parentId: String? = null,
    val season: Int? = null,
    val episode: Int? = null
)
