package br.com.mosanielbr.spikeacademy

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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

    var stage by remember { mutableStateOf(if (alreadyCompleted) 3 else 0) }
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
                else -> {
                    LessonSectionLabel("PARTE 4 · ATIVIDADE PRÁTICA", pink)
                    Text("Monte o programa na ordem correta.", color = text, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Objetivo: configurar o motor A em 50%, iniciar o motor, esperar 2 segundos e pará-lo. Adicione os blocos abaixo e organize-os de cima para baixo.", color = muted, fontSize = 13.sp, lineHeight = 19.sp)
                    LessonNote("Dica", "O bloco amarelo inicia o programa. Depois, configure a velocidade antes de iniciar o motor.", blue, panel, text)
                    Text("BLOCOS DISPONÍVEIS", color = muted, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                    blocks.forEach { block ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            LessonBlockTile(block, false, panel, text, Modifier.weight(1f))
                            TextButton(onClick = { if (!practicePassed) placedBlocks.add(block.id) }) { Text("+ ADICIONAR", color = blue, fontSize = 10.sp) }
                        }
                    }
                    Text("SEU PROGRAMA · ${placedBlocks.size} BLOCOS", color = muted, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                    if (placedBlocks.isEmpty()) {
                        Text("Adicione os blocos necessários para começar.", color = muted, fontSize = 13.sp)
                    } else {
                        placedBlocks.forEachIndexed { index, id ->
                            val block = blocks.first { it.id == id }
                            val wrong = practiceChecked && (index >= expected.size || expected.getOrNull(index) != id)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("%02d".format(index + 1), color = muted, fontSize = 11.sp, modifier = Modifier.width(25.dp))
                                LessonBlockTile(block, wrong, panel, text, Modifier.weight(1f))
                                Column {
                                    TextButton(onClick = { if (index > 0 && !practicePassed) { val item = placedBlocks.removeAt(index); placedBlocks.add(index - 1, item); practiceChecked = false } }, enabled = index > 0 && !practicePassed) { Text("↑", color = blue) }
                                    TextButton(onClick = { if (index < placedBlocks.lastIndex && !practicePassed) { val item = placedBlocks.removeAt(index); placedBlocks.add(index + 1, item); practiceChecked = false } }, enabled = index < placedBlocks.lastIndex && !practicePassed) { Text("↓", color = blue) }
                                    TextButton(onClick = { if (!practicePassed) { placedBlocks.removeAt(index); practiceChecked = false } }, enabled = !practicePassed) { Text("×", color = red) }
                                }
                            }
                        }
                    }
                    if (practiceChecked && !correctNow) {
                        LessonNote("Ainda há blocos fora de posição", practiceMessage, red, panel, text)
                    }
                    if (practicePassed) {
                        LessonNote("Missão concluída!", if (userName.isBlank()) "Você montou o programa corretamente. Excelente trabalho!" else "Muito bem, ${userName}! Você montou seu primeiro programa corretamente.", green, panel, text)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            practiceChecked = true
                            if (correctNow) {
                                practicePassed = true
                                practiceMessage = "Todos os blocos estão na posição correta."
                            } else {
                                val wrongIndexes = placedBlocks.indices.filter { expected.getOrNull(it) != placedBlocks[it] || it >= expected.size }
                                practiceMessage = if (wrongIndexes.isEmpty() && placedBlocks.size < expected.size) {
                                    "Faltam ${expected.size - placedBlocks.size} bloco(s)."
                                } else {
                                    "Confira os blocos destacados em vermelho. A sequência precisa ter cinco blocos e seguir a ordem indicada no objetivo."
                                }
                            }
                        }, enabled = quizPassed && !practicePassed, colors = ButtonDefaults.buttonColors(containerColor = blue)) {
                            Text("VERIFICAR PROGRAMA")
                        }
                        TextButton(onClick = { placedBlocks.clear(); practiceChecked = false; practiceMessage = ""; practicePassed = false }) {
                            Text("LIMPAR", color = pink)
                        }
                    }
                    if (practicePassed && !alreadyCompleted) {
                        Button(onClick = onCompleted, colors = ButtonDefaults.buttonColors(containerColor = green)) { Text("CONCLUIR LIÇÃO") }
                    } else if (practicePassed && alreadyCompleted) {
                        Text("LIÇÃO JÁ CONCLUÍDA", color = green, fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
        color = if (wrong) Color(0xFFFFE3E1) else block.color,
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
