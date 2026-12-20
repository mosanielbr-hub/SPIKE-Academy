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
    primary = Color.Black,
    onPrimary = Color.Black,
    secondary = Color.Black,
    onSecondary = Color.Black,
    tertiary = Color.Black,
    background = Color(0xFFFFFFFF),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFF1F7FB),
    onBackground = Color.Black,
    onSurface = Color.Black,
    onSurfaceVariant = Color(0xFF303030)
)

private val InventorDark = darkColorScheme(
    primary = Color(0xFF42D7E8),
    onPrimary = Color.White,
    secondary = Color(0xFFA855F7),
    onSecondary = Color.White,
    tertiary = Color(0xFFC084FC),
    background = Color(0xFF101827),
    surface = Color(0xFF192438),
    surfaceVariant = Color(0xFF24334B),
    onBackground = Color(0xFFF4F7FC),
    onSurface = Color(0xFFF4F7FC),
    onSurfaceVariant = Color(0xFFAAB8CC)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val preferences = getSharedPreferences("spike_academy_preferences", Context.MODE_PRIVATE)

        setContent {
            var isDark by remember { mutableStateOf(preferences.getBoolean("dark_theme", false)) }
            var userName by remember { mutableStateOf(preferences.getString("user_name", "") ?: "") }
            var completedLessons by remember {
                mutableStateOf(preferences.getStringSet("completed_lessons", emptySet())?.toSet() ?: emptySet())
            }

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
                    },
                    completedLessons = completedLessons,
                    onExitApp = { finish() },
                    onLessonCompleted = { lessonId ->
                        completedLessons = completedLessons + lessonId
                        preferences.edit().putStringSet("completed_lessons", completedLessons).apply()
                    }
                )
            }
        }
    }
}
