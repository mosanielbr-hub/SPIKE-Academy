package br.com.mosanielbr.spikeacademy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val AcademyBackground = Color(0xFF101014)
private val AcademyPurple = Color(0xFF8B5CF6)
private val AcademyText = Color(0xFFF5F3FF)
private val AcademyMuted = Color(0xFFAAA6B8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = AcademyPurple,
                    background = AcademyBackground,
                    surface = Color(0xFF1A1921),
                    onPrimary = Color.White,
                    onBackground = AcademyText,
                    onSurface = AcademyText
                )
            ) {
                AcademyWelcomeScreen()
            }
        }
    }
}

@Composable
private fun AcademyWelcomeScreen() {
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(AcademyBackground),
        color = AcademyBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "SPIKE",
                color = AcademyText,
                fontSize = 38.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp
            )
            Text(
                text = "ACADEMY",
                color = AcademyPurple,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 5.sp
            )

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Aprenda a programar robôs.",
                color = AcademyText,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Uma jornada prática para dominar a lógica de programação do LEGO SPIKE Prime.",
                color = AcademyMuted,
                fontSize = 15.sp,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(30.dp))

            Button(
                onClick = { },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AcademyPurple,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Começar a aprender",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "PROJETO EXPERIMENTAL • OPEN SOURCE",
                color = AcademyMuted,
                fontSize = 10.sp,
                letterSpacing = 1.4.sp
            )
        }
    }
}
