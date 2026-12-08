package com.perrillostv.app.data.repository

import com.perrillostv.app.data.model.AuthResult
import com.perrillostv.app.data.model.CategoryDto
import com.perrillostv.app.data.model.EpgListingDto
import com.perrillostv.app.data.model.LiveStreamDto
import com.perrillostv.app.data.model.SeasonDto
import com.perrillostv.app.data.model.SeriesDto
import com.perrillostv.app.data.model.SeriesInfoResponse
import com.perrillostv.app.data.model.Session
import com.perrillostv.app.data.model.VodInfoResponse
import com.perrillostv.app.data.model.VodStreamDto
import com.perrillostv.app.data.remote.ApiFactory
import com.perrillostv.app.data.remote.XtreamApiService
import com.perrillostv.app.data.remote.XtreamUrls
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

class XtreamRepository {

    private val clients = ConcurrentHashMap<String, XtreamApiService>()
    private val cache = ConcurrentHashMap<String, Any>()

    private fun service(serverUrl: String): XtreamApiService =
        clients.getOrPut(serverUrl) { ApiFactory.create(serverUrl) }

    private fun cacheKey(session: Session, name: String): String =
        "${session.serverUrl}|${session.username}|$name"

    @Suppress("UNCHECKED_CAST")
    private fun <T> cached(key: String): T? = cache[key] as? T

    suspend fun authenticate(serverUrl: String, username: String, password: String): AuthResult =
        withContext(Dispatchers.IO) {
            val base = XtreamUrls.normalizeBase(serverUrl)
            if (base.isBlank() || username.isBlank() || password.isBlank()) {
                return@withContext AuthResult.Failure(null)
            }
            try {
                val root = service(base).authenticate(username.trim(), password)
                val info = root.get("user_info")?.takeIf { it.isJsonObject }?.asJsonObject
                val auth = info?.get("auth")?.let { element ->
                    runCatching { element.asInt }.getOrDefault(0)
                } ?: 0
                if (auth == 1) {
                    AuthResult.Success(
                        status = info?.get("status")?.takeIf { it.isJsonPrimitive }?.asString,
                        expiresAt = info?.get("exp_date")?.takeIf { it.isJsonPrimitive }?.asString
                    )
                } else {
                    val message = info?.get("message")?.takeIf { it.isJsonPrimitive }?.asString
                    AuthResult.Failure(message)
                }
            } catch (t: Throwable) {
                AuthResult.Failure(t.message)
            }
        }

    suspend fun liveCategories(session: Session): List<CategoryDto> = withContext(Dispatchers.IO) {
        val key = cacheKey(session, "live_categories")
        cached<List<CategoryDto>>(key)?.let { return@withContext it }
        val result = service(session.serverUrl)
            .liveCategories(session.username, session.password, "get_live_categories")
            .orEmpty()
        cache[key] = result
        result
    }

    suspend fun liveStreams(session: Session): List<LiveStreamDto> = withContext(Dispatchers.IO) {
        val key = cacheKey(session, "live_streams")
        cached<List<LiveStreamDto>>(key)?.let { return@withContext it }
        val result = service(session.serverUrl)
            .liveStreams(session.username, session.password, "get_live_streams")
            .orEmpty()
        cache[key] = result
        result
    }

    suspend fun vodCategories(session: Session): List<CategoryDto> = withContext(Dispatchers.IO) {
        val key = cacheKey(session, "vod_categories")
        cached<List<CategoryDto>>(key)?.let { return@withContext it }
        val result = service(session.serverUrl)
            .vodCategories(session.username, session.password, "get_vod_categories")
            .orEmpty()
        cache[key] = result
        result
    }

    suspend fun vodStreams(session: Session): List<VodStreamDto> = withContext(Dispatchers.IO) {
        val key = cacheKey(session, "vod_streams")
        cached<List<VodStreamDto>>(key)?.let { return@withContext it }
        val result = service(session.serverUrl)
            .vodStreams(session.username, session.password, "get_vod_streams")
            .orEmpty()
        cache[key] = result
        result
    }

    suspend fun seriesCategories(session: Session): List<CategoryDto> = withContext(Dispatchers.IO) {
        val key = cacheKey(session, "series_categories")
        cached<List<CategoryDto>>(key)?.let { return@withContext it }
        val result = service(session.serverUrl)
            .seriesCategories(session.username, session.password, "get_series_categories")
            .orEmpty()
        cache[key] = result
        result
    }

    suspend fun seriesList(session: Session): List<SeriesDto> = withContext(Dispatchers.IO) {
        val key = cacheKey(session, "series_list")
        cached<List<SeriesDto>>(key)?.let { return@withContext it }
        val result = service(session.serverUrl)
            .seriesList(session.username, session.password, "get_series")
            .orEmpty()
        cache[key] = result
        result
    }

    suspend fun vodInfo(session: Session, vodId: String): VodInfoResponse? =
        withContext(Dispatchers.IO) {
            runCatching {
                service(session.serverUrl)
                    .vodInfo(session.username, session.password, "get_vod_info", vodId)
            }.getOrNull()
        }

    suspend fun seriesInfo(session: Session, seriesId: String): SeriesInfoResponse? =
        withContext(Dispatchers.IO) {
            runCatching {
                service(session.serverUrl)
                    .seriesInfo(session.username, session.password, "get_series_info", seriesId)
            }.getOrNull()
        }

    suspend fun shortEpg(session: Session, streamId: String, limit: Int = 1): List<EpgListingDto> =
        withContext(Dispatchers.IO) {
            runCatching {
                service(session.serverUrl)
                    .shortEpg(session.username, session.password, "get_short_epg", streamId, limit)
                    ?.listings
                    .orEmpty()
            }.getOrDefault(emptyList())
        }

    /** Reprograma el orden de temporadas para consumo directo en UI. */
    fun orderedSeasons(seasons: List<SeasonDto>?): List<SeasonDto> =
        seasons.orEmpty().sortedBy { it.number }

    fun clearCache() {
        cache.clear()
    }
}
