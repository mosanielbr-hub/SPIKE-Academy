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

    val lessonContext = LocalContext.current
    val lessonProgress = remember {
        lessonContext.getSharedPreferences("spike_academy_lesson_progress", Context.MODE_PRIVATE)
    }
    var stage by remember {
        mutableStateOf(
            if (alreadyCompleted) 4
            else lessonProgress.getInt("first_blocks_stage", 0).coerceIn(0, 3)
        )
    }
    val activity = lessonContext as? Activity
    SideEffect {
        activity?.requestedOrientation = if (stage == 3) ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE else ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    }
    DisposableEffect(activity) {
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }


    var questionIndex by remember {
        mutableStateOf(lessonProgress.getInt("first_blocks_question", 0).coerceIn(0, questions.lastIndex))
    }
    var selectedAnswer by remember {
        mutableStateOf(lessonProgress.getInt("first_blocks_selected_answer", -1).takeIf { it >= 0 })
    }
    var answerChecked by remember { mutableStateOf(lessonProgress.getBoolean("first_blocks_answer_checked", false)) }
    var quizPassed by remember { mutableStateOf(lessonProgress.getBoolean("first_blocks_quiz_passed", false)) }
    var practiceChecked by remember { mutableStateOf(false) }
    var practicePassed by remember { mutableStateOf(false) }
    var practiceMessage by remember { mutableStateOf("") }
    val placedBlocks = remember { mutableStateListOf<String>() }
    SideEffect {
        lessonProgress.edit()
            .putInt("first_blocks_stage", stage)
            .putInt("first_blocks_question", questionIndex)
            .putInt("first_blocks_selected_answer", selectedAnswer ?: -1)
            .putBoolean("first_blocks_answer_checked", answerChecked)
            .putBoolean("first_blocks_quiz_passed", quizPassed)
            .apply()
    }
    val currentQuestion = questions[questionIndex]
    val correctNow = placedBlocks.size == expected.size && placedBlocks.indices.all { placedBlocks[it] == expected[it] }

    if (stage == 3) {
        SpikeEditorWorkspace(
            isDark = isDark,
            onExit = onBack,
            onVerify = { correct ->
                if (correct) {
                    onCompleted()
                    onBack()
                } else {
                    Toast.makeText(
                        lessonContext,
                        "Monte a sequência correta: velocidade, iniciar motor, esperar e parar motor.",
                        Toast.LENGTH_LONG
                    ).show()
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
                                        stage = 3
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
                        Button(onClick = {
                            onCompleted()
                            stage = 4
                            lessonProgress.edit().putInt("first_blocks_stage", 4).apply()
                        }, colors = ButtonDefaults.buttonColors(containerColor = green)) {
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
    onVerify: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val accent = if (isDark) Color(0xFF42D7E8) else Color(0xFF159CC7)
    val text = if (isDark) Color(0xFFF4F7FC) else Color(0xFF172B45)
    val panel = if (isDark) Color(0xFF192438) else Color(0xFFF1F7FB)
    var editor by remember { mutableStateOf<android.webkit.WebView?>(null) }
    var ready by remember { mutableStateOf(false) }
    var editorError by remember { mutableStateOf("") }
    var webViewStatus by remember { mutableStateOf("Aguardando criação do WebView") }
    var loadProgress by remember { mutableStateOf(0) }
    var webViewProvider by remember { mutableStateOf("consultando provedor") }
    var renderDetails by remember { mutableStateOf("") }

    fun inspectEditor(view: android.webkit.WebView, attemptsRemaining: Int) {
        view.evaluateJavascript(
            "(function(){if(window.spikeEditorError)return 'ERROR';if(window.spikeEditorReady===true && window.spikeWorkspace && window.spikeEditorDiagnostics){var d=window.spikeEditorDiagnostics();return d.workspace.width>0 && d.workspace.height>0 && d.svg && d.svg.width>0 && d.svg.height>0 && d.renderedBlocks>0 ? 'READY' : 'WAIT';}return 'WAIT';})()"
        ) { raw ->
            when (raw?.trim('"')) {
                "READY" -> {
                    ready = true
                    editorError = ""
                    webViewStatus = "Scratch Blocks pronto; verificando renderização"
                    view.evaluateJavascript("JSON.stringify(window.spikeEditorDiagnostics ? window.spikeEditorDiagnostics() : {error:'diagnostics unavailable'})") { report ->
                        renderDetails = report ?: "Sem retorno das métricas de renderização"
                        webViewStatus = "Workspace criado; métricas SVG/toolbox coletadas"
                        android.util.Log.i("SpikeAcademyBlocks", "Métricas de renderização: $renderDetails")
                    }
                    android.util.Log.i("SpikeAcademyBlocks", "Scratch Blocks inicializado.")
                }
                "ERROR" -> {
                    ready = false
                    webViewStatus = "Erro na inicialização JavaScript"
                    view.evaluateJavascript("window.spikeEditorError || 'Erro JS sem mensagem'") { detail ->
                        editorError = "Erro Scratch Blocks: ${detail ?: "sem detalhe"}"
                        android.util.Log.e("SpikeAcademyBlocks", editorError)
                    }
                }
                else -> {
                    if (attemptsRemaining > 0) {
                        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(
                            { inspectEditor(view, attemptsRemaining - 1) },
                            250L
                        )
                    } else {
                        ready = false
                        webViewStatus = "Página aberta, mas Scratch Blocks não respondeu"
                        view.evaluateJavascript(
                            "JSON.stringify({href:location.href,title:document.title,ready:window.spikeEditorReady===true,jsError:window.spikeEditorError||null,render:window.spikeEditorDiagnostics?window.spikeEditorDiagnostics():null,body:document.body?document.body.innerText.slice(0,500):null})"
                        ) { diagnostic ->
                            editorError = "Diagnóstico do WebView: ${diagnostic ?: "JavaScript sem resposta"}"
                            android.util.Log.e("SpikeAcademyBlocks", editorError)
                        }
                    }
                }
            }
        }
    }

    // Pass the actual AndroidView measurement to Chromium in CSS pixels.
    // This bypasses the zero-height viewport previously observed in this device's WebView.
    fun syncNativeViewport(view: android.webkit.WebView) {
        val density = view.resources.displayMetrics.density
        val cssWidth = view.width / density
        val cssHeight = view.height / density
        if (cssWidth <= 0f || cssHeight <= 0f) return
        val script = "window.setSpikeNativeViewport ? window.setSpikeNativeViewport($cssWidth,$cssHeight) : false"
        view.evaluateJavascript(script, null)
        android.util.Log.i(
            "SpikeAcademyBlocks",
            "Dimensão nativa enviada ao editor: ${view.width}x${view.height}px Android = ${cssWidth}x${cssHeight} CSS px"
        )
    }

    // Keep the embedded Scratch workspace synchronized with the Compose theme.
    androidx.compose.runtime.LaunchedEffect(editor, isDark) {
        val activeWebView = editor
        if (activeWebView != null) {
            val mode = if (isDark) "dark" else "light"
            activeWebView.setBackgroundColor(
                if (isDark) android.graphics.Color.rgb(23, 29, 42)
                else android.graphics.Color.rgb(247, 248, 250)
            )
            activeWebView.evaluateJavascript(
                "window.setSpikeTheme && window.setSpikeTheme('$mode')",
                null
            )
        }
    }

    androidx.compose.runtime.LaunchedEffect(editor) {
        val activeWebView = editor
        if (activeWebView != null) {
            kotlinx.coroutines.delay(10_000L)
            if (!ready && editorError.isBlank()) {
                val webViewPackage = android.webkit.WebView.getCurrentWebViewPackage()
                val packageLabel = webViewPackage?.let {
                    "${it.packageName} ${it.versionName}"
                } ?: "provedor WebView indisponível"
                webViewStatus = "Timeout nativo; consultando página"
                activeWebView.evaluateJavascript(
                    "(function(){return JSON.stringify({url:location.href,state:document.readyState,ready:window.spikeEditorReady===true,jsError:window.spikeEditorError||null,workspace:!!window.spikeWorkspace,svg:!!document.querySelector('.blocklySvg'),body:document.body?.innerText?.slice(0,160)||''})})()"
                ) { detail ->
                    editorError = "Diagnóstico nativo ($packageLabel): ${detail ?: "evaluateJavascript sem retorno"}"
                    webViewStatus = "Timeout: confira o diagnóstico abaixo"
                    android.util.Log.e("SpikeAcademyBlocks", editorError)
                }
            }
        }
    }

    Column(Modifier.fillMaxSize().background(if (isDark) Color(0xFF101827) else Color.White)) {
        Row(
            Modifier.fillMaxWidth().height(50.dp).background(panel).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = onExit) { Text("← SAIR DA LIÇÃO", color = accent, fontWeight = FontWeight.Bold) }
            Text("SPIKE PRIME · BLOCOS", color = text, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            Text(
                when {
                    ready -> "EDITOR PRONTO"
                    editorError.isNotBlank() -> "ERRO"
                    else -> "CARREGANDO"
                },
                color = when {
                    ready -> Color(0xFF20A66A)
                    editorError.isNotBlank() -> Color(0xFFE34B4B)
                    else -> Color(0xFFE8890C)
                },
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        if (!ready && editorError.isBlank()) {
            Text(
                "Preparando editor · $loadProgress%",
                modifier = Modifier.fillMaxWidth().background(panel).padding(horizontal = 12.dp, vertical = 3.dp),
                color = text.copy(alpha = 0.72f),
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }

        if (editorError.isNotBlank()) {
            Text(
                editorError,
                modifier = Modifier.fillMaxWidth().background(Color(0xFFFFE7E7)).padding(horizontal = 10.dp, vertical = 6.dp),
                color = Color(0xFF9B2525),
                fontSize = 10.sp,
                maxLines = 5
            )
        }

        // Render metrics stay in Logcat; never occupy the user's programming canvas.
        androidx.compose.ui.viewinterop.AndroidView(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            factory = { ctx ->
                object : android.webkit.WebView(ctx) {
                    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
                        super.onSizeChanged(w, h, oldw, oldh)
                        post { syncNativeViewport(this) }
                    }
                }.apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.allowFileAccess = true
                    settings.allowContentAccess = false
                    settings.allowFileAccessFromFileURLs = true
                    settings.allowUniversalAccessFromFileURLs = false
                    settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    settings.loadsImagesAutomatically = true
                    settings.blockNetworkLoads = true
                    settings.useWideViewPort = true
                    settings.loadWithOverviewMode = true
                    settings.setSupportZoom(false)
                    settings.cacheMode = android.webkit.WebSettings.LOAD_NO_CACHE
                    isVerticalScrollBarEnabled = false
                    isHorizontalScrollBarEnabled = false
                    setBackgroundColor(
                        if (isDark) android.graphics.Color.rgb(23, 29, 42)
                        else android.graphics.Color.rgb(247, 248, 250)
                    )

                    webChromeClient = object : android.webkit.WebChromeClient() {
                        // Scratch Blocks uses window.prompt() for text fields, variables and
                        // custom procedure names. Render it as a branded Android dialog instead
                        // of the generic WebView "JavaScript" prompt.
                        override fun onJsPrompt(
                            view: android.webkit.WebView,
                            url: String,
                            message: String,
                            defaultValue: String?,
                            result: android.webkit.JsPromptResult
                        ): Boolean {
                            val input = android.widget.EditText(ctx).apply {
                                setSingleLine(true)
                                setText(defaultValue.orEmpty())
                                imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_DONE
                                setPadding(24, 18, 24, 18)
                            }
                            input.setSelection(input.text.length)
                            val dialog = android.app.AlertDialog.Builder(ctx)
                                .setTitle("SPIKE Academy")
                                .setMessage(message)
                                .setView(input)
                                .setPositiveButton("OK") { _, _ ->
                                    result.confirm(input.text?.toString().orEmpty())
                                }
                                .setNegativeButton("Cancelar") { _, _ -> result.cancel() }
                                .create()
                            dialog.setOnCancelListener { result.cancel() }
                            dialog.setOnShowListener {
                                dialog.window?.setSoftInputMode(
                                    android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE
                                )
                                input.requestFocus()
                            }
                            dialog.show()
                            return true
                        }

                        override fun onProgressChanged(view: android.webkit.WebView, newProgress: Int) {
                            loadProgress = newProgress
                            if (newProgress < 100 && !ready) {
                                webViewStatus = "Carregando HTML"
                            }
                        }

                        override fun onConsoleMessage(message: android.webkit.ConsoleMessage): Boolean {
                            val detail = "${message.message()} @${message.sourceId()}:${message.lineNumber()}"
                            if (message.messageLevel() == android.webkit.ConsoleMessage.MessageLevel.ERROR) {
                                editorError = detail
                                webViewStatus = "Erro JavaScript no documento"
                                android.util.Log.e("SpikeAcademyBlocks", detail)
                            } else {
                                android.util.Log.d("SpikeAcademyBlocks", detail)
                            }
                            return true
                        }
                    }

                    webViewClient = object : android.webkit.WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: android.webkit.WebView,
                            request: android.webkit.WebResourceRequest
                        ): Boolean {
                            val url = request.url.toString()
                            val allow = url.startsWith("file:///android_asset/spike-editor/")
                            if (!allow) {
                                webViewStatus = "Navegação externa bloqueada: $url"
                                android.util.Log.w("SpikeAcademyBlocks", webViewStatus)
                            }
                            return !allow
                        }

                        override fun onPageStarted(
                            view: android.webkit.WebView,
                            url: String,
                            favicon: android.graphics.Bitmap?
                        ) {
                            ready = false
                            editorError = ""
                            webViewStatus = "HTML iniciou: $url"
                            android.util.Log.i("SpikeAcademyBlocks", webViewStatus)
                        }

                        override fun onPageCommitVisible(view: android.webkit.WebView, url: String) {
                            webViewStatus = "HTML visível; aguardando Scratch Blocks"
                            android.util.Log.i("SpikeAcademyBlocks", webViewStatus)
                        }

                        override fun onPageFinished(view: android.webkit.WebView, url: String) {
                            webViewStatus = "HTML terminou; enviando dimensões nativas"
                            android.util.Log.i("SpikeAcademyBlocks", webViewStatus)
                            syncNativeViewport(view)
                            val mode = if (isDark) "dark" else "light"
                            view.setBackgroundColor(
                                if (isDark) android.graphics.Color.rgb(23, 29, 42)
                                else android.graphics.Color.rgb(247, 248, 250)
                            )
                            view.evaluateJavascript(
                                "window.setSpikeTheme && window.setSpikeTheme('$mode')",
                                null
                            )
                            view.postDelayed({ syncNativeViewport(view) }, 250L)
                            view.postDelayed({ syncNativeViewport(view) }, 750L)
                            inspectEditor(view, 40)
                        }

                        override fun onReceivedError(
                            view: android.webkit.WebView,
                            request: android.webkit.WebResourceRequest,
                            error: android.webkit.WebResourceError
                        ) {
                            val detail = "WebView erro ${error.errorCode}: ${error.description} — ${request.url}"
                            webViewStatus = "Falha no carregamento"
                            editorError = detail
                            android.util.Log.e("SpikeAcademyBlocks", detail)
                        }

                        override fun onRenderProcessGone(
                            view: android.webkit.WebView,
                            detail: android.webkit.RenderProcessGoneDetail
                        ): Boolean {
                            ready = false
                            webViewStatus = "Processo do WebView encerrado"
                            editorError = "O processo gráfico do WebView foi encerrado. DidCrash=${detail.didCrash()}."
                            android.util.Log.e("SpikeAcademyBlocks", editorError)
                            return true
                        }
                    }

                    editor = this
                    isFocusable = true
                    isFocusableInTouchMode = true
                    val provider = android.webkit.WebView.getCurrentWebViewPackage()
                    webViewProvider = provider?.let { "${it.packageName} ${it.versionName}" } ?: "provedor não identificado"
                    webViewStatus = "WebView criado; lendo HTML do APK"
                    try {
                        val html = ctx.assets.open("spike-editor/index.html")
                            .bufferedReader(Charsets.UTF_8)
                            .use { it.readText() }
                        webViewStatus = "HTML lido (${html.length} caracteres); enviando ao WebView"
                        android.util.Log.i("SpikeAcademyBlocks", "HTML local lido: ${html.length} caracteres; $webViewProvider")
                        loadDataWithBaseURL(
                            "file:///android_asset/spike-editor/",
                            html,
                            "text/html",
                            "UTF-8",
                            null
                        )
                    } catch (error: Exception) {
                        webViewStatus = "Falha ao ler HTML dos assets"
                        editorError = "Não foi possível abrir spike-editor/index.html: ${error.message}"
                        android.util.Log.e("SpikeAcademyBlocks", editorError, error)
                    }
                }
            },
            update = { editor = it }
        )

        Row(
            Modifier.fillMaxWidth().height(62.dp).background(panel).padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    editor?.evaluateJavascript(
                        "window.validateSpikeLessonProgram ? window.validateSpikeLessonProgram() : false"
                    ) { result ->
                        if (result == "true") {
                            onVerify(true)
                        } else {
                            Toast.makeText(
                                context,
                                "A sequência ainda não está correta. Confira os blocos e a ordem.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                },
                modifier = Modifier.weight(1f).height(46.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                enabled = ready
            ) { Text("VERIFICAR", color = Color(0xFF07131C), fontWeight = FontWeight.Bold) }
            TextButton(
                onClick = {
                    editor?.evaluateJavascript("window.clearSpikeWorkspace && window.clearSpikeWorkspace()", null)
                },
                enabled = ready
            ) { Text("LIMPAR", color = text, fontWeight = FontWeight.Bold) }
        }
    }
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
        Modifier.fillMaxWidth().fillMaxHeight(),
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
