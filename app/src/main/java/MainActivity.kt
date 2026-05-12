package com.example.moodarchive

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.moodarchive.data.local.datastore.SettingsDataStore
import com.example.moodarchive.ui.navigation.MoodArchiveNavGraph
import com.example.moodarchive.ui.theme.MoodArchiveTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val settingsDataStore = SettingsDataStore(applicationContext)
        val savedTheme = runBlocking { settingsDataStore.themeMode.first() }
        val initialDark = when (savedTheme) {
            "dark" -> true
            else -> false
        }

        setContent {
            var isDark by remember { mutableStateOf(initialDark) }

            MoodArchiveTheme(darkTheme = isDark) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MoodArchiveNavGraph(
                        isDarkTheme = isDark,
                        onThemeChange = { newDark ->
                            isDark = newDark
                        }
                    )
                }
            }
        }
    }
}