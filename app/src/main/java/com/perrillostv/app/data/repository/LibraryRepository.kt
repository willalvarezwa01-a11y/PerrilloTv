package com.perrillostv.app.data.repository

import com.perrillostv.app.data.local.FavoriteDao
import com.perrillostv.app.data.local.FavoriteEntity
import com.perrillostv.app.data.local.HistoryDao
import com.perrillostv.app.data.local.HistoryEntity
import kotlinx.coroutines.flow.Flow

class LibraryRepository(
    private val favorites: FavoriteDao,
    private val history: HistoryDao
) {
    fun favoriteIds(profileId: String): Flow<List<String>> = favorites.observeIds(profileId)

    fun favorites(profileId: String): Flow<List<FavoriteEntity>> = favorites.observe(profileId)

    fun isFavorite(profileId: String, contentId: String): Flow<Boolean> =
        favorites.observeIsFavorite(profileId, contentId)

    suspend fun toggleFavorite(
        profileId: String,
        contentId: String,
        type: String,
        name: String,
        image: String?
    ) {
        if (favorites.find(profileId, contentId) != null) {
            favorites.delete(profileId, contentId)
        } else {
            favorites.insert(
                FavoriteEntity(
                    profileId = profileId,
                    contentId = contentId,
                    type = type,
                    name = name,
                    image = image
                )
            )
        }
    }

    fun history(profileId: String): Flow<List<HistoryEntity>> = history.observeAll(profileId)

    fun historyEntry(profileId: String, contentId: String): Flow<HistoryEntity?> =
        history.observeOne(profileId, contentId)

    suspend fun getHistoryEntry(profileId: String, contentId: String): HistoryEntity? =
        history.find(profileId, contentId)

    suspend fun saveProgress(
        profileId: String,
        contentId: String,
        type: String,
        name: String,
        image: String?,
        positionMs: Long,
        durationMs: Long,
        parentId: String? = null,
        season: Int? = null,
        episode: Int? = null
    ) {
        if (positionMs <= 0L && durationMs <= 0L) return
        val existing = history.find(profileId, contentId)
        history.insert(
            HistoryEntity(
                id = existing?.id ?: 0,
                profileId = profileId,
                contentId = contentId,
                type = type,
                name = name,
                image = image ?: existing?.image,
                parentId = parentId ?: existing?.parentId,
                season = season ?: existing?.season,
                episode = episode ?: existing?.episode,
                positionMs = positionMs,
                durationMs = durationMs,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun clearHistory(profileId: String) {
        history.clear(profileId)
    }
}
