package com.perrillostv.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.perrillostv.app.data.model.Profile
import com.perrillostv.app.data.model.Session
import com.perrillostv.app.data.model.SessionState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.security.MessageDigest
import java.util.Locale

private val Context.perrillosStore by preferencesDataStore(name = "perrillos_prefs")

class PreferencesManager(context: Context) {

    private val store = context.applicationContext.perrillosStore
    private val gson = Gson()

    private object Keys {
        val SERVER = stringPreferencesKey("server_url")
        val USER = stringPreferencesKey("xtream_user")
        val PASS = stringPreferencesKey("xtream_pass")
        val LIST_NAME = stringPreferencesKey("list_name")
        val ACTIVE_PROFILE = stringPreferencesKey("active_profile")
        val PROFILES = stringPreferencesKey("profiles_json")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val DARK = booleanPreferencesKey("dark_theme")
        val LANGUAGE = stringPreferencesKey("language")
        fun lastLive(profileId: String) = stringPreferencesKey("last_live_$profileId")
    }

    private val safeData: Flow<Preferences> = store.data.catch { error ->
        if (error is IOException) emit(emptyPreferences()) else throw error
    }

    val sessionStateFlow: Flow<SessionState> = safeData.map { prefs ->
        val server = prefs[Keys.SERVER]
        val user = prefs[Keys.USER]
        val pass = prefs[Keys.PASS]
        if (server.isNullOrBlank() || user.isNullOrBlank() || pass.isNullOrBlank()) {
            SessionState.None
        } else {
            SessionState.Ready(Session(server, user, pass, prefs[Keys.LIST_NAME].orEmpty()))
        }
    }

    val profilesFlow: Flow<List<Profile>> = safeData.map { prefs ->
        parseProfiles(prefs[Keys.PROFILES]).sortedBy { it.createdAt }
    }

    val activeProfileIdFlow: Flow<String?> = safeData.map { it[Keys.ACTIVE_PROFILE] }

    val activeProfileFlow: Flow<Profile?> =
        combine(profilesFlow, activeProfileIdFlow) { profiles, id ->
            profiles.firstOrNull { it.id == id }
        }

    val darkThemeFlow: Flow<Boolean> = safeData.map { it[Keys.DARK] ?: true }

    val languageFlow: Flow<String> = safeData.map { prefs ->
        prefs[Keys.LANGUAGE]?.takeIf { it in SUPPORTED_LANGUAGES } ?: defaultLanguage()
    }

    val pinHashFlow: Flow<String?> = safeData.map { it[Keys.PIN_HASH] }

    suspend fun currentSession(): Session? {
        val state = sessionStateFlow.first()
        return (state as? SessionState.Ready)?.session
    }

    suspend fun saveSession(serverUrl: String, username: String, password: String, listName: String) {
        store.edit { prefs ->
            prefs[Keys.SERVER] = serverUrl.trimEnd('/')
            prefs[Keys.USER] = username.trim()
            prefs[Keys.PASS] = password
            prefs[Keys.LIST_NAME] = listName.trim()
        }
    }

    suspend fun clearSession() {
        store.edit { prefs ->
            prefs.remove(Keys.SERVER)
            prefs.remove(Keys.USER)
            prefs.remove(Keys.PASS)
            prefs.remove(Keys.LIST_NAME)
            prefs.remove(Keys.ACTIVE_PROFILE)
        }
    }

    suspend fun setActiveProfile(profileId: String?) {
        store.edit { prefs ->
            if (profileId == null) prefs.remove(Keys.ACTIVE_PROFILE)
            else prefs[Keys.ACTIVE_PROFILE] = profileId
        }
    }

    suspend fun upsertProfile(profile: Profile) {
        store.edit { prefs ->
            val existing = parseProfiles(prefs[Keys.PROFILES])
            val updated = if (existing.any { it.id == profile.id }) {
                existing.map { if (it.id == profile.id) profile else it }
            } else {
                (existing + profile).take(MAX_PROFILES)
            }
            prefs[Keys.PROFILES] = gson.toJson(updated)
        }
    }

    suspend fun deleteProfile(profileId: String) {
        store.edit { prefs ->
            val updated = parseProfiles(prefs[Keys.PROFILES]).filterNot { it.id == profileId }
            prefs[Keys.PROFILES] = gson.toJson(updated)
            if (prefs[Keys.ACTIVE_PROFILE] == profileId) prefs.remove(Keys.ACTIVE_PROFILE)
            prefs.remove(Keys.lastLive(profileId))
        }
    }

    suspend fun setPin(pin: String?) {
        store.edit { prefs ->
            if (pin.isNullOrBlank()) prefs.remove(Keys.PIN_HASH)
            else prefs[Keys.PIN_HASH] = sha256(pin)
        }
    }

    suspend fun verifyPin(pin: String): Boolean {
        val stored = pinHashFlow.first() ?: return true
        return stored == sha256(pin)
    }

    suspend fun hasPin(): Boolean = pinHashFlow.first() != null

    suspend fun setDarkTheme(dark: Boolean) {
        store.edit { it[Keys.DARK] = dark }
    }

    suspend fun setLanguage(tag: String) {
        if (tag !in SUPPORTED_LANGUAGES) return
        store.edit { it[Keys.LANGUAGE] = tag }
    }

    suspend fun setLastLiveChannel(profileId: String, streamId: String) {
        store.edit { it[Keys.lastLive(profileId)] = streamId }
    }

    suspend fun getLastLiveChannel(profileId: String): String? =
        safeData.first()[Keys.lastLive(profileId)]

    private fun parseProfiles(json: String?): List<Profile> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val type = object : TypeToken<List<Profile>>() {}.type
            gson.fromJson<List<Profile>>(json, type) ?: emptyList()
        }.getOrDefault(emptyList())
    }

    private fun defaultLanguage(): String {
        val lang = Locale.getDefault().language
        return if (lang in SUPPORTED_LANGUAGES) lang else "es"
    }

    private fun sha256(value: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(value.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

    companion object {
        const val MAX_PROFILES = 3
        val SUPPORTED_LANGUAGES = listOf("es", "en", "pt")
    }
}
