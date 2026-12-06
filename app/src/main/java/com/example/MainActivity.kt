package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.ui.SiteEngApp
import com.example.ui.SiteEngViewModel
import com.example.ui.theme.SiteEngTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or ViewModel creation.
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            val viewModel: SiteEngViewModel = viewModel()
            val appData by viewModel.appData.collectAsStateWithLifecycle()
            val baseDensity = LocalDensity.current
            val scaledDensity = Density(
                density = baseDensity.density,
                fontScale = baseDensity.fontScale * appData.preferences.fontScale
            )

            CompositionLocalProvider(LocalDensity provides scaledDensity) {
                SiteEngTheme(darkTheme = appData.preferences.darkThemeEnabled) {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        SiteEngApp(viewModel = viewModel)
                    }
                }
            }
        }
    }
}
