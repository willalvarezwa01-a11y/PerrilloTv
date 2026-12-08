package com.perrillostv.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.perrillostv.app.core.ServiceLocator
import com.perrillostv.app.ui.navigation.AppRoot
import com.perrillostv.app.ui.theme.PerrillosTheme

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            val darkTheme by ServiceLocator.preferences.darkThemeFlow
                .collectAsStateWithLifecycle(initialValue = true)
            PerrillosTheme(darkTheme = darkTheme) {
                AppRoot()
            }
        }
    }
}
