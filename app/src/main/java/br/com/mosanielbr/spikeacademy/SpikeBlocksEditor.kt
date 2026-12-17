package br.com.mosanielbr.spikeacademy

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class SpikeNativeCategory(val name: String, val color: Color, val icon: String)
private data class SpikeNativeBlock(
    val id: String,
    val category: String,
    val label: String,
    val color: Color,
    val kind: String = "statement",
    val defaultValue: String? = null
)

private val spikeCategories = listOf(
    SpikeNativeCategory("Eventos", Color(0xFFE6A800), "⚑"),
    SpikeNativeCategory("Motores", Color(0xFF0A84D6), "⚙"),
    SpikeNativeCategory("Movimento", Color(0xFFD63FAE), "↗"),
    SpikeNativeCategory("Sensores", Color(0xFF3E9EBF), "◉"),
    SpikeNativeCategory("Luz e console", Color(0xFF7D5BD6), "☼"),
    SpikeNativeCategory("Controle", Color(0xFFE8890C), "↻"),
    SpikeNativeCategory("Operadores", Color(0xFF3FA34D), "∑"),
    SpikeNativeCategory("Variáveis", Color(0xFFE2701A), "x"),
    SpikeNativeCategory("Minhas funções", Color(0xFFD9506A), "ƒ")
)

private val spikeNativeBlocks = listOf(
    SpikeNativeBlock("event", "Eventos", "quando o programa começar", Color(0xFFE6A800), "hat"),
    SpikeNativeBlock("mot_ligar", "Motores", "motor A ligar com potência", Color(0xFF0A84D6), defaultValue = "50%"),
    SpikeNativeBlock("mot_velocidade", "Motores", "motor A girar a", Color(0xFF0A84D6), defaultValue = "500 °/s"),
    SpikeNativeBlock("mot_graus", "Motores", "motor A girar por", Color(0xFF0A84D6), defaultValue = "360° · 500 °/s"),
    SpikeNativeBlock("mot_parar", "Motores", "motor A parar", Color(0xFF0A84D6)),
    SpikeNativeBlock("spk_vel", "Motores", "motor A definir velocidade para", Color(0xFF0A84D6), defaultValue = "75%"),
    SpikeNativeBlock("spk_iniciar", "Motores", "motor A iniciar o motor", Color(0xFF0A84D6)),
    SpikeNativeBlock("mov_andar", "Movimento", "andar com potência", Color(0xFFD63FAE), defaultValue = "40%"),
    SpikeNativeBlock("mov_direcao", "Movimento", "virar a direção para", Color(0xFFD63FAE), defaultValue = "0°"),
    SpikeNativeBlock("mov_tracao", "Movimento", "tração: esquerdo / direito", Color(0xFFD63FAE), defaultValue = "40% / 40%"),
    SpikeNativeBlock("mov_parar", "Movimento", "parar a tração", Color(0xFFD63FAE)),
    SpikeNativeBlock("sen_camera", "Sensores", "valor da câmera na porta A", Color(0xFF3E9EBF), "value"),
    SpikeNativeBlock("sen_refl", "Sensores", "reflexão do sensor A", Color(0xFF3E9EBF), "value"),
    SpikeNativeBlock("sen_cor", "Sensores", "cor do sensor A", Color(0xFF3E9EBF), "value"),
    SpikeNativeBlock("sen_guinada", "Sensores", "ângulo de guinada", Color(0xFF3E9EBF), "value"),
    SpikeNativeBlock("sen_cron", "Sensores", "cronômetro (s)", Color(0xFF3E9EBF), "value"),
    SpikeNativeBlock("luz_cor", "Luz e console", "acender a luz do hub em", Color(0xFF7D5BD6), defaultValue = "verde"),
    SpikeNativeBlock("luz_escrever", "Luz e console", "escrever no display", Color(0xFF7D5BD6), defaultValue = "Olá"),
    SpikeNativeBlock("luz_print", "Luz e console", "mostrar no console", Color(0xFF7D5BD6), defaultValue = "texto"),
    SpikeNativeBlock("ctl_esperar", "Controle", "esperar", Color(0xFFE8890C), defaultValue = "1 s"),
    SpikeNativeBlock("ctl_sempre", "Controle", "sempre executar", Color(0xFFE8890C), "container"),
    SpikeNativeBlock("ctl_esperar_ate", "Controle", "esperar até condição", Color(0xFFE8890C), "container"),
    SpikeNativeBlock("ctl_if", "Controle", "se condição então", Color(0xFFE8890C), "container"),
    SpikeNativeBlock("ctl_repeat", "Controle", "repetir", Color(0xFFE8890C), "container", "10 vezes"),
    SpikeNativeBlock("math_number", "Operadores", "número", Color(0xFF3FA34D), "value", "0"),
    SpikeNativeBlock("math_arithmetic", "Operadores", " [ A ] + [ B ] ", Color(0xFF3FA34D), "value"),
    SpikeNativeBlock("logic_compare", "Operadores", " [ A ] > [ B ] ", Color(0xFF3FA34D), "value"),
    SpikeNativeBlock("logic_boolean", "Operadores", "verdadeiro / falso", Color(0xFF3FA34D), "value"),
    SpikeNativeBlock("text", "Operadores", "texto", Color(0xFF3FA34D), "value", "texto"),
    SpikeNativeBlock("variables_set", "Variáveis", "definir variável para", Color(0xFFE2701A), defaultValue = "0"),
    SpikeNativeBlock("variables_get", "Variáveis", "valor da variável", Color(0xFFE2701A), "value"),
    SpikeNativeBlock("procedures_def", "Minhas funções", "definir função", Color(0xFFD9506A), "container")
)

private data class PlacedSpikeBlock(val instance: Long, val block: SpikeNativeBlock, var value: String = block.defaultValue ?: "")

@Composable
fun NativeSpikeBlocksEditor(
    isDark: Boolean,
    expected: List<String>,
    onExit: () -> Unit,
    onVerify: (Boolean) -> Unit
) {
    val bg = if (isDark) Color(0xFF0E1318) else Color(0xFFE9EDF1)
    val panel = if (isDark) Color(0xFF161C23) else Color.White
    val panel2 = if (isDark) Color(0xFF1C232C) else Color(0xFFF4F6F8)
    val ink = if (isDark) Color(0xFFE4E9EF) else Color(0xFF17202B)
    val muted = if (isDark) Color(0xFF93A0AF) else Color(0xFF5A6575)
    var selectedCategory by remember { mutableStateOf("Eventos") }
    val program = remember { mutableStateListOf<PlacedSpikeBlock>() }
    var workspaceBounds by remember { mutableStateOf(Rect.Zero) }
    var paletteBounds by remember { mutableStateOf(Rect.Zero) }
    val placedBounds = remember { mutableStateMapOf<Long, Rect>() }
    var dragBlock by remember { mutableStateOf<SpikeNativeBlock?>(null) }
    var paletteItemOrigin by remember { mutableStateOf(Offset.Zero) }
    var dragPointer by remember { mutableStateOf(Offset.Zero) }
    var selectedIndex by remember { mutableIntStateOf(-1) }
    var checked by remember { mutableStateOf(false) }
    var showValueDialog by remember { mutableStateOf(false) }
    var editValue by remember { mutableStateOf("") }
    var editIndex by remember { mutableIntStateOf(-1) }
    var workspaceZoom by remember { mutableFloatStateOf(1f) }
    var workspacePan by remember { mutableStateOf(Offset.Zero) }
    val palette = spikeNativeBlocks.filter { it.category == selectedCategory }

    Column(Modifier.fillMaxSize().background(bg)) {
        Row(
            Modifier.fillMaxWidth().height(48.dp).background(panel).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onExit) { Text("← SAIR DA LIÇÃO", color = Color(0xFF159CC7), fontWeight = FontWeight.Bold) }
            Spacer(Modifier.weight(1f))
            Text("SPIKE PRIME · EDITOR DE BLOCOS", color = ink, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.weight(1f))
            Text("NATIVO", color = Color(0xFF20A66A), fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
        Row(Modifier.fillMaxSize().padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(
                Modifier.width(92.dp).fillMaxHeight().background(panel, RoundedCornerShape(10.dp)).padding(5.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                spikeCategories.forEach { category ->
                    val active = selectedCategory == category.name
                    Row(
                        Modifier.fillMaxWidth().weight(1f).background(
                            if (active) category.color.copy(alpha = if (isDark) .22f else .13f) else Color.Transparent,
                            RoundedCornerShape(7.dp)
                        ).clickable { selectedCategory = category.name }.padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(Modifier.size(5.dp).background(category.color, RoundedCornerShape(2.dp)))
                        Text(category.name, color = if (active) category.color else ink, fontSize = 10.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, lineHeight = 12.sp)
                    }
                }
            }
            Column(
                Modifier.weight(.72f).fillMaxHeight().background(panel, RoundedCornerShape(10.dp)).padding(8.dp).onGloballyPositioned { paletteBounds = it.boundsInRoot() },
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text(selectedCategory.uppercase(), color = muted, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                LazyColumn(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    items(palette, key = { it.id }) { block ->
                        NativeSpikeBlockTile(
                            block = block, ink = ink, compact = false,
                            modifier = Modifier
                                .onGloballyPositioned { paletteItemOrigin = it.positionInRoot() }
                                .pointerInput(block.id, workspaceBounds) {
                                    detectDragGestures(
                                        onDragStart = { local ->
                                            dragBlock = block
                                            dragPointer = paletteItemOrigin + local
                                        },
                                        onDrag = { change, amount ->
                                            change.consume()
                                            dragPointer += amount
                                        },
                                        onDragEnd = {
                                            if (workspaceBounds.contains(dragPointer) && dragBlock?.id == block.id) {
                                                program.add(PlacedSpikeBlock(System.nanoTime(), block))
                                                selectedIndex = program.lastIndex
                                                checked = false
                                            }
                                            dragBlock = null
                                        },
                                        onDragCancel = { dragBlock = null }
                                    )
                                }
                                .clickable {
                                    program.add(PlacedSpikeBlock(System.nanoTime(), block))
                                    selectedIndex = program.lastIndex
                                    checked = false
                                }
                        )
                    }
                }
                Text("Toque para adicionar ou arraste para a área do programa.", color = muted, fontSize = 9.sp, lineHeight = 12.sp)
            }
            Column(
                Modifier.weight(2.05f).fillMaxHeight().background(panel, RoundedCornerShape(10.dp)).padding(9.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("PROGRAMA", color = muted, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                    Spacer(Modifier.weight(1f))
                    Text("${program.size} blocos", color = Color(0xFF159CC7), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(8.dp))
                    TextButton(onClick = { workspaceZoom = (workspaceZoom - 0.1f).coerceAtLeast(0.5f) }) { Text("−", fontSize = 18.sp) }
                    Text("${(workspaceZoom * 100).toInt()}%", color = ink, fontSize = 10.sp)
                    TextButton(onClick = { workspaceZoom = (workspaceZoom + 0.1f).coerceAtMost(2.2f) }) { Text("+", fontSize = 18.sp) }
                    TextButton(onClick = { workspaceZoom = 1f; workspacePan = Offset.Zero }) { Text("↺", fontSize = 16.sp) }
                }
                Text("Quando o programa começar", color = ink, fontSize = 10.sp)
                Box(
                    Modifier.weight(1f).fillMaxWidth()
                        .clipToBounds()
                        .background(panel2, RoundedCornerShape(8.dp))
                        .onGloballyPositioned { workspaceBounds = it.boundsInRoot() }
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoomChange, _ ->
                                workspaceZoom = (workspaceZoom * zoomChange).coerceIn(0.5f, 2.2f)
                                workspacePan += pan
                            }
                        }
                ) {
                    if (program.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Adicione blocos da\\npaleta ao programa", color = muted, fontSize = 14.sp)
                        }
                    } else {
                        Column(
                            Modifier
                                .graphicsLayer {
                                    scaleX = workspaceZoom
                                    scaleY = workspaceZoom
                                    translationX = workspacePan.x
                                    translationY = workspacePan.y
                                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0f)
                                }
                                .padding(14.dp)
                                .widthIn(min = 320.dp)
                        ) {
                            program.forEachIndexed { index, placed ->
                                Row(
                                    Modifier
                                        .onGloballyPositioned { placedBounds[placed.instance] = it.boundsInRoot() }
                                        .pointerInput(placed.instance, program.size) {
                                            detectDragGestures(
                                                onDragStart = {
                                                    dragPointer = placedBounds[placed.instance]?.center ?: Offset.Zero
                                                },
                                                onDrag = { change, amount ->
                                                    change.consume()
                                                    dragPointer += amount
                                                },
                                                onDragEnd = {
                                                    val from = program.indexOfFirst { it.instance == placed.instance }
                                                    if (from >= 0 && paletteBounds.contains(dragPointer)) {
                                                        program.removeAt(from)
                                                        placedBounds.remove(placed.instance)
                                                        checked = false
                                                    } else if (from >= 0) {
                                                        val targetId = placedBounds.entries
                                                            .filter { it.key != placed.instance }
                                                            .minByOrNull { kotlin.math.abs(it.value.center.y - dragPointer.y) }
                                                            ?.key
                                                        val to = program.indexOfFirst { it.instance == targetId }
                                                        if (to >= 0 && to != from) {
                                                            val moving = program.removeAt(from)
                                                            program.add(to, moving)
                                                            checked = false
                                                        }
                                                    }
                                                }
                                            )
                                        },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    NativeSpikeBlockTile(
                                        block = placed.block,
                                        ink = ink,
                                        compact = true,
                                        valueText = placed.value.takeIf { placed.block.defaultValue != null },
                                        fixedWidth = true,
                                        modifier = Modifier
                                            .widthIn(max = 300.dp)
                                            .clickable {
                                                selectedIndex = index
                                                if (placed.block.defaultValue != null) {
                                                    editIndex = index
                                                    editValue = placed.value
                                                    showValueDialog = true
                                                }
                                            }
                                    )
                                }
                            }
                        }
                    }
                }
                if (checked) {
                    val valid = program.map { it.block.id } == expected
                    Text(if (valid) "Sequência correta!" else "A sequência ainda não corresponde ao desafio.", color = if (valid) Color(0xFF20A66A) else Color(0xFFE34B4B), fontSize = 10.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Button(
                        onClick = {
                            checked = true
                            onVerify(program.map { it.block.id } == expected)
                        },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                    ) { Text("VERIFICAR", fontSize = 9.sp) }
                    OutlinedButton(
                        onClick = { program.clear(); checked = false; selectedIndex = -1 },
                        contentPadding = PaddingValues(horizontal = 5.dp, vertical = 2.dp)
                    ) { Text("LIMPAR", fontSize = 9.sp) }
                }
            }
        }
    }
    if (showValueDialog && editIndex in program.indices) {
        AlertDialog(
            onDismissRequest = { showValueDialog = false },
            title = { Text("Editar parâmetro") },
            text = {
                OutlinedTextField(value = editValue, onValueChange = { editValue = it }, singleLine = true, label = { Text("Valor") })
            },
            confirmButton = {
                TextButton(onClick = {
                    program[editIndex] = program[editIndex].copy(value = editValue)
                    showValueDialog = false
                }) { Text("Salvar") }
            },
            dismissButton = { TextButton(onClick = { showValueDialog = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun NativeSpikeBlockTile(
    block: SpikeNativeBlock,
    ink: Color,
    compact: Boolean,
    valueText: String? = block.defaultValue,
    fixedWidth: Boolean = false,
    modifier: Modifier = Modifier
) {
    val radius = when (block.kind) {
        "hat" -> RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 5.dp, bottomEnd = 5.dp)
        "value" -> RoundedCornerShape(18.dp)
        "container" -> RoundedCornerShape(7.dp)
        else -> RoundedCornerShape(6.dp)
    }
    Column(if (fixedWidth) modifier.widthIn(max = 300.dp) else modifier.fillMaxWidth()) {
        if (block.kind != "hat" && block.kind != "value") {
            Box(Modifier.padding(start = 17.dp).size(25.dp, 5.dp).background(block.color, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)))
        }
        Row(
            Modifier.fillMaxWidth().background(block.color, radius).border(1.dp, block.color.copy(alpha = .8f), radius)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(block.label, color = Color.White, fontSize = 10.sp, lineHeight = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            if (valueText != null) {
                Spacer(Modifier.width(8.dp))
                Surface(color = Color.White, shape = RoundedCornerShape(50)) {
                    Text(valueText, color = Color(0xFF263238), fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                }
            }
        }
        if (block.kind == "container") {
            Box(Modifier.padding(start = 13.dp).width(5.dp).height(if (compact) 9.dp else 15.dp).background(block.color))
        } else if (block.kind != "value") {
            Box(Modifier.padding(start = 17.dp).size(25.dp, 5.dp).background(block.color, RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp)))
        }
    }
}
