package com.perrillostv.app.data.remote

import com.google.gson.JsonObject
import com.perrillostv.app.data.model.CategoryDto
import com.perrillostv.app.data.model.EpgResponseDto
import com.perrillostv.app.data.model.LiveStreamDto
import com.perrillostv.app.data.model.SeriesDto
import com.perrillostv.app.data.model.SeriesInfoResponse
import com.perrillostv.app.data.model.VodInfoResponse
import com.perrillostv.app.data.model.VodStreamDto
import retrofit2.http.GET
import retrofit2.http.Query

interface XtreamApiService {

    @GET("player_api.php")
    suspend fun authenticate(
        @Query("username") username: String,
        @Query("password") password: String
    ): JsonObject

    @GET("player_api.php")
    suspend fun liveCategories(
        @Query("username") username: String,
        @Query("password") password: String,
        @Query("action") action: String
    ): List<CategoryDto>?

    @GET("player_api.php")
    suspend fun liveStreams(
        @Query("username") username: String,
        @Query("password") password: String,
        @Query("action") action: String
    ): List<LiveStreamDto>?

    @GET("player_api.php")
    suspend fun vodCategories(
        @Query("username") username: String,
        @Query("password") password: String,
        @Query("action") action: String
    ): List<CategoryDto>?

    @GET("player_api.php")
    suspend fun vodStreams(
        @Query("username") username: String,
        @Query("password") password: String,
        @Query("action") action: String
    ): List<VodStreamDto>?

    @GET("player_api.php")
    suspend fun vodInfo(
        @Query("username") username: String,
        @Query("password") password: String,
        @Query("action") action: String,
        @Query("vod_id") vodId: String
    ): VodInfoResponse?

    @GET("player_api.php")
    suspend fun seriesCategories(
        @Query("username") username: String,
        @Query("password") password: String,
        @Query("action") action: String
    ): List<CategoryDto>?

    @GET("player_api.php")
    suspend fun seriesList(
        @Query("username") username: String,
        @Query("password") password: String,
        @Query("action") action: String
    ): List<SeriesDto>?

    @GET("player_api.php")
    suspend fun seriesInfo(
        @Query("username") username: String,
        @Query("password") password: String,
        @Query("action") action: String,
        @Query("series_id") seriesId: String
    ): SeriesInfoResponse?

    @GET("player_api.php")
    suspend fun shortEpg(
        @Query("username") username: String,
        @Query("password") password: String,
        @Query("action") action: String,
        @Query("stream_id") streamId: String,
        @Query("limit") limit: Int
    ): EpgResponseDto?
}
