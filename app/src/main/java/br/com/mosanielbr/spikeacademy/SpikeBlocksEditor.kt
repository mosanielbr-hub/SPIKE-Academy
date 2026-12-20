package br.com.mosanielbr.spikeacademy

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import kotlin.math.roundToInt
import kotlin.math.abs

private enum class SpikeShape { HAT, STATEMENT, VALUE, BOOLEAN, CONTAINER }
private data class SpikeNativeCategory(val name: String, val color: Color)
private data class SpikeNativeBlock(
    val id: String,
    val category: String,
    val label: String,
    val color: Color,
    val shape: SpikeShape = SpikeShape.STATEMENT,
    val value: String? = null,
    val output: String? = null,
    val hasPrevious: Boolean = true,
    val hasNext: Boolean = true,
    val valueOptions: List<String> = emptyList(),
    val valueSuffix: String = "",
    val containerBranches: Int = 0
)
private data class PlacedSpikeBlock(
    val instance: Long,
    val block: SpikeNativeBlock,
    val x: Float,
    val y: Float,
    val value: String = block.value ?: "",
    val stackId: Long = instance,
    val parentInstance: Long? = null,
    val parentSlot: String? = null
)

private val spikeCategories = listOf(
    SpikeNativeCategory("Eventos", Color(0xFFE5B400)),
    SpikeNativeCategory("Motores", Color(0xFF078DCE)),
    SpikeNativeCategory("Movimento", Color(0xFFE83DB7)),
    SpikeNativeCategory("Luz", Color(0xFF9258E8)),
    SpikeNativeCategory("Controle", Color(0xFFF2A000)),
    SpikeNativeCategory("Sensores", Color(0xFF26BBD2)),
    SpikeNativeCategory("Operadores", Color(0xFF159B58)),
    SpikeNativeCategory("Variáveis", Color(0xFFF08B27)),
    SpikeNativeCategory("Meus Blocos", Color(0xFFE65C91))
)

private val spikeNativeBlocks = buildList {
    val event = Color(0xFFE5B400)
    val motor = Color(0xFF078DCE)
    val move = Color(0xFFE83DB7)
    val light = Color(0xFF9258E8)
    val control = Color(0xFFF2A000)
    val sensor = Color(0xFF26BBD2)
    val op = Color(0xFF159B58)
    val variable = Color(0xFFF08B27)
    val custom = Color(0xFFE65C91)
    fun b(id: String, cat: String, label: String, color: Color, shape: SpikeShape = SpikeShape.STATEMENT,
          value: String? = null, output: String? = null, prev: Boolean = true, next: Boolean = true,
          options: List<String> = emptyList(), suffix: String = "", branches: Int = 0) {
        add(SpikeNativeBlock(id, cat, label, color, shape, value, output, prev, next, options, suffix, branches))
    }
    // EVENTOS
    b("event", "Eventos", "quando o programa iniciar", event, SpikeShape.HAT, prev = false)
    b("event_color", "Eventos", "porta A · quando a cor é", event, SpikeShape.HAT, "vermelho", prev = false, options = listOf("magenta", "azul", "ciano", "verde", "amarelo", "vermelho", "branco", "preto", "sem cor"))
    b("event_button", "Eventos", "porta A · quando pressionado", event, SpikeShape.HAT, "pressionado", prev = false)
    b("event_distance", "Eventos", "sensor · quando mais perto que", event, SpikeShape.HAT, "15 cm", prev = false)
    b("event_tilt", "Eventos", "quando inclinado", event, SpikeShape.HAT, "↑", prev = false, options = listOf("↑", "↓", "←", "→"))
    b("event_front", "Eventos", "quando parte da frente está para cima", event, SpikeShape.HAT, prev = false)
    b("event_shake", "Eventos", "quando balançado", event, SpikeShape.HAT, prev = false)
    b("event_left", "Eventos", "quando botão esquerdo pressionado", event, SpikeShape.HAT, prev = false)
    b("event_timer", "Eventos", "quando o temporizador >", event, SpikeShape.HAT, "10", prev = false)
    b("event_condition", "Eventos", "quando condição", event, SpikeShape.HAT, "◇", prev = false)
    b("event_message", "Eventos", "quando receber mensagem", event, SpikeShape.HAT, "Mensagem 1", prev = false)
    b("event_broadcast", "Eventos", "difundir mensagem", event, value = "Mensagem 1")
    b("event_broadcast_wait", "Eventos", "difundir mensagem e esperar", event, value = "Mensagem 1")

    // MOTORES
    b("mot_ligar", "Motores", "A · executar", motor, value = "1", options = listOf("↻", "↺"), suffix = "por rotações")
    b("mot_path", "Motores", "A · ir pelo caminho mais curto", motor, value = "posição")
    b("mot_iniciar", "Motores", "A · iniciar motor", motor, value = "↻", options = listOf("↻", "↺"))
    b("mot_parar", "Motores", "A · parar motor", motor)
    b("mot_velocidade", "Motores", "A · definir velocidade a", motor, value = "75%")
    b("mot_posicao", "Motores", "A · posição", motor, SpikeShape.VALUE, output = "number", prev = false, next = false)
    b("mot_velocidade_valor", "Motores", "A · velocidade", motor, SpikeShape.VALUE, output = "number", prev = false, next = false)

    // MOVIMENTO
    b("mov_mover", "Movimento", "mover", move, value = "10", options = listOf("↑", "↓"), suffix = "por rotações")
    b("mov_iniciar", "Movimento", "iniciar movimento", move, value = "↑", options = listOf("↑", "↓"))
    b("mov_direcao", "Movimento", "mover direção", move, value = "30", options = listOf("frente", "trás", "esquerda", "direita"), suffix = "por rotações")
    b("mov_iniciar_dir", "Movimento", "iniciar movimento direção", move, value = "30", options = listOf("frente", "trás", "esquerda", "direita"))
    b("mov_parar", "Movimento", "parar de mover", move)
    b("mov_velocidade", "Movimento", "definir velocidade de movimento a", move, value = "50")
    b("mov_motores", "Movimento", "definir motores de movimento como", move, value = "A + B")
    b("mov_rotacao", "Movimento", "definir 1 rotação do motor a", move, value = "17.5 cm")
    b("mov_distancia", "Movimento", "distância percorrida", move, SpikeShape.VALUE, output = "number", prev = false, next = false)

    // LUZ
    b("light_on_time", "Luz", "ligar ▦ por", light, value = "2", suffix = "segundos")
    b("light_on", "Luz", "ligar ▦", light, value = "vermelho", options = listOf("magenta", "azul", "ciano", "verde", "amarelo", "vermelho", "branco", "preto"))
    b("light_write", "Luz", "gravar", light, value = "Hello")
    b("light_off", "Luz", "desligar pixels", light)
    b("light_brightness", "Luz", "definir brilho de pixels a", light, value = "75%")
    b("light_pixel", "Luz", "definir pixel em 1, 1 a", light, value = "100")
    b("light_rotate", "Luz", "gira", light, value = "↻", options = listOf("↻", "↺"))
    b("light_orientation", "Luz", "definir orientação para", light, value = "vertical", options = listOf("vertical", "horizontal"))
    b("light_button", "Luz", "definir luz do botão central como", light, value = "vermelho", options = listOf("magenta", "azul", "ciano", "verde", "amarelo", "vermelho", "branco", "preto"))
    b("light_motor", "Luz", "A · acender luz", light, value = "cor")

    // CONTROLE
    b("ctl_esperar", "Controle", "esperar", control, value = "1 s")
    b("ctl_repeat", "Controle", "repete", control, SpikeShape.CONTAINER, "10", suffix = "vezes", branches = 1)
    b("ctl_forever", "Controle", "repete para sempre", control, SpikeShape.CONTAINER, branches = 1)
    b("ctl_if", "Controle", "se", control, SpikeShape.CONTAINER, "◇", branches = 1)
    b("ctl_if_else", "Controle", "se", control, SpikeShape.CONTAINER, "◇", branches = 2)
    b("ctl_wait_until", "Controle", "espera até que", control, value = "◇")
    b("ctl_repeat_until", "Controle", "repita até que", control, SpikeShape.CONTAINER, "◇", branches = 1)
    b("ctl_stop_threads", "Controle", "parar outras pilhas", control)
    b("ctl_stop", "Controle", "parar", control, value = "todas", options = listOf("todas", "esta pilha", "outras pilhas"))

    // SENSORES
    b("sen_color_is", "Sensores", "A · é a cor", sensor, SpikeShape.BOOLEAN, "vermelho", "boolean", false, false, options = listOf("magenta", "azul", "ciano", "verde", "amarelo", "vermelho", "branco", "preto"))
    b("sen_color", "Sensores", "A · cor", sensor, SpikeShape.VALUE, output = "color", prev = false, next = false)
    b("sen_reflection", "Sensores", "A · reflexo < 50% ?", sensor, SpikeShape.BOOLEAN, "50%", "boolean", false, false)
    b("sen_reflected", "Sensores", "A · luz refletida", sensor, SpikeShape.VALUE, output = "number", prev = false, next = false)
    b("sen_pressed", "Sensores", "A · é pressionado?", sensor, SpikeShape.BOOLEAN, "pressionado", "boolean", false, false)
    b("sen_pressure", "Sensores", "A · pressão em %", sensor, SpikeShape.VALUE, output = "number", prev = false, next = false)
    b("sen_distance_is", "Sensores", "A · é mais perto que", sensor, SpikeShape.BOOLEAN, "15 cm", "boolean", false, false)
    b("sen_distance", "Sensores", "A · distância em %", sensor, SpikeShape.VALUE, output = "number", prev = false, next = false)
    b("sen_tilt", "Sensores", "inclinado", sensor, SpikeShape.BOOLEAN, "↑", "boolean", false, false, options = listOf("↑", "↓", "←", "→"))
    b("sen_front", "Sensores", "parte da frente está para cima?", sensor, SpikeShape.BOOLEAN, output = "boolean", prev = false, next = false)
    b("sen_shake", "Sensores", "é balançado?", sensor, SpikeShape.BOOLEAN, output = "boolean", prev = false, next = false)
    b("sen_angle", "Sensores", "arfagem · ângulo", sensor, SpikeShape.VALUE, output = "number", prev = false, next = false)
    b("sen_yaw", "Sensores", "definir o ângulo de guinada como 0", sensor)
    b("sen_button", "Sensores", "esquerda · botão pressionado", sensor, SpikeShape.BOOLEAN, output = "boolean", prev = false, next = false)
    b("sen_timer", "Sensores", "temporizador", sensor, SpikeShape.VALUE, output = "number", prev = false, next = false)
    b("sen_timer_reset", "Sensores", "redefinir temporizador", sensor)

    // OPERADORES
    b("op_random", "Operadores", "um valor ao acaso entre 1 e 10", op, SpikeShape.VALUE, "1 … 10", "number", false, false)
    b("op_add", "Operadores", "○ + ○", op, SpikeShape.VALUE, "○", "number", false, false)
    b("op_sub", "Operadores", "○ − ○", op, SpikeShape.VALUE, "○", "number", false, false)
    b("op_mul", "Operadores", "○ × ○", op, SpikeShape.VALUE, "○", "number", false, false)
    b("op_div", "Operadores", "○ / ○", op, SpikeShape.VALUE, "○", "number", false, false)
    b("op_lt", "Operadores", "○ < 100", op, SpikeShape.BOOLEAN, "100", "boolean", false, false)
    b("op_eq", "Operadores", "○ = 100", op, SpikeShape.BOOLEAN, "100", "boolean", false, false)
    b("op_gt", "Operadores", "○ > 100", op, SpikeShape.BOOLEAN, "100", "boolean", false, false)
    b("op_and", "Operadores", "○ e ◇", op, SpikeShape.BOOLEAN, output = "boolean", prev = false, next = false)
    b("op_or", "Operadores", "◇ ou ◇", op, SpikeShape.BOOLEAN, output = "boolean", prev = false, next = false)
    b("op_not", "Operadores", "é falso que ◇", op, SpikeShape.BOOLEAN, output = "boolean", prev = false, next = false)
    b("op_between", "Operadores", "0 está entre -10 e 10?", op, SpikeShape.BOOLEAN, output = "boolean", prev = false, next = false)
    b("op_join", "Operadores", "a junção de apple com banana", op, SpikeShape.VALUE, output = "text", prev = false, next = false)
    b("op_letter", "Operadores", "o caractere 1 de apple", op, SpikeShape.VALUE, output = "text", prev = false, next = false)
    b("op_length", "Operadores", "o comprimento de apple", op, SpikeShape.VALUE, output = "number", prev = false, next = false)
    b("op_contains", "Operadores", "apple contém a", op, SpikeShape.BOOLEAN, output = "boolean", prev = false, next = false)
    b("op_mod", "Operadores", "o resto de ○ a dividir por ○", op, SpikeShape.VALUE, output = "number", prev = false, next = false)
    b("op_round", "Operadores", "o arredondamento de ○", op, SpikeShape.VALUE, output = "number", prev = false, next = false)
    b("op_abs", "Operadores", "o valor absoluto de ○", op, SpikeShape.VALUE, output = "number", prev = false, next = false)

    // VARIÁVEIS E BLOCOS PERSONALIZADOS
    b("var_set", "Variáveis", "altera variável para", variable, value = "0")
    b("var_change", "Variáveis", "adiciona a variável o valor", variable, value = "1")
    b("var_get", "Variáveis", "variável", variable, SpikeShape.VALUE, output = "any", prev = false, next = false)
    b("custom_function", "Meus Blocos", "função", custom, SpikeShape.HAT, prev = false)
}

@Composable
fun NativeSpikeBlocksEditor(
    isDark: Boolean,
    expected: List<String>,
    hint: String = "",
    onExit: () -> Unit,
    onVerify: (Boolean) -> Unit
) {
    val bg = if (isDark) Color(0xFF0E1318) else Color(0xFFE9EDF1)
    val panel = if (isDark) Color(0xFF161C23) else Color.White
    val canvasBg = if (isDark) Color(0xFF202832) else Color(0xFFF8FAFC)
    val ink = if (isDark) Color(0xFFE4E9EF) else Color(0xFF17202B)
    val muted = if (isDark) Color(0xFF93A0AF) else Color(0xFF5A6575)
    var selectedCategory by remember { mutableStateOf("Eventos") }
    val program = remember { mutableStateListOf<PlacedSpikeBlock>() }
    val selectedOptions = remember { mutableStateMapOf<Long, String>() }
    val createdVariables = remember { mutableStateListOf<String>() }
    val createdFunctions = remember { mutableStateListOf<String>() }
    var showCreateVariable by remember { mutableStateOf(false) }
    var showCreateFunction by remember { mutableStateOf(false) }
    var newItemName by remember { mutableStateOf("") }
    var paletteOrigin by remember { mutableStateOf(Offset.Zero) }
    var workspaceOrigin by remember { mutableStateOf(Offset.Zero) }
    var paletteBounds by remember { mutableStateOf(Rect.Zero) }
    var workspaceBounds by remember { mutableStateOf(Rect.Zero) }
    val placedSizes = remember { mutableStateMapOf<Long, IntSize>() }
    val placedBounds = remember { mutableStateMapOf<Long, Rect>() }
    val containerSlotBounds = remember { mutableStateMapOf<String, Rect>() }
    var workspaceZoom by remember { mutableFloatStateOf(1f) }
    var workspacePan by remember { mutableStateOf(Offset.Zero) }
    var dragPointer by remember { mutableStateOf(Offset.Zero) }
    var checked by remember { mutableStateOf(false) }
    var showChallengeHint by remember { mutableStateOf(false) }
    var showValueDialog by remember { mutableStateOf(false) }
    var editValue by remember { mutableStateOf("") }
    var editInstance by remember { mutableStateOf<Long?>(null) }
    val density = androidx.compose.ui.platform.LocalDensity.current
    val snapDistance = with(density) { 30.dp.toPx() }
    val generatedVariableBlocks = createdVariables.flatMap { name ->
        listOf(
            SpikeNativeBlock("var_set_$name", "Variáveis", "altera $name para", Color(0xFFF08B27), value = "0"),
            SpikeNativeBlock("var_change_$name", "Variáveis", "adiciona a $name o valor", Color(0xFFF08B27), value = "1"),
            SpikeNativeBlock("var_get_$name", "Variáveis", name, Color(0xFFF08B27), SpikeShape.VALUE, output = "any", hasPrevious = false, hasNext = false)
        )
    }
    val generatedFunctionBlocks = createdFunctions.map { name ->
        SpikeNativeBlock("custom_$name", "Meus Blocos", name, Color(0xFFE65C91), SpikeShape.HAT, hasPrevious = false)
    }
    val palette = when (selectedCategory) {
        "Variáveis" -> generatedVariableBlocks
        "Meus Blocos" -> generatedFunctionBlocks
        else -> spikeNativeBlocks.filter { it.category == selectedCategory }
    }

    fun workspacePoint(rootPoint: Offset): Offset =
        Offset((rootPoint.x - workspaceOrigin.x - workspacePan.x) / workspaceZoom,
               (rootPoint.y - workspaceOrigin.y - workspacePan.y) / workspaceZoom)

    fun nestedDescendants(rootInstance: Long): Set<Long> {
        val result = mutableSetOf<Long>()
        var frontier = setOf(rootInstance)
        while (frontier.isNotEmpty()) {
            val next = program.filter { it.parentInstance != null && it.parentInstance in frontier && it.instance !in result }
                .map { it.instance }.toSet()
            result.addAll(next)
            frontier = next
        }
        return result
    }

    fun addFromPalette(block: SpikeNativeBlock, rootPoint: Offset) {
        val p = workspacePoint(rootPoint)
        if (workspaceBounds.contains(rootPoint)) {
            val slot = containerSlotBounds.entries.firstOrNull { entry ->
                if (!entry.value.contains(rootPoint)) false
                else {
                    val parent = program.firstOrNull { it.instance == entry.key.substringBefore(":").toLongOrNull() }
                    when (entry.key.substringAfter(":")) {
                        "input" -> block.output != null && parent != null &&
                            (parent.block.shape == SpikeShape.CONTAINER || parent.block.shape == SpikeShape.BOOLEAN || parent.block.value != null)
                        else -> parent != null && block.shape in setOf(SpikeShape.HAT, SpikeShape.STATEMENT, SpikeShape.CONTAINER)
                    }
                }
            }
            val parentId = slot?.key?.substringBefore(":")?.toLongOrNull()
            val slotName = slot?.key?.substringAfter(":")
            val instance = System.nanoTime()
            val slotPoint = slot?.value?.let {
                workspacePoint(Offset(it.left + 14f, it.top + 24f))
            }
            val dropX = slotPoint?.x ?: p.x
            val dropY = slotPoint?.y ?: p.y
            val item = PlacedSpikeBlock(
                instance, block,
                dropX.coerceAtLeast(0f), dropY.coerceAtLeast(0f),
                parentInstance = parentId, parentSlot = slotName,
                stackId = instance
            )
            program.add(item)
            block.valueOptions.firstOrNull()?.let { selectedOptions[item.instance] = it }
            checked = false
        }
    }

    fun finishBlockDrag(instance: Long, rootPoint: Offset) {
        val index = program.indexOfFirst { it.instance == instance }
        if (index < 0) return

        if (paletteBounds.contains(rootPoint)) {
            val removed = program[index]
            val lowerSegment = program.filter {
                it.stackId == removed.stackId && it.y > removed.y + 1f
            }
            val detachedStack = System.nanoTime()
            lowerSegment.forEach { lower ->
                val i = program.indexOfFirst { it.instance == lower.instance }
                if (i >= 0) program[i] = program[i].copy(stackId = detachedStack)
            }
            program.filter { it.parentInstance == instance }.forEach { child ->
                val childIndex = program.indexOfFirst { it.instance == child.instance }
                if (childIndex >= 0) {
                    program[childIndex] = child.copy(
                        parentInstance = null,
                        parentSlot = null,
                        stackId = System.nanoTime()
                    )
                }
            }
            selectedOptions.remove(instance)
            placedBounds.remove(instance)
            program.removeAt(index)
            checked = false
            return
        }

        val moving = program[index]
        val current = workspacePoint(rootPoint)
        var x = current.x
        var y = current.y
        val descendants = nestedDescendants(instance)

        // A dragged block can be moved between faça/senão, inserted into a value socket,
        // or detached from a container by dropping it on the free workspace.
        val destination = containerSlotBounds.entries.firstOrNull { entry ->
            if (!entry.value.contains(rootPoint)) {
                false
            } else {
                val parentId = entry.key.substringBefore(":").toLongOrNull()
                val slotName = entry.key.substringAfter(":")
                val parent = program.firstOrNull { it.instance == parentId }
                parentId != null &&
                    parent != null &&
                    parentId != instance &&
                    parentId !in descendants &&
                    when (slotName) {
                        "input" -> moving.block.output != null &&
                            (parent.block.shape == SpikeShape.CONTAINER ||
                                parent.block.shape == SpikeShape.BOOLEAN ||
                                parent.block.value != null)
                        else -> moving.block.shape in setOf(
                            SpikeShape.HAT,
                            SpikeShape.STATEMENT,
                            SpikeShape.CONTAINER
                        )
                    }
            }
        }

        val destinationParentId = destination?.key?.substringBefore(":")?.toLongOrNull()
        val destinationSlotName = destination?.key?.substringAfter(":")
        val oldSlotBounds = moving.parentInstance?.let { parentId ->
            moving.parentSlot?.let { slotName ->
                containerSlotBounds["$parentId:$slotName"]
            }
        }
        val detachFromContainer = moving.parentInstance != null &&
            destination == null &&
            (oldSlotBounds == null || !oldSlotBounds.contains(rootPoint))

        val finalParentId = destinationParentId ?: if (detachFromContainer) null else moving.parentInstance
        val finalSlotName = destinationSlotName ?: if (detachFromContainer) null else moving.parentSlot

        var targetStackId: Long? = null
        if (moving.block.hasPrevious) {
            val target = program.filter {
                it.instance != instance &&
                    it.instance !in descendants &&
                    it.block.hasNext &&
                    it.stackId != moving.stackId &&
                    it.block.shape in setOf(
                        SpikeShape.HAT,
                        SpikeShape.STATEMENT,
                        SpikeShape.CONTAINER
                    ) &&
                    it.parentInstance == finalParentId &&
                    it.parentSlot == finalSlotName
            }.map { candidate ->
                val height = placedSizes[candidate.instance]?.height?.toFloat()
                    ?: with(density) { 48.dp.toPx() }
                candidate to Offset(
                    candidate.x,
                    candidate.y + height - with(density) { 4.dp.toPx() }
                )
            }.minByOrNull { (_, point) -> (point - Offset(x, y)).getDistance() }

            if (target != null && (target.second - Offset(x, y)).getDistance() <= snapDistance) {
                x = target.second.x
                y = target.second.y
                targetStackId = target.first.stackId
            }
        }

        val dx = x - moving.x
        val dy = y - moving.y
        val oldStackId = moving.stackId
        val newStackId = targetStackId ?: System.nanoTime()
        val movingStackIds = program.filter {
            it.stackId == oldStackId && it.y >= moving.y - 1f
        }.map { it.instance }.toSet()

        program.indices.forEach { i ->
            val item = program[i]
            when {
                item.instance in movingStackIds -> {
                    program[i] = item.copy(
                        x = (item.x + dx).coerceAtLeast(0f),
                        y = (item.y + dy).coerceAtLeast(0f),
                        stackId = newStackId,
                        parentInstance = finalParentId,
                        parentSlot = finalSlotName
                    )
                }
                item.instance in descendants -> {
                    program[i] = item.copy(
                        x = (item.x + dx).coerceAtLeast(0f),
                        y = (item.y + dy).coerceAtLeast(0f)
                    )
                }
            }
        }
        checked = false
    }

    Column(Modifier.fillMaxSize().background(bg)) {
        Row(
            Modifier.fillMaxWidth().height(48.dp).background(panel).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onExit) { Text("← SAIR DA LIÇÃO", color = Color(0xFF159CC7), fontWeight = FontWeight.Bold) }
            Spacer(Modifier.weight(1f))
            Text("SPIKE PRIME · BLOCOS", color = ink, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { showChallengeHint = true }) { Text("DICA", color = Color(0xFF42D7E8), fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            Text("NATIVO", color = Color(0xFF20A66A), fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
        Row(Modifier.fillMaxSize().padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(
                Modifier.width(88.dp).fillMaxHeight().background(panel, RoundedCornerShape(10.dp)).padding(5.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                spikeCategories.forEach { category ->
                    val active = selectedCategory == category.name
                    Row(
                        Modifier.fillMaxWidth().weight(1f)
                            .background(if (active) category.color.copy(alpha = .16f) else Color.Transparent, RoundedCornerShape(7.dp))
                            .clickable { selectedCategory = category.name }.padding(horizontal = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(5.dp).background(category.color, RoundedCornerShape(3.dp)))
                        Spacer(Modifier.width(4.dp))
                        Text(category.name, color = if (active) category.color else ink, fontSize = 9.sp, lineHeight = 10.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
                    }
                }
            }
            Column(
                Modifier.weight(.88f).fillMaxHeight().background(panel, RoundedCornerShape(10.dp)).padding(7.dp).onGloballyPositioned { paletteBounds = it.boundsInRoot() },
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(selectedCategory.uppercase(), color = muted, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (selectedCategory == "Variáveis") {
                        item(key = "create-variable-action") {
                            OutlinedButton(onClick = { newItemName = ""; showCreateVariable = true }, modifier = Modifier.fillMaxWidth()) {
                                Text("＋ Criar variável", fontSize = 11.sp)
                            }
                        }
                    }
                    if (selectedCategory == "Meus Blocos") {
                        item(key = "create-function-action") {
                            OutlinedButton(onClick = { newItemName = ""; showCreateFunction = true }, modifier = Modifier.fillMaxWidth()) {
                                Text("＋ Criar função", fontSize = 11.sp)
                            }
                        }
                    }
                    items(palette, key = { it.id }) { block ->
                        var tileOrigin by remember(block.id) { mutableStateOf(Offset.Zero) }
                        NativeSpikeBlockTile(
                            block = block, ink = ink, compact = false,
                            valueText = block.value.takeIf { block.valueOptions.isEmpty() },
                            selectedOption = block.valueOptions.firstOrNull(),
                            modifier = Modifier
                                .onGloballyPositioned { tileOrigin = it.positionInRoot() }
                                .pointerInput(block.id, workspaceBounds) {
                                    // A short swipe belongs to LazyColumn scrolling.
                                    // Only a long press activates block dragging, avoiding
                                    // competition between the palette scroll and drag gesture.
                                    detectDragGesturesAfterLongPress(
                                        onDragStart = { local -> dragPointer = tileOrigin + local },
                                        onDrag = { change, amount ->
                                            change.consume()
                                            dragPointer += amount
                                        },
                                        onDragEnd = { addFromPalette(block, dragPointer) },
                                        onDragCancel = { }
                                    )
                                }
                        )
                    }
                }
                Text("Arraste um bloco para a área de programação.", color = muted, fontSize = 9.sp, lineHeight = 11.sp)
            }
            Column(
                Modifier.weight(1.55f).fillMaxHeight().background(panel, RoundedCornerShape(10.dp)).padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("PROGRAMA", color = muted, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.weight(1f))
                    Text("${program.size} blocos", color = Color(0xFF159CC7), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    TextButton(onClick = { workspaceZoom = (workspaceZoom - .1f).coerceAtLeast(.5f) }) { Text("−") }
                    Text("${(workspaceZoom * 100).roundToInt()}%", color = ink, fontSize = 9.sp)
                    TextButton(onClick = { workspaceZoom = (workspaceZoom + .1f).coerceAtMost(2.2f) }) { Text("+") }
                    TextButton(onClick = { workspaceZoom = 1f; workspacePan = Offset.Zero }) { Text("↺") }
                }
                Box(
                    Modifier.weight(1f).fillMaxWidth().clipToBounds()
                        .background(canvasBg, RoundedCornerShape(8.dp))
                        .onGloballyPositioned {
                            workspaceBounds = it.boundsInRoot()
                            workspaceOrigin = it.positionInRoot()
                        }
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoomChange, _ ->
                                workspaceZoom = (workspaceZoom * zoomChange).coerceIn(.5f, 2.2f)
                                workspacePan += pan
                            }
                        }
                ) {
                    Box(Modifier.fillMaxSize().graphicsLayer {
                        scaleX = workspaceZoom; scaleY = workspaceZoom
                        translationX = workspacePan.x; translationY = workspacePan.y
                        transformOrigin = TransformOrigin(0f, 0f)
                    }) {
                        fun blockModifier(placed: PlacedSpikeBlock, topLevel: Boolean): Modifier {
                            val positioned = if (topLevel) {
                                Modifier.offset {
                                    IntOffset(placed.x.roundToInt(), placed.y.roundToInt())
                                }
                            } else {
                                Modifier
                            }
                            return positioned
                                .onGloballyPositioned { placedBounds[placed.instance] = it.boundsInRoot() }
                                .pointerInput(placed.instance, workspaceZoom) {
                                    detectDragGestures(
                                        onDragStart = { local ->
                                            val bounds = placedBounds[placed.instance]
                                            dragPointer = bounds?.let { Offset(it.left, it.top) + local }
                                                ?: workspaceOrigin + Offset(
                                                    placed.x * workspaceZoom + workspacePan.x,
                                                    placed.y * workspaceZoom + workspacePan.y
                                                )
                                        },
                                        onDrag = { change, amount ->
                                            change.consume()
                                            dragPointer += amount
                                            val selectedIndex = program.indexOfFirst { it.instance == placed.instance }
                                            if (selectedIndex >= 0) {
                                                val dx = amount.x / workspaceZoom
                                                val dy = amount.y / workspaceZoom
                                                val selected = program[selectedIndex]
                                                val movingIds = program.filter {
                                                    it.stackId == selected.stackId && it.y >= selected.y - 1f
                                                }.map { it.instance }.toSet() + nestedDescendants(placed.instance)
                                                program.indices.forEach { index ->
                                                    val block = program[index]
                                                    if (block.instance in movingIds) {
                                                        program[index] = block.copy(
                                                            x = (block.x + dx).coerceAtLeast(0f),
                                                            y = (block.y + dy).coerceAtLeast(0f)
                                                        )
                                                    }
                                                }
                                            }
                                        },
                                        onDragEnd = { finishBlockDrag(placed.instance, dragPointer) },
                                        onDragCancel = { finishBlockDrag(placed.instance, dragPointer) }
                                    )
                                }
                        }

                        program.filter { it.parentInstance == null }
                            .sortedBy { it.y }
                            .forEach { placed ->
                                NativePlacedSpikeBlock(
                                    placed = placed,
                                    program = program,
                                    ink = ink,
                                    selectedOptions = selectedOptions,
                                    onOptionSelected = { id, option -> selectedOptions[id] = option },
                                    onValueClick = { id, value ->
                                        editInstance = id
                                        editValue = value
                                        showValueDialog = true
                                    },
                                    onBlockSize = { id, size -> placedSizes[id] = size },
                                    onSlotBounds = { id, slot, bounds ->
                                        containerSlotBounds[id.toString() + ":" + slot] = bounds
                                    },
                                    modifier = blockModifier(placed, true),
                                    modifierForChild = { child -> blockModifier(child, false) }
                                )
                            }
                    }
                    if (program.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Arraste os blocos da paleta para qualquer posição.", color = muted, fontSize = 12.sp)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = { onVerify(program.map { it.block.id } == expected) },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 3.dp)
                    ) { Text("VERIFICAR", fontSize = 10.sp) }
                    OutlinedButton(onClick = { program.clear() }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 3.dp)) {
                        Text("LIMPAR", fontSize = 10.sp)
                    }
                }
            }
        }
    }
    if (showChallengeHint) {
        AlertDialog(
            onDismissRequest = { showChallengeHint = false },
            title = { Text("Dica da atividade") },
            text = { Text(hint) },
            confirmButton = { TextButton(onClick = { showChallengeHint = false }) { Text("CONTINUAR") } }
        )
    }
    if (showValueDialog && editInstance != null) {
        AlertDialog(
            onDismissRequest = { showValueDialog = false },
            title = { Text("Editar valor") },
            text = { OutlinedTextField(value = editValue, onValueChange = { editValue = it }, singleLine = true) },
            confirmButton = {
                TextButton(onClick = {
                    val i = program.indexOfFirst { it.instance == editInstance }
                    if (i >= 0) program[i] = program[i].copy(value = editValue)
                    showValueDialog = false
                }) { Text("Salvar") }
            },
            dismissButton = { TextButton(onClick = { showValueDialog = false }) { Text("Cancelar") } }
        )
    }
    if (showCreateVariable || showCreateFunction) {
        val creatingVariable = showCreateVariable
        AlertDialog(
            onDismissRequest = { showCreateVariable = false; showCreateFunction = false },
            title = { Text(if (creatingVariable) "Criar variável" else "Criar função") },
            text = {
                OutlinedTextField(value = newItemName, onValueChange = { newItemName = it.take(24) }, singleLine = true, label = { Text("Nome") })
            },
            confirmButton = {
                TextButton(onClick = {
                    val name = newItemName.trim()
                    if (name.isNotEmpty()) {
                        if (creatingVariable && name !in createdVariables) createdVariables.add(name)
                        if (!creatingVariable && name !in createdFunctions) createdFunctions.add(name)
                    }
                    showCreateVariable = false
                    showCreateFunction = false
                }) { Text("Criar") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateVariable = false; showCreateFunction = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun NativePlacedSpikeBlock(
    placed: PlacedSpikeBlock,
    program: List<PlacedSpikeBlock>,
    ink: Color,
    selectedOptions: Map<Long, String>,
    onOptionSelected: (Long, String) -> Unit,
    onValueClick: (Long, String) -> Unit,
    onBlockSize: (Long, IntSize) -> Unit,
    onSlotBounds: (Long, String, Rect) -> Unit,
    modifier: Modifier = Modifier,
    modifierForChild: (PlacedSpikeBlock) -> Modifier
) {
    val inputChild = program.firstOrNull {
        it.parentInstance == placed.instance && it.parentSlot == "input"
    }

    NativeSpikeBlockTile(
        block = placed.block,
        ink = ink,
        compact = true,
        valueText = placed.value.takeIf {
            placed.block.value != null && placed.block.valueOptions.isEmpty()
        },
        selectedOption = selectedOptions[placed.instance],
        onOptionSelected = { option -> onOptionSelected(placed.instance, option) },
        onValueClick = { onValueClick(placed.instance, placed.value) },
        onBlockSize = { size -> onBlockSize(placed.instance, size) },
        onSlotBounds = { slot, bounds -> onSlotBounds(placed.instance, slot, bounds) },
        inputContent = if (inputChild == null) null else {
            {
                NativePlacedSpikeBlock(
                    placed = inputChild,
                    program = program,
                    ink = ink,
                    selectedOptions = selectedOptions,
                    onOptionSelected = onOptionSelected,
                    onValueClick = onValueClick,
                    onBlockSize = onBlockSize,
                    onSlotBounds = onSlotBounds,
                    modifier = modifierForChild(inputChild),
                    modifierForChild = modifierForChild
                )
            }
        },
        branchContent = { branch ->
            val slotName = if (branch == 0) "do" else "else"
            val children = program
                .filter { it.parentInstance == placed.instance && it.parentSlot == slotName }
                .sortedBy { it.y }

            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                if (children.isEmpty()) {
                    Spacer(Modifier.height(18.dp))
                } else {
                    children.forEach { child ->
                        NativePlacedSpikeBlock(
                            placed = child,
                            program = program,
                            ink = ink,
                            selectedOptions = selectedOptions,
                            onOptionSelected = onOptionSelected,
                            onValueClick = onValueClick,
                            onBlockSize = onBlockSize,
                            onSlotBounds = onSlotBounds,
                            modifier = modifierForChild(child),
                            modifierForChild = modifierForChild
                        )
                    }
                }
            }
        },
        modifier = modifier
    )
}

@Composable
private fun NativeSpikeBlockTile(
    block: SpikeNativeBlock,
    ink: Color,
    compact: Boolean,
    valueText: String? = block.value,
    selectedOption: String? = block.valueOptions.firstOrNull(),
    onOptionSelected: ((String) -> Unit)? = null,
    onValueClick: (() -> Unit)? = null,
    onBlockSize: ((IntSize) -> Unit)? = null,
    onSlotBounds: ((String, Rect) -> Unit)? = null,
    inputContent: (@Composable () -> Unit)? = null,
    branchContent: (@Composable (Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var optionPickerExpanded by remember(block.id) { mutableStateOf(false) }
    val shape = when (block.shape) {
        SpikeShape.HAT -> RoundedCornerShape(topStart = 18.dp, topEnd = 8.dp, bottomStart = 8.dp, bottomEnd = 8.dp)
        SpikeShape.VALUE -> RoundedCornerShape(50)
        SpikeShape.BOOLEAN -> RoundedCornerShape(50)
        SpikeShape.CONTAINER -> RoundedCornerShape(8.dp)
        SpikeShape.STATEMENT -> RoundedCornerShape(7.dp)
    }
    val intrinsicBlock = block.shape == SpikeShape.VALUE ||
        block.shape == SpikeShape.BOOLEAN ||
        block.category == "Variáveis" ||
        block.category == "Operadores"
    val tileWidth = when {
        intrinsicBlock -> Modifier.widthIn(min = if (compact) 76.dp else 88.dp, max = if (compact) 300.dp else 250.dp).wrapContentWidth()
        compact -> Modifier.widthIn(min = 150.dp, max = 270.dp).wrapContentWidth()
        else -> Modifier.fillMaxWidth()
    }
    Column(modifier.then(tileWidth).onGloballyPositioned { onBlockSize?.invoke(it.size) }) {
        if (block.shape == SpikeShape.STATEMENT || block.shape == SpikeShape.CONTAINER) {
            Box(Modifier.padding(start = 17.dp).size(24.dp, 5.dp).background(block.color, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)))
        }
        Row(
            Modifier.then(if (intrinsicBlock) Modifier.wrapContentWidth() else Modifier.fillMaxWidth())
                .background(block.color, shape)
                .border(1.dp, block.color.copy(alpha = .9f), shape)
                .padding(horizontal = if (compact) 8.dp else 7.dp, vertical = if (compact) 6.dp else 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                block.label, color = Color.White, fontSize = if (compact) 10.sp else 9.sp,
                lineHeight = 12.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f, fill = false).then(
                    if (block.label.contains("◇") || block.label.contains("○"))
                        Modifier.onGloballyPositioned { onSlotBounds?.invoke("input", it.boundsInRoot()) }
                    else Modifier
                )
            )
            if (block.valueOptions.isNotEmpty() && selectedOption != null) {
                Spacer(Modifier.width(5.dp))
                Box {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.clickable { optionPickerExpanded = true }
                    ) {
                        Row(
                            Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (selectedOption in setOf("magenta", "azul", "ciano", "verde", "amarelo", "vermelho", "branco", "preto", "sem cor")) {
                                Box(
                                    Modifier.size(12.dp)
                                        .background(spikeOptionColor(selectedOption), CircleShape)
                                        .border(0.6.dp, Color.DarkGray.copy(alpha = .4f), CircleShape)
                                )
                            } else {
                                Text(selectedOption, color = Color(0xFF263238), fontSize = 9.sp)
                            }
                            Spacer(Modifier.width(3.dp))
                            Text("▾", color = Color(0xFF263238), fontSize = 8.sp)
                        }
                    }
                    DropdownMenu(
                        expanded = optionPickerExpanded,
                        onDismissRequest = { optionPickerExpanded = false }
                    ) {
                        val colorOptions = block.valueOptions.all {
                            it in setOf("magenta", "azul", "ciano", "verde", "amarelo", "vermelho", "branco", "preto", "sem cor")
                        }
                        if (colorOptions) {
                            block.valueOptions.chunked(3).forEach { rowOptions ->
                                Row(Modifier.padding(horizontal = 8.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    rowOptions.forEach { option ->
                                        Surface(
                                            modifier = Modifier.size(38.dp).clickable {
                                                onOptionSelected?.invoke(option)
                                                optionPickerExpanded = false
                                            },
                                            shape = CircleShape,
                                            color = spikeOptionColor(option),
                                            border = androidx.compose.foundation.BorderStroke(1.dp, Color.Black.copy(alpha = .18f))
                                        ) {
                                            if (option == "sem cor") {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text("╱", color = Color.Red, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            block.valueOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        onOptionSelected?.invoke(option)
                                        optionPickerExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
            if (inputContent != null) {
                Spacer(Modifier.width(5.dp))
                Box(
                    Modifier.onGloballyPositioned {
                        onSlotBounds?.invoke("input", it.boundsInRoot())
                    }
                ) {
                    inputContent()
                }
            } else if (valueText != null) {
                Spacer(Modifier.width(5.dp))
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(50),
                    modifier = (if (onValueClick != null) Modifier.clickable { onValueClick() } else Modifier)
                        .then(
                            if (block.valueOptions.isEmpty() && block.value != null)
                                Modifier.onGloballyPositioned { onSlotBounds?.invoke("input", it.boundsInRoot()) }
                            else Modifier
                        )
                ) {
                    Text(valueText, color = Color(0xFF263238), fontSize = 9.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
                }
                if (block.valueSuffix.isNotBlank()) {
                    Text(block.valueSuffix, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        if (block.containerBranches > 0) {
            repeat(block.containerBranches) { branch ->
                Box(
                    Modifier.fillMaxWidth()
                        .padding(start = 12.dp, end = 3.dp, top = 2.dp)
                        .heightIn(min = if (compact) 42.dp else 48.dp)
                        .background(block.color.copy(alpha = .82f), RoundedCornerShape(4.dp))
                        .border(1.dp, Color.White.copy(alpha = .28f), RoundedCornerShape(4.dp))
                        .onGloballyPositioned {
                            onSlotBounds?.invoke(if (branch == 0) "do" else "else", it.boundsInRoot())
                        }
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(horizontal = 5.dp, vertical = 3.dp),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Text(
                            if (block.containerBranches == 2 && branch == 1) "senão" else "faça",
                            color = Color.White.copy(alpha = .9f),
                            fontSize = if (compact) 8.sp else 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (branchContent != null) {
                            branchContent(branch)
                        } else {
                            Spacer(Modifier.height(18.dp))
                        }
                    }
                }
            }
        }
        if (block.shape == SpikeShape.STATEMENT || block.shape == SpikeShape.CONTAINER || block.shape == SpikeShape.HAT) {
            Box(Modifier.padding(start = 17.dp).size(24.dp, 5.dp).background(block.color, RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp)))
        }
    }
}

private fun spikeOptionColor(option: String): Color = when (option) {
    "magenta" -> Color(0xFFE500A4)
    "azul" -> Color(0xFF168DE2)
    "ciano" -> Color(0xFF55D5E5)
    "verde" -> Color(0xFF00A85A)
    "amarelo" -> Color(0xFFFFE66D)
    "vermelho" -> Color(0xFFF01828)
    "branco" -> Color.White
    "preto" -> Color.Black
    else -> Color(0xFFF5F5F5)
}
