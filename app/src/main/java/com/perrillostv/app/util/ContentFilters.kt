package com.perrillostv.app.util

import com.perrillostv.app.data.model.CategoryDto
import com.perrillostv.app.data.model.LiveStreamDto
import com.perrillostv.app.data.model.SeriesDto
import com.perrillostv.app.data.model.VodStreamDto
import java.text.Normalizer

object ContentFilters {

    private val kidsKeywords = listOf(
        "kids", "infantil", "nino", "nina", "animacion", "dibujo", "cartoon",
        "family", "familiar", "disney", "nickelodeon", "cartoon network",
        "discovery kids", "baby", "preescolar", "junior", "teen", "aventura",
        "cuento", "superheroe", "marvel", "pixar", "dreamworks", "anime"
    )

    private val blockedKeywords = listOf(
        "adult", "xxx", "erotic", "porn", "sex", "+18", "18+", "terror",
        "horror", "gore", "violencia", "violence", "crimen", "crime", "narco",
        "guerra", "war", "sangre", "miedo", "asesino", "slasher", "hentai",
        "vicio", "droga", "drug"
    )

    private fun normalize(value: String?): String {
        if (value.isNullOrBlank()) return ""
        val decomposed = Normalizer.normalize(value.lowercase(LocaleHolder.ROOT), Normalizer.Form.NFD)
        return decomposed.replace(Regex("\\p{Mn}+"), "")
    }

    fun isKidsCategory(name: String?): Boolean {
        val text = normalize(name)
        if (text.isEmpty()) return false
        if (blockedKeywords.any { text.contains(it) }) return false
        return kidsKeywords.any { text.contains(it) }
    }

    fun isBlockedTitle(title: String?): Boolean {
        val text = normalize(title)
        if (text.isEmpty()) return false
        return blockedKeywords.any { text.contains(it) }
    }

    fun allowedCategories(categories: List<CategoryDto>, kids: Boolean): List<CategoryDto> =
        if (!kids) categories else categories.filter { isKidsCategory(it.categoryName) }

    fun filterLive(
        channels: List<LiveStreamDto>,
        categories: List<CategoryDto>,
        kids: Boolean
    ): List<LiveStreamDto> {
        if (!kids) return channels
        val allowedIds = allowedCategories(categories, true).mapNotNull { it.categoryId }.toSet()
        return channels.filter {
            it.categoryId in allowedIds && !isBlockedTitle(it.name)
        }
    }

    fun filterVod(
        streams: List<VodStreamDto>,
        categories: List<CategoryDto>,
        kids: Boolean
    ): List<VodStreamDto> {
        if (!kids) return streams
        val allowedIds = allowedCategories(categories, true).mapNotNull { it.categoryId }.toSet()
        return streams.filter {
            it.categoryId in allowedIds && !isBlockedTitle(it.name)
        }
    }

    fun filterSeries(
        series: List<SeriesDto>,
        categories: List<CategoryDto>,
        kids: Boolean
    ): List<SeriesDto> {
        if (!kids) return series
        val allowedIds = allowedCategories(categories, true).mapNotNull { it.categoryId }.toSet()
        return series.filter {
            it.categoryId in allowedIds && !isBlockedTitle(it.name)
        }
    }

    /** Agrupación heurística de plataformas usando título + nombre de categoría. */
    data class Platform(val label: String, val keywords: List<String>)

    val platforms = listOf(
        Platform("Netflix", listOf("netflix")),
        Platform("Disney+", listOf("disney")),
        Platform("Max", listOf("hbo", "max")),
        Platform("Prime Video", listOf("prime", "amazon")),
        Platform("Apple TV+", listOf("apple tv", "appletv")),
        Platform("Paramount+", listOf("paramount")),
        Platform("Star+", listOf("star+", "star plus")),
        Platform("Crunchyroll", listOf("crunchyroll")),
        Platform("Vix", listOf("vix"))
    )

    fun detectPlatform(title: String?, category: String?): Platform? {
        val haystack = normalize("${title.orEmpty()} ${category.orEmpty()}")
        if (haystack.isEmpty()) return null
        return platforms.firstOrNull { platform ->
            platform.keywords.any { haystack.contains(normalize(it)) }
        }
    }

    private object LocaleHolder {
        val ROOT: java.util.Locale = java.util.Locale.ROOT
    }
}
