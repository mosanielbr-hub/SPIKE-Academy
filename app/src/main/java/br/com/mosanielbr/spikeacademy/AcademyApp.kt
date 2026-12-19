package br.com.mosanielbr.spikeacademy

import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class AcademyPalette(
    val background: Color, val surface: Color, val surfaceAlt: Color,
    val text: Color, val muted: Color, val primary: Color,
    val secondary: Color, val yellow: Color
)

private fun palette(dark: Boolean) = if (dark) AcademyPalette(
    Color(0xFF101827), Color(0xFF192438), Color(0xFF24334B),
    Color(0xFFF4F7FC), Color(0xFFAAB8CC), Color(0xFF42D7E8),
    Color(0xFFA855F7), Color(0xFFC084FC)
) else AcademyPalette(
    Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFF1F7FB),
    Color(0xFF172B45), Color(0xFF65758B), Color(0xFF159CC7),
    Color(0xFFE5008A), Color(0xFFF472B6)
)

private data class AcademyTab(val label: String, val symbol: String)
private val tabs = listOf(
    AcademyTab("Aprender", "⌂"),
    AcademyTab("Praticar", "▦"),
    AcademyTab("Biblioteca", "▤"),
    AcademyTab("Configurações", "⚙")
)

@Composable
fun AcademyApp(
    isDark: Boolean,
    onThemeChange: (Boolean) -> Unit,
    userName: String,
    onNameChange: (String) -> Unit,
    completedLessons: Set<String>,
    onLessonCompleted: (String) -> Unit
) {
    val p = palette(isDark)
    var selectedTab by remember { mutableIntStateOf(0) }
    var activeLessonId by remember { mutableStateOf<String?>(null) }
    val firstLessonCompleted = "u1_l1" in completedLessons
    var showNameDialog by remember { mutableStateOf(userName.isBlank()) }
    var nameDraft by remember { mutableStateOf(userName) }

    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = { if (userName.isNotBlank()) showNameDialog = false },
            title = { Text("Como podemos te chamar?") },
            text = {
                Column {
                    Text("Vamos usar seu nome nas mensagens quando você concluir uma lição.")
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = nameDraft,
                        onValueChange = { value -> nameDraft = value.replaceFirstChar { first -> first.titlecase() } },
                        singleLine = true,
                        label = { Text("Seu nome") },
                        placeholder = { Text("Digite seu nome") }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleanName = nameDraft.trim().replaceFirstChar { first -> first.titlecase() }
                        if (cleanName.isNotEmpty()) {
                            onNameChange(cleanName)
                            showNameDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = p.primary)
                ) { Text("Continuar") }
            },
            containerColor = p.surface,
            titleContentColor = p.text,
            textContentColor = p.muted
        )
    }

    if (activeLessonId != null) {
        when (activeLessonId) {
            "u1_l1" -> FirstBlocksLesson(
                isDark = isDark,
                userName = userName,
                alreadyCompleted = firstLessonCompleted,
                onBack = { activeLessonId = null },
                onCompleted = { onLessonCompleted("u1_l1") }
            )
            "u1_l2" -> ProgressiveSpikeLesson(2, isDark, userName, "u1_l2" in completedLessons, { activeLessonId = null }) { onLessonCompleted("u1_l2") }
            "u1_l3" -> ProgressiveSpikeLesson(3, isDark, userName, "u1_l3" in completedLessons, { activeLessonId = null }) { onLessonCompleted("u1_l3") }
            "u1_l4" -> ProgressiveSpikeLesson(4, isDark, userName, "u1_l4" in completedLessons, { activeLessonId = null }) { onLessonCompleted("u1_l4") }
            "u1_l5" -> ProgressiveSpikeLesson(5, isDark, userName, "u1_l5" in completedLessons, { activeLessonId = null }) { onLessonCompleted("u1_l5") }
        }
    } else {
        Scaffold(
            containerColor = p.background,
            bottomBar = {
                NavigationBar(containerColor = p.surface, contentColor = p.text) {
                    tabs.forEachIndexed { index, tab ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = { Text(tab.symbol, fontSize = 20.sp, fontWeight = FontWeight.Bold) },
                            label = { Text(tab.label, fontSize = 10.sp, maxLines = 1) }
                        )
                    }
                }
            }
        ) { padding ->
            when (selectedTab) {
                0 -> LearningScreen(Modifier.padding(padding), p, userName, completedLessons) { lessonId -> activeLessonId = lessonId }
                1 -> SimpleSectionScreen(Modifier.padding(padding), p, "MÃO NA MASSA", "Aprenda fazendo", "Desafios curtos para testar sua lógica e interpretar programas.", listOf("Monte uma sequência", "Encontre o erro", "Escolha o comando correto"))
                2 -> BlockLibraryScreen(Modifier.padding(padding), p)
                else -> SettingsScreen(
                    Modifier.padding(padding), p, isDark, onThemeChange, userName,
                    onEditName = { nameDraft = userName; showNameDialog = true }
                )
            }
        }
    }
}

@Composable
private fun LearningScreen(modifier: Modifier, p: AcademyPalette, userName: String, completedLessons: Set<String>, onStartLesson: (String) -> Unit) {
    val lessonCompleted = "u1_l1" in completedLessons
    val lesson2Completed = "u1_l2" in completedLessons
    val lesson3Completed = "u1_l3" in completedLessons
    val lesson4Completed = "u1_l4" in completedLessons
    val lesson5Completed = "u1_l5" in completedLessons
    val completedCount = listOf(lessonCompleted, lesson2Completed, lesson3Completed, lesson4Completed, lesson5Completed).count { it }
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(22.dp))
        BrandHeader(p)
        Spacer(Modifier.height(28.dp))
        Text(if (userName.isBlank()) "OLÁ, EXPLORADOR!" else "OLÁ, ${userName.uppercase()}!", color = p.secondary, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.4.sp)
        Spacer(Modifier.height(6.dp))
        Text("Vamos construir\nideias com robôs.", color = p.text, fontSize = 29.sp, lineHeight = 34.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(8.dp))
        Text("Aprenda programação, experimente e descubra o que seu SPIKE Prime pode fazer.", color = p.muted, fontSize = 14.sp, lineHeight = 21.sp)
        Spacer(Modifier.height(22.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickStat("AULAS", "$completedCount / 5", p.primary, p, Modifier.weight(1f))
            QuickStat("PROGRESSO", "${completedCount * 20}%", p.secondary, p, Modifier.weight(1f))
        }
        Spacer(Modifier.height(24.dp))
        Card(Modifier.fillMaxWidth().clickable { onStartLesson("u1_l1") }, colors = CardDefaults.cardColors(containerColor = p.primary), shape = RoundedCornerShape(24.dp)) {
            Column(Modifier.padding(20.dp)) {
                Text("SUA PRIMEIRA MISSÃO", color = Color.White.copy(alpha = 0.85f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Spacer(Modifier.height(8.dp))
                Text("Conheça a lógica\npor trás dos blocos.", color = Color.White, fontSize = 22.sp, lineHeight = 27.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(14.dp))
                Surface(color = Color.White, shape = RoundedCornerShape(50)) {
                    Text(if (lessonCompleted) "REVISAR LIÇÃO  →" else "COMEÇAR A APRENDER  →", Modifier.padding(horizontal = 15.dp, vertical = 10.dp), color = Color(0xFF9B3F1D), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
        Spacer(Modifier.height(26.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Trilha de aprendizagem", color = p.text, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.weight(1f))
            Text("01 — 06", color = p.muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(12.dp))
        UnitCard("01", "Primeiros passos", "Lógica, blocos e sequência de comandos", if (lessonCompleted) "LIÇÃO CONCLUÍDA" else "COMEÇAR LIÇÃO", p.primary, false, p) { onStartLesson("u1_l1") }
        UnitCard("02", "Motores e movimento", "Portas, potência, direção e duração", if (lesson2Completed) "LIÇÃO CONCLUÍDA" else if (lessonCompleted) "PRÓXIMA LIÇÃO" else "CONCLUA A LIÇÃO 01", p.secondary, !lessonCompleted, p) { onStartLesson("u1_l2") }
        UnitCard("03", "Sensores", "Leitura de dados e interação com o ambiente", if (lesson3Completed) "LIÇÃO CONCLUÍDA" else if (lesson2Completed) "PRÓXIMA LIÇÃO" else "CONCLUA A LIÇÃO 02", p.secondary, !lesson2Completed, p) { onStartLesson("u1_l3") }
        UnitCard("04", "Estruturas de controle", "Condições, comparações e repetições", if (lesson4Completed) "LIÇÃO CONCLUÍDA" else if (lesson3Completed) "PRÓXIMA LIÇÃO" else "CONCLUA A LIÇÃO 03", p.primary, !lesson3Completed, p) { onStartLesson("u1_l4") }
        UnitCard("05", "Dados e organização", "Variáveis, operadores e funções", if (lesson5Completed) "LIÇÃO CONCLUÍDA" else if (lesson4Completed) "PRÓXIMA LIÇÃO" else "CONCLUA A LIÇÃO 04", p.yellow, !lesson4Completed, p) { onStartLesson("u1_l5") }
        UnitCard("06", "Desafios de robótica", "Use a lógica para resolver missões", "RESERVADO PARA DESAFIOS", p.secondary, true, p)
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun BrandHeader(p: AcademyPalette) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(p.primary), contentAlignment = Alignment.Center) {
            Text("S", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Black)
        }
        Spacer(Modifier.width(11.dp))
        Column {
            Text("SPIKE", color = p.text, fontSize = 19.sp, fontWeight = FontWeight.Black, letterSpacing = 1.4.sp)
            Text("ACADEMY", color = p.muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.6.sp)
        }
        Spacer(Modifier.weight(1f))
        Surface(color = p.surfaceAlt, shape = RoundedCornerShape(50)) {
            Text("LEARN • BUILD", Modifier.padding(horizontal = 11.dp, vertical = 8.dp), color = p.muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun QuickStat(label: String, value: String, accent: Color, p: AcademyPalette, modifier: Modifier) {
    Surface(modifier, color = p.surface, shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 13.dp)) {
            Text(label, color = p.muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(Modifier.height(4.dp))
            Text(value, color = accent, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun UnitCard(number: String, title: String, subtitle: String, status: String, accent: Color, locked: Boolean, p: AcademyPalette, onClick: (() -> Unit)? = null) {
    Card(Modifier.fillMaxWidth().padding(bottom = 10.dp).clickable(enabled = !locked && onClick != null) { onClick?.invoke() }, colors = CardDefaults.cardColors(containerColor = p.surface), shape = RoundedCornerShape(18.dp)) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)).background(accent.copy(alpha = 0.15f)).border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                Text(number, color = accent, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = if (locked) p.muted else p.text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(3.dp))
                Text(subtitle, color = p.muted, fontSize = 11.sp, lineHeight = 15.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(6.dp))
                Text(status, color = accent, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.8.sp)
            }
            Text(if (locked) "🔒" else "→", color = accent, fontSize = 17.sp)
        }
    }
}


private data class LibraryEntry(val title: String, val description: String)
private data class LibraryGroup(val title: String, val color: Color, val icon: String, val summary: String, val entries: List<LibraryEntry>)

private val libraryGroups = listOf(
    LibraryGroup("Motores", Color(0xFF159ED5), "⚙", "Controle dos motores conectados ao Hub.", listOf(
        LibraryEntry("Executar motor por tempo", "Gira o motor selecionado no sentido escolhido durante o tempo definido."),
        LibraryEntry("Ir pelo caminho mais curto", "Move o eixo até a posição angular escolhendo o menor percurso."),
        LibraryEntry("Iniciar motor", "Inicia o giro contínuo do motor até receber outro comando."),
        LibraryEntry("Parar motor", "Encerra o movimento do motor selecionado."),
        LibraryEntry("Definir velocidade", "Configura a velocidade solicitada ao motor em porcentagem."),
        LibraryEntry("Posição do motor", "Retorna a posição angular medida pelo motor."),
        LibraryEntry("Velocidade do motor", "Retorna a velocidade atual medida pelo motor.")
    )),
    LibraryGroup("Movimento", Color(0xFFE94BB5), "➜", "Deslocamento coordenado da base do robô.", listOf(
        LibraryEntry("Mover por rotações", "Move a base na direção escolhida pela quantidade de rotações informada."),
        LibraryEntry("Iniciar movimento", "Começa o deslocamento contínuo da base na direção selecionada."),
        LibraryEntry("Mover com direção", "Move por uma distância definida aplicando direção para seguir reto ou fazer curva."),
        LibraryEntry("Iniciar movimento com direção", "Inicia o deslocamento contínuo com o valor de direção configurado."),
        LibraryEntry("Parar movimento", "Interrompe o deslocamento coordenado da base."),
        LibraryEntry("Definir velocidade de movimento", "Ajusta a velocidade solicitada para os motores da base."),
        LibraryEntry("Definir motores de movimento", "Seleciona as portas conectadas aos motores da base, por exemplo A+B."),
        LibraryEntry("Definir distância por rotação", "Configura a distância percorrida pela base em uma rotação dos motores.")
    )),
    LibraryGroup("Luz", Color(0xFF9254DE), "▦", "Matriz de LEDs e luzes do Hub.", listOf(
        LibraryEntry("Ligar matriz por tempo", "Exibe o padrão escolhido durante o intervalo configurado."),
        LibraryEntry("Ligar matriz", "Acende a matriz com o desenho selecionado até outro comando alterá-la."),
        LibraryEntry("Gravar texto", "Apresenta uma mensagem na matriz de LEDs."),
        LibraryEntry("Desligar pixels", "Apaga os pixels da matriz."),
        LibraryEntry("Definir brilho", "Ajusta a intensidade luminosa da matriz em porcentagem."),
        LibraryEntry("Definir pixel", "Altera um pixel específico usando suas coordenadas."),
        LibraryEntry("Girar matriz", "Altera a orientação do conteúdo exibido."),
        LibraryEntry("Definir orientação", "Escolhe a orientação de textos e imagens na matriz."),
        LibraryEntry("Luz do botão central", "Altera a cor ou o estado luminoso do botão central do Hub."),
        LibraryEntry("Acender luz da porta", "Controla os LEDs indicadores associados à porta selecionada.")
    )),
    LibraryGroup("Eventos", Color(0xFFF2C500), "⚑", "Gatilhos que iniciam sequências quando algo acontece.", listOf(
        LibraryEntry("Quando o programa iniciar", "Dispara os comandos conectados quando a execução começa."),
        LibraryEntry("Quando a cor for detectada", "Inicia a sequência quando o sensor reconhecer a cor configurada."),
        LibraryEntry("Quando o sensor de força for pressionado", "Dispara quando o sensor de força detectar um pressionamento."),
        LibraryEntry("Quando a distância atingir um limite", "Inicia quando a leitura do sensor de distância alcançar o limite."),
        LibraryEntry("Quando o Hub inclinar", "Dispara quando a orientação corresponder à inclinação escolhida."),
        LibraryEntry("Quando um lado ficar para cima", "Detecta quando o lado selecionado do Hub está voltado para cima."),
        LibraryEntry("Quando o Hub ficar equilibrado", "Inicia quando o Hub detectar a posição equilibrada."),
        LibraryEntry("Quando um botão for pressionado", "Dispara quando o botão selecionado do Hub for pressionado."),
        LibraryEntry("Quando o temporizador atingir um valor", "Inicia quando o temporizador alcançar o tempo configurado."),
        LibraryEntry("Quando uma condição for verdadeira", "Dispara quando a expressão lógica conectada resultar verdadeira."),
        LibraryEntry("Quando receber mensagem", "Inicia a sequência ao receber a mensagem selecionada."),
        LibraryEntry("Transmitir mensagem", "Envia uma mensagem para outros scripts que aguardam esse evento."),
        LibraryEntry("Transmitir mensagem e esperar", "Envia uma mensagem e aguarda as sequências iniciadas antes de continuar.")
    )),
    LibraryGroup("Controle", Color(0xFFFFAB19), "↻", "Decisões, esperas e estruturas de repetição.", listOf(
        LibraryEntry("Esperar", "Pausa a sequência pelo número de segundos informado."),
        LibraryEntry("Repetir N vezes", "Executa os blocos internos uma quantidade definida de vezes."),
        LibraryEntry("Repetir para sempre", "Repete os comandos internos enquanto o programa estiver ativo."),
        LibraryEntry("Se", "Executa os comandos internos somente quando a condição for verdadeira."),
        LibraryEntry("Se / senão", "Escolhe um caminho quando a condição é verdadeira e outro quando é falsa."),
        LibraryEntry("Esperar até que", "Pausa a sequência até que a condição conectada seja satisfeita."),
        LibraryEntry("Repetir até que", "Repete os comandos até que a condição se torne verdadeira."),
        LibraryEntry("Parar outras tarefas", "Interrompe outras sequências de execução conforme a opção escolhida."),
        LibraryEntry("Parar", "Encerra a execução conforme o modo selecionado.")
    )),
    LibraryGroup("Sensores", Color(0xFF32BBD0), "◉", "Leituras dos sensores e do Hub.", listOf(
        LibraryEntry("Sensor de cor: é a cor?", "Retorna verdadeiro quando a cor detectada corresponde à selecionada."),
        LibraryEntry("Cor detectada", "Retorna a cor identificada pelo sensor."),
        LibraryEntry("Comparar reflexão", "Compara a luz refletida com um valor de referência."),
        LibraryEntry("Luz refletida", "Retorna a intensidade de luz refletida medida."),
        LibraryEntry("Sensor de força pressionado?", "Informa se o botão do sensor de força está pressionado."),
        LibraryEntry("Pressão do sensor", "Retorna o nível de pressão medido."),
        LibraryEntry("Distância passou do limite?", "Compara a distância medida com o limite configurado."),
        LibraryEntry("Distância em porcentagem", "Retorna a leitura de distância em escala percentual."),
        LibraryEntry("Orientação do Hub", "Verifica a inclinação do Hub na direção selecionada."),
        LibraryEntry("Hub equilibrado?", "Indica se o Hub está na posição equilibrada."),
        LibraryEntry("Ângulo do giroscópio", "Retorna o ângulo medido pelo sensor de movimento."),
        LibraryEntry("Redefinir ângulo", "Zera a referência angular para iniciar nova medição."),
        LibraryEntry("Botão do Hub pressionado?", "Verifica se o botão selecionado está pressionado."),
        LibraryEntry("Temporizador", "Retorna o tempo decorrido desde a última redefinição."),
        LibraryEntry("Redefinir temporizador", "Zera a contagem de tempo."),
        LibraryEntry("Valor de cor", "Retorna o valor numérico associado à leitura de cor."),
        LibraryEntry("Distância", "Retorna a leitura de distância do sensor."),
        LibraryEntry("Força", "Retorna o valor medido pelo sensor de força."),
        LibraryEntry("Inclinação", "Retorna informação numérica sobre a inclinação detectada.")
    )),
    LibraryGroup("Operadores", Color(0xFF00A651), "∑", "Cálculos, comparações e lógica.", listOf(
        LibraryEntry("Número aleatório", "Gera um número dentro do intervalo mínimo e máximo."),
        LibraryEntry("Adição (+)", "Soma dois valores."),
        LibraryEntry("Subtração (−)", "Subtrai o segundo valor do primeiro."),
        LibraryEntry("Multiplicação (×)", "Multiplica dois valores."),
        LibraryEntry("Divisão (÷)", "Divide o primeiro valor pelo segundo; o divisor não deve ser zero."),
        LibraryEntry("Menor que (<)", "Verdadeiro quando o valor esquerdo é menor que o direito."),
        LibraryEntry("Igual a (=)", "Verdadeiro quando os valores comparados são iguais."),
        LibraryEntry("Maior que (>)", "Verdadeiro quando o valor esquerdo é maior que o direito."),
        LibraryEntry("E", "Verdadeiro somente quando todas as condições forem verdadeiras."),
        LibraryEntry("OU", "Verdadeiro quando pelo menos uma condição for verdadeira."),
        LibraryEntry("Não", "Inverte o resultado lógico: verdadeiro vira falso e vice-versa."),
        LibraryEntry("Número", "Representa um valor numérico conectado a outro bloco.")
    ))
)


private fun libraryGroupPreviewType(title: String): String = when (title) {
    "Motores" -> "spike_motor_run"
    "Movimento" -> "spike_move"
    "Luz" -> "spike_light_display"
    "Eventos" -> "event_whenflagclicked"
    "Controle" -> "control_repeat"
    "Sensores" -> "spike_color_sensor"
    "Operadores" -> "operator_add"
    else -> error("Categoria sem prévia: $title")
}

private fun libraryEntryPreviewType(title: String, group: String): String = when (group to title) {
    "Motores" to "Executar motor por tempo" -> "spike_motor_run"
    "Motores" to "Ir pelo caminho mais curto" -> "spike_motor_go_to"
    "Motores" to "Iniciar motor" -> "spike_motor_start"
    "Motores" to "Parar motor" -> "spike_motor_stop"
    "Motores" to "Definir velocidade" -> "spike_motor_speed"
    "Motores" to "Posição do motor" -> "spike_motor_position"
    "Motores" to "Velocidade do motor" -> "spike_motor_velocity"

    "Movimento" to "Mover por rotações" -> "spike_move"
    "Movimento" to "Iniciar movimento" -> "spike_move_start"
    "Movimento" to "Mover com direção" -> "spike_move_steering"
    "Movimento" to "Iniciar movimento com direção" -> "spike_move_steering_start"
    "Movimento" to "Parar movimento" -> "spike_move_stop"
    "Movimento" to "Definir velocidade de movimento" -> "spike_move_speed"
    "Movimento" to "Definir motores de movimento" -> "spike_move_pair"
    "Movimento" to "Definir distância por rotação" -> "spike_move_rotation_distance"

    "Luz" to "Ligar matriz por tempo" -> "spike_light_on"
    "Luz" to "Ligar matriz" -> "spike_light_display"
    "Luz" to "Gravar texto" -> "spike_light_text"
    "Luz" to "Desligar pixels" -> "spike_light_off"
    "Luz" to "Definir brilho" -> "spike_light_brightness"
    "Luz" to "Definir pixel" -> "spike_light_pixel"
    "Luz" to "Girar matriz" -> "spike_light_rotate"
    "Luz" to "Definir orientação" -> "spike_orientation_up"
    "Luz" to "Luz do botão central" -> "spike_hub_light"
    "Luz" to "Acender luz da porta" -> "spike_port_light"

    "Eventos" to "Quando o programa iniciar" -> "event_whenflagclicked"
    "Eventos" to "Quando a cor for detectada" -> "spike_event_color"
    "Eventos" to "Quando o sensor de força for pressionado" -> "spike_event_force"
    "Eventos" to "Quando a distância atingir um limite" -> "spike_event_distance"
    "Eventos" to "Quando o Hub inclinar" -> "spike_event_tilted"
    "Eventos" to "Quando um lado ficar para cima" -> "spike_event_side_up"
    "Eventos" to "Quando o Hub ficar equilibrado" -> "spike_event_balanced"
    "Eventos" to "Quando um botão for pressionado" -> "spike_event_button"
    "Eventos" to "Quando o temporizador atingir um valor" -> "spike_event_timer"
    "Eventos" to "Quando uma condição for verdadeira" -> "spike_event_condition"
    "Eventos" to "Quando receber mensagem" -> "spike_event_receive_message"
    "Eventos" to "Transmitir mensagem" -> "spike_event_broadcast"
    "Eventos" to "Transmitir mensagem e esperar" -> "spike_event_broadcast_wait"

    "Controle" to "Esperar" -> "control_wait"
    "Controle" to "Repetir N vezes" -> "control_repeat"
    "Controle" to "Repetir para sempre" -> "control_forever"
    "Controle" to "Se" -> "control_if"
    "Controle" to "Se / senão" -> "control_if_else"
    "Controle" to "Esperar até que" -> "control_wait_until"
    "Controle" to "Repetir até que" -> "control_repeat_until"
    "Controle" to "Parar outras tarefas" -> "control_stop_other"
    "Controle" to "Parar" -> "control_stop"

    "Sensores" to "Sensor de cor: é a cor?" -> "spike_color_sensor"
    "Sensores" to "Cor detectada" -> "spike_color_value"
    "Sensores" to "Comparar reflexão" -> "spike_reflection_compare"
    "Sensores" to "Luz refletida" -> "spike_reflected_light"
    "Sensores" to "Sensor de força pressionado?" -> "spike_force_pressed"
    "Sensores" to "Pressão do sensor" -> "spike_force_pressure"
    "Sensores" to "Distância passou do limite?" -> "spike_distance_compare"
    "Sensores" to "Distância em porcentagem" -> "spike_distance_percent"
    "Sensores" to "Orientação do Hub" -> "spike_orientation_up"
    "Sensores" to "Hub equilibrado?" -> "spike_balanced"
    "Sensores" to "Ângulo do giroscópio" -> "spike_gyro_angle"
    "Sensores" to "Redefinir ângulo" -> "spike_gyro_reset"
    "Sensores" to "Botão do Hub pressionado?" -> "spike_hub_button_pressed"
    "Sensores" to "Temporizador" -> "spike_timer"
    "Sensores" to "Redefinir temporizador" -> "spike_timer_reset"
    "Sensores" to "Valor de cor" -> "spike_color_value"
    "Sensores" to "Distância" -> "spike_distance"
    "Sensores" to "Força" -> "spike_force"
    "Sensores" to "Inclinação" -> "spike_tilt"

    "Operadores" to "Número aleatório" -> "operator_random"
    "Operadores" to "Adição (+)" -> "operator_add"
    "Operadores" to "Subtração (−)" -> "operator_subtract"
    "Operadores" to "Multiplicação (×)" -> "operator_multiply"
    "Operadores" to "Divisão (÷)" -> "operator_divide"
    "Operadores" to "Menor que (<)" -> "operator_lt"
    "Operadores" to "Igual a (=)" -> "operator_equals"
    "Operadores" to "Maior que (>)" -> "operator_gt"
    "Operadores" to "E" -> "operator_and"
    "Operadores" to "OU" -> "operator_or"
    "Operadores" to "Não" -> "operator_not"
    "Operadores" to "Número" -> "spike_number"
    else -> error("Bloco sem prévia mapeada: $group / $title")
}

@Composable
private fun BlockLibraryScreen(modifier: Modifier, p: AcademyPalette) {
    var openedGroup by remember { mutableStateOf<String?>(null) }
    var openedEntry by remember { mutableStateOf<LibraryEntry?>(null) }
    val group = libraryGroups.firstOrNull { it.title == openedGroup }

    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Spacer(Modifier.height(22.dp))
        BrandHeader(p)
        Spacer(Modifier.height(28.dp))
        if (group == null) {
            Text("GUIA DE REFERÊNCIA", color = p.secondary, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.4.sp)
            Spacer(Modifier.height(8.dp))
            Text("Biblioteca de blocos", color = p.text, fontSize = 27.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(8.dp))
            Text("Escolha uma categoria para explorar os blocos do SPIKE Prime. Toque em um bloco para ver o que ele faz.", color = p.muted, fontSize = 14.sp, lineHeight = 21.sp)
            Spacer(Modifier.height(20.dp))
            libraryGroups.forEachIndexed { index, item ->
                Card(Modifier.fillMaxWidth().padding(bottom = 10.dp).border(1.dp, p.surfaceAlt, RoundedCornerShape(18.dp)).clickable { openedGroup = item.title }, colors = CardDefaults.cardColors(containerColor = p.surface), shape = RoundedCornerShape(18.dp)) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(112.dp).height(54.dp).clip(RoundedCornerShape(11.dp)).background(item.color.copy(alpha = 0.08f)).padding(5.dp), contentAlignment = Alignment.Center) {
                            ScratchBlockPreview(blockType = libraryGroupPreviewType(item.title), modifier = Modifier.fillMaxSize())
                        }
                        Spacer(Modifier.width(13.dp))
                        Column(Modifier.weight(1f)) {
                            Text(item.title, color = p.text, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(3.dp))
                            Text(item.summary, color = p.muted, fontSize = 12.sp, lineHeight = 17.sp)
                            Spacer(Modifier.height(5.dp))
                            Text("${item.entries.size} BLOCOS  ·  EXPLORAR", color = item.color, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Text("›", color = item.color, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { openedGroup = null; openedEntry = null }) { Text("← BIBLIOTECA", color = p.primary, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.weight(1f))
                Text("${group.entries.size} blocos", color = p.muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(group.color.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
                    Text(group.icon, color = group.color, fontSize = 22.sp, fontWeight = FontWeight.Black)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(group.title, color = p.text, fontSize = 25.sp, fontWeight = FontWeight.Black)
                    Text(group.summary, color = p.muted, fontSize = 12.sp, lineHeight = 17.sp)
                }
            }
            Spacer(Modifier.height(18.dp))
            group.entries.forEachIndexed { index, entry ->
                Card(Modifier.fillMaxWidth().padding(bottom = 9.dp).border(1.dp, p.surfaceAlt, RoundedCornerShape(16.dp)).clickable { openedEntry = entry }, colors = CardDefaults.cardColors(containerColor = p.surface), shape = RoundedCornerShape(16.dp)) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(164.dp).height(58.dp).clip(RoundedCornerShape(11.dp)).background(group.color.copy(alpha = 0.08f)).padding(5.dp), contentAlignment = Alignment.Center) {
                            ScratchBlockPreview(blockType = libraryEntryPreviewType(entry.title, group.title), modifier = Modifier.fillMaxSize())
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(entry.title, Modifier.weight(1f), color = p.text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("ⓘ", color = group.color, fontSize = 18.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(18.dp))
    }

    openedEntry?.let { entry ->
        AlertDialog(onDismissRequest = { openedEntry = null }, containerColor = p.surface, titleContentColor = p.text, textContentColor = p.muted,
            title = { Text(entry.title, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold) },
            text = { Text(entry.description, fontSize = 14.sp, lineHeight = 21.sp) },
            confirmButton = { TextButton(onClick = { openedEntry = null }) { Text("ENTENDI", color = p.primary, fontWeight = FontWeight.Bold) } }
        )
    }
}

@Composable
private fun SimpleSectionScreen(modifier: Modifier, p: AcademyPalette, eyebrow: String, title: String, description: String, items: List<String>) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Spacer(Modifier.height(22.dp))
        BrandHeader(p)
        Spacer(Modifier.height(34.dp))
        Text(eyebrow, color = p.secondary, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.4.sp)
        Spacer(Modifier.height(8.dp))
        Text(title, color = p.text, fontSize = 27.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(8.dp))
        Text(description, color = p.muted, fontSize = 14.sp, lineHeight = 21.sp)
        Spacer(Modifier.height(22.dp))
        items.forEachIndexed { index, item ->
            Surface(Modifier.fillMaxWidth().padding(bottom = 10.dp), color = p.surface, shape = RoundedCornerShape(16.dp)) {
                Row(Modifier.padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("%02d".format(index + 1), color = p.primary, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.width(14.dp))
                    Text(item, color = p.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("CONTEÚDO EM DESENVOLVIMENTO", color = p.muted, fontSize = 10.sp, letterSpacing = 1.sp)
    }
}

@Composable
private fun SettingsScreen(modifier: Modifier, p: AcademyPalette, isDark: Boolean, onThemeChange: (Boolean) -> Unit, userName: String, onEditName: () -> Unit) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Spacer(Modifier.height(22.dp))
        BrandHeader(p)
        Spacer(Modifier.height(32.dp))
        Text("PREFERÊNCIAS", color = p.secondary, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.4.sp)
        Spacer(Modifier.height(7.dp))
        Text("Configurações", color = p.text, fontSize = 28.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(8.dp))
        Text("Personalize sua experiência no SPIKE Academy.", color = p.muted, fontSize = 14.sp)
        Spacer(Modifier.height(25.dp))
        Text("SEU NOME", color = p.muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
        Spacer(Modifier.height(8.dp))
        Surface(color = p.surface, shape = RoundedCornerShape(18.dp)) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(userName.ifBlank { "Nome não definido" }, color = p.text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Usado nas mensagens das lições", color = p.muted, fontSize = 11.sp)
                }
                TextButton(onClick = onEditName) { Text("ALTERAR", color = p.primary, fontWeight = FontWeight.ExtraBold) }
            }
        }
        Spacer(Modifier.height(25.dp))
        Text("APARÊNCIA", color = p.muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
        Spacer(Modifier.height(8.dp))
        ThemeOption("Claro", "Visual inspirado no LEGO Education SPIKE Prime", "☀", !isDark, p) { onThemeChange(false) }
        ThemeOption("Escuro", "Visual inspirado no LEGO MINDSTORMS Inventor", "◐", isDark, p) { onThemeChange(true) }
        Spacer(Modifier.height(22.dp))
        HorizontalDivider(color = p.surfaceAlt)
        Spacer(Modifier.height(16.dp))
        Text("Suas preferências são salvas neste dispositivo.", color = p.muted, fontSize = 12.sp, lineHeight = 18.sp)
    }
}

@Composable
private fun ThemeOption(title: String, description: String, icon: String, selected: Boolean, p: AcademyPalette, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(bottom = 9.dp).border(if (selected) 2.dp else 1.dp, if (selected) p.primary else p.surfaceAlt, RoundedCornerShape(16.dp)),
        color = p.surface,
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(icon, color = p.primary, fontSize = 23.sp)
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = p.text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(description, color = p.muted, fontSize = 11.sp, lineHeight = 15.sp)
            }
            Text(if (selected) "●" else "○", color = if (selected) p.primary else p.muted, fontSize = 18.sp)
        }
    }
}