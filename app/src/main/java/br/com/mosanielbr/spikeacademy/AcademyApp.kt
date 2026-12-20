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
import androidx.activity.compose.BackHandler
import android.os.SystemClock
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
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
    AcademyTab("Desafio", "▦"),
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
    onLessonCompleted: (String) -> Unit,
    onExitApp: () -> Unit
) {
    val p = palette(isDark)
    var selectedTab by remember { mutableIntStateOf(0) }
    var activeLessonId by remember { mutableStateOf<String?>(null) }
    var activeChallengeId by remember { mutableStateOf<String?>(null) }
    val firstLessonCompleted = "u1_l1" in completedLessons
    var showNameDialog by remember { mutableStateOf(userName.isBlank()) }
    var nameDraft by remember { mutableStateOf(userName) }
    val context = LocalContext.current
    var lastBackPress by remember { mutableStateOf(0L) }
    BackHandler {
        if (activeChallengeId != null) activeChallengeId = null
        else if (activeLessonId != null) activeLessonId = null
        else {
            val now = SystemClock.elapsedRealtime()
            if (now - lastBackPress <= 2000L) onExitApp()
            else {
                lastBackPress = now
                Toast.makeText(context, "Pressione voltar novamente para sair", Toast.LENGTH_SHORT).show()
            }
        }
    }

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

    if (activeChallengeId != null) {
        ChallengeActivityScreen(challengeId = activeChallengeId!!, isDark = isDark, onBack = { activeChallengeId = null })
    } else if (activeLessonId != null) {
        when (activeLessonId) {
            "u1_l1" -> FirstBlocksLesson(
                isDark = isDark,
                userName = userName,
                alreadyCompleted = firstLessonCompleted,
                onBack = { activeLessonId = null },
                onContinueNext = { activeLessonId = "u1_l2" },
                onCompleted = { onLessonCompleted("u1_l1") }
            )
            "u1_l2" -> ProgressiveSpikeLesson(2, isDark, userName, "u1_l2" in completedLessons, { activeLessonId = null }, { activeLessonId = "u1_l3" }) { onLessonCompleted("u1_l2") }
            "u1_l3" -> ProgressiveSpikeLesson(3, isDark, userName, "u1_l3" in completedLessons, { activeLessonId = null }, { activeLessonId = "u1_l4" }) { onLessonCompleted("u1_l3") }
            "u1_l4" -> ProgressiveSpikeLesson(4, isDark, userName, "u1_l4" in completedLessons, { activeLessonId = null }, { activeLessonId = "u1_l5" }) { onLessonCompleted("u1_l4") }
            "u1_l5" -> ProgressiveSpikeLesson(5, isDark, userName, "u1_l5" in completedLessons, { activeLessonId = null }, { activeLessonId = "u1_l6" }) { onLessonCompleted("u1_l5") }
            "u1_l6" -> ModuleSixLesson(
                isDark = isDark,
                alreadyCompleted = "u1_l6" in completedLessons,
                onBack = { activeLessonId = null },
                onCompleted = { onLessonCompleted("u1_l6") },
                onGoToChallenges = { activeLessonId = null; selectedTab = 1 }
            )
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
                1 -> ChallengeHubScreen(isDark = isDark, onOpenChallenge = { activeChallengeId = it }, modifier = Modifier.padding(padding))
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
    val lesson6Completed = "u1_l6" in completedLessons
    val completedCount = listOf(lessonCompleted, lesson2Completed, lesson3Completed, lesson4Completed, lesson5Completed, lesson6Completed).count { it }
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
            QuickStat("AULAS", "$completedCount / 6", p.primary, p, Modifier.weight(1f))
            QuickStat("PROGRESSO", "${completedCount * 100 / 6}%", p.secondary, p, Modifier.weight(1f))
        }
        Spacer(Modifier.height(24.dp))
        val lastCompletedLesson = listOf("u1_l1", "u1_l2", "u1_l3", "u1_l4", "u1_l5", "u1_l6")
            .lastOrNull { it in completedLessons } ?: "u1_l1"
        val lastCompletedNumber = lastCompletedLesson.substringAfter("_l")
        Card(Modifier.fillMaxWidth().clickable { onStartLesson(lastCompletedLesson) }, colors = CardDefaults.cardColors(containerColor = p.primary), shape = RoundedCornerShape(24.dp)) {
            Column(Modifier.padding(20.dp)) {
                Text("SUA PRIMEIRA MISSÃO", color = Color.White.copy(alpha = 0.85f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Spacer(Modifier.height(8.dp))
                Text("Conheça a lógica\npor trás dos blocos.", color = Color.White, fontSize = 22.sp, lineHeight = 27.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(14.dp))
                Surface(color = Color.White, shape = RoundedCornerShape(50)) {
                    Text(
                        if (completedLessons.isNotEmpty()) "REVISAR MÓDULO $lastCompletedNumber  →" else "COMEÇAR A APRENDER  →",
                        Modifier.padding(horizontal = 15.dp, vertical = 10.dp),
                        color = Color(0xFF9B3F1D), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold
                    )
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
        UnitCard("06", "Introdução à programação prática", "Seis códigos reais de robótica explicados passo a passo", if (lesson6Completed) "MÓDULO CONCLUÍDO" else if (lesson5Completed) "PRÓXIMO MÓDULO" else "CONCLUA O MÓDULO 05", p.secondary, !lesson5Completed, p) { onStartLesson("u1_l6") }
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
    LibraryGroup("Motores", Color(0xFF159ED5), "⚙", "Blocos para comandar e consultar cada motor conectado ao Hub.", listOf(
        LibraryEntry("Executar motor por tempo", "Gira o motor da porta selecionada no sentido escolhido pela quantidade de rotações informada. O comando termina quando o eixo completa o deslocamento solicitado."),
        LibraryEntry("Ir pelo caminho mais curto", "Move o eixo do motor até o ângulo informado. O motor escolhe automaticamente o sentido que exige menor deslocamento angular até a posição-alvo."),
        LibraryEntry("Iniciar motor", "Começa a girar continuamente o motor selecionado no sentido escolhido. O movimento continua até que outro bloco altere seu estado ou mande parar."),
        LibraryEntry("Parar motor", "Interrompe o motor conectado à porta selecionada. Use-o quando quiser encerrar um giro contínuo ou interromper um movimento em andamento."),
        LibraryEntry("Definir velocidade", "Ajusta a velocidade solicitada para o motor selecionado em porcentagem. A velocidade efetiva pode variar conforme carga, atrito, bateria e esforço mecânico."),
        LibraryEntry("Posição do motor", "Retorna a posição angular registrada pelo motor. Use esse valor em comparações ou cálculos para saber quanto o eixo girou em relação à referência do motor."),
        LibraryEntry("Velocidade do motor", "Retorna a velocidade atual medida para o motor selecionado. Como é uma leitura, pode ser encaixada em operadores e condições.")
    )),
    LibraryGroup("Movimento", Color(0xFFE94BB5), "➜", "Blocos que coordenam o deslocamento e a direção da base do robô.", listOf(
        LibraryEntry("Mover por rotações", "Move a base para frente ou para trás pela quantidade configurada. A unidade pode ser rotações, centímetros ou segundos; a distância física depende das rodas e da configuração dos motores."),
        LibraryEntry("Iniciar movimento", "Inicia o deslocamento contínuo da base na direção selecionada. O robô continua se movendo até receber um comando de parada ou outro comando de movimento."),
        LibraryEntry("Mover com direção", "Move a base pela quantidade escolhida e aplica um valor de direção. Direção próxima de zero tende a manter o robô reto; valores positivos ou negativos fazem a base curvar para lados opostos."),
        LibraryEntry("Iniciar movimento com direção", "Começa o movimento contínuo usando o valor de direção informado. É útil para manter uma curva enquanto outras condições são verificadas."),
        LibraryEntry("Parar movimento", "Interrompe o movimento coordenado da base, parando o conjunto de motores configurado para movimentação."),
        LibraryEntry("Definir velocidade de movimento", "Define a velocidade solicitada para os motores de deslocamento. A alteração afeta os próximos comandos de movimento e deve ser ajustada conforme o peso e a aderência do robô."),
        LibraryEntry("Definir motores de movimento", "Escolhe quais portas do Hub estão conectadas aos motores que formam a base. A seleção precisa corresponder às conexões físicas do robô."),
        LibraryEntry("Definir distância por rotação", "Informa quantos centímetros a base percorre em uma rotação do motor. Esse parâmetro permite converter rotações em distância e deve ser calibrado com as rodas e a transmissão reais.")
    )),
    LibraryGroup("Luz", Color(0xFF9254DE), "▦", "Blocos para controlar a matriz de LEDs, orientação e luzes do Hub.", listOf(
        LibraryEntry("Ligar matriz por tempo", "Exibe o padrão selecionado na matriz de LEDs durante o número de segundos configurado. Ao terminar o intervalo, a sequência pode continuar para o próximo bloco."),
        LibraryEntry("Ligar matriz", "Acende a matriz com o ícone ou padrão escolhido. A imagem permanece até outro comando modificar ou apagar a matriz."),
        LibraryEntry("Gravar texto", "Mostra o texto digitado na matriz de LEDs. Mensagens maiores podem ser apresentadas em rolagem para caber na área de cinco por cinco pixels."),
        LibraryEntry("Desligar pixels", "Apaga os pixels da matriz, deixando o visor sem o desenho ou texto que estava sendo exibido."),
        LibraryEntry("Definir brilho", "Ajusta a intensidade luminosa da matriz em porcentagem. Um valor menor reduz o brilho; um valor maior aumenta a intensidade."),
        LibraryEntry("Definir pixel", "Define o brilho do pixel indicado pelas coordenadas X e Y da matriz. As coordenadas selecionam uma posição na grade de cinco por cinco pixels, e o valor determina a intensidade aplicada."),
        LibraryEntry("Girar matriz", "Gira o conteúdo da matriz pelo ângulo selecionado. Isso altera a orientação do desenho exibido, sem mudar a posição física do Hub."),
        LibraryEntry("Definir orientação", "Define se o conteúdo da matriz deve ser apresentado na orientação vertical ou horizontal. Use a opção que corresponde à montagem e à leitura desejada do Hub."),
        LibraryEntry("Luz do botão central", "Define a cor ou o estado luminoso do botão central do Hub. A cor escolhida funciona como indicação visual durante a execução do programa."),
        LibraryEntry("Acender luz da porta", "Controla os LEDs indicadores da porta selecionada no Hub. Escolha a porta correta para identificar visualmente a conexão usada.")
    )),
    LibraryGroup("Eventos", Color(0xFFF2C500), "⚑", "Blocos de início que disparam scripts quando ocorre um evento.", listOf(
        LibraryEntry("Quando o programa iniciar", "Inicia os blocos conectados assim que a execução do programa começa. É o ponto de entrada para uma sequência principal."),
        LibraryEntry("Quando a cor for detectada", "Dispara quando o sensor de cor conectado à porta escolhida identifica a cor selecionada. A cor precisa estar dentro das condições de leitura do sensor."),
        LibraryEntry("Quando o sensor de força for pressionado", "Inicia a sequência quando o sensor de força da porta selecionada detecta um pressionamento."),
        LibraryEntry("Quando a distância atingir um limite", "Dispara quando a leitura do sensor de distância cruza o limite configurado. Posicione o sensor voltado para o objeto que deseja detectar."),
        LibraryEntry("Quando o Hub inclinar", "Inicia a sequência quando o Hub alcança o estado de inclinação selecionado. A orientação é medida pelo sensor interno do Hub."),
        LibraryEntry("Quando um lado ficar para cima", "Dispara quando o lado do Hub escolhido estiver voltado para cima. A opção permite reagir à orientação física do Hub."),
        LibraryEntry("Quando o Hub ficar equilibrado", "Inicia a sequência quando o estado de equilíbrio selecionado é detectado pelo Hub."),
        LibraryEntry("Quando um botão for pressionado", "Dispara quando o botão selecionado do Hub é pressionado. O evento pode ser usado como entrada do usuário para iniciar uma ação."),
        LibraryEntry("Quando o temporizador atingir um valor", "Inicia a sequência quando o temporizador ultrapassa o tempo configurado. Reinicie o temporizador antes da contagem se precisar começar do zero."),
        LibraryEntry("Quando uma condição for verdadeira", "Executa a sequência quando a condição encaixada se torna verdadeira. A condição pode combinar leituras de sensores e operadores lógicos."),
        LibraryEntry("Quando receber mensagem", "Inicia a sequência quando chega a mensagem selecionada. O nome da mensagem precisa corresponder ao que outro script transmite."),
        LibraryEntry("Transmitir mensagem", "Envia a mensagem selecionada para iniciar os scripts que aguardam esse evento. A sequência transmissora continua sem esperar os outros scripts terminarem."),
        LibraryEntry("Transmitir mensagem e esperar", "Envia a mensagem e pausa a sequência atual até que os scripts iniciados por ela terminem. Use quando a próxima etapa depende da conclusão dessas ações.")
    )),
    LibraryGroup("Controle", Color(0xFFFFAB19), "↻", "Blocos para temporização, decisões, repetições e interrupção de scripts.", listOf(
        LibraryEntry("Esperar", "Pausa a sequência pelo número de segundos informado. Depois do intervalo, a execução continua no próximo bloco."),
        LibraryEntry("Repetir N vezes", "Executa os blocos internos exatamente a quantidade de vezes definida. É indicado para movimentos ou ações com número conhecido de repetições."),
        LibraryEntry("Repetir para sempre", "Volta ao início do conjunto de blocos internos continuamente enquanto o script estiver ativo. Use uma condição de saída ou um bloco de parada quando a repetição precisar terminar."),
        LibraryEntry("Se", "Testa uma condição. Se ela for verdadeira, executa os blocos internos; se for falsa, pula esse conjunto e continua depois do bloco."),
        LibraryEntry("Se / senão", "Escolhe entre dois caminhos: executa a primeira sequência quando a condição é verdadeira e a sequência de senão quando é falsa."),
        LibraryEntry("Esperar até que", "Mantém a execução pausada até que a condição conectada se torne verdadeira. Diferente de esperar por tempo, a duração depende do estado observado."),
        LibraryEntry("Repetir até que", "Repete os blocos internos enquanto a condição ainda não for verdadeira. Quando a condição é satisfeita, sai do laço e continua a sequência."),
        LibraryEntry("Parar outras tarefas", "Interrompe os outros scripts em execução, preservando a tarefa que contém este bloco. Use para cancelar comportamentos paralelos."),
        LibraryEntry("Parar", "Encerra os scripts conforme a opção selecionada no menu, como parar todas as tarefas. Escolha o escopo de parada com atenção.")
    )),
    LibraryGroup("Sensores", Color(0xFF32BBD0), "◉", "Blocos de leitura dos sensores conectados e dos sensores internos do Hub.", listOf(
        LibraryEntry("Sensor de cor: é a cor?", "Retorna verdadeiro quando a cor lida pelo sensor da porta selecionada corresponde à cor escolhida. Use em condições para decidir o caminho do robô."),
        LibraryEntry("Cor detectada", "Retorna o valor da cor identificada pelo sensor conectado à porta selecionada. É uma leitura para usar em comparações ou outras operações."),
        LibraryEntry("Comparar reflexão", "Compara a porcentagem de luz refletida pelo sensor com o limite informado, usando o operador de comparação selecionado."),
        LibraryEntry("Luz refletida", "Retorna a intensidade percentual de luz refletida pela superfície observada. Superfícies claras e escuras costumam produzir leituras diferentes."),
        LibraryEntry("Sensor de força pressionado?", "Retorna verdadeiro enquanto o sensor de força da porta selecionada estiver pressionado."),
        LibraryEntry("Pressão do sensor", "Retorna o nível de pressão medido pelo sensor de força, na unidade escolhida no bloco."),
        LibraryEntry("Distância passou do limite?", "Compara a distância detectada com o limite em centímetros e informa se o objeto está mais perto ou mais longe que esse valor."),
        LibraryEntry("Distância em porcentagem", "Retorna a leitura de distância em porcentagem, conforme a escala fornecida pelo sensor."),
        LibraryEntry("Inclinação", "Verifica se o Hub está inclinado na direção selecionada. O resultado pode ser usado como condição lógica."),
        LibraryEntry("Orientação do Hub", "Informa se o lado escolhido do Hub está voltado para cima. A leitura depende da orientação física do dispositivo."),
        LibraryEntry("Hub equilibrado?", "Retorna o estado de equilíbrio do Hub, permitindo detectar se ele está balanceado ou inclinado."),
        LibraryEntry("Ângulo do giroscópio", "Retorna o ângulo medido no eixo selecionado, como arfagem, rolagem ou guinada. Use a leitura para acompanhar a rotação do Hub."),
        LibraryEntry("Redefinir ângulo", "Define a referência do ângulo de guinada para o valor informado. Usar zero permite iniciar uma nova medição a partir da orientação atual."),
        LibraryEntry("Botão do Hub pressionado?", "Retorna verdadeiro enquanto o botão selecionado do Hub estiver pressionado."),
        LibraryEntry("Temporizador", "Retorna o tempo decorrido desde a última redefinição do temporizador. Pode ser usado em cálculos, comparações e eventos temporizados."),
        LibraryEntry("Redefinir temporizador", "Zera o temporizador para iniciar uma nova contagem de tempo.")
    )),
    LibraryGroup("Variáveis", Color(0xFFFF8C1A), "x", "Crie variáveis e use seus valores para guardar informações durante o programa.", listOf(
        LibraryEntry("Variável", "O bloco oval retorna o valor armazenado na variável selecionada. Encaixe-o em uma entrada de número, texto ou condição para reutilizar uma informação. O valor muda quando um bloco de atribuição ou incremento modifica essa variável."),
        LibraryEntry("Definir variável", "Atribui um valor à variável selecionada, substituindo completamente o conteúdo anterior. Exemplo: definir pontuação para 0 reinicia a pontuação antes de começar uma rodada."),
        LibraryEntry("Adicionar à variável", "Soma o valor informado ao conteúdo atual da variável. Exemplo: se tentativas vale 2 e você adicionar 1, o resultado passa a ser 3. É útil para contadores dentro de laços e eventos.")
    )),
    LibraryGroup("Meus Blocos", Color(0xFFFF6680), "ƒ", "Crie funções personalizadas para reutilizar sequências de programação.", listOf(
        LibraryEntry("Definir função", "Cria a definição de um bloco personalizado. Dê um nome e, se necessário, adicione entradas numéricas, de texto ou booleanas. Os comandos conectados abaixo da definição formam o corpo da função e só serão executados quando ela for chamada."),
        LibraryEntry("Chamar função", "Executa uma função que você criou. O bloco de chamada aparece automaticamente em Meus Blocos depois que a função é definida. Se a função tiver entradas, preencha os valores correspondentes antes de executá-la. Alterar a definição atualiza as chamadas associadas.")
    )),
    LibraryGroup("Operadores", Color(0xFF00A651), "∑", "Blocos numéricos, comparações, lógica e manipulação de texto.", listOf(
        LibraryEntry("Número aleatório", "Gera um número aleatório entre os limites mínimo e máximo informados. O resultado pode ser usado em cálculos, escolhas ou variações de comportamento."),
        LibraryEntry("Adição (+)", "Soma os dois valores conectados e retorna o resultado. Exemplo: 3 + 2 produz 5."),
        LibraryEntry("Subtração (−)", "Subtrai o segundo valor do primeiro e retorna a diferença. Exemplo: 8 − 3 produz 5."),
        LibraryEntry("Multiplicação (×)", "Multiplica os dois valores conectados. Exemplo: 4 × 3 produz 12."),
        LibraryEntry("Divisão (÷)", "Divide o primeiro valor pelo segundo. O divisor precisa ser diferente de zero."),
        LibraryEntry("Menor que (<)", "Retorna verdadeiro quando o valor da esquerda é estritamente menor que o da direita."),
        LibraryEntry("Igual a (=)", "Retorna verdadeiro quando os dois valores são iguais. Pode comparar números ou textos."),
        LibraryEntry("Maior que (>)", "Retorna verdadeiro quando o valor da esquerda é estritamente maior que o da direita."),
        LibraryEntry("E", "Retorna verdadeiro somente quando as duas condições conectadas são verdadeiras."),
        LibraryEntry("OU", "Retorna verdadeiro quando pelo menos uma das condições conectadas é verdadeira."),
        LibraryEntry("Não", "Inverte o resultado lógico da condição: verdadeiro passa a falso e falso passa a verdadeiro."),
        LibraryEntry("Está entre", "Verifica se o primeiro valor está dentro do intervalo definido pelos limites inferior e superior, incluindo os limites."),
        LibraryEntry("Juntar textos", "Concatena dois textos em uma única sequência. Exemplo: juntar “robô” com “móvel” produz “robômóvel”."),
        LibraryEntry("Caractere de texto", "Retorna o caractere que ocupa a posição informada no texto. A contagem começa em 1."),
        LibraryEntry("Comprimento do texto", "Retorna a quantidade de caracteres do texto, incluindo espaços."),
        LibraryEntry("Texto contém", "Retorna verdadeiro quando o primeiro texto contém a sequência informada no segundo campo."),
        LibraryEntry("Resto da divisão", "Retorna o resto da divisão do primeiro número pelo segundo. Exemplo: 7 dividido por 2 deixa resto 1."),
        LibraryEntry("Arredondamento", "Arredonda o número para o inteiro mais próximo, seguindo a regra matemática de arredondamento."),
        LibraryEntry("Valor absoluto", "Retorna a distância do número até zero, removendo o sinal. Por exemplo, o valor absoluto de −5 é 5.")
    ))
)

private fun libraryGroupPreviewType(title: String): String = when (title) {
    "Motores" -> "spike_motor_run"
    "Movimento" -> "spike_move"
    "Luz" -> "spike_light_display"
    "Eventos" -> "event_whenflagclicked"
    "Controle" -> "control_repeat"
    "Sensores" -> "spike_color_sensor"
    "Variáveis" -> "data_setvariableto"
    "Meus Blocos" -> "procedures_call"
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
    "Luz" to "Definir orientação" -> "spike_light_orientation"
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
    "Eventos" to "Quando receber mensagem" -> "event_whenbroadcastreceived"
    "Eventos" to "Transmitir mensagem" -> "event_broadcast"
    "Eventos" to "Transmitir mensagem e esperar" -> "event_broadcastandwait"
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
    "Sensores" to "Inclinação" -> "spike_tilt"
    "Sensores" to "Orientação do Hub" -> "spike_orientation_up"
    "Sensores" to "Hub equilibrado?" -> "spike_balanced"
    "Sensores" to "Ângulo do giroscópio" -> "spike_gyro_angle"
    "Sensores" to "Redefinir ângulo" -> "spike_gyro_reset"
    "Sensores" to "Botão do Hub pressionado?" -> "spike_hub_button_pressed"
    "Sensores" to "Temporizador" -> "spike_timer"
    "Sensores" to "Redefinir temporizador" -> "spike_timer_reset"
    "Variáveis" to "Variável" -> "data_variable"
    "Variáveis" to "Definir variável" -> "data_setvariableto"
    "Variáveis" to "Adicionar à variável" -> "data_changevariableby"
    "Meus Blocos" to "Definir função" -> "procedures_definition"
    "Meus Blocos" to "Chamar função" -> "procedures_call"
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
    "Operadores" to "Está entre" -> "spike_operator_between"
    "Operadores" to "Juntar textos" -> "operator_join"
    "Operadores" to "Caractere de texto" -> "operator_letter_of"
    "Operadores" to "Comprimento do texto" -> "operator_length"
    "Operadores" to "Texto contém" -> "operator_contains"
    "Operadores" to "Resto da divisão" -> "operator_mod"
    "Operadores" to "Arredondamento" -> "operator_round"
    "Operadores" to "Valor absoluto" -> "operator_mathop"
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
                Card(
                    Modifier.fillMaxWidth().padding(bottom = 12.dp)
                        .border(1.dp, p.surfaceAlt.copy(alpha = 0.72f), RoundedCornerShape(20.dp))
                        .clickable { openedGroup = item.title },
                    colors = CardDefaults.cardColors(containerColor = p.surface),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(item.title, color = p.text, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                                Spacer(Modifier.height(3.dp))
                                Text(item.summary, color = p.muted, fontSize = 12.sp, lineHeight = 17.sp)
                                Spacer(Modifier.height(5.dp))
                                Text("${item.entries.size} BLOCOS  ·  EXPLORAR", color = item.color, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            Text("›", color = item.color, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(14.dp))
                        // Uma única amostra maior deixa a categoria mais limpa:
                        // evita duas faixas repetidas e dá destaque ao bloco real.
                        Box(
                            Modifier.fillMaxWidth().height(70.dp)
                                .padding(horizontal = 2.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            ScratchBlockPreview(
                                blockType = libraryEntryPreviewType(item.entries.first().title, item.title),
                                modifier = Modifier.fillMaxSize()
                            )
                        }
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
                Card(
                    Modifier.fillMaxWidth().padding(bottom = 10.dp)
                        .border(1.dp, p.surfaceAlt, RoundedCornerShape(16.dp))
                        .clickable { openedEntry = entry },
                    colors = CardDefaults.cardColors(containerColor = p.surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(Modifier.fillMaxWidth().padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(entry.title, Modifier.weight(1f), color = p.text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("ⓘ", color = group.color, fontSize = 18.sp)
                        }
                        Spacer(Modifier.height(9.dp))
                        Box(
                            Modifier.fillMaxWidth().height(76.dp)
                                .padding(horizontal = 2.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            ScratchBlockPreview(
                                blockType = libraryEntryPreviewType(entry.title, group.title),
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        Text("TOQUE PARA VER A EXPLICAÇÃO", color = p.muted, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(18.dp))
    }

    openedEntry?.let { entry ->
        AlertDialog(onDismissRequest = { openedEntry = null }, containerColor = p.surface, titleContentColor = p.text, textContentColor = p.muted,
            title = { Text(entry.title, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold) },
            text = {
                Column {
                    Box(
                        Modifier.fillMaxWidth().height(88.dp)
                            .padding(2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (group != null) {
                            ScratchBlockPreview(
                                blockType = libraryEntryPreviewType(entry.title, group.title),
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(entry.description, fontSize = 14.sp, lineHeight = 21.sp)
                }
            },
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