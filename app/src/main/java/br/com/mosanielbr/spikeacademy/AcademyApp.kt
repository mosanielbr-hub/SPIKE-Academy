package br.com.mosanielbr.spikeacademy

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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

private val Bg = Color(0xFF111116)
private val Panel = Color(0xFF1B1A22)
private val PanelAlt = Color(0xFF24222D)
private val Purple = Color(0xFF9B72F2)
private val PurpleSoft = Color(0xFFB69AF8)
private val TextMain = Color(0xFFF4F0FF)
private val TextMuted = Color(0xFFA7A1B5)
private val Green = Color(0xFF73D6A0)
private val Yellow = Color(0xFFFFD166)

private data class AcademyTab(val label: String, val symbol: String)

private val tabs = listOf(
    AcademyTab("Aprender", "⌂"),
    AcademyTab("Praticar", "▦"),
    AcademyTab("Biblioteca", "▤"),
    AcademyTab("Conquistas", "★"),
    AcademyTab("Perfil", "●")
)

@Composable
fun AcademyApp() {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        containerColor = Bg,
        bottomBar = {
            NavigationBar(
                containerColor = Panel,
                contentColor = TextMain
            ) {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {
                            Text(
                                text = tab.symbol,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        label = {
                            Text(tab.label, fontSize = 10.sp, maxLines = 1)
                        }
                    )
                }
            }
        }
    ) { padding ->
        when (selectedTab) {
            0 -> LearningScreen(Modifier.padding(padding))
            1 -> SimpleSectionScreen(
                modifier = Modifier.padding(padding),
                eyebrow = "TREINO",
                title = "Pratique programação",
                description = "Reforce o que aprendeu com desafios rápidos de lógica e interpretação de blocos.",
                items = listOf("Organize uma sequência", "Encontre o erro", "Escolha a lógica correta")
            )
            2 -> SimpleSectionScreen(
                modifier = Modifier.padding(padding),
                eyebrow = "CONSULTA",
                title = "Biblioteca de blocos",
                description = "Um guia de referência para entender os blocos e os conceitos do SPIKE Prime.",
                items = listOf("Movimento e motores", "Sensores", "Controle e lógica", "Variáveis e operadores")
            )
            3 -> SimpleSectionScreen(
                modifier = Modifier.padding(padding),
                eyebrow = "PROGRESSO",
                title = "Suas conquistas",
                description = "As conquistas serão liberadas conforme você avança nas lições.",
                items = listOf("Primeiros passos — conclua sua primeira lição", "Ritmo constante — estude em dias consecutivos", "Pensamento lógico — acerte um desafio sem ajuda")
            )
            else -> ProfileScreen(Modifier.padding(padding))
        }
    }
}

@Composable
private fun LearningScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(18.dp))
        Header()

        Spacer(Modifier.height(28.dp))
        Text("SUA JORNADA", color = PurpleSoft, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
        Spacer(Modifier.height(7.dp))
        Text("Aprenda. Programe. Evolua.", color = TextMain, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(7.dp))
        Text(
            "Domine a lógica por trás dos robôs SPIKE Prime, uma etapa de cada vez.",
            color = TextMuted,
            fontSize = 14.sp,
            lineHeight = 21.sp
        )

        Spacer(Modifier.height(20.dp))
        StatsRow()

        Spacer(Modifier.height(24.dp))
        ContinueCard()

        Spacer(Modifier.height(27.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Trilha de aprendizagem", color = TextMain, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text("0 de 6 unidades", color = TextMuted, fontSize = 11.sp)
        }
        Spacer(Modifier.height(14.dp))

        UnitCard(
            number = "01",
            title = "Primeiros passos",
            subtitle = "Lógica, programação em blocos e sequência de comandos",
            status = "DISPONÍVEL",
            accent = Purple,
            locked = false
        )
        UnitCard(
            number = "02",
            title = "Motores e movimento",
            subtitle = "Portas, potência, direção e duração",
            status = "BLOQUEADO",
            accent = Color(0xFF4FA8D8),
            locked = true
        )
        UnitCard(
            number = "03",
            title = "Sensores",
            subtitle = "Leitura de dados e interação com o ambiente",
            status = "BLOQUEADO",
            accent = Color(0xFFE6B653),
            locked = true
        )
        UnitCard(
            number = "04",
            title = "Estruturas de controle",
            subtitle = "Condições, comparações e repetições",
            status = "BLOQUEADO",
            accent = Color(0xFFE58A65),
            locked = true
        )
        UnitCard(
            number = "05",
            title = "Dados e organização",
            subtitle = "Variáveis, operadores e funções",
            status = "BLOQUEADO",
            accent = Color(0xFF8F9BE8),
            locked = true
        )
        UnitCard(
            number = "06",
            title = "Desafios de robótica",
            subtitle = "Aplicação da lógica em situações de competição",
            status = "BLOQUEADO",
            accent = Green,
            locked = true
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun Header() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text("SPIKE", color = TextMain, fontSize = 20.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
            Text("ACADEMY", color = PurpleSoft, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.5.sp)
        }
        Spacer(Modifier.weight(1f))
        Surface(
            color = PanelAlt,
            shape = RoundedCornerShape(50)
        ) {
            Text(
                "EXPERIMENTAL",
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                color = TextMuted,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
private fun StatsRow() {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        StatPill("⚡", "0 XP", Modifier.weight(1f))
        StatPill("◷", "0 dias", Modifier.weight(1f))
        StatPill("✓", "0%", Modifier.weight(1f))
    }
}

@Composable
private fun StatPill(symbol: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = Panel,
        shape = RoundedCornerShape(13.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(symbol, color = PurpleSoft, fontSize = 14.sp)
            Spacer(Modifier.width(6.dp))
            Text(value, color = TextMain, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun ContinueCard() {
    Card(
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(color = Purple.copy(alpha = 0.16f), shape = RoundedCornerShape(9.dp)) {
                    Text("UNIDADE 01", modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp), color = PurpleSoft, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.weight(1f))
                Text("INÍCIO", color = Green, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(13.dp))
            Text("Sua primeira sequência", color = TextMain, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(5.dp))
            Text("Entenda como os comandos são organizados para formar um programa.", color = TextMuted, fontSize = 13.sp, lineHeight = 19.sp)
            Spacer(Modifier.height(15.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Primeira lição", color = TextMuted, fontSize = 11.sp)
                Spacer(Modifier.weight(1f))
                Text("5–7 min", color = TextMuted, fontSize = 11.sp)
            }
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = 0f,
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                color = Purple,
                trackColor = PanelAlt
            )
        }
    }
}

@Composable
private fun UnitCard(
    number: String,
    title: String,
    subtitle: String,
    status: String,
    accent: Color,
    locked: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(43.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(accent.copy(alpha = if (locked) 0.10f else 0.20f))
                    .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(number, color = if (locked) TextMuted else accent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = if (locked) TextMuted else TextMain, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(3.dp))
                Text(subtitle, color = TextMuted, fontSize = 11.sp, lineHeight = 15.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(7.dp))
                Text(status, color = if (locked) TextMuted else accent, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
            Text(if (locked) "▣" else "›", color = if (locked) TextMuted else PurpleSoft, fontSize = 21.sp)
        }
    }
}

@Composable
private fun SimpleSectionScreen(
    modifier: Modifier,
    eyebrow: String,
    title: String,
    description: String,
    items: List<String>
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Spacer(Modifier.height(20.dp))
        Header()
        Spacer(Modifier.height(34.dp))
        Text(eyebrow, color = PurpleSoft, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
        Spacer(Modifier.height(8.dp))
        Text(title, color = TextMain, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(description, color = TextMuted, fontSize = 14.sp, lineHeight = 21.sp)
        Spacer(Modifier.height(24.dp))
        items.forEachIndexed { index, item ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                colors = CardDefaults.cardColors(containerColor = Panel),
                shape = RoundedCornerShape(15.dp)
            ) {
                Row(
                    modifier = Modifier.padding(17.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("%02d".format(index + 1), color = PurpleSoft, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(14.dp))
                    Text(item, color = TextMain, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("CONTEÚDO EM DESENVOLVIMENTO", color = TextMuted, fontSize = 10.sp, letterSpacing = 1.2.sp)
    }
}

@Composable
private fun ProfileScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Spacer(Modifier.height(20.dp))
        Header()
        Spacer(Modifier.height(34.dp))
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .clip(CircleShape)
                        .background(PanelAlt)
                        .border(2.dp, Purple, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("S", color = PurpleSoft, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(13.dp))
                Text("Estudante", color = TextMain, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("Começando a jornada", color = TextMuted, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(30.dp))
        Text("SEU DESEMPENHO", color = PurpleSoft, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ProfileMetric("0", "Lições", Modifier.weight(1f))
            ProfileMetric("0", "XP total", Modifier.weight(1f))
            ProfileMetric("0", "Sequência", Modifier.weight(1f))
        }
        Spacer(Modifier.height(22.dp))
        HorizontalDivider(color = PanelAlt)
        Spacer(Modifier.height(18.dp))
        Text("O progresso será salvo localmente neste dispositivo.", color = TextMuted, fontSize = 12.sp, lineHeight = 18.sp)
    }
}

@Composable
private fun ProfileMetric(value: String, label: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, color = Panel, shape = RoundedCornerShape(14.dp)) {
        Column(
            modifier = Modifier.padding(vertical = 17.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, color = TextMain, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(label, color = TextMuted, fontSize = 10.sp)
        }
    }
}
