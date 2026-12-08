package com.perrillostv.app.ui.profiles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.perrillostv.app.data.local.PreferencesManager
import com.perrillostv.app.data.model.Profile
import com.perrillostv.app.data.repository.XtreamRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfilesViewModel(
    private val preferences: PreferencesManager,
    private val xtream: XtreamRepository
) : ViewModel() {

    val profiles = preferences.profilesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    fun select(profile: Profile) {
        viewModelScope.launch { preferences.setActiveProfile(profile.id) }
    }

    fun save(profile: Profile) {
        viewModelScope.launch { preferences.upsertProfile(profile) }
    }

    fun delete(profile: Profile) {
        viewModelScope.launch { preferences.deleteProfile(profile.id) }
    }

    fun logout() {
        viewModelScope.launch {
            preferences.clearSession()
            xtream.clearCache()
        }
    }
}
