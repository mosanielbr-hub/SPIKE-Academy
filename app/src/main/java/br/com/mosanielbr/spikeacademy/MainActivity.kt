package br.com.mosanielbr.spikeacademy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

private val AcademyPurple = Color(0xFF9B72F2)
private val AcademyBackground = Color(0xFF111116)
private val AcademySurface = Color(0xFF1B1A22)
private val AcademyText = Color(0xFFF4F0FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = AcademyPurple,
                    secondary = Color(0xFFB69AF8),
                    background = AcademyBackground,
                    surface = AcademySurface,
                    onPrimary = Color.White,
                    onBackground = AcademyText,
                    onSurface = AcademyText
                )
            ) {
                AcademyApp()
            }
        }
    }
}
