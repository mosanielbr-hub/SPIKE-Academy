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
                2 -> SimpleSectionScreen(Modifier.padding(padding), p, "GUIA DE REFERÊNCIA", "Biblioteca SPIKE", "Consulte conceitos e componentes usados na programação do robô.", listOf("Motores e movimento", "Sensores", "Controle e lógica", "Variáveis e operadores"))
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