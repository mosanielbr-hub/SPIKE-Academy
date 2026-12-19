package br.com.mosanielbr.spikeacademy

import android.graphics.Color as AndroidColor
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Renderiza um bloco diretamente pelo Scratch Blocks empacotado no APK.
 * A página de preview usa o mesmo bundle offline do editor principal.
 */
@Composable
internal fun ScratchBlockPreview(
    blockType: String,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                setBackgroundColor(AndroidColor.TRANSPARENT)
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = false
                settings.allowFileAccess = true
                settings.allowContentAccess = false
                isVerticalScrollBarEnabled = false
                isHorizontalScrollBarEnabled = false
                overScrollMode = WebView.OVER_SCROLL_NEVER
                webViewClient = WebViewClient()
                loadUrl("file:///android_asset/spike-editor/index.html?preview=$blockType")
            }
        },
        update = { }
    )
}
