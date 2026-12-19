package br.com.mosanielbr.spikeacademy

import android.graphics.Color as AndroidColor
import android.view.View
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

/** Prévia de um bloco Scratch real usando o bundle offline do editor. */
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
                setLayerType(View.LAYER_TYPE_HARDWARE, null)
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = false
                settings.allowFileAccess = true
                settings.allowContentAccess = false
                settings.useWideViewPort = false
                isVerticalScrollBarEnabled = false
                isHorizontalScrollBarEnabled = false
                overScrollMode = View.OVER_SCROLL_NEVER
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView, url: String) {
                        val density = view.resources.displayMetrics.density
                        val width = view.width / density
                        val height = view.height / density
                        view.evaluateJavascript(
                            "window.setSpikeNativeViewport?.($width,$height);window.spikeFitPreview?.();",
                            null
                        )
                    }
                }
                loadUrl("file:///android_asset/spike-editor/index.html?preview=$blockType")
            }
        },
        update = { webView ->
            val density = webView.resources.displayMetrics.density
            val width = webView.width / density
            val height = webView.height / density
            if (width > 0f && height > 0f) {
                webView.evaluateJavascript(
                    "window.setSpikeNativeViewport?.($width,$height);window.spikeFitPreview?.();",
                    null
                )
            }
        }
    )
}
