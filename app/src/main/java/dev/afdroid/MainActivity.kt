package dev.afdroid

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import dev.afdroid.data.local.prefs.PreferencesDataStore
import dev.afdroid.ui.navigation.AfdroidNavGraph
import dev.afdroid.ui.theme.AfdroidTheme
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var prefs: PreferencesDataStore

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val useDynamicColor by prefs.useDynamicColor.collectAsStateWithLifecycle(true)
            val darkTheme by prefs.darkTheme.collectAsStateWithLifecycle(false)

            AfdroidTheme(
                darkTheme = darkTheme,
                dynamicColor = useDynamicColor
            ) {
                AfdroidNavGraph()
            }
        }
    }
}
