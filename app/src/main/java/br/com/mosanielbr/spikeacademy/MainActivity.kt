package br.com.mosanielbr.spikeacademy

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

private val SpikeLight = lightColorScheme(
    primary = Color(0xFFFF6B35),
    onPrimary = Color.White,
    secondary = Color(0xFF00A6A6),
    background = Color(0xFFF5F6F8),
    surface = Color.White,
    onBackground = Color(0xFF202632),
    onSurface = Color(0xFF202632)
)

private val InventorDark = darkColorScheme(
    primary = Color(0xFFFF914D),
    onPrimary = Color(0xFF21170F),
    secondary = Color(0xFF35C6B0),
    background = Color(0xFF151B27),
    surface = Color(0xFF222B3B),
    onBackground = Color(0xFFF3F5F8),
    onSurface = Color(0xFFF3F5F8)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val preferences = getSharedPreferences("spike_academy_preferences", Context.MODE_PRIVATE)

        setContent {
            var isDark by remember { mutableStateOf(preferences.getBoolean("dark_theme", false)) }
            var userName by remember { mutableStateOf(preferences.getString("user_name", "") ?: "") }

            MaterialTheme(colorScheme = if (isDark) InventorDark else SpikeLight) {
                AcademyApp(
                    isDark = isDark,
                    onThemeChange = {
                        isDark = it
                        preferences.edit().putBoolean("dark_theme", it).apply()
                    },
                    userName = userName,
                    onNameChange = {
                        userName = it
                        preferences.edit().putString("user_name", it).apply()
                    }
                )
            }
        }
    }
}