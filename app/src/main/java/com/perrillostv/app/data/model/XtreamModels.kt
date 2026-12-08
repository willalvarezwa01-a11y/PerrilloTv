package com.perrillostv.app.data.model

import com.google.gson.annotations.SerializedName

data class CategoryDto(
    @SerializedName("category_id") val categoryId: String? = null,
    @SerializedName("category_name") val categoryName: String? = null,
    @SerializedName("parent_id") val parentId: String? = null
) {
    val displayName: String get() = categoryName?.trim().orEmpty()
}

data class LiveStreamDto(
    @SerializedName("num") val num: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("stream_id") val streamId: String? = null,
    @SerializedName("stream_icon") val streamIcon: String? = null,
    @SerializedName("epg_channel_id") val epgChannelId: String? = null,
    @SerializedName("added") val added: String? = null,
    @SerializedName("category_id") val categoryId: String? = null,
    @SerializedName("tv_archive") val tvArchive: String? = null
) {
    val displayName: String get() = name?.trim().orEmpty()
}

data class VodStreamDto(
    @SerializedName("num") val num: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("stream_type") val streamType: String? = null,
    @SerializedName("stream_id") val streamId: String? = null,
    @SerializedName("stream_icon") val streamIcon: String? = null,
    @SerializedName("rating") val rating: String? = null,
    @SerializedName("rating_5based") val rating5Based: String? = null,
    @SerializedName("added") val added: String? = null,
    @SerializedName("category_id") val categoryId: String? = null,
    @SerializedName("container_extension") val containerExtension: String? = null
) {
    val displayName: String get() = name?.trim().orEmpty()
}

data class SeriesDto(
    @SerializedName("num") val num: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("series_id") val seriesId: String? = null,
    @SerializedName("cover") val cover: String? = null,
    @SerializedName("plot") val plot: String? = null,
    @SerializedName("cast") val cast: String? = null,
    @SerializedName("director") val director: String? = null,
    @SerializedName("genre") val genre: String? = null,
    @SerializedName("releaseDate") val releaseDate: String? = null,
    @SerializedName("rating") val rating: String? = null,
    @SerializedName("backdrop_path") val backdropPath: List<String>? = null,
    @SerializedName("category_id") val categoryId: String? = null,
    @SerializedName("episode_run_time") val episodeRunTime: String? = null
) {
    val displayName: String get() = name?.trim().orEmpty()
}

data class VodInfoResponse(
    @SerializedName("info") val info: VodMetaDto? = null,
    @SerializedName("movie_data") val movieData: VodMovieDto? = null
)

data class VodMetaDto(
    @SerializedName("movie_image") val movieImage: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("backdrop_path") val backdropPath: List<String>? = null,
    @SerializedName("genre") val genre: String? = null,
    @SerializedName("plot") val plot: String? = null,
    @SerializedName("cast") val cast: String? = null,
    @SerializedName("director") val director: String? = null,
    @SerializedName("rating") val rating: String? = null,
    @SerializedName("duration_secs") val durationSecs: String? = null,
    @SerializedName("duration") val duration: String? = null,
    @SerializedName("releasedate") val releaseDate: String? = null,
    @SerializedName("release_date") val releaseDateAlt: String? = null,
    @SerializedName("youtube_trailer") val youtubeTrailer: String? = null
)

data class VodMovieDto(
    @SerializedName("stream_id") val streamId: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("added") val added: String? = null,
    @SerializedName("category_id") val categoryId: String? = null,
    @SerializedName("container_extension") val containerExtension: String? = null
)

data class SeriesInfoResponse(
    @SerializedName("info") val info: SeriesMetaDto? = null,
    @SerializedName("seasons") val seasons: List<SeasonDto>? = null,
    @SerializedName("episodes") val episodes: Map<String, List<EpisodeDto>>? = null
)

data class SeriesMetaDto(
    @SerializedName("name") val name: String? = null,
    @SerializedName("cover") val cover: String? = null,
    @SerializedName("plot") val plot: String? = null,
    @SerializedName("cast") val cast: String? = null,
    @SerializedName("genre") val genre: String? = null,
    @SerializedName("releaseDate") val releaseDate: String? = null,
    @SerializedName("rating") val rating: String? = null,
    @SerializedName("backdrop_path") val backdropPath: List<String>? = null,
    @SerializedName("episode_run_time") val episodeRunTime: String? = null,
    @SerializedName("youtube_trailer") val youtubeTrailer: String? = null
)

data class SeasonDto(
    @SerializedName("season_number") val seasonNumber: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("episode_count") val episodeCount: String? = null,
    @SerializedName("cover") val cover: String? = null,
    @SerializedName("cover_big") val coverBig: String? = null,
    @SerializedName("overview") val overview: String? = null,
    @SerializedName("air_date") val airDate: String? = null
) {
    val number: Int get() = seasonNumber?.toIntOrNull() ?: 1
}

data class EpisodeDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("episode_num") val episodeNum: String? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("container_extension") val containerExtension: String? = null,
    @SerializedName("season") val season: String? = null,
    @SerializedName("info") val info: EpisodeInfoDto? = null
) {
    val number: Int get() = episodeNum?.toIntOrNull() ?: 1
    val displayName: String get() = title?.trim().orEmpty()
}

data class EpisodeInfoDto(
    @SerializedName("plot") val plot: String? = null,
    @SerializedName("duration") val duration: String? = null,
    @SerializedName("duration_secs") val durationSecs: String? = null,
    @SerializedName("movie_image") val image: String? = null,
    @SerializedName("rating") val rating: String? = null,
    @SerializedName("releasedate") val releaseDate: String? = null
)

data class EpgResponseDto(
    @SerializedName("epg_listings") val listings: List<EpgListingDto>? = null
)

data class EpgListingDto(
    @SerializedName("title") val title: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("start") val start: String? = null,
    @SerializedName("end") val end: String? = null,
    @SerializedName("start_timestamp") val startTimestamp: String? = null,
    @SerializedName("stop_timestamp") val stopTimestamp: String? = null,
    @SerializedName("now_playing") val nowPlaying: String? = null
)
