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
import androidx.compose.runtime.mutableIntStateOf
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
private fun ModuleRetryScreen(
    isDark: Boolean,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    val background = if (isDark) Color(0xFF101827) else Color.White
    val text = if (isDark) Color.White else Color(0xFF202020)
    val muted = if (isDark) Color(0xFFE0E0E0) else Color(0xFF505050)
    val accent = if (isDark) Color(0xFFA855F7) else Color(0xFF159CC7)
    Column(Modifier.fillMaxSize().background(background).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("TENTATIVAS ESGOTADAS", color = Color(0xFFE34B4B), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(14.dp))
        Text("Vamos revisar este módulo?", color = text, fontSize = 23.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(10.dp))
        Text("Você errou as três tentativas da atividade prática. Para continuar, será necessário refazer o módulo desde o início.", color = muted, fontSize = 14.sp, lineHeight = 21.sp)
        Spacer(Modifier.height(24.dp))
        Button(onClick = onRetry, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = accent)) { Text("REFAZER MÓDULO COMPLETO", color = Color.White, fontWeight = FontWeight.Bold) }
        TextButton(onClick = onBack) { Text("VOLTAR À TRILHA", color = muted) }
    }
}

@Composable
fun FirstBlocksLesson(
    isDark: Boolean,
    userName: String,
    alreadyCompleted: Boolean,
    onBack: () -> Unit,
    onContinueNext: () -> Unit,
    onCompleted: () -> Unit
) {
    val bg = if (isDark) Color(0xFF101827) else Color(0xFFFFFFFF)
    val panel = if (isDark) Color(0xFF192438) else Color(0xFFF1F7FB)
    val text = if (isDark) Color.White else Color.Black
    val muted = if (isDark) Color(0xFFE0E0E0) else Color(0xFF303030)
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
            if (alreadyCompleted) 6
            else lessonProgress.getInt("first_blocks_stage", 0).coerceIn(0, 7)
        )
    }
    var maxStageSeen by remember {
        mutableIntStateOf(maxOf(stage, lessonProgress.getInt("first_blocks_max_stage", stage)).coerceIn(0, 6))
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
    val firstTfAnswers = remember { androidx.compose.runtime.mutableStateMapOf<Int, Boolean>() }
    var firstTfSelectedAnswer by remember { mutableStateOf<Boolean?>(null) }
    var firstTfAnswerChecked by remember { mutableStateOf(false) }
    var showFirstHint by remember { mutableStateOf(false) }
    var firstHintUsed by remember { mutableStateOf(lessonProgress.getBoolean("first_blocks_hint_used", false)) }
    val firstHintText = when (stage) {
        0 -> "Observe a função de cada bloco: evento inicia o programa; os demais executam em sequência."
        1 -> "A velocidade precisa ser configurada antes de iniciar o motor. A espera não substitui o comando de parada."
        2 -> "Leia com atenção o que cada comando faz. Lembre-se de conferir a porta física do motor."
        3 -> "O evento fica primeiro. Configure a velocidade antes de iniciar; espere somente depois que o motor começou e finalize parando."
        4 -> "Confira o efeito de cada bloco: esperar apenas pausa a sequência; parar é o que encerra o movimento contínuo."
        else -> "Na missão, use o bloco de rotação angular do motor A, informe 180° e conecte a parada logo depois."
    }
    val placedBlocks = remember { mutableStateListOf("event", "start", "wait", "stop", "speed") }
    var firstLessonSelectedPosition by remember { mutableStateOf<Int?>(null) }
    SideEffect {
        if (stage > maxStageSeen && stage <= 6) maxStageSeen = stage
        lessonProgress.edit()
            .putInt("first_blocks_stage", stage)
            .putInt("first_blocks_max_stage", maxStageSeen.coerceAtLeast(stage).coerceAtMost(6))
            .putInt("first_blocks_question", questionIndex)
            .putInt("first_blocks_selected_answer", selectedAnswer ?: -1)
            .putBoolean("first_blocks_answer_checked", answerChecked)
            .putBoolean("first_blocks_quiz_passed", quizPassed)
            .apply()
    }
    val currentQuestion = questions[questionIndex]
    val correctNow = placedBlocks.size == expected.size && placedBlocks.indices.all { placedBlocks[it] == expected[it] }

    if (showFirstHint) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showFirstHint = false },
            title = { Text("Dica da atividade") },
            text = { Text(firstHintText) },
            confirmButton = { TextButton(onClick = { showFirstHint = false }) { Text("ENTENDI") } }
        )
    }

    if (stage == 7) {
        ModuleRetryScreen(
            isDark = isDark,
            onRetry = {
                lessonProgress.edit()
                    .remove("first_blocks_stage")
                    .remove("first_blocks_question")
                    .remove("first_blocks_selected_answer")
                    .remove("first_blocks_answer_checked")
                    .remove("first_blocks_quiz_passed")
                    .remove("first_blocks_hint_used")
                    .apply()
                stage = 0
                questionIndex = 0
                selectedAnswer = null
                answerChecked = false
                quizPassed = false
                practiceChecked = false
                practicePassed = false
                practiceMessage = ""
                firstHintUsed = false
                firstTfAnswers.clear()
                firstTfSelectedAnswer = null
                firstTfAnswerChecked = false
                placedBlocks.clear()
                placedBlocks.addAll(listOf("event", "start", "wait", "stop", "speed"))
                firstLessonSelectedPosition = null
            },
            onBack = onBack
        )
    } else if (stage == 5) {
        SpikeEditorWorkspace(
            isDark = isDark,
            objective = "Missão inédita: ao iniciar, gire o motor A exatamente 180° e encerre o movimento. Use o comando de rotação por ângulo e finalize com a parada do motor.",
            hintText = "Monte a sequência com o evento de início, o comando para girar o motor A até 180° e, logo abaixo, o comando para parar o motor A. Confira se o motor está conectado à porta A.",
            validationProfile = "first_mission",
            onExit = onBack,
            onAttemptsExhausted = { stage = 7 },
            onVerify = { correct ->
                if (correct) {
                    stage = 6
                    lessonProgress.edit().putInt("first_blocks_stage", 6).apply()
                    onCompleted()
                } else {
                    Toast.makeText(
                        lessonContext,
                        "A missão da Lição 01 é girar o motor A por 180° e pará-lo.",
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
                TextButton(onClick = { if (!firstHintUsed) { firstHintUsed = true; lessonProgress.edit().putBoolean("first_blocks_hint_used", true).apply(); showFirstHint = true } }, enabled = !firstHintUsed) { Text(if (firstHintUsed) "💡" else "💡 DICA", color = if (firstHintUsed) muted else pink, fontWeight = FontWeight.Bold) }
                Text("LIÇÃO 01", color = muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Text("Primeiros passos", color = text, fontSize = 25.sp, fontWeight = FontWeight.Black)
            Text("Blocos, eventos e sequência de comandos", color = muted, fontSize = 13.sp)
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { (stage + 1) / 7f },
                modifier = Modifier.fillMaxWidth().height(6.dp),
                color = pink,
                trackColor = panel
            )

        }

        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (stage) {
                0 -> {
                    LessonSectionLabel("IDEIA-CHAVE", pink)
                    Text("Um programa é uma sequência de blocos.", color = text, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                    Text("O evento inicia. Os comandos conectados executam na ordem, de cima para baixo.", color = muted, fontSize = 14.sp, lineHeight = 20.sp)
                    blocks.forEach { block -> LessonInfoBlock(block, panel, text, muted) }
                    LessonNote("Lembre-se", "A porta escolhida no bloco deve ser a mesma do motor conectado ao Hub.", blue, panel, text)
                    Text("Agora veja os blocos trabalhando juntos.", color = pink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                1 -> {
                    LessonSectionLabel("VEJA O PROGRAMA", pink)
                    Text("Faça o motor girar e depois parar.", color = text, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    listOf(blocks[0], blocks[1], blocks[2], blocks[3], blocks[4]).forEachIndexed { index, block ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("%02d".format(index + 1), color = muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(28.dp))
                            ScratchBlockPreview(firstLessonPreviewType(block.id), Modifier.weight(1f).height(52.dp))
                        }
                    }
                    LessonNote("Por que nessa ordem?", "Configure a velocidade, inicie o motor, espere dois segundos e só então pare.", blue, panel, text)
                    LessonNote("Segurança", "Teste com o robô estável, mecanismo livre e velocidade moderada.", Color(0xFFE8890C), panel, text)
                }
                2 -> {
                    LessonSectionLabel("PARTE 3 · TESTE SEU ENTENDIMENTO", pink)
                    Text("Quiz rápido", color = text, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Responda a todas as perguntas. Você precisa acertar cada uma para liberar a atividade prática.", color = muted, fontSize = 13.sp)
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
                    Text("Organize os blocos na ordem correta", color = text, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Os cinco blocos já estão prontos, mas embaralhados. Toque em um bloco e depois em outro para trocar suas posições.", color = muted, fontSize = 13.sp, lineHeight = 19.sp)
                    placedBlocks.forEachIndexed { position, blockId ->
                        val block = blocks.first { it.id == blockId }
                        val selected = firstLessonSelectedPosition == position
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable {
                                val previous = firstLessonSelectedPosition
                                if (previous == null) firstLessonSelectedPosition = position
                                else if (previous == position) firstLessonSelectedPosition = null
                                else {
                                    val temporary = placedBlocks[previous]
                                    placedBlocks[previous] = placedBlocks[position]
                                    placedBlocks[position] = temporary
                                    firstLessonSelectedPosition = null
                                    practiceChecked = false
                                    practicePassed = false
                                    practiceMessage = ""
                                }
                            },
                            colors = CardDefaults.cardColors(containerColor = if (selected) blue.copy(alpha = 0.22f) else panel),
                            border = androidx.compose.foundation.BorderStroke(if (selected) 2.dp else 1.dp, if (selected) blue else panel)
                        ) {
                            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(30.dp).background(if (selected) blue else pink.copy(alpha = 0.16f), RoundedCornerShape(9.dp)), contentAlignment = Alignment.Center) {
                                    Text("${position + 1}", color = if (selected) Color.White else pink, fontWeight = FontWeight.ExtraBold)
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(block.label, color = text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                Text(if (selected) "SELECIONADO" else "↕", color = if (selected) blue else muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = {
                            placedBlocks.clear()
                            placedBlocks.addAll(listOf("event", "start", "wait", "stop", "speed"))
                            firstLessonSelectedPosition = null
                            practiceChecked = false
                            practicePassed = false
                            practiceMessage = ""
                        }) { Text("REINICIAR ORDEM", color = blue) }
                        Text("${placedBlocks.size} blocos", color = muted, fontSize = 11.sp)
                    }
                    if (correctNow) {
                        LessonNote("Sequência correta!", "Agora você pode continuar para a próxima atividade.", green, panel, text)
                        Button(onClick = { practiceChecked = true; practicePassed = true; stage = 4; lessonProgress.edit().putInt("first_blocks_stage", 4).apply() }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = green)) { Text("CONTINUAR") }
                    }
                    if (practiceChecked && !correctNow && !practicePassed) {
                        LessonNote("Confira os encaixes", practiceMessage, red, panel, text)
                    }
                    if (practicePassed) {
                        LessonNote("Missão concluída!", if (userName.isBlank()) "Você montou o programa corretamente. Excelente trabalho!" else "Muito bem, ${userName}! Você montou seu primeiro programa corretamente.", green, panel, text)
                        Button(onClick = {
                            stage = 4
                            lessonProgress.edit().putInt("first_blocks_stage", 4).apply()
                        }, colors = ButtonDefaults.buttonColors(containerColor = green)) {
                            Text("CONTINUAR")
                        }
                    }
                }
                4 -> {
                    LessonSectionLabel("PARTE 5 · VERDADEIRO OU FALSO", pink)
                    Text("Confira o que você aprendeu", color = text, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    val statements = listOf(
                        "A porta selecionada no programa deve corresponder à porta física do motor." to true,
                        "O bloco esperar encerra automaticamente o motor." to false,
                        "O comando de parada encerra o movimento contínuo." to true,
                        "Uma volta completa do eixo corresponde a 360°." to true,
                        "Definir a velocidade depois de iniciar o motor garante que o comando anterior use o novo valor." to false
                    )

                    val tfExplanations = listOf(
                        "O programa precisa selecionar a mesma porta indicada no Hub. Se o motor está na porta B, escolha o motor B no bloco.",
                        "Esperar pausa a sequência, mas não envia um comando para desligar o motor. Para encerrar o movimento, use um bloco de parada.",
                        "O bloco de parada envia o comando para encerrar o movimento contínuo do motor.",
                        "Uma volta completa equivale a 360 graus. Meia volta equivale a 180 graus.",
                        "A velocidade deve ser configurada antes de iniciar o motor para que o comando de início use esse valor."
                    )
                    val tfIndex = firstTfAnswers.size.coerceAtMost(statements.lastIndex)
                    val tfCorrect = firstTfSelectedAnswer == statements[tfIndex].second
                    Card(colors = CardDefaults.cardColors(containerColor = panel)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("PERGUNTA ${tfIndex + 1} DE ${statements.size}", color = pink, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                            Text(statements[tfIndex].first, color = text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(onClick = { if (!firstTfAnswerChecked) firstTfSelectedAnswer = true }, modifier = Modifier.weight(1f), enabled = !firstTfAnswerChecked, colors = ButtonDefaults.buttonColors(containerColor = if (firstTfSelectedAnswer == true) blue else panel)) { Text("VERDADEIRO", color = if (firstTfSelectedAnswer == true) Color.White else text) }
                                Button(onClick = { if (!firstTfAnswerChecked) firstTfSelectedAnswer = false }, modifier = Modifier.weight(1f), enabled = !firstTfAnswerChecked, colors = ButtonDefaults.buttonColors(containerColor = if (firstTfSelectedAnswer == false) blue else panel)) { Text("FALSO", color = if (firstTfSelectedAnswer == false) Color.White else text) }
                            }
                            if (firstTfAnswerChecked) {
                                Text(if (tfCorrect) "Você acertou!" else "Você errou. A resposta correta é ${if (statements[tfIndex].second) "VERDADEIRO" else "FALSO"}.", color = if (tfCorrect) green else red, fontWeight = FontWeight.Bold)
                                Text(tfExplanations[tfIndex], color = muted, fontSize = 13.sp, lineHeight = 19.sp)
                            }
                            if (!firstTfAnswerChecked) {
                                Button(onClick = { if (firstTfSelectedAnswer != null) firstTfAnswerChecked = true }, enabled = firstTfSelectedAnswer != null, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = blue)) { Text("CONFERIR RESPOSTA") }
                            } else {
                                Button(onClick = {
                                    firstTfAnswers[tfIndex] = firstTfSelectedAnswer ?: false
                                    firstTfSelectedAnswer = null
                                    firstTfAnswerChecked = false
                                    if (tfIndex == statements.lastIndex) stage = 5
                                }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = blue)) {
                                    Text(if (tfIndex == statements.lastIndex) "ABRIR PROGRAMAÇÃO" else "PRÓXIMA PERGUNTA")
                                }
                            }
                        }
                    }
                    if (firstTfAnswers.size == statements.size) LessonNote("Etapa concluída", "Você respondeu às cinco afirmações e recebeu o feedback de cada resposta.", green, panel, text)
                }
                6 -> {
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
                            Button(onClick = onContinueNext, colors = ButtonDefaults.buttonColors(containerColor = blue)) {
                                Text("CONTINUAR PARA A PRÓXIMA LIÇÃO  →")
                            }
                        }
                    }
                }
            }
        }
        if (stage != 5 && stage != 7) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = { if (stage > 0) stage -= 1 }, enabled = stage > 0) {
                    Text("← PARTE ANTERIOR", color = if (stage > 0) blue else muted)
                }
                TextButton(onClick = { if (stage < maxStageSeen) stage += 1 }, enabled = stage < maxStageSeen) {
                    Text("REVER PRÓXIMA PARTE →", color = if (stage < maxStageSeen) blue else muted)
                }
            }
        }
        if (stage < 3 || stage == 4) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp), horizontalArrangement = Arrangement.End) {
                Button(
                    onClick = {
                        if (stage == 2 && quizPassed) stage = 3
                        else if (stage == 4) stage = 5
                        else if (stage < 2) stage += 1
                    },
                    enabled = (stage != 2 || quizPassed) && (stage != 4 || (firstTfAnswers.size == 5 && !firstTfAnswerChecked)),
                    colors = ButtonDefaults.buttonColors(containerColor = blue)
                ) { Text(if (stage == 4) "ABRIR PROGRAMAÇÃO  →" else "CONTINUAR  →") }
            }
        }
    }
    }
}

@Composable
private fun SpikeEditorWorkspace(
    isDark: Boolean,
    objective: String,
    hintText: String,
    validationProfile: String = "lesson1",
    onExit: () -> Unit,
    onVerify: (Boolean) -> Unit,
    onAttemptsExhausted: () -> Unit = {}
) {
    val context = LocalContext.current
    val editorActivity = context as? Activity
    val previousOrientation = remember(editorActivity) { editorActivity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED }
    SideEffect { editorActivity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE }
    DisposableEffect(editorActivity) {
        onDispose { editorActivity?.requestedOrientation = previousOrientation }
    }
    val accent = if (isDark) Color(0xFF42D7E8) else Color(0xFF159CC7)
    val text = if (isDark) Color.White else Color.Black
    val panel = if (isDark) Color(0xFF192438) else Color(0xFFF1F7FB)
    var editor by remember { mutableStateOf<android.webkit.WebView?>(null) }
    var ready by remember { mutableStateOf(false) }
    var editorError by remember { mutableStateOf("") }
    var webViewStatus by remember { mutableStateOf("Aguardando criação do WebView") }
    var loadProgress by remember { mutableStateOf(0) }
    var webViewProvider by remember { mutableStateOf("consultando provedor") }
    var renderDetails by remember { mutableStateOf("") }
    var verificationAttempts by remember { mutableStateOf(0) }
    var showProgrammingHint by remember { mutableStateOf(false) }
    val attemptsRemaining = 3 - verificationAttempts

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

    if (showProgrammingHint) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showProgrammingHint = false },
            title = { Text("Dica da programação") },
            text = { Text(hintText) },
            confirmButton = {
                TextButton(onClick = { showProgrammingHint = false }) {
                    Text("ENTENDI", color = accent, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = panel,
            titleContentColor = text,
            textContentColor = text
        )
    }

    Column(Modifier.fillMaxSize().background(if (isDark) Color(0xFF101827) else Color.White)) {
        Row(
            Modifier.fillMaxWidth().height(50.dp).background(panel).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = onExit) { Text("← SAIR DA LIÇÃO", color = accent, fontWeight = FontWeight.Bold) }
            Text("SPIKE PRIME · BLOCOS", color = text, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            TextButton(onClick = { showProgrammingHint = true }) {
                Text("💡 DICA", color = accent, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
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

        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
            color = panel,
            shape = RoundedCornerShape(10.dp)
        ) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
                Text("OBJETIVO DA PROGRAMAÇÃO", color = accent, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                Text(objective, color = text, fontSize = 11.sp, lineHeight = 15.sp)
            }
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
                                // O tema nativo do dispositivo pode renderizar os botões
                                // em branco sobre o fundo claro do AlertDialog.
                                val buttonColor = if (isDark) {
                                    android.graphics.Color.rgb(66, 215, 232)
                                } else {
                                    android.graphics.Color.rgb(21, 105, 145)
                                }
                                dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE)
                                    ?.setTextColor(buttonColor)
                                dialog.getButton(android.app.AlertDialog.BUTTON_NEGATIVE)
                                    ?.setTextColor(buttonColor)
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
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Button(
                    onClick = {
                        verificationAttempts += 1
                        editor?.evaluateJavascript(
                            "window.validateSpikeLessonProgram ? window.validateSpikeLessonProgram('${validationProfile}') : false"
                        ) { result ->
                            if (result == "true") {
                                onVerify(true)
                            } else if (verificationAttempts >= 3) {
                                Toast.makeText(context, "Você utilizou as 3 tentativas. Será necessário refazer o módulo.", Toast.LENGTH_LONG).show()
                                onAttemptsExhausted()
                            } else {
                                editor?.evaluateJavascript(
                                    "window.spikeLessonValidationError || 'Confira a estrutura dos blocos.'"
                                ) { diagnostic ->
                                    val reason = diagnostic?.trim('"')
                                        ?: "Confira a estrutura dos blocos."
                                    Toast.makeText(
                                        context,
                                        "${reason} Tentativas restantes: ${3 - verificationAttempts}.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    enabled = ready && verificationAttempts < 3
                ) { Text("VERIFICAR", color = if (isDark) Color.White else Color.Black, fontWeight = FontWeight.Bold) }
                Text("Tentativas: $attemptsRemaining/3", color = text, fontSize = 10.sp)
            }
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
            ScratchBlockPreview(firstLessonPreviewType(block.id), Modifier.fillMaxWidth().height(52.dp))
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

private fun firstLessonPreviewType(id: String): String = when (id) {
    "event" -> "event_whenflagclicked"
    "speed" -> "spike_motor_speed"
    "start" -> "spike_motor_start"
    "wait" -> "control_wait"
    "stop" -> "spike_motor_stop"
    "turn" -> "spike_motor_go_to"
    else -> "event_whenflagclicked"
}

private fun lessonConceptPreviewType(lessonId: String, title: String): String {
    val t = title.lowercase()
    return when (lessonId) {
        "u1_l2" -> when {
            "portas do hub" in t -> "spike_motor_start"
            "motores angulares" in t -> "spike_motor_position"
            "velocidade" in t -> "spike_motor_speed"
            "sentido" in t -> "spike_motor_run"
            "tempo, graus" in t -> "spike_motor_go_to"
            "movimento coordenado" in t -> "spike_move_pair"
            "parada" in t -> "spike_move_stop"
            "segurança" in t -> "spike_move_stop"
            else -> "spike_motor_run"
        }
        "u1_l3" -> when {
            "sensor de cor" in t -> "spike_color_sensor"
            "sensor de distância" in t -> "spike_distance"
            "sensor de força" in t -> "spike_force"
            "sensor de movimento" in t -> "spike_tilt"
            "eventos dos sensores" in t -> "spike_event_color"
            "leitura não é ação" in t -> "spike_distance"
            "limites e calibração" in t -> "spike_distance_compare"
            "atualização das leituras" in t -> "spike_distance"
            else -> "spike_color_sensor"
        }
        "u1_l4" -> when {
            "condição 'se / senão'" in t -> "control_if_else"
            "condição 'se'" in t -> "control_if"
            "comparações" in t -> "operator_lt"
            "repetir n vezes" in t -> "control_repeat"
            "para sempre" in t -> "control_forever"
            "repetir até" in t -> "control_repeat_until"
            "esperar até" in t -> "control_wait_until"
            "estruturas aninhadas" in t -> "control_if"
            else -> "control_if"
        }
        "u1_l5" -> when {
            "o que é uma variável" in t -> "data_variable"
            "inicializar e definir" in t -> "data_setvariableto"
            "adicionar a uma variável" in t -> "data_changevariableby"
            "operadores matemáticos" in t -> "operator_add"
            "comparações e resultados" in t -> "operator_equals"
            "operadores e e ou" in t -> "operator_and"
            "meus blocos" in t -> "procedures_definition"
            "planejamento e escopo" in t -> "procedures_call"
            "depuração de dados" in t -> "data_changevariableby"
            else -> "data_variable"
        }
        else -> "event_whenflagclicked"
    }
}

private fun lessonExamplePreviewType(lessonId: String, title: String): String {
    val t = title.lowercase()
    return when (lessonId) {
        "u1_l2" -> when {
            "programa iniciar" in t -> "event_whenflagclicked"
            "motores de movimento" in t -> "spike_move_pair"
            "mover com direção" in t -> "spike_move_steering"
            "avançar por" in t || "rotação" in t -> "spike_move"
            "parar" in t -> "spike_move_stop"
            else -> "spike_move"
        }
        "u1_l3" -> when {
            "sensor de distância" in t -> "spike_event_distance"
            "parar" in t -> "spike_move_stop"
            else -> "spike_event_distance"
        }
        "u1_l4" -> when {
            "programa iniciar" in t -> "event_whenflagclicked"
            "para sempre" in t || "repetição" in t -> "control_forever"
            "ler o sensor de distância" in t -> "spike_distance"
            "se a distância" in t -> "control_if"
            "parar motores" in t -> "spike_move_stop"
            "senão" in t -> "control_if_else"
            "motores avançando" in t -> "spike_move_start"
            "voltar ao início" in t -> "control_forever"
            else -> "control_if"
        }
        "u1_l5" -> when {
            "criar o bloco próprio" in t -> "procedures_definition"
            "alterar voltas para" in t -> "data_setvariableto"
            "repetir até" in t -> "control_repeat_until"
            "chamar" in t && "bloco próprio" in t -> "procedures_call"
            "adicionar 1 a voltas" in t -> "data_changevariableby"
            "verificar novamente" in t -> "operator_equals"
            else -> "procedures_call"
        }
        else -> "event_whenflagclicked"
    }
}

@Composable
private fun LessonConceptCard(
    number: Int,
    title: String,
    explanation: String,
    blockType: String,
    expanded: Boolean,
    onClick: () -> Unit,
    accent: Color,
    panel: Color,
    text: Color,
    muted: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = panel),
        shape = RoundedCornerShape(15.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(30.dp).background(accent.copy(alpha = 0.14f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(number.toString(), color = accent, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                }
                Spacer(Modifier.width(11.dp))
                Text(title, color = text, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(if (expanded) "−" else "+", color = accent, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            if (expanded) {
                HorizontalDivider(color = accent.copy(alpha = 0.22f))
                Text(explanation, color = muted, fontSize = 13.sp, lineHeight = 21.sp)
                ScratchBlockPreview(blockType = blockType, modifier = Modifier.fillMaxWidth().height(54.dp))
                Text("TOQUE PARA RECOLHER", color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
            } else {
                Text("Toque para explorar este tópico", color = muted, fontSize = 11.sp)
            }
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
    val practiceHint: String,
    val practiceObjective: String,
    val validationProfile: String,
    val practiceSteps: List<String>,
    val practiceInitialOrder: List<Int>
)

private val progressiveLessons = listOf(
    ProgressiveLessonContent(
        id = "u1_l2", number = "02", title = "Motores e movimento",
        subtitle = "Controle velocidade, sentido e deslocamento",
        introduction = "Agora que você já conhece a sequência de blocos, vamos controlar o que o robô faz de verdade. Os motores ligados ao Hub transformam os comandos do programa em movimento. Para conseguir o resultado esperado, confira primeiro em qual porta cada motor está conectado. Depois escolha a velocidade, o sentido e a distância ou o tempo do movimento. Lembre-se: um motor girando livremente pode se comportar de maneira diferente de um motor que precisa empurrar o robô. Comece com velocidades moderadas e observe o resultado antes de aumentar a potência.",
        concepts = listOf(
            "1. Portas do Hub" to "O Hub SPIKE Prime possui seis portas identificadas pelas letras A, B, C, D, E e F. Antes de programar, confira onde cada motor foi conectado. Selecionar a porta errada faz o programa comandar outro componente ou não produzir o movimento esperado.",
            "2. Motores angulares" to "Os motores angulares do SPIKE Prime possuem leitura de posição. O programa pode usar essa informação para solicitar movimentos por graus ou rotações, em vez de depender apenas de uma estimativa por tempo.",
            "3. Velocidade solicitada" to "A velocidade costuma ser configurada em porcentagem. Aumentar de 30% para 70% solicita um movimento mais rápido, mas não significa que a velocidade física será exatamente proporcional: peso, atrito, bateria e esforço mecânico interferem no resultado.",
            "4. Sentido de rotação" to "O sentido positivo ou negativo determina para qual lado o eixo gira. Em mecanismos com dois motores, a orientação de montagem pode fazer com que os motores precisem de sentidos diferentes para produzir o mesmo deslocamento do robô.",
            "5. Tempo, graus e rotações" to "Uma ação por tempo depende de quanto tempo o motor permanece ativo. Uma ação por graus define o deslocamento angular solicitado. Uma rotação completa corresponde a 360°; meia rotação corresponde a 180°. Para movimentos repetíveis, graus ou rotações costumam ser mais previsíveis do que estimar apenas pelo tempo.",
            "6. Movimento coordenado da base" to "Para mover um robô com duas rodas, use primeiro o bloco 'definir motores de movimento como' e selecione as portas A + B. Depois use 'mover direção' com valor 0 para seguir reto; valores negativos ou positivos aplicam curvas. No comando por distância, selecione rotações e informe 2 para duas voltas da base.",
            "7. Parada e teste" to "O bloco 'parar movimento' encerra o deslocamento coordenado. Confira a montagem e mantenha o robô em uma área livre durante o teste.",
            "8. Segurança e teste" to "Durante os testes, observe se o mecanismo está livre, se a montagem está firme e se a velocidade é adequada. Um valor alto pode provocar impacto, escorregamento ou travamento."
        ),
        exampleTitle = "Faça a base do robô avançar em linha reta",
        exampleDescription = "Agora vamos usar os dois motores que movimentam a base do robô. Primeiro, informe ao SPIKE quais portas estão conectadas às rodas. Depois configure a direção para 0, que significa seguir reto, e avance por uma rotação. Ao final, pare o movimento. Essa mesma sequência será usada na missão prática, que aumentará o deslocamento para duas rotações.",
        exampleSteps = listOf(
            "Quando o programa iniciar" to "Dispara a sequência de comandos.",
            "Definir os motores de movimento como A + B" to "Informa ao Hub quais portas controlam as duas rodas da base.",
            "Mover com direção 0" to "Configura a direção para seguir em linha reta, sem aplicar curva.",
            "Avançar por 1 rotação" to "Define a distância do deslocamento. Uma rotação corresponde a uma volta completa dos motores de movimento.",
            "Parar o movimento" to "Encerra o deslocamento coordenado da base."
        ),
        questions = listOf(
            ProgressiveLessonQuestion("Um motor está conectado fisicamente à porta C. Qual porta deve ser selecionada no comando?", listOf("A", "B", "C", "F"), 2, "A letra da porta no bloco é o endereço físico do componente no Hub. Se o motor está conectado à porta C, selecionar A não faz o programa procurar automaticamente o motor correto. Antes de executar, confira a letra impressa ao lado do conector e mantenha essa associação consistente em todos os blocos da sequência."),
            ProgressiveLessonQuestion("O que é correto afirmar ao mudar a velocidade solicitada de 30% para 70%?", listOf("O motor tende a girar mais rápido, mas a carga também influencia", "O motor troca automaticamente de porta", "O robô passa a repetir o programa", "O sensor de cor é desativado"), 0, "A porcentagem altera a velocidade solicitada ao motor, não garante uma velocidade física exata. Por exemplo, 50% pede uma velocidade intermediária dentro da faixa disponível, mas o eixo pode girar mais devagar quando precisa empurrar uma estrutura pesada. Atrito, bateria, rodas e esforço mecânico também influenciam. Para calibrar, comece com um valor baixo, execute um teste curto e aumente gradualmente."),
            ProgressiveLessonQuestion("Quantos graus correspondem a meia volta do eixo?", listOf("90°", "180°", "270°", "360°"), 1, "O ângulo representa o deslocamento do eixo: 360° equivalem a uma volta completa, 180° a meia volta e 90° a um quarto de volta. Isso não significa necessariamente que o robô percorra uma distância fixa: o deslocamento no chão depende do diâmetro da roda e da transmissão. Use o ângulo para controlar a rotação e teste a distância real do robô."),
            ProgressiveLessonQuestion("Qual é a principal diferença entre iniciar um motor continuamente e girá-lo por 180°?", listOf("O primeiro mantém o motor ativo até outro comando; o segundo define um deslocamento angular", "Os dois sempre param após um segundo", "O comando de 180° controla um sensor", "O comando contínuo só funciona na porta F"), 0, "O comando contínuo precisa ser encerrado por outra instrução. O comando por graus define uma quantidade de rotação."),
            ProgressiveLessonQuestion("Por que um motor pode se comportar de forma diferente quando está conectado a uma roda pesada?", listOf("Porque a carga mecânica influencia o movimento", "Porque a porta muda de letra", "Porque os graus deixam de existir", "Porque o Hub ignora a velocidade"), 0, "Peso, atrito e esforço mecânico alteram a resposta real do motor.")
        ),
        practiceTitle = "Missão: mova e pare",
        practiceDescription = "Monte o programa no editor de blocos. Confira a porta do motor antes de executar.",
        practiceHint = "Comece configurando as portas A + B como motores de movimento. Depois encaixe o bloco de deslocamento: direção 0 significa seguir reto; conecte o valor 2 na entrada de rotações. Finalize com parar movimento. Confira se os dois motores estão realmente nas portas A e B.",
        practiceObjective = "Use 'definir motores de movimento como' para selecionar A + B. Em seguida, use 'mover direção 0 por 2 rotações' e finalize com 'parar movimento'.",
        validationProfile = "motors",
        practiceSteps = listOf(
            "Iniciar o programa",
            "Selecionar os motores A + B",
            "Definir a direção do deslocamento",
            "Mover o robô por 2 rotações",
            "Parar o movimento"
        ),
        practiceInitialOrder = listOf(0, 3, 2, 4, 1)
    ),
    ProgressiveLessonContent(
        id = "u1_l3", number = "03", title = "Sensores",
        subtitle = "Perceba o ambiente e transforme leituras em informação",
        introduction = "Até aqui, o robô recebeu comandos e executou movimentos. Mas como ele pode perceber uma linha, identificar um obstáculo ou responder quando alguém aperta um botão? É aí que entram os sensores. Eles funcionam como os sentidos do robô: captam informações do ambiente e enviam essas informações ao programa. O sensor não decide sozinho o que fazer. O programa precisa interpretar a leitura e escolher uma resposta, como parar, virar ou iniciar outra tarefa.",
        concepts = listOf(
            "1. Sensor de cor" to "O sensor de cor pode reconhecer cores e medir a intensidade da luz refletida. Isso permite diferenciar superfícies, detectar uma linha escura ou identificar uma área colorida. A leitura depende da distância até o piso, da iluminação e das características da superfície.",
            "2. Sensor de distância" to "O sensor de distância mede a separação entre o sensor e um objeto à frente. É útil para detectar obstáculos e estimar proximidade. Formato, material, ângulo e tamanho do objeto podem influenciar a leitura; portanto, não trate toda medição como perfeitamente exata.",
            "3. Sensor de força" to "O sensor de força detecta quando seu botão é pressionado e pode fornecer informação sobre a força aplicada. Ele permite criar comandos iniciados por contato, como apertar um botão para começar uma missão ou confirmar uma etapa.",
            "4. Sensor de movimento do Hub" to "O Hub possui sensores internos de orientação e movimento, incluindo giroscópio. Eles permitem identificar inclinação e mudanças de orientação. Esses dados são úteis em projetos que precisam perceber se o robô tombou, inclinou ou girou.",
            "5. Eventos dos sensores" to "Um evento de sensor pode iniciar uma sequência quando uma leitura específica acontece. Por exemplo, 'quando a cor do sensor A for preto' dispara os comandos conectados abaixo dele. Esse recurso permite reagir sem montar um bloco SE nesta lição.",
            "6. Leitura não é ação" to "O sensor fornece um valor ou estado, mas não movimenta nem para o robô sozinho. O programa precisa conectar essa informação a um evento ou a um comando que execute a resposta desejada.",
            "7. Limites e calibração" to "O limiar é uma referência numérica para proximidade. Escolha o valor considerando a velocidade do robô e o espaço necessário para parar. Para o sensor de cor, compare leituras reais do piso e da linha antes de definir o reconhecimento.",
            "8. Atualização das leituras" to "Sensores podem ser consultados repetidamente enquanto o robô se movimenta. A lógica deve verificar a leitura com frequência adequada, mas sem criar ações contraditórias ou deixar motores funcionando depois que a condição de parada for identificada."
        ),
        exampleTitle = "Pare o robô quando o sensor detectar proximidade",
        exampleDescription = "O evento do sensor de distância inicia uma sequência quando um objeto entra no limite configurado. O programa então envia o comando para parar o movimento. O limite é ilustrativo: em um robô rápido, a distância de segurança precisa ser maior.",
        exampleSteps = listOf(
            "Quando o sensor de distância A detectar um objeto a menos de 10 cm" to "O evento é disparado quando a leitura alcança o limite configurado.",
            "Parar o movimento" to "Encerra o deslocamento quando o evento do sensor acontece."
        ),
        questions = listOf(
            ProgressiveLessonQuestion("Qual sensor é mais adequado para detectar um obstáculo à frente?", listOf("Sensor de cor", "Sensor de distância", "Sensor de força", "Alto-falante do Hub"), 1, "O sensor de distância mede a separação entre o robô e um objeto."),
            ProgressiveLessonQuestion("Por que o sensor de cor pode ajudar um robô a seguir uma linha?", listOf("Porque mede luz refletida e reconhece cores", "Porque aumenta a potência dos motores", "Porque armazena o programa", "Porque mede a força aplicada"), 0, "A leitura de cor ou luz refletida permite diferenciar a linha do restante do piso."),
            ProgressiveLessonQuestion("O que significa definir o limiar de distância em 10 cm?", listOf("Criar uma referência para comparar a leitura", "Configurar a velocidade em 10%", "Limitar o motor a dez rotações", "Desligar o sensor após dez segundos"), 0, "O limiar é o valor usado na comparação. A condição pode ser verdadeira quando a leitura fica abaixo desse limite."),
            ProgressiveLessonQuestion("O sensor de força é mais adequado para qual situação?", listOf("Detectar o toque ou a pressão em seu botão", "Medir a distância de um obstáculo", "Reconhecer uma linha no piso", "Controlar diretamente a rotação do motor"), 0, "O sensor de força permite reconhecer uma interação física por pressão ou toque."),
            ProgressiveLessonQuestion("Por que um robô rápido pode precisar de um limite de parada maior que 10 cm?", listOf("Porque precisa de espaço para desacelerar e parar", "Porque o sensor deixa de medir centímetros", "Porque a porta do motor muda", "Porque a cor do piso altera a distância"), 0, "A distância necessária para parar depende da velocidade, da massa, da aderência e da resposta do mecanismo.")
        ),
        practiceTitle = "Missão: pare ao encontrar a linha preta",
        practiceDescription = "Use o evento do sensor de cor para iniciar a ação de parada, sem precisar de uma estrutura condicional.",
        practiceHint = "Na categoria Eventos, procure o bloco que começa com “quando a cor é”. Selecione a porta A e a cor preta. Encaixe “parar movimento” diretamente abaixo do evento. O evento já funciona como gatilho: não coloque um bloco SE nesta missão.",
        practiceObjective = "Use o evento 'quando a cor do sensor A for preto' e conecte abaixo dele o bloco 'parar movimento'. Não use o bloco SE nesta missão.",
        validationProfile = "sensors",
        practiceSteps = listOf(
            "Evento: quando o sensor de cor A detectar preto",
            "Parar o movimento do robô"
        ),
        practiceInitialOrder = listOf(1, 0)
    ),
    ProgressiveLessonContent(
        id = "u1_l4", number = "04", title = "Estruturas de controle",
        subtitle = "Decida, repita e organize o fluxo do programa",
        introduction = "Um programa feito apenas com comandos em sequência sempre segue o mesmo caminho. Na robótica, porém, o ambiente muda: um obstáculo pode aparecer, uma linha pode terminar ou um botão pode ser pressionado. Para lidar com essas situações, usamos estruturas de controle. Com elas, o robô pode tomar decisões, escolher entre dois caminhos e repetir uma tarefa. Nesta lição, você vai aprender a usar condições e repetições para controlar quando cada parte do programa deve acontecer.",
        concepts = listOf(
            "1. Condição 'se'" to "O bloco 'se' avalia uma expressão lógica. Se ela for verdadeira, os comandos internos são executados. Se for falsa, esse conjunto de comandos é ignorado e o programa segue adiante.",
            "2. Condição 'se / senão'" to "Essa estrutura oferece dois caminhos. O programa executa o trecho 'se' quando a condição é verdadeira e o trecho 'senão' quando ela é falsa. Use-a quando as duas situações exigirem respostas diferentes.",
            "3. Comparações" to "Operadores como igual, diferente, maior que e menor que comparam valores. Uma comparação produz um resultado lógico: verdadeiro ou falso. Exemplo: distância menor que 10 cm.",
            "4. Repetir N vezes" to "Executa os comandos internos uma quantidade definida de vezes. É apropriado quando o número de repetições é conhecido, como piscar uma luz cinco vezes ou realizar três movimentos iguais.",
            "5. Para sempre" to "Repete os comandos internos continuamente enquanto o programa estiver ativo. É útil para monitorar sensores durante o funcionamento do robô. Como não termina sozinho, deve haver uma condição ou ação que permita controlar o comportamento.",
            "6. Repetir até" to "Executa um conjunto de comandos até que uma condição se torne verdadeira. É adequado quando o término depende de um acontecimento, como alcançar uma distância, completar uma contagem ou detectar uma cor.",
            "7. Esperar até" to "Pausa o avanço da sequência até que uma condição seja satisfeita. Diferentemente de esperar um número fixo de segundos, acompanha o estado medido pelo sensor ou outra expressão.",
            "8. Estruturas aninhadas" to "É possível colocar um 'se' dentro de uma repetição ou combinar condições dentro de outra estrutura. O encaixe define o escopo: os comandos internos pertencem à estrutura que os contém. Uma indentação ou encaixe incorreto pode alterar a lógica."
        ),
        exampleTitle = "Monitore um obstáculo continuamente",
        exampleDescription = "O robô precisa verificar a distância repetidamente. Se o obstáculo estiver próximo, deve parar. Caso contrário, continua avançando. A condição fica dentro de uma repetição para que o robô não faça a verificação apenas uma vez.",
        exampleSteps = listOf(
            "Quando o programa iniciar" to "Inicia o algoritmo de monitoramento.",
            "Entrar no laço 'para sempre'" to "Mantém a verificação ativa durante a execução.",
            "Ler o sensor de distância" to "Obtém a medida atual do obstáculo.",
            "Se a distância for menor que 10 cm" to "Avalia a condição de proximidade.",
            "Executar o bloco 'parar motores'" to "Interrompe o movimento quando a condição é verdadeira.",
            "Senão, manter os motores avançando devagar" to "Executa o caminho alternativo quando o obstáculo ainda está distante.",
            "Voltar ao início da repetição" to "A leitura é atualizada e a decisão é avaliada novamente."
        ),
        questions = listOf(
            ProgressiveLessonQuestion("Qual estrutura mantém a verificação do sensor acontecendo continuamente?", listOf("Repetir 3 vezes", "Para sempre", "Esperar 2 segundos", "Parar motor"), 1, "O laço 'para sempre' volta ao primeiro comando interno assim que chega ao fim. Por isso, uma leitura de sensor colocada dentro dele é atualizada continuamente. Se você colocar a leitura fora do laço, ela será feita apenas uma vez. Como a repetição não termina sozinha, inclua uma condição de parada ou encerre o programa quando necessário."),
            ProgressiveLessonQuestion("O que acontece no bloco 'se / senão' quando a condição é falsa?", listOf("O caminho do 'senão' é executado", "O Hub desliga", "O programa sempre reinicia", "Os dois caminhos são executados ao mesmo tempo"), 0, "O 'senão' define o caminho alternativo para quando a condição não é verdadeira."),
            ProgressiveLessonQuestion("Quando você sabe que uma ação deve acontecer exatamente cinco vezes, qual estrutura é mais adequada?", listOf("Para sempre", "Se", "Repetir 5 vezes", "Esperar até"), 2, "Repetir N vezes executa o conteúdo interno a quantidade definida."),
            ProgressiveLessonQuestion("Qual comparação representa corretamente 'a distância está abaixo de 10 cm'?", listOf("distância = 10", "distância > 10", "distância < 10", "distância diferente de 10"), 2, "A comparação menor que (<) só é verdadeira quando o valor da esquerda é estritamente inferior ao da direita. Se a distância for 8 cm, a expressão 8 < 10 é verdadeira; se for exatamente 10 cm, é falsa. Se o limite também deve ser aceito, use menor ou igual (≤), quando esse operador estiver disponível."),
            ProgressiveLessonQuestion("Por que colocar a condição dentro de uma repetição ao monitorar um obstáculo?", listOf("Para atualizar a leitura e tomar novas decisões durante o movimento", "Para impedir que o sensor funcione", "Para executar a condição apenas uma vez", "Para aumentar automaticamente a velocidade"), 0, "Sem repetição, o programa pode avaliar o sensor apenas uma vez e não reagir a mudanças posteriores.")
        ),
        practiceTitle = "Missão: repita o movimento com controle",
        practiceDescription = "Use uma repetição com quantidade definida para executar o mesmo movimento quatro vezes. Em cada ciclo, o motor deve chegar ao ângulo solicitado e depois parar.",
        practiceHint = "Use o bloco de evento “quando programa iniciar” e encaixe dentro dele “repetir 4 vezes”. Dentro da área interna da repetição, coloque “motor A ir para 180°” e, logo depois, “parar motor A”. O número 4 deve ficar no campo da repetição; 180 deve ficar na entrada de ângulo do comando do motor. A parada precisa estar dentro do laço para acontecer em cada ciclo.",
        practiceObjective = "Use repetir 4 vezes para comandar o motor A até 180 graus e, depois de cada movimento, garantir a parada do motor.",
        validationProfile = "control",
        practiceSteps = listOf(
            "Quando o programa iniciar",
            "Repetir a tarefa 4 vezes",
            "Comandar o motor A até 180 graus",
            "Parar o motor A ao concluir cada movimento"
        ),
        practiceInitialOrder = listOf(0, 2, 1, 3)
    ),
    ProgressiveLessonContent(
        id = "u1_l5", number = "05", title = "Dados e organização",
        subtitle = "Armazene informações, calcule e reutilize comandos",
        introduction = "Conforme os programas ficam maiores, precisamos guardar informações e organizar melhor os comandos. Imagine que o robô precise contar quantas voltas completou ou quantos obstáculos encontrou. Uma variável funciona como uma pequena caixa com nome, onde podemos guardar e atualizar um valor. Também podemos fazer contas, comparar números e criar nossos próprios blocos para reutilizar tarefas. Nesta lição, você vai juntar esses recursos e acompanhar como os dados mudam enquanto o robô trabalha.",
        concepts = listOf(
            "1. O que é uma variável?" to "Uma variável é um espaço identificado por um nome que guarda um valor. Em um robô, ela pode armazenar número de voltas, pontuação, distância medida, quantidade de objetos ou velocidade desejada. Escolha nomes que expliquem o significado do dado, como 'voltas' ou 'distancia_cm'.",
            "2. Inicializar e definir" to "No SPIKE, o bloco 'alterar variável para' define um valor diretamente: ele substitui o conteúdo atual. Exemplo: se 'voltas' vale 1 e você usar 'alterar voltas para 1000', o novo valor será 1000 — não 1001. Use esse bloco para inicializar ou atribuir um valor específico.",
            "3. Adicionar a uma variável" to "No SPIKE, o bloco 'adicionar' soma a quantidade informada ao valor que a variável já possui. Exemplo: se 'voltas' vale 1 e você adicionar 1, o resultado será 2. Para contar ciclos, use 'adicionar 1 a voltas' dentro da repetição. Não confunda com 'alterar voltas para 1', que substitui o valor atual por 1.",
            "4. Operadores matemáticos" to "Adição, subtração, multiplicação e divisão permitem calcular valores. Um programa pode somar pontos, calcular uma média simples ou ajustar um valor. Confira unidades e limites: somar centímetros com segundos, por exemplo, não representa uma grandeza coerente.",
            "5. Comparações e resultados lógicos" to "Igual, diferente, maior que e menor que comparam valores e produzem verdadeiro ou falso. O resultado pode controlar um bloco 'se', uma repetição ou uma espera condicional.",
            "6. Operadores E e OU" to "O operador E exige que as duas condições sejam verdadeiras. O operador OU exige que pelo menos uma delas seja verdadeira. Exemplo: parar se a distância for pequena E o botão de força estiver pressionado; ou iniciar se o botão A OU o botão B for pressionado.",
            "7. Meus Blocos (procedimentos)" to "Meus Blocos permitem criar uma sequência nomeada de comandos e reutilizá-la. Em vez de copiar várias vezes os mesmos comandos de parada, crie um bloco chamado 'parar robo' e chame-o sempre que precisar. Isso reduz repetição e facilita manutenção.",
            "8. Planejamento e escopo" to "Uma variável deve ter um propósito claro e ser atualizada no momento correto. Um bloco personalizado deve representar uma tarefa específica. Separe a lógica em partes: inicialização, execução, atualização dos dados e encerramento.",
            "9. Depuração de dados" to "Quando um contador apresenta resultado errado, confira o valor inicial e o bloco usado para atualizá-lo. 'Alterar variável para' substitui o valor; 'adicionar' soma ao valor existente. Confira também se o bloco de adição está dentro da repetição, para somar uma vez a cada ciclo."
        ),
        exampleTitle = "Conte três voltas usando uma variável e um bloco próprio",
        exampleDescription = "O programa cria um contador chamado 'voltas', inicia com zero e repete a tarefa até completar três voltas. Uma rotina personalizada agrupa os comandos necessários para executar uma volta. Ao final, outra chamada encerra os motores. Acompanhe a evolução: 0 → 1 → 2 → 3.",
        exampleSteps = listOf(
            "Criar o bloco próprio 'executar volta'" to "Agrupa os comandos que fazem o robô percorrer uma volta completa.",
            "Criar o bloco próprio 'parar robo'" to "Agrupa os comandos de parada para reutilização no programa.",
            "Alterar voltas para 0" to "Define o valor inicial do contador. Esse bloco substitui qualquer valor anterior por zero.",
            "Repetir até voltas = 3" to "A condição determina quando o laço deve terminar.",
            "Chamar o bloco próprio 'executar volta'" to "Executa a rotina que reúne os comandos para percorrer uma volta.",
            "Adicionar 1 a voltas" to "Atualiza o contador somando 1 ao valor que já estava armazenado. Este comando fica dentro da repetição.",
            "Verificar novamente a condição" to "O programa compara o contador com 3 e decide se continua.",
            "Chamar 'parar robo'" to "Depois de completar as três voltas, executa a rotina de encerramento."
        ),
        questions = listOf(
            ProgressiveLessonQuestion("Qual é a finalidade de uma variável chamada 'voltas'?", listOf("Guardar a quantidade de voltas concluídas", "Ligar diretamente o motor", "Detectar a cor do piso", "Substituir o Hub"), 0, "A variável armazena um valor que pode ser consultado e atualizado durante o programa."),
            ProgressiveLessonQuestion("Uma variável contador vale 1. O que acontece ao usar 'adicionar 1 a contador'?", listOf("Passa a valer 1000", "Continua valendo 1", "Passa a valer 2", "É apagada"), 2, "O bloco adicionar soma ao valor que já existe: 1 + 1 = 2."),
            ProgressiveLessonQuestion("Uma variável vale 1. Qual é o resultado de 'alterar contador para 1000'?", listOf("1001", "2", "1000", "1"), 2, "Alterar para substitui o valor armazenado: o valor passa diretamente de 1 para 1000. Para somar, use o bloco adicionar."),
            ProgressiveLessonQuestion("Qual operador lógico exige que duas condições sejam verdadeiras ao mesmo tempo?", listOf("OU", "E", "MAIOR QUE", "DIFERENTE"), 1, "O operador E só resulta verdadeiro quando todas as condições combinadas são verdadeiras."),
            ProgressiveLessonQuestion("Por que criar um bloco próprio chamado 'parar robo'?", listOf("Para reutilizar uma sequência de comandos sem repeti-la manualmente", "Para aumentar a memória do Hub", "Para transformar variável em sensor", "Para impedir o uso de condições"), 0, "Meus Blocos agrupam comandos em uma rotina reutilizável e deixam o programa mais organizado."),
            ProgressiveLessonQuestion("O contador não chega a 3 porque o bloco 'adicionar 1 a voltas' ficou fora da repetição. Qual é o problema?", listOf("A variável não é atualizada a cada volta", "O sensor de cor está desconectado", "A porta do motor foi trocada", "O operador E foi convertido em OU"), 0, "A adição precisa acontecer dentro do laço para que o contador avance a cada volta executada.")
        ),
        practiceTitle = "Missão final: registre alertas de proximidade",
        practiceDescription = "Comece a variável alertas em zero e monitore continuamente o sensor A. Sempre que a distância estiver abaixo de 15 cm, some 1 à variável e pare o movimento. Como a verificação acontece em um laço contínuo, o contador pode aumentar novamente enquanto a condição continuar verdadeira.",
        practiceHint = "Crie a variável “alertas” e use “alterar alertas para 0” para inicializá-la. Depois use “para sempre”; dentro dele coloque um SE com a comparação: distância do sensor A menor que 15 cm. Dentro do SE, use “adicionar 1 a alertas” para somar 1 ao valor atual e, em seguida, pare o movimento. Atenção: “alterar para” substitui o valor; “adicionar” soma. O bloco de comparação precisa encaixar na condição do SE, e os dois comandos de resposta devem ficar dentro do SE.",
        practiceObjective = "Crie a variável alertas e inicialize com 0. Dentro de para sempre, verifique se a distância do sensor A é menor que 15 cm. Se for, adicione 1 a alertas e pare o movimento. A variável registra as verificações em que a condição é verdadeira.",
        validationProfile = "data",
        practiceSteps = listOf(
            "Criar a variável alertas",
            "Alterar alertas para 0 (define o valor inicial)",
            "Iniciar a repetição para sempre",
            "Verificar se a distância A é menor que 15 cm",
            "Adicionar 1 a alertas quando houver proximidade (somar ao valor atual)",
            "Parar o movimento nessa condição"
        ),
        practiceInitialOrder = listOf(0, 2, 1, 4, 3, 5)
    )
)

@Composable
fun ProgressiveSpikeLesson(
    lessonNumber: Int,
    isDark: Boolean,
    userName: String,
    alreadyCompleted: Boolean,
    onBack: () -> Unit,
    onContinueNext: () -> Unit,
    onCompleted: () -> Unit
) {
    val lesson = progressiveLessons.firstOrNull { it.number.toInt() == lessonNumber } ?: return
    val bg = if (isDark) Color(0xFF101827) else Color.White
    val panel = if (isDark) Color(0xFF192438) else Color(0xFFF1F7FB)
    val text = if (isDark) Color.White else Color.Black
    val muted = if (isDark) Color(0xFFE0E0E0) else Color(0xFF303030)
    val accent = if (isDark) Color(0xFF42D7E8) else Color(0xFF159CC7)
    val pink = if (isDark) Color(0xFFA855F7) else Color(0xFFE5008A)
    val green = Color(0xFF20A66A)
    val red = Color(0xFFE34B4B)
    val ctx = LocalContext.current
    val prefs = remember(lesson.id) { ctx.getSharedPreferences("spike_academy_lesson_progress", Context.MODE_PRIVATE) }
    var stage by remember(lesson.id) {
        mutableStateOf(if (alreadyCompleted) 6 else prefs.getInt("${lesson.id}_stage", 0).coerceIn(0, 7))
    }
    var maxStageSeen by remember(lesson.id) {
        mutableIntStateOf(maxOf(stage, prefs.getInt("${lesson.id}_max_stage", stage)).coerceIn(0, 6))
    }
    var expandedConcept by remember(lesson.id) { mutableStateOf(0) }
    var questionIndex by remember(lesson.id) {
        mutableStateOf(prefs.getInt("${lesson.id}_question", 0).coerceIn(0, lesson.questions.lastIndex))
    }
    var selectedAnswer by remember(lesson.id) { mutableStateOf<Int?>(null) }
    var answerChecked by remember(lesson.id) { mutableStateOf(false) }
    var practiceChecked by remember(lesson.id) { mutableStateOf(false) }
    var practicePassed by remember(lesson.id) { mutableStateOf(false) }
    var practiceOrder by remember(lesson.id) {
        val validIndexes = lesson.practiceInitialOrder
            .filter { it in lesson.practiceSteps.indices }
            .distinct()
        mutableStateOf((validIndexes + lesson.practiceSteps.indices.filterNot { it in validIndexes }).toList())
    }
    var practiceMessage by remember(lesson.id) { mutableStateOf("") }
    var showProgramming by remember(lesson.id) { mutableStateOf(false) }
    val trueFalseItems = when (lesson.id) {
        "u1_l2" -> listOf(
            "A porta escolhida no programa deve corresponder à conexão física." to true,
            "A carga mecânica pode alterar a resposta do motor." to true,
            "Meia volta corresponde a 90°." to false,
            "Um comando contínuo precisa de uma instrução para encerrar o movimento." to true,
            "A velocidade real depende somente da porcentagem configurada." to false
        )
        "u1_l3" -> listOf(
            "O sensor de distância fornece uma medida do objeto à frente." to true,
            "Uma leitura de sensor executa uma ação automaticamente." to false,
            "O sensor de força pode detectar um pressionamento." to true,
            "O limiar é um valor usado para comparar uma leitura." to true,
            "A iluminação e a superfície nunca influenciam o sensor de cor." to false
        )
        "u1_l4" -> listOf(
            "O bloco se executa seus comandos quando a condição é verdadeira." to true,
            "O bloco para sempre executa apenas uma vez." to false,
            "Repetir N vezes é adequado quando a quantidade de ciclos é conhecida." to true,
            "O caminho senão é usado quando a condição do se é falsa." to true,
            "Uma condição dentro de um laço pode ser reavaliada a cada ciclo." to true
        )
        else -> listOf(
            "Uma variável pode armazenar a quantidade de ciclos concluídos." to true,
            "Alterar contador para 0 é o mesmo que adicionar 0 a contador." to false,
            "Adicionar 1 a uma variável soma uma unidade ao valor atual." to true,
            "O operador E exige que as duas condições sejam verdadeiras." to true,
            "Meus Blocos ajudam a reutilizar sequências de comandos." to true
        )
    }
    val tfAnswers = remember(lesson.id) { androidx.compose.runtime.mutableStateMapOf<Int, Boolean>() }
    var tfSelectedAnswer by remember(lesson.id) { mutableStateOf<Boolean?>(null) }
    var tfAnswerChecked by remember(lesson.id) { mutableStateOf(false) }
    val trueFalseExplanations = when (lesson.id) {
        "u1_l2" -> listOf(
            "O programa deve selecionar a mesma porta em que o motor está conectado. Assim, o comando controla o componente correto.",
            "Peso, atrito e esforço mecânico podem alterar a resposta do motor.",
            "Meia volta corresponde a 180°. Uma volta completa corresponde a 360°.",
            "Um motor iniciado continuamente continua girando até receber outro comando, como o comando de parar.",
            "A porcentagem é a velocidade solicitada. A carga, o atrito e a bateria também influenciam o resultado."
        )
        "u1_l3" -> listOf(
            "O sensor de distância mede a separação entre ele e um objeto, permitindo perceber obstáculos.",
            "O sensor fornece uma leitura ou detecta um evento. O programa precisa associar essa informação a uma ação.",
            "O sensor de força percebe quando sua parte móvel é pressionada.",
            "O limiar é um valor de referência usado para comparar a leitura do sensor.",
            "A iluminação, a distância até o piso e as características da superfície podem alterar a leitura do sensor de cor."
        )
        "u1_l4" -> listOf(
            "O bloco “se” executa os comandos internos somente quando a condição avaliada é verdadeira.",
            "O bloco “para sempre” repete os comandos internos enquanto o programa estiver ativo.",
            "“Repetir N vezes” permite definir exatamente quantas execuções serão feitas.",
            "O caminho “senão” é executado quando a condição do “se” resulta falsa.",
            "Quando a condição está dentro de um laço, ela pode ser verificada novamente em cada repetição."
        )
        else -> listOf(
            "Uma variável pode guardar um contador, como a quantidade de ciclos que o robô já concluiu.",
            "“Alterar contador para 0” substitui o valor atual por zero. “Adicionar 0” mantém o valor atual; portanto, as operações não são equivalentes.",
            "O bloco adicionar soma a quantidade indicada ao valor que já estava armazenado.",
            "O operador “E” só resulta verdadeiro quando as duas condições são verdadeiras.",
            "Meus Blocos agrupam comandos em uma rotina que pode ser chamada mais de uma vez."
        )
    }
    var showLessonHint by remember(lesson.id) { mutableStateOf(false) }
    var lessonHintUsed by remember(lesson.id) {
        mutableStateOf(prefs.getBoolean("${lesson.id}_hint_used", false))
    }
    val lessonHintText = when (lesson.id) {
        "u1_l2" -> when (stage) {
            0 -> "Para mover a base, configure primeiro quais portas controlam os motores. A velocidade solicitada não garante a mesma velocidade real sob qualquer carga."
            1 -> "O exemplo usa motor individual e tempo: velocidade, iniciar, esperar e parar. Repare que a missão usa os blocos de movimento coordenado da base."
            2 -> "Diferencie porta física, porcentagem de velocidade, meia volta (180°) e volta completa (360°)."
            3 -> "A ordem lógica começa pelo evento. Depois selecione A+B, configure o deslocamento e finalize com a parada."
            4 -> "Lembre que esperar não interrompe o motor; um comando contínuo precisa de uma parada explícita."
            else -> "Use 'definir motores de movimento como A+B', depois 'mover direção 0 por 2 rotações' e finalize com 'parar movimento'."
        }
        "u1_l3" -> when (stage) {
            0 -> "O sensor fornece uma leitura ou detecta um evento; o programa precisa ter um bloco que inicie a ação."
            1 -> "O exemplo usa o evento do sensor de distância. Observe que o evento pode iniciar uma sequência sem usar o bloco SE."
            2 -> "Sensor de distância mede proximidade; sensor de cor identifica cores ou luz refletida; sensor de força detecta pressão."
            3 -> "O evento deve vir antes da ação. Organize o gatilho do sensor e depois o comando que encerra o movimento."
            4 -> "Uma leitura não movimenta nem para o robô sozinha. É necessário programar a ação correspondente."
            else -> "Use 'quando a cor do sensor A for preto' e encaixe 'parar movimento' logo abaixo. Não use SE nesta missão."
        }
        "u1_l4" -> when (stage) {
            0 -> "SE escolhe um caminho; repetir N vezes executa uma quantidade fixa; para sempre repete continuamente."
            1 -> "A condição fica dentro do laço para ser reavaliada. Observe onde ficam os blocos internos do SE e do SENÃO."
            2 -> "Associe cada situação à estrutura adequada: quantidade conhecida usa repetir N vezes; monitoramento contínuo usa para sempre."
            3 -> "O bloco repetir 4 vezes envolve os comandos do motor. O movimento de 180° e a parada ficam dentro dele."
            4 -> "O caminho SENÃO é executado quando a condição do SE é falsa."
            else -> "Coloque o bloco repetir 4 vezes; dentro dele, motor A ir para 180° e depois parar motor A."
        }
        else -> when (stage) {
            0 -> "No SPIKE, alterar variável para substitui o valor atual; adicionar soma uma quantidade ao valor armazenado."
            1 -> "Acompanhe o contador: inicialize em zero, atualize uma vez por ciclo e verifique a condição de término."
            2 -> "Pense no valor armazenado antes e depois de cada operação. O operador E exige que ambas as condições sejam verdadeiras."
            3 -> "Na ordenação, inicializar vem antes do laço; atualizar o contador precisa ocorrer dentro da repetição."
            4 -> "Uma variável guarda dados, mas não executa ações. Para substituir seu valor use alterar para; para acumular use adicionar."
            else -> "Crie alertas, altere alertas para 0, use para sempre, verifique distância A menor que 15 cm, adicione 1 a alertas e pare o movimento. Lembre-se: alterar para substitui; adicionar soma."
        }
    }

    SideEffect {
        if (stage > maxStageSeen && stage <= 6) maxStageSeen = stage
        prefs.edit()
            .putInt("${lesson.id}_stage", stage)
            .putInt("${lesson.id}_max_stage", maxStageSeen.coerceAtLeast(stage).coerceAtMost(6))
            .putInt("${lesson.id}_question", questionIndex)
            .apply()
    }
    val correctAnswer = selectedAnswer == lesson.questions[questionIndex].correct
    val correctOrder = practiceOrder == lesson.practiceSteps.indices.toList()

    if (showLessonHint) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showLessonHint = false },
            title = { Text("Dica da atividade") },
            text = { Text(lessonHintText) },
            confirmButton = { TextButton(onClick = { showLessonHint = false }) { Text("ENTENDI") } }
        )
    }

    if (stage == 7) {
        ModuleRetryScreen(
            isDark = isDark,
            onRetry = {
                prefs.edit().remove("\u0024{lesson.id}_stage").remove("\u0024{lesson.id}_question").remove("\u0024{lesson.id}_hint_used").apply()
                stage = 0
                questionIndex = 0
                selectedAnswer = null
                answerChecked = false
                practiceChecked = false
                practicePassed = false
                practiceOrder = lesson.practiceInitialOrder.toList()
                practiceMessage = ""
                tfAnswers.clear()
                tfSelectedAnswer = null
                tfAnswerChecked = false
                lessonHintUsed = false
                showLessonHint = false
            },
            onBack = onBack
        )
    } else if (showProgramming) {
        SpikeEditorWorkspace(
            isDark = isDark,
            objective = lesson.practiceObjective,
            hintText = lesson.practiceHint,
            validationProfile = lesson.validationProfile,
            onExit = { showProgramming = false },
            onAttemptsExhausted = { showProgramming = false; stage = 7 },
            onVerify = { correct ->
                if (correct) { showProgramming = false; stage = 6; onCompleted() }
                else Toast.makeText(ctx, "Ainda faltam blocos da missão. Confira o objetivo e tente novamente.", Toast.LENGTH_LONG).show()
            }
        )
    } else {
    Column(Modifier.fillMaxSize().background(bg)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack) { Text("← VOLTAR", color = accent, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { if (!lessonHintUsed) { lessonHintUsed = true; prefs.edit().putBoolean("${lesson.id}_hint_used", true).apply(); showLessonHint = true } }, enabled = !lessonHintUsed) { Text(if (lessonHintUsed) "💡" else "💡 DICA", color = if (lessonHintUsed) muted else pink, fontWeight = FontWeight.Bold) }
                Text("LIÇÃO ${lesson.number}", color = muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Text(lesson.title, color = text, fontSize = 25.sp, fontWeight = FontWeight.Black)
            Text(lesson.subtitle, color = muted, fontSize = 13.sp)
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { (stage + 1) / 7f },
                modifier = Modifier.fillMaxWidth().height(6.dp),
                color = pink,
                trackColor = panel
            )

        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (stage) {
                0 -> {
                    LessonSectionLabel("PARTE 1 · EXPLORE NO SEU RITMO", pink)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = panel),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Vamos entender isso juntos", color = text, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                            Text(lesson.introduction, color = muted, fontSize = 14.sp, lineHeight = 22.sp)
                            Text("Toque nos tópicos abaixo para explorar cada ideia.", color = accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    lesson.concepts.forEachIndexed { index, item ->
                        LessonConceptCard(
                            number = index + 1,
                            title = item.first.substringAfter(". ").ifBlank { item.first },
                            explanation = item.second,
                            blockType = lessonConceptPreviewType(lesson.id, item.first),
                            expanded = expandedConcept == index,
                            onClick = { expandedConcept = if (expandedConcept == index) -1 else index },
                            accent = accent,
                            panel = panel,
                            text = text,
                            muted = muted
                        )
                    }
                    LessonNote("Conecte com a prática", "Não precisa memorizar tudo de uma vez. Explore os tópicos, observe os exemplos e veja como cada ideia aparece nos blocos.", accent, panel, text)
                    Text("Quando estiver pronto, vamos ver um programa funcionando.", color = accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                1 -> {
                    LessonSectionLabel("PARTE 2 · VEJA COMO FUNCIONA", pink)
                    Card(colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(lesson.exampleTitle, color = text, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                            Text(lesson.exampleDescription, color = muted, fontSize = 14.sp, lineHeight = 22.sp)
                        }
                    }
                    Text("Acompanhe o que acontece em cada etapa:", color = text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    lesson.exampleSteps.forEachIndexed { index, step ->
                        Card(colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(14.dp)) {
                            Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.Top) {
                                Box(Modifier.size(30.dp).background(accent.copy(alpha = 0.14f), RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
                                    Text("${index + 1}", color = accent, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                                }
                                Spacer(Modifier.width(11.dp))
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    ScratchBlockPreview(
                                        blockType = lessonExamplePreviewType(lesson.id, step.first),
                                        modifier = Modifier.fillMaxWidth().height(54.dp)
                                    )
                                    Text(step.first, color = text, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text(step.second, color = muted, fontSize = 12.sp, lineHeight = 18.sp)
                                }
                            }
                        }
                    }
                    LessonNote("Sua vez está chegando", "No próximo passo, você vai conferir o que entendeu. Depois, poderá aplicar essas ideias em uma atividade prática.", accent, panel, text)
                }
                2 -> {
                    val q = lesson.questions[questionIndex]
                    LessonSectionLabel("PARTE 3 · VERIFIQUE O APRENDIZADO", pink)
                    Text("Quiz da lição", color = text, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Responda a todas as perguntas. É necessário acertar cada uma para avançar.", color = muted, fontSize = 13.sp)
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
                    LessonSectionLabel("PARTE 4 · CORRIJA O PROGRAMA", pink)
                    var selectedPosition by remember(lesson.id) { mutableStateOf<Int?>(null) }
                    Text("Organize os blocos", color = text, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Os blocos já estão prontos, mas fora de ordem. Toque em um bloco e depois na posição com que deseja trocar.", color = muted, fontSize = 13.sp, lineHeight = 19.sp)
                    practiceOrder.forEachIndexed { position, stepIndex ->
                        val selected = selectedPosition == position
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable {
                                val previous = selectedPosition
                                if (previous == null) selectedPosition = position
                                else if (previous == position) selectedPosition = null
                                else {
                                    val reordered = practiceOrder.toMutableList()
                                    val temporary = reordered[previous]
                                    reordered[previous] = reordered[position]
                                    reordered[position] = temporary
                                    practiceOrder = reordered
                                    selectedPosition = null
                                }
                            },
                            colors = CardDefaults.cardColors(containerColor = if (selected) accent.copy(alpha = 0.22f) else panel),
                            border = androidx.compose.foundation.BorderStroke(if (selected) 2.dp else 1.dp, if (selected) accent else panel)
                        ) {
                            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(30.dp).background(if (selected) accent else pink.copy(alpha = 0.16f), RoundedCornerShape(9.dp)), contentAlignment = Alignment.Center) {
                                    Text("${position + 1}", color = if (selected) Color.White else pink, fontWeight = FontWeight.ExtraBold)
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(lesson.practiceSteps[stepIndex], color = text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                Text(if (selected) "SELECIONADO" else "↕", color = if (selected) accent else muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { practiceOrder = lesson.practiceInitialOrder.toList(); selectedPosition = null }) { Text("REINICIAR ORDEM", color = accent) }
                        Spacer(Modifier.weight(1f))
                        Text("${practiceOrder.size} blocos", color = muted, fontSize = 11.sp)
                    }
                    if (correctOrder) LessonNote("Sequência correta", "Perfeito! Você organizou todos os blocos. Continue para a próxima atividade.", green, panel, text)
                }
                4 -> {
                    LessonSectionLabel("PARTE 5 · VERDADEIRO OU FALSO", pink)
                    Text("Confira seu raciocínio", color = text, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)

                    val tfIndex = tfAnswers.size.coerceAtMost(trueFalseItems.lastIndex)
                    val tfCorrect = tfSelectedAnswer == trueFalseItems[tfIndex].second
                    Card(colors = CardDefaults.cardColors(containerColor = panel)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("PERGUNTA ${tfIndex + 1} DE ${trueFalseItems.size}", color = pink, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                            Text(trueFalseItems[tfIndex].first, color = text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(onClick = { if (!tfAnswerChecked) tfSelectedAnswer = true }, modifier = Modifier.weight(1f), enabled = !tfAnswerChecked, colors = ButtonDefaults.buttonColors(containerColor = if (tfSelectedAnswer == true) accent else panel)) { Text("VERDADEIRO", color = if (tfSelectedAnswer == true) Color.White else text) }
                                Button(onClick = { if (!tfAnswerChecked) tfSelectedAnswer = false }, modifier = Modifier.weight(1f), enabled = !tfAnswerChecked, colors = ButtonDefaults.buttonColors(containerColor = if (tfSelectedAnswer == false) accent else panel)) { Text("FALSO", color = if (tfSelectedAnswer == false) Color.White else text) }
                            }
                            if (tfAnswerChecked) {
                                Text(if (tfCorrect) "Você acertou!" else "Você errou. A resposta correta é ${if (trueFalseItems[tfIndex].second) "VERDADEIRO" else "FALSO"}.", color = if (tfCorrect) green else red, fontWeight = FontWeight.Bold)
                                Text(trueFalseExplanations[tfIndex], color = muted, fontSize = 13.sp, lineHeight = 19.sp)
                            }
                            if (!tfAnswerChecked) {
                                Button(onClick = { if (tfSelectedAnswer != null) tfAnswerChecked = true }, enabled = tfSelectedAnswer != null, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = accent)) { Text("CONFERIR RESPOSTA") }
                            } else {
                                Button(onClick = {
                                    tfAnswers[tfIndex] = tfSelectedAnswer ?: false
                                    tfSelectedAnswer = null
                                    tfAnswerChecked = false
                                    if (tfIndex == trueFalseItems.lastIndex) stage = 5
                                }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = accent)) {
                                    Text(if (tfIndex == trueFalseItems.lastIndex) "IR PARA A MISSÃO" else "PRÓXIMA PERGUNTA")
                                }
                            }
                        }
                    }
                    if (tfAnswers.size == trueFalseItems.size) LessonNote("Etapa concluída", "Você respondeu às cinco afirmações e recebeu o feedback de cada resposta.", green, panel, text)
                }
                5 -> {
                    LessonSectionLabel("PARTE 6 · MISSÃO DE PROGRAMAÇÃO", pink)
                    Text(lesson.practiceTitle, color = text, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text(lesson.practiceDescription, color = muted, fontSize = 13.sp, lineHeight = 19.sp)
                    Card(colors = CardDefaults.cardColors(containerColor = panel)) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("DESAFIO DO MÓDULO", color = accent, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                            Text(lesson.practiceObjective, color = text, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold)
                            Text("Construa o programa no editor usando os blocos do SPIKE Prime.", color = muted, fontSize = 12.sp)
                        }
                    }
                    Button(onClick = { showProgramming = true }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = accent)) { Text("ABRIR ÁREA DE PROGRAMAÇÃO  →") }
                }
                6 -> {
                    Spacer(Modifier.height(20.dp))
                    Box(Modifier.fillMaxWidth().background(panel, RoundedCornerShape(22.dp)).padding(24.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(Modifier.size(64.dp).background(green, RoundedCornerShape(50)), contentAlignment = Alignment.Center) { Text("✓", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Black) }
                            Text("PARABÉNS!", color = green, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                            Text("Módulo " + lesson.number + " concluído!", color = text, fontSize = 23.sp, fontWeight = FontWeight.Black)
                            Text("Você concluiu " + lesson.title + ".", color = muted, fontSize = 14.sp, lineHeight = 21.sp)
                            val nextLesson = progressiveLessons.firstOrNull { it.number.toInt() == lesson.number.toInt() + 1 }
                            Text(if (nextLesson != null) "PRÓXIMA LIÇÃO: " + nextLesson.number + " · " + nextLesson.title else "Você concluiu os cinco módulos introdutórios!", color = text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Button(onClick = onContinueNext, colors = ButtonDefaults.buttonColors(containerColor = accent)) { Text(if (nextLesson != null) "CONTINUAR PARA A PRÓXIMA LIÇÃO" else "VOLTAR À TRILHA") }
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
        if (stage != 5 && stage != 7) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = { if (stage > 0) stage -= 1 }, enabled = stage > 0) {
                    Text("← PARTE ANTERIOR", color = if (stage > 0) accent else muted)
                }
                TextButton(onClick = { if (stage < maxStageSeen) stage += 1 }, enabled = stage < maxStageSeen) {
                    Text("REVER PRÓXIMA PARTE →", color = if (stage < maxStageSeen) accent else muted)
                }
            }
        }
        if (stage < 6) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (stage > 0 && stage != 2) {
                    TextButton(onClick = { stage -= 1 }) { Text("VOLTAR ETAPA", color = muted) }
                }
                Spacer(Modifier.weight(1f))
                if (stage == 0 || stage == 1 || (stage == 3 && correctOrder) || (stage == 4 && tfAnswers.size == trueFalseItems.size && !tfAnswerChecked)) {
                    Button(onClick = { stage += 1 }, colors = ButtonDefaults.buttonColors(containerColor = accent)) {
                        Text(when (stage) { 0 -> "VER EXEMPLO"; 1 -> "FAZER QUIZ"; 3 -> "CONTINUAR"; else -> "ABRIR MISSÃO" })
                    }
                }
            }
        }
    }
    }
}
