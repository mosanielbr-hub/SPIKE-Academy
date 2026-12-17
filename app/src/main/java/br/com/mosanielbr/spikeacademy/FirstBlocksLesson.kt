package br.com.mosanielbr.spikeacademy

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import kotlin.math.roundToInt
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.viewinterop.AndroidView
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebChromeClient
import android.webkit.ConsoleMessage
import android.webkit.WebResourceRequest
import android.webkit.WebResourceError
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class LessonBlock(
    val id: String,
    val label: String,
    val explanation: String,
    val color: Color
)

private data class LessonQuestion(
    val prompt: String,
    val answers: List<String>,
    val correct: Int,
    val explanation: String
)

@Composable
fun FirstBlocksLesson(
    isDark: Boolean,
    userName: String,
    alreadyCompleted: Boolean,
    onBack: () -> Unit,
    onCompleted: () -> Unit
) {
    val bg = if (isDark) Color(0xFF101827) else Color(0xFFFFFFFF)
    val panel = if (isDark) Color(0xFF192438) else Color(0xFFF1F7FB)
    val text = if (isDark) Color(0xFFF4F7FC) else Color(0xFF172B45)
    val muted = if (isDark) Color(0xFFAAB8CC) else Color(0xFF65758B)
    val blue = if (isDark) Color(0xFF42D7E8) else Color(0xFF159CC7)
    val pink = if (isDark) Color(0xFFA855F7) else Color(0xFFE5008A)
    val orange = Color(0xFFE8890C)
    val red = Color(0xFFE34B4B)
    val green = Color(0xFF20A66A)

    val blocks = listOf(
        LessonBlock("event", "QUANDO O PROGRAMA INICIAR", "Marca o começo do programa. Os comandos encaixados abaixo dele são executados em sequência.", Color(0xFFE6A800)),
        LessonBlock("speed", "DEFINIR VELOCIDADE DO MOTOR A PARA 50%", "Define a velocidade que será usada pelo motor. Neste exemplo, 50% representa metade da potência configurada.", Color(0xFF0A84D6)),
        LessonBlock("start", "INICIAR MOTOR A", "Faz o motor começar a girar usando a velocidade definida anteriormente.", Color(0xFF0A84D6)),
        LessonBlock("wait", "ESPERAR 2 SEGUNDOS", "Pausa a execução por um tempo determinado antes de continuar para o próximo bloco.", orange),
        LessonBlock("stop", "PARAR MOTOR A", "Encerra o movimento do motor. O robô não deve continuar executando a ação depois deste comando.", Color(0xFF0A84D6)),
        LessonBlock("turn", "GIRAR MOTOR A POR 360°", "Executa uma rotação com quantidade definida de graus. É um bloco de ação alternativo para esta atividade.", Color(0xFF0A84D6))
    )
    val expected = listOf("event", "speed", "start", "wait", "stop")
    val questions = listOf(
        LessonQuestion(
            "Qual bloco marca o início da execução de um programa?",
            listOf("Esperar 2 segundos", "Quando o programa iniciar", "Parar motor A", "Definir velocidade do motor"),
            1,
            "O bloco de evento inicia a sequência. Os demais comandos são executados depois dele."
        ),
        LessonQuestion(
            "Se o motor precisa girar usando 50% de velocidade, qual é a ordem correta entre estes dois comandos?",
            listOf("Iniciar o motor e depois definir a velocidade", "Parar o motor e depois iniciar", "Definir a velocidade e depois iniciar o motor", "Esperar e remover o motor"),
            2,
            "Primeiro definimos a velocidade; depois iniciamos o motor para que ele use esse valor."
        ),
        LessonQuestion(
            "O que acontece quando o programa encontra o bloco 'esperar 2 segundos'?",
            listOf("O programa pausa por dois segundos", "O motor muda automaticamente de porta", "Todos os blocos são apagados", "O programa reinicia do começo"),
            0,
            "O bloco de espera cria uma pausa temporizada. Depois dela, o próximo bloco é executado."
        )
    )

    var stage by remember { mutableStateOf(0) }
    val activity = LocalContext.current as? Activity
    SideEffect {
        activity?.requestedOrientation = if (stage == 3) ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE else ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    }
    DisposableEffect(activity) {
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }


    var questionIndex by remember { mutableStateOf(0) }
    var selectedAnswer by remember { mutableStateOf<Int?>(null) }
    var answerChecked by remember { mutableStateOf(false) }
    var quizPassed by remember { mutableStateOf(alreadyCompleted) }
    var practiceChecked by remember { mutableStateOf(alreadyCompleted) }
    var practicePassed by remember { mutableStateOf(alreadyCompleted) }
    var practiceMessage by remember { mutableStateOf("") }
    val placedBlocks = remember { mutableStateListOf<String>().apply { if (alreadyCompleted) addAll(expected) } }
    val currentQuestion = questions[questionIndex]
    val correctNow = placedBlocks.size == expected.size && placedBlocks.indices.all { placedBlocks[it] == expected[it] }

    if (stage == 3) {
        SpikeEditorWorkspace(
            isDark = isDark,
            onExit = onBack,
            onVerify = { view ->
                view.evaluateJavascript("window.__academyVerify ? window.__academyVerify() : false") { result ->
                    if (result == "true") {
                        onCompleted()
                        onBack()
                    } else {
                        Toast.makeText(activity, "Programa incorreto. Ajuste os blocos e tente novamente.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    } else {
    Column(Modifier.fillMaxSize().background(bg)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack) { Text("← VOLTAR", color = blue, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.weight(1f))
                Text("LIÇÃO 01", color = muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Text("Seu primeiro programa", color = text, fontSize = 25.sp, fontWeight = FontWeight.Black)
            Text("Blocos, eventos e sequência de comandos", color = muted, fontSize = 13.sp)
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { (stage + 1) / 4f },
                modifier = Modifier.fillMaxWidth().height(6.dp),
                color = pink,
                trackColor = panel
            )
            Spacer(Modifier.height(7.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("1. Entender", "2. Exemplos", "3. Quiz", "4. Praticar").forEachIndexed { index, label ->
                    Text(label, color = if (stage == index) pink else muted, fontSize = 9.sp, fontWeight = if (stage == index) FontWeight.Bold else FontWeight.Normal)
                }
            }
        }

        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (stage) {
                0 -> {
                    LessonSectionLabel("PARTE 1 · ENTENDA OS BLOCOS", pink)
                    Text("Um programa é uma sequência de instruções.", color = text, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text("No SPIKE, cada bloco representa uma instrução. Os blocos se encaixam para formar um programa, e a posição deles define a ordem em que as ações acontecem.", color = muted, fontSize = 14.sp, lineHeight = 21.sp)
                    blocks.take(5).forEach { block ->
                        LessonInfoBlock(block, panel, text, muted)
                    }
                    LessonNote("Ideia principal", "O programa começa no evento. Depois, executa os comandos de cima para baixo, na ordem em que estão encaixados.", blue, panel, text)
                }
                1 -> {
                    LessonSectionLabel("PARTE 2 · EXEMPLOS E UTILIDADES", pink)
                    Text("Uma sequência simples pode controlar um motor.", color = text, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Imagine um robô que precisa ligar um motor, aguardar um pouco e depois parar. A sequência abaixo representa esse comportamento.", color = muted, fontSize = 14.sp, lineHeight = 21.sp)
                    listOf(blocks[0], blocks[1], blocks[2], blocks[3], blocks[4]).forEachIndexed { index, block ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("%02d".format(index + 1), color = muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(28.dp))
                            LessonBlockTile(block, false, panel, text)
                        }
                    }
                    LessonNote("Onde isso é útil?", "A mesma lógica pode acender uma luz, mover um mecanismo, esperar um sensor ou parar um robô depois de uma ação.", pink, panel, text)
                }
                2 -> {
                    LessonSectionLabel("PARTE 3 · TESTE SEU ENTENDIMENTO", pink)
                    Text("Quiz rápido", color = text, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Responda às três perguntas. Você precisa acertar todas para liberar a atividade prática.", color = muted, fontSize = 13.sp)
                    Card(colors = CardDefaults.cardColors(containerColor = panel)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp)) {
                            Text("PERGUNTA ${questionIndex + 1} DE ${questions.size}", color = pink, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(8.dp))
                            Text(currentQuestion.prompt, color = text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            currentQuestion.answers.forEachIndexed { index, answer ->
                                Row(
                                    Modifier.fillMaxWidth().clickable(enabled = !answerChecked) { selectedAnswer = index }.padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(selected = selectedAnswer == index, onClick = { if (!answerChecked) selectedAnswer = index }, enabled = !answerChecked)
                                    Text(answer, color = text, fontSize = 13.sp)
                                }
                            }
                            if (answerChecked) {
                                val right = selectedAnswer == currentQuestion.correct
                                Text(if (right) "Isso mesmo!" else "Ainda não. Tente novamente.", color = if (right) green else red, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(currentQuestion.explanation, color = muted, fontSize = 12.sp, lineHeight = 18.sp)
                            }
                            Spacer(Modifier.height(8.dp))
                            if (!answerChecked) {
                                Button(
                                    onClick = { if (selectedAnswer != null) answerChecked = true },
                                    enabled = selectedAnswer != null,
                                    colors = ButtonDefaults.buttonColors(containerColor = blue)
                                ) { Text("CONFERIR RESPOSTA") }
                            } else if (selectedAnswer == currentQuestion.correct) {
                                Button(onClick = {
                                    if (questionIndex == questions.lastIndex) {
                                        quizPassed = true
                                    } else {
                                        questionIndex += 1
                                        selectedAnswer = null
                                        answerChecked = false
                                    }
                                }, colors = ButtonDefaults.buttonColors(containerColor = blue)) {
                                    Text(if (questionIndex == questions.lastIndex) "FINALIZAR QUIZ" else "PRÓXIMA PERGUNTA")
                                }
                            } else {
                                TextButton(onClick = { selectedAnswer = null; answerChecked = false }) { Text("TENTAR NOVAMENTE", color = pink) }
                            }
                        }
                    }
                    if (quizPassed) LessonNote("Quiz concluído", "Você acertou as perguntas. Agora pode montar o programa na área prática.", green, panel, text)
                }
                3 -> {
                    LessonSectionLabel("PARTE 4 · ATIVIDADE PRÁTICA", pink)
                    Text("Monte o programa como no SPIKE Prime.", color = text, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Arraste os blocos das categorias para a área de programação. Eles se encaixam em sequência. Você pode mover um bloco para reorganizar o programa.", color = muted, fontSize = 13.sp, lineHeight = 19.sp)
                    SpikeBlockWorkspace(
                        blocks = blocks,
                        expected = expected,
                        placedBlocks = placedBlocks,
                        checked = practiceChecked,
                        passed = practicePassed,
                        onCheck = {
                            practiceChecked = true
                            if (correctNow) {
                                practicePassed = true
                                practiceMessage = "Todos os blocos estão encaixados na ordem correta."
                            } else {
                                val wrongIndexes = placedBlocks.indices.filter { expected.getOrNull(it) != placedBlocks[it] || it >= expected.size }
                                practiceMessage = if (wrongIndexes.isEmpty() && placedBlocks.size < expected.size) {
                                    "Faltam ${expected.size - placedBlocks.size} bloco(s)."
                                } else {
                                    "Os blocos destacados em vermelho estão fora da sequência esperada. Arraste-os para a posição correta."
                                }
                            }
                        },
                        onReset = {
                            placedBlocks.clear()
                            practiceChecked = false
                            practiceMessage = ""
                            practicePassed = false
                        },
                        panel = panel,
                        text = text,
                        muted = muted,
                        accent = blue
                    )
                    if (practiceChecked && !correctNow && !practicePassed) {
                        LessonNote("Confira os encaixes", practiceMessage, red, panel, text)
                    }
                    if (practicePassed) {
                        LessonNote("Missão concluída!", if (userName.isBlank()) "Você montou o programa corretamente. Excelente trabalho!" else "Muito bem, ${userName}! Você montou seu primeiro programa corretamente.", green, panel, text)
                        Button(onClick = { onCompleted(); stage = 4 }, colors = ButtonDefaults.buttonColors(containerColor = green)) {
                            Text(if (alreadyCompleted) "IR PARA A PRÓXIMA LIÇÃO" else "CONCLUIR E IR PARA A PRÓXIMA LIÇÃO")
                        }
                    }
                }
                4 -> {
                    Spacer(Modifier.height(24.dp))
                    Box(
                        Modifier.fillMaxWidth().background(panel, RoundedCornerShape(22.dp)).padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(Modifier.size(64.dp).background(green, RoundedCornerShape(50)), contentAlignment = Alignment.Center) {
                                Text("✓", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Black)
                            }
                            Text("LIÇÃO CONCLUÍDA", color = green, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.3.sp)
                            Text(if (userName.isBlank()) "Mandou bem!" else "Mandou bem, ${userName}!", color = text, fontSize = 25.sp, fontWeight = FontWeight.Black)
                            Text("Você concluiu sua primeira atividade de programação em blocos.", color = muted, fontSize = 13.sp, lineHeight = 19.sp)
                            HorizontalDivider(color = muted.copy(alpha = 0.2f))
                            Text("PRÓXIMA LIÇÃO", color = blue, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                            Text("02 · Motores e movimento", color = text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text("Na próxima etapa, você vai aprender a controlar motores, potência, direção e duração dos movimentos.", color = muted, fontSize = 12.sp, lineHeight = 18.sp)
                            Button(onClick = onBack, colors = ButtonDefaults.buttonColors(containerColor = blue)) {
                                Text("VOLTAR À TRILHA DE APRENDIZAGEM")
                            }
                        }
                    }
                }
            }
        }
        if (stage < 3) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp), horizontalArrangement = Arrangement.End) {
                Button(
                    onClick = {
                        if (stage == 2 && quizPassed) stage = 3
                        else if (stage < 2) stage += 1
                    },
                    enabled = stage != 2 || quizPassed,
                    colors = ButtonDefaults.buttonColors(containerColor = blue)
                ) { Text("CONTINUAR  →") }
            }
        }
    }
    }
}

@Composable
private fun SpikeEditorWorkspace(
    isDark: Boolean,
    onExit: () -> Unit,
    onVerify: (WebView) -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    var webView by remember { mutableStateOf<WebView?>(null) }
    var pageReady by remember { mutableStateOf(false) }
    var pageError by remember { mutableStateOf<String?>(null) }
    val accent = if (isDark) Color(0xFF42D7E8) else Color(0xFF078BD5)

    Column(Modifier.fillMaxSize().background(Color.White)) {
        Row(
            Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = onExit) { Text("SAIR DA LIÇÃO", color = accent, fontWeight = FontWeight.Bold) }
            Button(
                onClick = { webView?.let(onVerify) },
                enabled = pageReady && pageError == null,
                colors = ButtonDefaults.buttonColors(containerColor = accent)
            ) { Text("VERIFICAR") }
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
                    webChromeClient = object : WebChromeClient() {
                        override fun onConsoleMessage(message: ConsoleMessage): Boolean {
                            if (message.messageLevel() == ConsoleMessage.MessageLevel.ERROR) {
                                pageError = "Erro no editor: ${message.message()} (linha ${message.lineNumber()})"
                            }
                            return true
                        }
                    }
                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView?, url: String?) {
                            view?.evaluateJavascript(
                                "if(window.__slsim && window.__slsim.setTab) window.__slsim.setTab('blocks');",
                                null
                            )
                            pageReady = true
                        }
                        override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: WebResourceError?) {
                            if (request?.isForMainFrame == true) {
                                pageError = "Não foi possível carregar o editor: ${error?.description ?: "erro desconhecido"}"
                            }
                        }
                    }
                    loadDataWithBaseURL(
                        "file:///android_asset/",
                        buildSpikeEditorHtml(viewContext),
                        "text/html",
                        "UTF-8",
                        null
                    )
                }.also { webView = it }
            },
            update = { }
        )
        pageError?.let { message ->
            Surface(color = Color(0xFFFFE8E8), modifier = Modifier.fillMaxWidth()) {
                Text(message, color = Color(0xFF9B1C1C), modifier = Modifier.padding(10.dp), fontSize = 11.sp)
            }
        }
    }
    DisposableEffect(activity) {
        onDispose {
            webView?.apply { stopLoading(); loadUrl("about:blank"); removeAllViews(); destroy() }
            webView = null
        }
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
        html, body { width:100%; height:100%; margin:0!important; padding:0!important; overflow:hidden!important; }
        body { min-width:0!important; }
        .app { display:flex!important; flex-direction:column!important; height:100vh!important; min-height:0!important; }
        .top, .simcol { display:none!important; }
        .work { display:flex!important; flex:1 1 auto!important; min-height:0!important; width:100%!important; height:100%!important; padding:0!important; margin:0!important; gap:0!important; overflow:hidden!important; }
        .code-pane { display:flex!important; flex:1 1 auto!important; width:100%!important; height:100%!important; min-height:0!important; border:0!important; border-radius:0!important; }
        .code-pane > .pane-head { display:none!important; }
        .code-body { display:flex!important; flex:1 1 auto!important; min-height:0!important; height:100%!important; overflow:hidden!important; }
        .tabpanel#panelBlocks:not([hidden]) { display:flex!important; flex:1 1 auto!important; min-height:0!important; height:100%!important; width:100%!important; }
        .tabpanel#panelBlocks[hidden] { display:none!important; }
        #blocklyDiv { display:block!important; flex:1 1 auto!important; width:100%!important; height:100%!important; min-height:0!important; touch-action:none; }
        #genBox, #panelPy, #panelPi, .gen { display:none!important; }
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
        .replace(
            "const saved = store.get('blocks');\n      let ok = false;\n      if (saved) { try { Blockly.serialization.workspaces.load(saved, ws); ok = ws.getTopBlocks().length > 0; } catch (e) { ok = false; } }\n      if (!ok) loadDefaultBlocks();",
            "store.del('blocks');\n      ws.clear();"
        )
        .replace(
            "window.__slsim = { S, runCode, setTab, generatedCode: () => ws && generatedCode() };",
            "window.__slsim = { S, runCode, setTab, generatedCode: () => ws && generatedCode() };\n$verifier".replace("$verifier", verifier)
        )
}

@Composable
private fun LessonSectionLabel(label: String, color: Color) {
    Text(label, color = color, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.1.sp)
}

@Composable
private fun LessonInfoBlock(block: LessonBlock, panel: Color, text: Color, muted: Color) {
    Card(colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.fillMaxWidth().padding(13.dp)) {
            LessonBlockTile(block, false, panel, text)
            Spacer(Modifier.height(7.dp))
            Text(block.explanation, color = muted, fontSize = 12.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
private fun LessonBlockTile(
    block: LessonBlock,
    wrong: Boolean,
    panel: Color,
    text: Color,
    modifier: Modifier = Modifier
) {
    val borderColor = if (wrong) Color(0xFFE34B4B) else block.color
    Surface(
        modifier = modifier.border(if (wrong) 3.dp else 1.dp, borderColor, RoundedCornerShape(11.dp)),
        color = if (wrong) Color(0xFFE34B4B) else block.color,
        shape = RoundedCornerShape(11.dp)
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(11.dp).background(Color.White.copy(alpha = 0.9f), RoundedCornerShape(3.dp)))
            Spacer(Modifier.width(9.dp))
            Text(block.label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun LessonNote(title: String, body: String, accent: Color, panel: Color, text: Color) {
    Surface(color = panel, shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Text(title, color = accent, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(4.dp))
            Text(body, color = text, fontSize = 12.sp, lineHeight = 18.sp)
        }
    }
}


private enum class LessonBlockCategory(val title: String, val icon: String, val tint: Color) {
    EVENTS("Eventos", "▶", Color(0xFFE6B800)),
    MOTORS("Motores", "⚙", Color(0xFF078BD5)),
    MOVEMENT("Movimento", "↗", Color(0xFFE23DAE)),
    CONTROL("Controle", "◷", Color(0xFFE8890C))
}

@Composable
private fun SpikeBlockWorkspace(
    blocks: List<LessonBlock>,
    expected: List<String>,
    placedBlocks: androidx.compose.runtime.snapshots.SnapshotStateList<String>,
    checked: Boolean,
    passed: Boolean,
    onCheck: () -> Unit,
    onReset: () -> Unit,
    panel: Color,
    text: Color,
    muted: Color,
    accent: Color
) {
    var selectedCategory by remember { mutableStateOf(LessonBlockCategory.EVENTS) }
    var workspaceBounds by remember { mutableStateOf(Rect.Zero) }
    val itemBounds = remember { androidx.compose.runtime.mutableStateMapOf<Int, Rect>() }
    var dragId by remember { mutableStateOf<String?>(null) }
    var dragFromIndex by remember { mutableStateOf<Int?>(null) }
    var dragPointer by remember { mutableStateOf(Offset.Zero) }
    var dragOrigin by remember { mutableStateOf(Offset.Zero) }
    val density = LocalDensity.current
    val slotHeight = with(density) { 58.dp.toPx() }

    val categoryIds = when (selectedCategory) {
        LessonBlockCategory.EVENTS -> listOf("event")
        LessonBlockCategory.MOTORS -> listOf("speed", "start", "stop", "turn")
        LessonBlockCategory.MOVEMENT -> emptyList()
        LessonBlockCategory.CONTROL -> listOf("wait")
    }
    val byId = blocks.associateBy { it.id }

    Text("EDITOR DE BLOCOS", color = muted, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp)
    Row(
        Modifier.fillMaxWidth().height(270.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(
            Modifier.width(76.dp).fillMaxHeight().background(panel, RoundedCornerShape(14.dp)).padding(5.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            LessonBlockCategory.entries.forEach { category ->
                val active = selectedCategory == category
                Column(
                    Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(11.dp))
                        .background(if (active) category.tint.copy(alpha = 0.18f) else Color.Transparent)
                        .clickable { selectedCategory = category }
                        .padding(vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        Modifier.size(30.dp).background(category.tint, RoundedCornerShape(50)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(category.icon, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(category.title, color = if (active) category.tint else muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Column(
            Modifier.weight(0.92f).fillMaxHeight().background(panel, RoundedCornerShape(14.dp)).padding(9.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("BLOCOS", color = muted, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
            if (selectedCategory == LessonBlockCategory.MOVEMENT) {
                Text("Os blocos de movimento serão liberados na próxima unidade.", color = muted, fontSize = 11.sp, lineHeight = 16.sp)
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Text("🔒", fontSize = 24.sp)
                }
            } else {
                categoryIds.mapNotNull { byId[it] }.forEach { block ->
                    DraggableLessonBlock(
                        block = block,
                        text = text,
                        muted = muted,
                        onDragStart = { origin, pointer ->
                            if (!passed) {
                                dragId = block.id
                                dragFromIndex = null
                                dragOrigin = origin
                                dragPointer = pointer
                            }
                        },
                        onDrag = { pointer -> dragPointer = pointer },
                        onDrop = { pointer ->
                            if (!passed && workspaceBounds.contains(pointer) && dragId != null) {
                                val index = ((pointer.y - workspaceBounds.top) / slotHeight).roundToInt()
                                    .coerceIn(0, placedBlocks.size)
                                placedBlocks.add(index, dragId!!)
                            }
                            dragId = null
                        }
                    )
                }
                Spacer(Modifier.weight(1f))
                Text("Arraste um bloco para o programa →", color = muted, fontSize = 9.sp, lineHeight = 13.sp)
            }
        }

        Column(
            Modifier.weight(1.25f).fillMaxHeight().background(panel, RoundedCornerShape(14.dp)).padding(9.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("PROGRAMA", color = muted, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.weight(1f))
                Text("${placedBlocks.size} blocos", color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
            Text("Solte aqui para encaixar", color = muted, fontSize = 9.sp)
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).onGloballyPositioned { workspaceBounds = it.boundsInRoot() }) {
                if (placedBlocks.isEmpty()) {
                    Box(
                        Modifier.fillMaxWidth().height(90.dp).border(1.dp, muted.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Arraste o primeiro bloco", color = muted, fontSize = 10.sp)
                    }
                }
                placedBlocks.forEachIndexed { index, id ->
                    val block = byId[id] ?: return@forEachIndexed
                    val wrong = checked && expected.getOrNull(index) != id
                    DraggableLessonBlock(
                        block = block,
                        text = text,
                        muted = muted,
                        wrong = wrong,
                        compact = true,
                        modifier = Modifier.onGloballyPositioned { itemBounds[index] = it.boundsInRoot() },
                        onDragStart = { origin, pointer ->
                            if (!passed) {
                                dragId = id
                                dragFromIndex = index
                                dragOrigin = origin
                                dragPointer = pointer
                            }
                        },
                        onDrag = { pointer -> dragPointer = pointer },
                        onDrop = { pointer ->
                            if (!passed && workspaceBounds.contains(pointer)) {
                                val old = dragFromIndex
                                if (old != null && old in placedBlocks.indices) {
                                    val item = placedBlocks.removeAt(old)
                                    val target = ((pointer.y - workspaceBounds.top) / slotHeight).roundToInt()
                                        .coerceIn(0, placedBlocks.size)
                                    placedBlocks.add(target, item)
                                }
                            }
                            dragId = null
                            dragFromIndex = null
                        },
                        onRemove = { if (!passed) placedBlocks.removeAt(index) }
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Button(
                    onClick = onCheck,
                    enabled = !passed,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 7.dp, vertical = 4.dp)
                ) { Text("VERIFICAR", fontSize = 9.sp) }
                TextButton(onClick = onReset, enabled = !passed) { Text("LIMPAR", color = muted, fontSize = 9.sp) }
            }
        }
    }
    if (dragId != null) {
        Text("Solte o bloco na área PROGRAMA para encaixá-lo.", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DraggableLessonBlock(
    block: LessonBlock,
    text: Color,
    muted: Color,
    modifier: Modifier = Modifier,
    wrong: Boolean = false,
    compact: Boolean = false,
    onDragStart: (Offset, Offset) -> Unit,
    onDrag: (Offset) -> Unit,
    onDrop: (Offset) -> Unit,
    onRemove: (() -> Unit)? = null
) {
    var rootOrigin by remember { mutableStateOf(Offset.Zero) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    val connector = if (compact) 7.dp else 9.dp
    Column(
        modifier.fillMaxWidth()
            .graphicsLayer { translationX = dragOffset.x; translationY = dragOffset.y }
            .onGloballyPositioned { rootOrigin = it.positionInRoot() }
            .pointerInput(block.id) {
                var pointer = Offset.Zero
                detectDragGestures(
                    onDragStart = { local ->
                        pointer = rootOrigin + local
                        onDragStart(rootOrigin, pointer)
                    },
                    onDrag = { change, amount ->
                        change.consume()
                        pointer += amount
                        dragOffset += amount
                        onDrag(pointer)
                    },
                    onDragEnd = { onDrop(pointer); dragOffset = Offset.Zero },
                    onDragCancel = { onDrop(Offset.Unspecified); dragOffset = Offset.Zero }
                )
            }
    ) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
            Box(
                Modifier.padding(start = 23.dp).size(width = 30.dp, height = connector)
                    .background(if (wrong) Color(0xFFE34B4B) else block.color, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
            )
        }
        Row(
            Modifier.fillMaxWidth()
                .border(if (wrong) 2.dp else 1.dp, if (wrong) Color(0xFFE34B4B) else block.color, RoundedCornerShape(8.dp))
                .background(if (wrong) Color(0xFFE34B4B) else block.color, RoundedCornerShape(8.dp))
                .padding(horizontal = if (compact) 7.dp else 9.dp, vertical = if (compact) 7.dp else 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(if (compact) 8.dp else 10.dp).background(Color.White.copy(alpha = 0.95f), RoundedCornerShape(3.dp)))
            Spacer(Modifier.width(6.dp))
            Text(block.label, color = Color.White, fontSize = if (compact) 8.sp else 9.sp, lineHeight = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            if (onRemove != null) {
                Text("×", Modifier.clickable { onRemove() }.padding(start = 4.dp), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Black)
            }
        }
        Box(Modifier.padding(start = 23.dp).size(width = 30.dp, height = connector)
            .background(if (wrong) Color(0xFFE34B4B) else block.color, RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp)))
    }
}
