package com.perrillostv.app.core

import android.content.Context
import com.perrillostv.app.data.local.AppDatabase
import com.perrillostv.app.data.local.PreferencesManager
import com.perrillostv.app.data.repository.LibraryRepository
import com.perrillostv.app.data.repository.XtreamRepository
import com.perrillostv.app.ui.update.UpdateManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

object ServiceLocator {

    private var initialized = false

    lateinit var preferences: PreferencesManager
        private set

    lateinit var library: LibraryRepository
        private set

    lateinit var xtream: XtreamRepository
        private set

    lateinit var updateManager: UpdateManager
        private set

    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun init(context: Context) {
        if (initialized) return
        initialized = true
        val app = context.applicationContext
        preferences = PreferencesManager(app)
        val database = AppDatabase.get(app)
        library = LibraryRepository(database.favoriteDao(), database.historyDao())
        xtream = XtreamRepository()
        updateManager = UpdateManager(app)
    }
}
