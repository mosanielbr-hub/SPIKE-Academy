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
        LessonBlock("event", "QUANDO O PROGRAMA INICIAR", "É um bloco de evento: define o ponto de entrada da execução. Sem um evento de início, a sequência não começa automaticamente.", Color(0xFFE6A800)),
        LessonBlock("speed", "DEFINIR VELOCIDADE DO MOTOR A PARA 50%", "Configura a velocidade solicitada ao motor A. A porcentagem é um parâmetro do comando; a velocidade real também depende da carga e do mecanismo.", Color(0xFF0A84D6)),
        LessonBlock("start", "INICIAR MOTOR A", "Envia o comando para o motor conectado à porta A começar a girar usando a configuração de velocidade definida.", Color(0xFF0A84D6)),
        LessonBlock("wait", "ESPERAR 2 SEGUNDOS", "Cria uma pausa de tempo. Durante a espera, o programa não avança para o próximo bloco desta sequência.", orange),
        LessonBlock("stop", "PARAR MOTOR A", "Encerra o movimento do motor A. É importante incluir uma ação de parada quando a tarefa exige que o mecanismo termine em repouso.", Color(0xFF0A84D6)),
        LessonBlock("turn", "GIRAR MOTOR A POR 360°", "Comanda uma volta completa do eixo do motor. Diferentemente de iniciar o motor continuamente, este comando define uma quantidade de rotação.", Color(0xFF0A84D6))
    )
    val expected = listOf("event", "speed", "start", "wait", "stop")
    val questions = listOf(
        LessonQuestion(
            "Qual bloco marca o início da execução de um programa?",
            listOf("Esperar 2 segundos", "Quando o programa iniciar", "Parar motor A", "Definir velocidade do motor"),
            1,
            "O bloco de evento funciona como ponto de entrada. Os comandos conectados abaixo dele são executados depois que o evento acontece."
        ),
        LessonQuestion(
            "Se o motor precisa girar usando 50% de velocidade, qual é a ordem correta entre estes dois comandos?",
            listOf("Iniciar o motor e depois definir a velocidade", "Parar o motor e depois iniciar", "Definir a velocidade e depois iniciar o motor", "Esperar e remover o motor"),
            2,
            "Primeiro configuramos o parâmetro de velocidade; depois iniciamos o motor para que ele use essa configuração."
        ),
        LessonQuestion(
            "O que acontece quando o programa encontra o bloco 'esperar 2 segundos'?",
            listOf("O programa pausa por dois segundos", "O motor muda automaticamente de porta", "Todos os blocos são apagados", "O programa reinicia do começo"),
            0,
            "O bloco de espera pausa o avanço da sequência durante o intervalo definido. Depois, o próximo comando é executado."
        ),
        LessonQuestion(
            "Um motor está conectado fisicamente à porta B do Hub. Qual motor deve ser selecionado no comando?",
            listOf("Motor A", "Motor B", "Qualquer motor, pois as portas são automáticas", "O sensor de distância"),
            1,
            "A porta selecionada no programa precisa corresponder à conexão física. Se o motor está na porta B, o comando deve controlar o motor B."
        ),
        LessonQuestion(
            "Por que a sequência deve terminar com um comando de parada?",
            listOf("Para garantir que o motor encerre a ação solicitada", "Para aumentar a velocidade do motor", "Para reiniciar o Hub", "Para trocar a porta do sensor"),
            0,
            "Iniciar um motor continuamente não significa que ele vai parar sozinho após dois segundos. O comando de parada encerra explicitamente o movimento."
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
                    Text("Programar é organizar instruções para que o robô execute uma tarefa.", color = text, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text(
                        "O Hub é o centro de controle do SPIKE Prime. Ele recebe o programa e envia comandos aos motores, além de receber informações dos sensores. No ambiente de programação em blocos, cada peça representa uma instrução ou uma estrutura que organiza outras instruções.",
                        color = muted, fontSize = 14.sp, lineHeight = 21.sp
                    )
                    blocks.take(5).forEach { block ->
                        LessonInfoBlock(block, panel, text, muted)
                    }
                    LessonNote(
                        "1. Evento de início",
                        "O bloco 'Quando o programa iniciar' indica quando a sequência deve começar. Ele não movimenta o robô sozinho: apenas dispara os comandos conectados a ele.",
                        blue, panel, text
                    )
                    LessonNote(
                        "2. Sequência e fluxo",
                        "Os comandos conectados são executados na ordem do encaixe, de cima para baixo. Trocar a posição de dois blocos pode mudar completamente o comportamento do robô.",
                        pink, panel, text
                    )
                    LessonNote(
                        "3. Portas do Hub",
                        "As portas A, B, C, D, E e F identificam onde motores e sensores são conectados. O programa precisa selecionar a mesma porta usada na montagem física.",
                        blue, panel, text
                    )
                    LessonNote(
                        "4. Comando e parâmetro",
                        "Um comando representa uma ação. Valores como 50% e 2 segundos são parâmetros que configuram essa ação. Alterar um parâmetro muda o resultado sem necessariamente trocar o tipo de comando.",
                        pink, panel, text
                    )
                    LessonNote(
                        "5. Teste e depuração",
                        "Se o robô não fizer o esperado, confira o evento de início, a ordem dos blocos, a porta escolhida e os valores configurados. Mude uma coisa por vez para descobrir a causa do erro.",
                        blue, panel, text
                    )
                    LessonNote(
                        "Ideia principal",
                        "Um programa é uma sequência organizada de instruções. O Hub executa essa sequência e transforma os comandos em ações nos componentes conectados.",
                        pink, panel, text
                    )
                }
                1 -> {
                    LessonSectionLabel("PARTE 2 · EXEMPLOS E UTILIDADES", pink)
                    Text("Do comando ao movimento: acompanhe a execução.", color = text, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text(
                        "Imagine um mecanismo de demonstração com um motor conectado à porta A. O objetivo é iniciar o motor em velocidade moderada, mantê-lo em movimento por dois segundos e pará-lo. Observe por que cada bloco está nessa posição.",
                        color = muted, fontSize = 14.sp, lineHeight = 21.sp
                    )
                    listOf(blocks[0], blocks[1], blocks[2], blocks[3], blocks[4]).forEachIndexed { index, block ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("%02d".format(index + 1), color = muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(28.dp))
                            LessonBlockTile(block, false, panel, text)
                        }
                    }
                    LessonNote(
                        "Por que esta ordem?",
                        "A velocidade é configurada antes de iniciar o motor. Depois, o programa espera dois segundos e envia o comando de parada. Se a parada vier antes do início, o motor poderá voltar a girar no comando seguinte.",
                        blue, panel, text
                    )
                    LessonNote(
                        "O que aconteceria se...",
                        "Se você retirar o bloco de parada, o motor iniciado continuamente poderá continuar girando. Se colocar a espera antes de iniciar, o programa ficará parado por dois segundos antes de movimentar o motor.",
                        pink, panel, text
                    )
                    LessonNote(
                        "Teste com segurança",
                        "Na primeira execução, mantenha o robô apoiado de forma estável e deixe rodas ou mecanismos livres de obstáculos. Confira a porta do motor e use velocidade moderada. Prenda cabelos e mantenha os dedos longe das partes móveis.",
                        Color(0xFFE8890C), panel, text
                    )
                    LessonNote(
                        "Onde isso é útil?",
                        "A mesma lógica serve para acionar uma garra, movimentar um braço, abrir uma barreira ou executar uma etapa temporizada de um mecanismo.",
                        blue, panel, text
                    )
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



private data class ProgressiveLessonQuestion(
    val prompt: String,
    val answers: List<String>,
    val correct: Int,
    val explanation: String
)

private data class ProgressiveLessonContent(
    val id: String,
    val number: String,
    val title: String,
    val subtitle: String,
    val introduction: String,
    val concepts: List<Pair<String, String>>,
    val exampleTitle: String,
    val exampleDescription: String,
    val exampleSteps: List<Pair<String, String>>,
    val questions: List<ProgressiveLessonQuestion>,
    val practiceTitle: String,
    val practiceDescription: String,
    val practiceSteps: List<String>,
    val practiceInitialOrder: List<Int>
)

private val progressiveLessons = listOf(
    ProgressiveLessonContent(
        id = "u1_l2", number = "02", title = "Motores e movimento",
        subtitle = "Controle velocidade, direção e deslocamento",
        introduction = "Os motores do SPIKE Prime transformam comandos do programa em movimento. Para controlar esse movimento com precisão, você precisa entender a porta usada, a velocidade, o sentido de rotação e como definir quando o motor deve parar.",
        concepts = listOf(
            "Portas do Hub" to "Os motores são conectados às portas identificadas por letras (A–F). O programa precisa comandar a mesma porta em que o motor está conectado.",
            "Velocidade" to "A velocidade é configurada em porcentagem. Valores maiores fazem o motor girar mais rápido; valores menores produzem um movimento mais lento. A carga mecânica também influencia o resultado real.",
            "Direção e sentido" to "O sentido de rotação determina para que lado o eixo gira. Em um robô com dois motores, a combinação dos sentidos é importante para andar em linha reta ou fazer curvas.",
            "Tempo, rotações e graus" to "Um motor pode funcionar continuamente ou executar uma quantidade definida de tempo, rotações ou graus. Use uma duração definida quando precisar de movimentos repetíveis.",
            "Parada" to "Ao terminar uma ação, escolha o comportamento de parada adequado. Não confunda parar o motor com apenas definir uma velocidade baixa."
        ),
        exampleTitle = "Movimento controlado de um mecanismo",
        exampleDescription = "Imagine uma garra simples que precisa girar meia volta, sem continuar se movendo depois da ação.",
        exampleSteps = listOf(
            "Quando o programa iniciar" to "Dispara a sequência uma vez.",
            "Definir velocidade do motor A para 30%" to "Usa uma velocidade moderada para o mecanismo.",
            "Girar o motor A por 180°" to "Executa meia volta com quantidade definida.",
            "Aguardar a conclusão do movimento" to "Evita iniciar a próxima ação antes do término.",
            "Parar o motor A" to "Encerra o movimento explicitamente."
        ),
        questions = listOf(
            ProgressiveLessonQuestion("Um motor está conectado à porta C. Qual porta deve ser selecionada no comando?", listOf("A", "B", "C", "F"), 2, "O comando deve apontar para a mesma porta física em que o motor está conectado."),
            ProgressiveLessonQuestion("O que muda ao aumentar a velocidade de 30% para 70%?", listOf("O motor tende a girar mais rápido", "O motor troca de porta", "O programa passa a repetir sozinho", "O sensor deixa de funcionar"), 0, "A porcentagem configura a velocidade solicitada ao motor. O resultado pode variar conforme a carga."),
            ProgressiveLessonQuestion("Quando você precisa de uma meia volta controlada, qual parâmetro é mais adequado?", listOf("180 graus", "10 segundos obrigatoriamente", "100% de velocidade", "Porta A–F aleatória"), 0, "180° representa meia rotação. A velocidade e a porta são configurações diferentes.")
        ),
        practiceTitle = "Programe uma rotação precisa",
        practiceDescription = "Organize os comandos para o motor A executar meia volta em velocidade moderada e finalizar a ação.",
        practiceSteps = listOf(
            "Evento: quando o programa iniciar",
            "Configurar a velocidade do motor A para 30%",
            "Girar o motor A por 180°",
            "Aguardar o movimento terminar",
            "Parar o motor A"
        ),
        practiceInitialOrder = listOf(0, 2, 1, 4, 3)
    ),
    ProgressiveLessonContent(
        id = "u1_l3", number = "03", title = "Sensores",
        subtitle = "Faça o robô perceber e responder ao ambiente",
        introduction = "Um robô autônomo precisa obter informações do ambiente. Os sensores do SPIKE Prime medem grandezas físicas e entregam valores que o programa pode consultar para tomar decisões. Sensor não é um comando de movimento: ele fornece informação para a lógica do programa.",
        concepts = listOf(
            "Sensor de cor" to "Pode detectar cores e medir a intensidade da luz refletida. A leitura depende da distância, da iluminação e da superfície. Use-o para seguir linhas ou reconhecer superfícies.",
            "Sensor de distância" to "Mede a distância até um objeto à frente. É útil para detectar obstáculos, mas a leitura pode variar conforme o formato e o material do objeto.",
            "Sensor de força" to "Detecta quando o botão é pressionado e pode medir a força aplicada. É útil para iniciar ações por interação física.",
            "Sensor de movimento do Hub" to "O Hub possui sensores internos que permitem detectar inclinação, orientação e movimento. Esses dados ajudam em projetos que precisam reconhecer a posição do robô.",
            "Leitura e decisão" to "O valor do sensor só altera o comportamento quando o programa consulta essa leitura, por exemplo em uma condição ou em um bloco de espera até que algo aconteça."
        ),
        exampleTitle = "Parar antes de bater em um obstáculo",
        exampleDescription = "O robô avança enquanto o caminho está livre. Quando o sensor de distância identifica um objeto próximo, o programa interrompe os motores.",
        exampleSteps = listOf(
            "Quando o programa iniciar" to "Inicia o controle do robô.",
            "Definir velocidade dos motores" to "Escolhe uma velocidade segura.",
            "Iniciar os motores de movimento" to "O robô começa a avançar.",
            "Esperar até a distância ser menor que 10 cm" to "O programa consulta o sensor até a condição ser verdadeira.",
            "Parar os motores" to "O robô interrompe o avanço ao detectar proximidade."
        ),
        questions = listOf(
            ProgressiveLessonQuestion("Qual sensor é mais adequado para detectar um obstáculo à frente?", listOf("Sensor de cor", "Sensor de distância", "Sensor de força", "Alto-falante do Hub"), 1, "O sensor de distância mede a separação entre o robô e um objeto."),
            ProgressiveLessonQuestion("O sensor de cor pode ser usado para seguir uma linha porque consegue:", listOf("Medir luz refletida e reconhecer cores", "Aumentar a potência do motor", "Armazenar o programa", "Medir a força no botão"), 0, "A leitura de cor ou luz refletida permite diferenciar a linha do piso."),
            ProgressiveLessonQuestion("Por que usar 'esperar até distância menor que 10 cm' em vez de apenas esperar 2 segundos?", listOf("Porque a condição depende da leitura real do ambiente", "Porque o sensor controla diretamente o motor", "Porque 2 segundos apagam a leitura", "Porque o Hub não aceita tempo"), 0, "A espera condicional acompanha o ambiente. O tempo fixo não garante que o obstáculo esteja naquela distância.")
        ),
        practiceTitle = "Crie uma proteção contra obstáculos",
        practiceDescription = "Organize a sequência para o robô avançar e parar quando o objeto estiver a menos de 10 cm.",
        practiceSteps = listOf(
            "Quando o programa iniciar",
            "Definir velocidade dos motores em 35%",
            "Iniciar os motores para avançar",
            "Esperar até o sensor de distância indicar menos de 10 cm",
            "Parar os motores"
        ),
        practiceInitialOrder = listOf(0, 2, 1, 4, 3)
    ),
    ProgressiveLessonContent(
        id = "u1_l4", number = "04", title = "Estruturas de controle",
        subtitle = "Use condições e repetições para criar comportamento",
        introduction = "Até aqui, os programas executaram comandos em sequência. Estruturas de controle mudam esse fluxo: condições escolhem caminhos diferentes e repetições executam instruções várias vezes. Elas são essenciais para que o robô reaja ao que acontece durante a execução.",
        concepts = listOf(
            "Se (if)" to "Executa os comandos internos somente quando uma condição é verdadeira. Exemplo: se o sensor detectar preto, corrigir a direção.",
            "Se / senão (if / else)" to "Escolhe entre dois caminhos. Se a condição for verdadeira executa um bloco; caso contrário, executa o caminho alternativo.",
            "Repetir N vezes" to "Executa o conteúdo interno uma quantidade definida de vezes. É indicado quando você sabe quantas repetições deseja.",
            "Para sempre" to "Mantém os comandos internos em execução contínua enquanto o programa estiver ativo. É comum em robôs que precisam monitorar sensores constantemente.",
            "Esperar até" to "Pausa o fluxo até uma condição se tornar verdadeira. Diferentemente de uma espera por segundos, depende de uma leitura ou evento."
        ),
        exampleTitle = "Reagir à cor do piso",
        exampleDescription = "O robô verifica continuamente o sensor de cor. Ao encontrar a linha escura, executa uma correção; caso contrário, continua avançando.",
        exampleSteps = listOf(
            "Quando o programa iniciar" to "Inicia o algoritmo.",
            "Para sempre" to "Mantém a verificação ativa.",
            "Se o sensor de cor detectar preto" to "Avalia a leitura atual do sensor.",
            "Corrigir a direção para acompanhar a linha" to "Executa a ação quando a condição é verdadeira.",
            "Senão: continuar avançando" to "Executa o caminho alternativo quando a condição é falsa."
        ),
        questions = listOf(
            ProgressiveLessonQuestion("Qual estrutura mantém a verificação do sensor acontecendo continuamente?", listOf("Repetir 3 vezes", "Para sempre", "Esperar 2 segundos", "Parar motor"), 1, "O laço para sempre repete os comandos internos continuamente até a execução ser interrompida."),
            ProgressiveLessonQuestion("O que acontece no bloco 'se / senão' quando a condição é falsa?", listOf("O programa sempre reinicia", "O caminho do 'senão' é executado", "O Hub desliga", "O bloco é ignorado junto com o restante do programa"), 1, "O 'senão' define o caminho alternativo para quando a condição não é verdadeira."),
            ProgressiveLessonQuestion("Quando você sabe que uma ação deve acontecer exatamente cinco vezes, qual estrutura é mais adequada?", listOf("Para sempre", "Se", "Repetir 5 vezes", "Esperar até"), 2, "Repetir N vezes executa o conteúdo interno a quantidade definida.")
        ),
        practiceTitle = "Monte uma decisão com repetição",
        practiceDescription = "Organize a lógica para verificar continuamente a cor do piso e escolher uma ação conforme a leitura.",
        practiceSteps = listOf(
            "Quando o programa iniciar",
            "Entrar no laço 'para sempre'",
            "Verificar se o sensor de cor detecta preto",
            "Se verdadeiro: corrigir a direção",
            "Senão: continuar avançando"
        ),
        practiceInitialOrder = listOf(0, 2, 1, 4, 3)
    ),
    ProgressiveLessonContent(
        id = "u1_l5", number = "05", title = "Dados e organização",
        subtitle = "Use variáveis, operadores e funções",
        introduction = "Programas maiores ficam difíceis de manter quando toda informação e toda ação ficam repetidas em vários lugares. Variáveis guardam valores, operadores calculam ou comparam informações e funções (meus blocos) agrupam comandos que podem ser reutilizados.",
        concepts = listOf(
            "Variáveis" to "Uma variável guarda um dado que pode mudar durante o programa, como pontuação, número de voltas ou velocidade desejada. Dê nomes que indiquem o que o valor representa.",
            "Definir e alterar" to "Definir uma variável substitui seu valor atual. Alterar uma variável soma ou subtrai uma quantidade do valor que ela já possui.",
            "Operadores matemáticos" to "Adição, subtração, multiplicação e divisão permitem calcular novos valores. Por exemplo, somar 1 ao contador a cada volta concluída.",
            "Operadores de comparação e lógica" to "Comparações como igual, maior que e menor que produzem verdadeiro ou falso. Operadores E e OU combinam condições para decisões mais específicas.",
            "Meus Blocos (funções)" to "Permitem criar um conjunto nomeado de comandos e chamá-lo em diferentes partes do programa. Use funções para evitar repetir sequências e separar tarefas."
        ),
        exampleTitle = "Contar três voltas",
        exampleDescription = "O programa mantém um contador. A cada volta, soma 1. Quando o contador chega a 3, a condição é verdadeira e o robô encerra a atividade.",
        exampleSteps = listOf(
            "Definir variável voltas = 0" to "Inicializa o contador antes da repetição.",
            "Repetir até voltas = 3" to "A condição determina quando a repetição deve terminar.",
            "Executar uma volta do percurso" to "Realiza a tarefa que será contada.",
            "Alterar voltas por 1" to "Atualiza o valor armazenado na variável.",
            "Chamar o bloco 'parar robô'" to "Uma função agrupa os comandos de encerramento e pode ser reutilizada."
        ),
        questions = listOf(
            ProgressiveLessonQuestion("Qual é a finalidade de uma variável chamada 'voltas'?", listOf("Guardar a quantidade de voltas concluídas", "Ligar diretamente o motor", "Detectar a cor do piso", "Substituir o Hub"), 0, "A variável armazena um valor que pode ser consultado e atualizado durante o programa."),
            ProgressiveLessonQuestion("Qual comando aumenta um contador que atualmente vale 2 em mais 1?", listOf("Definir contador para 1", "Alterar contador por 1", "Apagar contador", "Comparar contador com 1"), 1, "Alterar por 1 soma uma unidade ao valor atual. O contador passa de 2 para 3."),
            ProgressiveLessonQuestion("Por que criar um bloco próprio chamado 'parar robô'?", listOf("Para reutilizar uma sequência de comandos sem repeti-la manualmente", "Para aumentar a memória do Hub", "Para transformar variável em sensor", "Para impedir o uso de condições"), 0, "Meus Blocos agrupam comandos em uma função reutilizável e deixam o programa mais organizado.")
        ),
        practiceTitle = "Conte voltas e finalize a missão",
        practiceDescription = "Organize os comandos para iniciar um contador, executar três voltas, atualizar o valor e encerrar usando uma função.",
        practiceSteps = listOf(
            "Definir variável voltas = 0",
            "Repetir até voltas = 3",
            "Executar uma volta do percurso",
            "Alterar voltas por 1",
            "Chamar o bloco próprio 'parar robô'"
        ),
        practiceInitialOrder = listOf(0, 2, 1, 4, 3)
    )
)

@Composable
fun ProgressiveSpikeLesson(
    lessonNumber: Int,
    isDark: Boolean,
    userName: String,
    alreadyCompleted: Boolean,
    onBack: () -> Unit,
    onCompleted: () -> Unit
) {
    val lesson = progressiveLessons.firstOrNull { it.number.toInt() == lessonNumber } ?: return
    val bg = if (isDark) Color(0xFF101827) else Color.White
    val panel = if (isDark) Color(0xFF192438) else Color(0xFFF1F7FB)
    val text = if (isDark) Color(0xFFF4F7FC) else Color(0xFF172B45)
    val muted = if (isDark) Color(0xFFAAB8CC) else Color(0xFF65758B)
    val accent = if (isDark) Color(0xFF42D7E8) else Color(0xFF159CC7)
    val pink = if (isDark) Color(0xFFA855F7) else Color(0xFFE5008A)
    val green = Color(0xFF20A66A)
    val red = Color(0xFFE34B4B)
    val ctx = LocalContext.current
    val prefs = remember(lesson.id) { ctx.getSharedPreferences("spike_academy_lesson_progress", Context.MODE_PRIVATE) }
    var stage by remember(lesson.id) {
        mutableStateOf(if (alreadyCompleted) 4 else prefs.getInt("${lesson.id}_stage", 0).coerceIn(0, 4))
    }
    var questionIndex by remember(lesson.id) {
        mutableStateOf(prefs.getInt("${lesson.id}_question", 0).coerceIn(0, lesson.questions.lastIndex))
    }
    var selectedAnswer by remember(lesson.id) { mutableStateOf<Int?>(null) }
    var answerChecked by remember(lesson.id) { mutableStateOf(false) }
    var practiceChecked by remember(lesson.id) { mutableStateOf(false) }
    var practicePassed by remember(lesson.id) { mutableStateOf(false) }
    var practiceOrder by remember(lesson.id) {
        mutableStateOf(lesson.practiceInitialOrder.toList())
    }
    var practiceMessage by remember(lesson.id) { mutableStateOf("") }

    SideEffect {
        prefs.edit()
            .putInt("${lesson.id}_stage", stage)
            .putInt("${lesson.id}_question", questionIndex)
            .apply()
    }
    val correctAnswer = selectedAnswer == lesson.questions[questionIndex].correct
    val correctOrder = practiceOrder == lesson.practiceSteps.indices.toList()

    Column(Modifier.fillMaxSize().background(bg)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack) { Text("← VOLTAR", color = accent, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.weight(1f))
                Text("LIÇÃO ${lesson.number}", color = muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Text(lesson.title, color = text, fontSize = 25.sp, fontWeight = FontWeight.Black)
            Text(lesson.subtitle, color = muted, fontSize = 13.sp)
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { (stage + 1) / 5f },
                modifier = Modifier.fillMaxWidth().height(6.dp),
                color = pink,
                trackColor = panel
            )
            Spacer(Modifier.height(7.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("Entender", "Exemplo", "Quiz", "Praticar", "Concluída").forEachIndexed { index, label ->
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
                    LessonSectionLabel("PARTE 1 · CONCEITOS", pink)
                    Text(lesson.introduction, color = muted, fontSize = 14.sp, lineHeight = 22.sp)
                    lesson.concepts.forEachIndexed { index, item ->
                        LessonNote("${index + 1}. ${item.first}", item.second, accent, panel, text)
                    }
                    LessonNote("Antes de avançar", "Leia os conceitos e pense em como eles aparecem em um robô real. Na próxima etapa você verá uma sequência completa aplicada a uma situação.", pink, panel, text)
                }
                1 -> {
                    LessonSectionLabel("PARTE 2 · EXEMPLO APLICADO", pink)
                    Text(lesson.exampleTitle, color = text, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text(lesson.exampleDescription, color = muted, fontSize = 14.sp, lineHeight = 21.sp)
                    lesson.exampleSteps.forEachIndexed { index, step ->
                        Card(colors = CardDefaults.cardColors(containerColor = panel)) {
                            Column(Modifier.fillMaxWidth().padding(13.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("%02d".format(index + 1), color = pink, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                    Spacer(Modifier.width(9.dp))
                                    Text(step.first, color = text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.height(5.dp))
                                Text(step.second, color = muted, fontSize = 12.sp, lineHeight = 18.sp)
                            }
                        }
                    }
                    LessonNote("Observe a lógica", "A ordem dos comandos importa. Identifique quais blocos iniciam a execução, quais consultam ou alteram algo e qual comando encerra a ação.", accent, panel, text)
                }
                2 -> {
                    val q = lesson.questions[questionIndex]
                    LessonSectionLabel("PARTE 3 · VERIFIQUE O APRENDIZADO", pink)
                    Text("Quiz da lição", color = text, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Responda às três perguntas. É necessário acertar cada uma para avançar.", color = muted, fontSize = 13.sp)
                    Card(colors = CardDefaults.cardColors(containerColor = panel)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp)) {
                            Text("PERGUNTA ${questionIndex + 1} DE ${lesson.questions.size}", color = pink, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(8.dp))
                            Text(q.prompt, color = text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            q.answers.forEachIndexed { index, answer ->
                                Row(
                                    Modifier.fillMaxWidth().clickable(enabled = !answerChecked) { selectedAnswer = index }.padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(selected = selectedAnswer == index, onClick = { if (!answerChecked) selectedAnswer = index }, enabled = !answerChecked)
                                    Text(answer, color = text, fontSize = 13.sp, lineHeight = 18.sp)
                                }
                            }
                            if (answerChecked) {
                                Text(if (correctAnswer) "Resposta correta!" else "Não é essa ainda. Revise e tente novamente.", color = if (correctAnswer) green else red, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(q.explanation, color = muted, fontSize = 12.sp, lineHeight = 18.sp)
                            }
                            Spacer(Modifier.height(8.dp))
                            if (!answerChecked) {
                                Button(onClick = { if (selectedAnswer != null) answerChecked = true }, enabled = selectedAnswer != null, colors = ButtonDefaults.buttonColors(containerColor = accent)) {
                                    Text("CONFERIR RESPOSTA")
                                }
                            } else if (correctAnswer) {
                                Button(onClick = {
                                    if (questionIndex == lesson.questions.lastIndex) {
                                        stage = 3
                                        selectedAnswer = null
                                        answerChecked = false
                                    } else {
                                        questionIndex += 1
                                        selectedAnswer = null
                                        answerChecked = false
                                    }
                                }, colors = ButtonDefaults.buttonColors(containerColor = accent)) {
                                    Text(if (questionIndex == lesson.questions.lastIndex) "IR PARA A PRÁTICA" else "PRÓXIMA PERGUNTA")
                                }
                            } else {
                                TextButton(onClick = { selectedAnswer = null; answerChecked = false }) { Text("TENTAR NOVAMENTE", color = pink) }
                            }
                        }
                    }
                }
                3 -> {
                    LessonSectionLabel("PARTE 4 · ATIVIDADE PRÁTICA", pink)
                    Text(lesson.practiceTitle, color = text, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text(lesson.practiceDescription, color = muted, fontSize = 13.sp, lineHeight = 20.sp)
                    Text("Use as setas para reorganizar os blocos. Depois confira a sequência.", color = muted, fontSize = 12.sp)
                    practiceOrder.forEachIndexed { position, stepIndex ->
                        Card(colors = CardDefaults.cardColors(containerColor = if (practiceChecked && !correctOrder) panel else panel)) {
                            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("%02d".format(position + 1), color = pink, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                                Spacer(Modifier.width(10.dp))
                                Text(lesson.practiceSteps[stepIndex], color = text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    TextButton(
                                        onClick = {
                                            if (position > 0) {
                                                val mutable = practiceOrder.toMutableList()
                                                val temp = mutable[position - 1]
                                                mutable[position - 1] = mutable[position]
                                                mutable[position] = temp
                                                practiceOrder = mutable
                                                practiceChecked = false
                                                practiceMessage = ""
                                            }
                                        },
                                        enabled = position > 0
                                    ) { Text("↑", color = accent) }
                                    TextButton(
                                        onClick = {
                                            if (position < practiceOrder.lastIndex) {
                                                val mutable = practiceOrder.toMutableList()
                                                val temp = mutable[position + 1]
                                                mutable[position + 1] = mutable[position]
                                                mutable[position] = temp
                                                practiceOrder = mutable
                                                practiceChecked = false
                                                practiceMessage = ""
                                            }
                                        },
                                        enabled = position < practiceOrder.lastIndex
                                    ) { Text("↓", color = accent) }
                                }
                            }
                        }
                    }
                    Button(onClick = {
                        practiceChecked = true
                        if (correctOrder) {
                            practicePassed = true
                            practiceMessage = "Sequência correta. Você organizou os comandos e aplicou os conceitos da lição."
                        } else {
                            practicePassed = false
                            practiceMessage = "Ainda há comandos fora de ordem. Revise o exemplo e use as setas para ajustar a sequência."
                        }
                    }, colors = ButtonDefaults.buttonColors(containerColor = accent)) { Text("CONFERIR SEQUÊNCIA") }
                    if (practiceChecked) {
                        LessonNote(if (correctOrder) "Muito bem!" else "Revise a sequência", practiceMessage, if (correctOrder) green else red, panel, text)
                    }
                    if (practicePassed && correctOrder) {
                        Button(onClick = {
                            stage = 4
                            onCompleted()
                        }, colors = ButtonDefaults.buttonColors(containerColor = green)) {
                            Text("CONCLUIR LIÇÃO")
                        }
                    }
                }
                4 -> {
                    Spacer(Modifier.height(20.dp))
                    Box(Modifier.fillMaxWidth().background(panel, RoundedCornerShape(22.dp)).padding(24.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(Modifier.size(64.dp).background(green, RoundedCornerShape(50)), contentAlignment = Alignment.Center) {
                                Text("✓", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Black)
                            }
                            Text("Lição concluída!", color = text, fontSize = 23.sp, fontWeight = FontWeight.Black)
                            Text(
                                if (userName.isBlank()) "Você concluiu esta etapa. Continue praticando para consolidar o aprendizado."
                                else "Excelente trabalho, ${userName}! Você concluiu esta etapa da trilha SPIKE Prime.",
                                color = muted, fontSize = 14.sp, lineHeight = 21.sp
                            )
                            Text("Você está pronto para avançar para a próxima lição.", color = text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Button(onClick = onBack, colors = ButtonDefaults.buttonColors(containerColor = accent)) { Text("VOLTAR À TRILHA") }
                            TextButton(onClick = {
                                stage = 0
                                questionIndex = 0
                                selectedAnswer = null
                                answerChecked = false
                                practiceChecked = false
                                practicePassed = false
                                practiceOrder = lesson.practiceInitialOrder.toList()
                                practiceMessage = ""
                            }) { Text("REVER LIÇÃO", color = pink) }
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
        if (stage < 4) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (stage > 0 && stage != 2) {
                    TextButton(onClick = { stage -= 1 }) { Text("VOLTAR ETAPA", color = muted) }
                }
                Spacer(Modifier.weight(1f))
                if (stage == 0 || stage == 1) {
                    Button(onClick = { stage += 1 }, colors = ButtonDefaults.buttonColors(containerColor = accent)) {
                        Text(if (stage == 0) "VER EXEMPLO" else "FAZER QUIZ")
                    }
                }
            }
        }
    }
}
