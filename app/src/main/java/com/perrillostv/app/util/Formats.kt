package com.perrillostv.app.util

import android.util.Base64
import java.util.Locale

fun safeRating(value: String?): Double? =
    value?.trim()?.replace(',', '.')?.toDoubleOrNull()

fun ratingText(value: String?): String? =
    safeRating(value)?.takeIf { it > 0.0 }?.let { String.format(Locale.US, "%.1f", it) }

fun addedEpoch(value: String?): Long = value?.trim()?.toLongOrNull() ?: 0L

fun yearOf(value: String?): String? {
    val candidate = value?.trim()?.take(4) ?: return null
    return candidate.takeIf { it.length == 4 && it.all(Char::isDigit) }
}

fun formatSeconds(seconds: Long?): String {
    if (seconds == null || seconds <= 0L) return ""
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    return if (hours > 0) "${hours}h ${minutes}min" else "${minutes}min"
}

fun durationText(raw: String?): String? {
    val value = raw?.trim().orEmpty()
    if (value.isEmpty()) return null
    val numeric = value.toLongOrNull()
    return if (numeric != null) formatSeconds(numeric) else value
}

fun formatClock(ms: Long): String {
    if (ms <= 0L) return "00:00"
    val total = ms / 1000
    val hours = total / 3600
    val minutes = (total % 3600) / 60
    val seconds = total % 60
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}

fun decodeEpgText(value: String?): String? {
    val raw = value?.trim().orEmpty()
    if (raw.isEmpty()) return null
    return runCatching {
        val bytes = Base64.decode(raw, Base64.DEFAULT)
        val text = String(bytes, Charsets.UTF_8).trim()
        val looksBroken = text.isEmpty() || text.any { it.isISOControl() && it != '\n' && it != '\t' }
        if (looksBroken) raw else text
    }.getOrDefault(raw)
}
