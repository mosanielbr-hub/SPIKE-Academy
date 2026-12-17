package br.com.mosanielbr.spikeacademy

import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun FirstBlocksLesson(
    isDark: Boolean,
    userName: String,
    alreadyCompleted: Boolean,
    onBack: () -> Unit,
    onCompleted: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val background = if (isDark) Color(0xFF101827) else Color.White
    val foreground = if (isDark) Color(0xFFF4F7FC) else Color(0xFF263238)
    val accent = if (isDark) Color(0xFF42D7E8) else Color(0xFF078BD5)
    var editorWebView by remember { mutableStateOf<WebView?>(null) }
    var pageReady by remember { mutableStateOf(false) }

    SideEffect {
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
    }
    DisposableEffect(activity) {
        onDispose {
            editorWebView?.apply {
                stopLoading()
                loadUrl("about:blank")
                removeAllViews()
                destroy()
            }
            editorWebView = null
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }
    BackHandler { onBack() }

    Column(Modifier.fillMaxSize().background(background)) {
        Row(
            Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = onBack) {
                Text("SAIR DA LIÇÃO", color = accent, fontSize = 12.sp)
            }
            Button(
                onClick = {
                    val view = editorWebView
                    if (!pageReady || view == null) {
                        Toast.makeText(context, "O editor ainda está carregando.", Toast.LENGTH_SHORT).show()
                    } else {
                        view.evaluateJavascript(
                            "window.__academyVerify ? window.__academyVerify() : false"
                        ) { result ->
                            if (result == "true") {
                                onCompleted()
                            } else {
                                Toast.makeText(
                                    context,
                                    "Ainda não está correto. Ajuste os blocos e tente novamente.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                },
                enabled = pageReady,
                colors = ButtonDefaults.buttonColors(containerColor = accent)
            ) {
                Text("VERIFICAR", fontSize = 12.sp)
            }
        }

        AndroidView(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            factory = { viewContext ->
                WebView(viewContext).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.allowFileAccess = true
                    settings.allowContentAccess = true
                    settings.useWideViewPort = true
                    settings.loadWithOverviewMode = false
                    settings.setSupportZoom(true)
                    settings.builtInZoomControls = false
                    settings.displayZoomControls = false
                    isVerticalScrollBarEnabled = false
                    isHorizontalScrollBarEnabled = false
                    setBackgroundColor(android.graphics.Color.WHITE)
                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView?, url: String?) {
                            pageReady = true
                            view?.evaluateJavascript(
                                "if(window.__slsim && window.__slsim.setTab) window.__slsim.setTab('blocks');",
                                null
                            )
                        }
                    }
                    loadDataWithBaseURL(
                        "file:///android_asset/",
                        buildSpikeEditorHtml(viewContext),
                        "text/html",
                        "UTF-8",
                        null
                    )
                }.also { editorWebView = it }
            },
            update = { }
        )
    }
}

private fun buildSpikeEditorHtml(context: Context): String {
    val source = listOf(
        "spike_editor_part1.txt",
        "spike_editor_part2.txt",
        "spike_editor_part3.txt",
        "spike_editor_part4.txt"
    ).joinToString("\n") { name ->
        context.assets.open(name).bufferedReader(Charsets.UTF_8).use { it.readText() }
    }

    val editorCss = """
        /* SPIKE Academy: Blockly workspace ocupa toda a área disponível */
        html, body { width:100%; height:100%; margin:0!important; padding:0!important; overflow:hidden!important; }
        body { min-width:0!important; }
        .app { display:flex!important; flex-direction:column!important; height:100dvh!important; min-height:0!important; }
        .top, .simcol { display:none!important; }
        .work { display:flex!important; flex:1 1 auto!important; min-height:0!important; width:100%!important; height:100%!important; padding:0!important; margin:0!important; gap:0!important; overflow:hidden!important; }
        .code-pane { display:flex!important; flex:1 1 auto!important; width:100%!important; height:100%!important; min-height:0!important; border:0!important; border-radius:0!important; }
        .code-pane > .pane-head { display:none!important; }
        .code-body { display:flex!important; flex:1 1 auto!important; min-height:0!important; height:100%!important; }
        #panelBlocks { display:flex!important; flex:1 1 auto!important; min-height:0!important; height:100%!important; }
        #blocklyDiv { display:block!important; flex:1 1 auto!important; width:100%!important; height:100%!important; min-height:0!important; touch-action:none; }
        #panelPy, #panelPi, #genBox, .gen { display:none!important; }
        .blocklyToolboxDiv { overflow-y:auto!important; }
    """.trimIndent()

    val toolboxReplacement = """
        toolbox: (() => {
          const definition = BLOCOS.TOOLBOX(S.cfg.tipo, camPort());
          const allowed = {
            'Eventos': new Set(['ev_inicio']),
            'Motores': new Set(['spk_vel', 'spk_iniciar', 'mot_parar']),
            'Controle': new Set(['ctl_esperar'])
          };
          definition.contents = definition.contents.filter(category =>
            Object.prototype.hasOwnProperty.call(allowed, category.name)
          );
          definition.contents.forEach(category => {
            category.contents = category.contents.filter(item =>
              item.kind !== 'block' || allowed[category.name].has(item.type)
            );
            category.contents.forEach(item => {
              if (item.type === 'spk_vel') {
                item.fields = { ...(item.fields || {}), PORT: 'A' };
                item.inputs = { N: { shadow: { type: 'math_number', fields: { NUM: 50 } } } };
              } else if (item.type === 'spk_iniciar' || item.type === 'mot_parar') {
                item.fields = { ...(item.fields || {}), PORT: 'A' };
              } else if (item.type === 'ctl_esperar') {
                item.inputs = { N: { shadow: { type: 'math_number', fields: { NUM: 2 } } } };
              }
            });
          });
          return definition;
        })(), renderer: 'zelos'
    """.trimIndent().replace("\n", " ")

    val verifier = """
        window.__academyVerify = () => {
          if (!ws) return false;
          const roots = ws.getTopBlocks(true);
          if (roots.length !== 1 || roots[0].type !== 'ev_inicio') return false;
          const chain = [];
          let block = roots[0].getInputTargetBlock('DO');
          while (block) { chain.push(block); block = block.getNextBlock(); }
          const required = ['spk_vel', 'spk_iniciar', 'ctl_esperar', 'mot_parar'];
          if (chain.length !== required.length || chain.some((item, index) => item.type !== required[index])) return false;
          const portA = item => item.getFieldValue('PORT') === 'A';
          const numberValue = (item, input) => {
            const value = item.getInputTargetBlock(input);
            return value ? Number(value.getFieldValue('NUM')) : NaN;
          };
          return portA(chain[0]) && numberValue(chain[0], 'N') === 50 &&
            portA(chain[1]) && numberValue(chain[2], 'N') === 2 && portA(chain[3]);
        };
    """.trimIndent()

    return source
        .replace("<title>Simulador Seguidor de Linha</title>", "<title>SPIKE Academy - Programação</title>\n<meta name=\"viewport\" content=\"width=device-width, initial-scale=1, maximum-scale=1, user-scalable=no\">")
        .replace("</style>", "$editorCss\n</style>")
        .replace("toolbox: BLOCOS.TOOLBOX(S.cfg.tipo, camPort()), renderer: 'zelos'", toolboxReplacement)
        .replace("if (!ok) loadDefaultBlocks();", "if (!ok) ws.clear();")
        .replace(
            "setTab(['blocks', 'python', 'pi'].includes(S.tab) ? (S.tab === 'pi' && !hasCam() ? 'python' : S.tab) : 'blocks');",
            "setTab('blocks');"
        )
        .replace(
            "window.__slsim = { S, runCode, setTab, generatedCode: () => ws && generatedCode() };",
            "window.__slsim = { S, runCode, setTab, generatedCode: () => ws && generatedCode() };\n$verifier"
                .replace("$verifier", verifier)
        )
}
