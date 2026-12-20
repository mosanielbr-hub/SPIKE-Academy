package br.com.mosanielbr.spikeacademy

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Exibe exclusivamente a captura PNG do bloco real gerada pelo Scratch Blocks
 * durante o build. A biblioteca não cria WebViews nem workspaces por cartão.
 */
@Composable
internal fun ScratchBlockPreview(
    blockType: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val imageId = context.resources.getIdentifier(
        "spike_preview_$blockType",
        "drawable",
        context.packageName
    )

    if (imageId != 0) {
        Image(
            painter = painterResource(imageId),
            contentDescription = "Bloco de programação: $blockType",
            modifier = modifier,
            contentScale = ContentScale.Fit,
            alignment = Alignment.Center
        )
    } else {
        // Falha explícita: não instancia uma WebView silenciosamente.
        // Assim, qualquer prévia ausente fica visível durante a validação.
        Box(
            modifier = modifier.background(Color(0x1AFF5252)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Prévia ausente: $blockType",
                color = Color(0xFFD32F2F),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
