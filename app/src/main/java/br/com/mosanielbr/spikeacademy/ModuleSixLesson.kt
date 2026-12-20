package br.com.mosanielbr.spikeacademy

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.ScrollState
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class ModuleSixQuiz(
    val prompt: String,
    private val originalOptions: List<String>,
    private val originalAnswer: Int,
    val explanation: String
) {
    // Alternativas em ordem determinística, com a resposta correta em posições variadas.
    val options: List<String>
    val answer: Int

    init {
        val order = originalOptions.indices.sortedBy {
            (prompt.hashCode().toLong() * 31L + it * 17L) and 0x7fffffffL
        }
        options = order.map { originalOptions[it] }
        answer = order.indexOf(originalAnswer)
    }
}

private data class ModuleSixPart(
    val title: String,
    val blockPreviews: List<String>,
    val problem: String,
    val explanation: List<Pair<String, String>>,
    val values: List<Triple<String, String, String>>,
    val logic: List<String>,
    val lesson: String,
    val quiz: List<ModuleSixQuiz>,
    val trueFalse: List<Triple<String, Boolean, String>>
)

private val moduleSixParts = listOf(
    ModuleSixPart(
        title = "Giro à direita",
        blockPreviews = listOf("event_whenflagclicked", "spike_gyro_reset", "control_repeat_until", "spike_gyro_angle", "spike_move_start", "spike_move_stop"),
        problem = "O robô precisa mudar de direção e completar um quarto de volta para a direita. Em vez de estimar o tempo de giro, o programa acompanha o ângulo medido pelo giroscópio.",
        explanation = listOf(
            "O giroscópio como referência" to "O Hub SPIKE Prime mede a orientação angular. Antes de iniciar o giro, o programa redefine o ângulo de guinada para 0°. Assim, a medição começa a partir de uma referência conhecida.",
            "Motores em sentidos opostos" to "O código comanda os dois motores de movimento em sentidos contrários. Enquanto um lado empurra a base para frente, o outro puxa para trás; essa combinação faz o robô girar em torno do próprio eixo.",
            "A condição de parada" to "O bloco de repetição verifica o ângulo continuamente. Quando a condição de ângulo do programa é satisfeita, a repetição termina e o bloco PARAR DE MOVER encerra o giro. O texto do PDF descreve o alvo como aproximadamente -88°."
        ),
        values = listOf(
            Triple("0°", "Referência inicial", "Zera a guinada antes de medir o novo giro."),
            Triple("-88°", "Alvo aproximado descrito no material", "Representa quase um quarto de volta no sentido definido pelo código."),
            Triple("50% / -50%", "Velocidades em sentidos opostos", "Os sinais indicam sentidos de rotação diferentes; a associação entre sinal e lado depende da montagem.")
        ),
        logic = listOf(
            "O programa começa e redefine a guinada para zero.",
            "Os motores recebem comandos em sentidos opostos.",
            "A condição compara a guinada medida com o ângulo-alvo.",
            "Quando o alvo é alcançado, o programa sai da repetição.",
            "O comando de parada encerra o movimento."
        ),
        lesson = "O robô não precisa girar por um tempo estimado: ele usa uma medição do próprio movimento para decidir quando parar. O sinal positivo ou negativo depende da orientação e da convenção de giro do robô.",
        quiz = listOf(
            ModuleSixQuiz("Por que o programa redefine a guinada para 0° antes de girar?", listOf("Para criar uma referência inicial", "Para aumentar a velocidade", "Para desligar os motores", "Para medir a cor do chão"), 0, "Zerar a guinada cria um ponto de referência para medir somente o giro que será realizado."),
            ModuleSixQuiz("Por que os motores recebem velocidades em sentidos opostos?", listOf("Para o robô girar sobre o próprio eixo", "Para andar sempre em linha reta", "Para ler o giroscópio", "Para reduzir o ângulo a zero automaticamente"), 0, "Quando os lados da base giram em sentidos opostos, o robô pode girar em torno do próprio eixo."),
            ModuleSixQuiz("O que encerra o movimento no exemplo?", listOf("Atingir a condição de ângulo e executar a parada", "Esperar um tempo fixo", "Detectar uma cor", "Desconectar um motor"), 0, "A repetição acompanha o ângulo e, quando a condição é satisfeita, o bloco de parada encerra o movimento.")
        ),
        trueFalse = listOf(
            Triple("O giroscópio fornece informação sobre a orientação angular do robô.", true, "O giroscópio permite acompanhar a guinada e usar essa informação no controle do giro."),
            Triple("O programa depende exclusivamente de um temporizador para decidir quando parar.", false, "A lógica descrita utiliza a condição do ângulo, não apenas um tempo fixo."),
            Triple("Motores em sentidos opostos podem fazer a base girar sobre o próprio eixo.", true, "Esse é o princípio de movimento utilizado no giro apresentado.")
        )
    ),
    ModuleSixPart(
        title = "Giro à esquerda",
        blockPreviews = listOf("event_whenflagclicked", "spike_gyro_reset", "control_repeat_until", "spike_gyro_angle", "spike_move_start", "spike_move_stop"),
        problem = "Agora o robô precisa executar o movimento contrário. A estrutura é semelhante à do giro à direita, mas os sentidos dos motores e o sinal do ângulo-alvo mudam.",
        explanation = listOf(
            "A mesma referência" to "Assim como no giro anterior, o código redefine o ângulo de guinada para 0°. Isso evita que uma medição antiga interfira no novo giro.",
            "Inversão dos motores" to "Para mudar o sentido da rotação, o programa inverte os comandos relativos aos motores. O lado que antes avançava passa a girar no sentido contrário, e vice-versa.",
            "Alvo angular" to "O texto do material descreve o giro à esquerda até aproximadamente +88°. O programa monitora a guinada até a condição correspondente ser satisfeita e então para o movimento."
        ),
        values = listOf(
            Triple("0°", "Referência inicial", "A guinada é redefinida antes de começar."),
            Triple("+88°", "Alvo aproximado descrito no material", "Representa quase um quarto de volta no sentido oposto ao exemplo anterior."),
            Triple("-50% / +50%", "Exemplo de sentidos opostos", "A inversão dos sinais troca o sentido relativo dos motores.")
        ),
        logic = listOf(
            "Redefinir a guinada para zero.",
            "Enviar velocidades opostas aos motores.",
            "Verificar continuamente o ângulo medido.",
            "Encerrar a repetição quando a condição angular for satisfeita.",
            "Parar o movimento."
        ),
        lesson = "Entender a estrutura do primeiro giro permite adaptá-la. Em robótica, reutilizar uma lógica conhecida e alterar os parâmetros corretos costuma ser melhor do que começar todo programa do zero.",
        quiz = listOf(
            ModuleSixQuiz("O que muda principalmente entre o giro à direita e o giro à esquerda?", listOf("Os sentidos dos motores e o alvo angular", "O tipo de sensor de cor", "A quantidade de portas do Hub", "A necessidade de iniciar o programa"), 0, "A estrutura geral permanece; o sentido dos motores e o sinal do ângulo-alvo são invertidos."),
            ModuleSixQuiz("Por que zerar a guinada novamente?", listOf("Para medir o novo giro a partir de uma referência conhecida", "Para apagar o programa", "Para calibrar a cor", "Para alterar o diâmetro da roda"), 0, "Cada novo giro deve começar com uma referência angular conhecida."),
            ModuleSixQuiz("Se invertermos os sentidos dos dois motores, o que pode acontecer?", listOf("O robô pode girar no sentido oposto", "O sensor passa a medir distância", "O Hub troca as portas automaticamente", "O ângulo deixa de existir"), 0, "A inversão dos sentidos relativos dos motores muda o sentido de rotação da base.")
        ),
        trueFalse = listOf(
            Triple("O giro à esquerda aproveita o mesmo princípio básico do giro à direita.", true, "Ambos usam a guinada como referência, motores em sentidos opostos e uma condição de parada."),
            Triple("É obrigatório criar uma arquitetura totalmente diferente para inverter o giro.", false, "A lógica pode ser reutilizada, alterando os parâmetros de direção e o alvo angular."),
            Triple("O sinal do ângulo ajuda a distinguir sentidos de rotação.", true, "O sinal indica o sentido conforme a orientação e a convenção usada pelo Hub.")
        )
    ),
    ModuleSixPart(
        title = "Andar reto com giroscópio",
        blockPreviews = listOf("event_whenflagclicked", "spike_move_pair", "spike_gyro_reset", "spike_gyro_angle", "operator_multiply", "spike_move_start", "control_repeat_until", "spike_move_stop"),
        problem = "Mesmo com dois motores configurados para avançar, o robô pode desviar por diferenças de atrito, rodas, carga ou motores. O giroscópio permite perceber a mudança de orientação e aplicar uma correção.",
        explanation = listOf(
            "Preparação dos motores e sensores" to "O programa define os motores de movimento como A+B, redefine a guinada para 0° e zera a posição relativa do motor A. Isso estabelece referências para o controle e para o deslocamento.",
            "Leitura do desvio" to "Durante o movimento, o código consulta a guinada. Para seguir reto, a referência angular é 0°. Um valor diferente de zero indica que a orientação mudou em relação à referência.",
            "Correção do sentido contrário" to "O bloco de movimento usa a guinada multiplicada por -1 e por um fator de correção visível no programa. A multiplicação por -1 inverte o sinal: uma correção é comandada no sentido oposto ao desvio detectado."
        ),
        values = listOf(
            Triple("A+B", "Motores de movimento", "Seleciona as portas usadas pela base neste exemplo."),
            Triple("0°", "Referência de guinada", "É a orientação desejada para manter o trajeto reto."),
            Triple("50%", "Velocidade configurada", "É a velocidade solicitada no bloco de movimento."),
            Triple("-1", "Inversão do sinal", "Transforma um desvio positivo em correção negativa e vice-versa."),
            Triple("6", "Fator mostrado no bloco de correção", "Escala a resposta calculada a partir da guinada no exemplo do PDF.")
        ),
        logic = listOf(
            "Selecionar os motores A+B e estabelecer as referências.",
            "Ler continuamente o ângulo de guinada.",
            "Calcular uma correção com sinal contrário ao desvio.",
            "Aplicar a correção ao movimento enquanto o programa repete.",
            "Parar quando a condição de encerramento do programa for satisfeita."
        ),
        lesson = "Um sensor pode fechar o ciclo de controle: o robô mede seu comportamento, compara com uma referência e reage ao desvio. A intensidade da correção precisa ser ajustada ao robô real.",
        quiz = listOf(
            ModuleSixQuiz("Qual é a referência angular para seguir reto neste exemplo?", listOf("0°", "50°", "90°", "360°"), 0, "O programa redefine a guinada para zero e usa essa orientação como referência."),
            ModuleSixQuiz("Se a guinada medida for +5, quanto resulta da multiplicação por -1?", listOf("-5", "+5", "0", "+10"), 0, "Multiplicar por -1 inverte o sinal do valor: +5 se torna -5."),
            ModuleSixQuiz("Por que o programa acompanha a guinada durante o movimento?", listOf("Para detectar e compensar desvios de orientação", "Para contar cores", "Para medir a bateria", "Para escolher uma música"), 0, "A leitura contínua permite que o programa atualize a correção conforme o robô desvia.")
        ),
        trueFalse = listOf(
            Triple("A guinada pode indicar que o robô mudou sua orientação.", true, "A leitura angular permite observar desvios em relação à referência."),
            Triple("Multiplicar um valor por -1 mantém o mesmo sinal.", false, "A multiplicação por -1 inverte o sinal do valor."),
            Triple("A correção é aplicada para tentar compensar o desvio detectado.", true, "O programa usa o sinal contrário ao desvio para ajustar o movimento.")
        )
    ),
    ModuleSixPart(
        title = "Graus contabilizados",
        blockPreviews = listOf("event_whenflagclicked", "spike_move_pair", "spike_motor_position", "spike_gyro_reset", "control_repeat_until", "spike_move", "spike_move_stop"),
        problem = "Como fazer o robô percorrer um deslocamento controlado sem depender apenas de quanto tempo os motores ficam ligados? Uma alternativa é acompanhar a rotação do motor.",
        explanation = listOf(
            "Referência da posição" to "O programa define os motores de movimento e redefine a posição relativa do motor A para 0°. Assim, a rotação passa a ser contada a partir de uma posição inicial conhecida.",
            "Graus de rotação" to "O motor informa sua posição angular. Uma volta completa corresponde a 360°. O programa compara a posição relativa com um valor-alvo X e mantém a rotina de movimento enquanto a condição ainda não foi alcançada.",
            "Da rotação até a distância" to "A rotação da roda pode ser convertida em distância quando conhecemos o diâmetro da roda. Uma roda maior percorre uma distância maior por volta do que uma roda menor, mesmo com a mesma rotação."
        ),
        values = listOf(
            Triple("0°", "Posição relativa inicial", "Zera a contagem usada como referência para o deslocamento."),
            Triple("360°", "Uma volta completa", "Equivale a uma rotação completa do eixo."),
            Triple("X", "Posição-alvo", "É o valor que a condição do programa acompanha até ser alcançado."),
            Triple("π × diâmetro", "Circunferência da roda", "É a distância aproximada percorrida pela roda em uma volta, sem considerar escorregamento.")
        ),
        logic = listOf(
            "Definir os motores de movimento.",
            "Zerar a posição relativa do motor usado como referência.",
            "Comparar a posição atual com o alvo X.",
            "Manter o movimento enquanto a condição do programa indicar que o alvo ainda não foi alcançado.",
            "Parar o movimento ao concluir o deslocamento."
        ),
        lesson = "Tempo e rotação são referências diferentes. Controlar pela posição do motor permite definir um deslocamento angular; para estimar centímetros, também é necessário conhecer a roda e considerar possíveis escorregamentos.",
        quiz = listOf(
            ModuleSixQuiz("Quantos graus correspondem a uma volta completa do motor?", listOf("90°", "180°", "360°", "720°"), 2, "Uma volta completa corresponde a 360 graus."),
            ModuleSixQuiz("O que a posição relativa do motor permite acompanhar?", listOf("A rotação em relação a uma referência", "A cor do piso", "A distância de um obstáculo", "A temperatura do Hub"), 0, "A posição relativa informa o deslocamento angular desde a referência definida."),
            ModuleSixQuiz("Por que o diâmetro da roda importa ao converter rotação em distância?", listOf("Porque altera a distância percorrida por volta", "Porque muda o sinal do giroscópio", "Porque altera a porta do motor", "Porque determina a cor detectada"), 0, "A circunferência depende do diâmetro; por isso, rodas diferentes percorrem distâncias diferentes por volta.")
        ),
        trueFalse = listOf(
            Triple("Uma volta completa corresponde a 360 graus.", true, "Essa é a equivalência angular de uma rotação completa."),
            Triple("Duas rodas de diâmetros diferentes percorrem necessariamente a mesma distância com uma volta.", false, "A distância por volta depende da circunferência, que varia com o diâmetro."),
            Triple("A posição relativa pode ser zerada para criar uma referência de contagem.", true, "O programa redefine a posição relativa antes de acompanhar o deslocamento.")
        )
    ),
    ModuleSixPart(
        title = "Alinhar pela cor",
        blockPreviews = listOf("event_whenflagclicked", "spike_color_sensor", "control_if", "control_if_else", "spike_move_start", "spike_move_stop"),
        problem = "O robô precisa acompanhar uma região colorida e avançar até perceber que a cor de referência mudou. Para isso, o programa usa as leituras do sensor de cor em condições.",
        explanation = listOf(
            "O sensor observa a superfície" to "O sensor de cor fornece uma leitura da superfície. O programa utiliza essa informação para reconhecer a cor atual ou comparar a leitura com uma cor escolhida.",
            "Condições decidem o comportamento" to "Blocos SE e SENÃO permitem selecionar ações diferentes conforme a leitura. O programa pode comandar os motores de um jeito quando a cor esperada está presente e de outro quando a leitura muda.",
            "Alinhamento pela mudança" to "A lógica descrita no PDF usa a cor atual como referência e mantém o avanço até que ela deixe de ser identificada. A programação de exemplo também apresenta ajustes de movimento conforme as cores detectadas."
        ),
        values = listOf(
            Triple("Cor atual", "Referência da comparação", "É a leitura ou cor que o programa usa para decidir se continua alinhado."),
            Triple("SE", "Condição", "Executa os blocos internos quando a expressão de comparação é verdadeira."),
            Triple("SENÃO", "Caminho alternativo", "Executa outra sequência quando a condição anterior não é satisfeita."),
            Triple("Velocidades dos motores", "Resposta do robô", "Os valores dos blocos de movimento determinam como a base reage à leitura.")
        ),
        logic = listOf(
            "Ler a cor apresentada pelo sensor.",
            "Comparar a leitura com a cor de referência.",
            "Executar o comando de movimento correspondente à condição.",
            "Continuar verificando a leitura enquanto o robô avança.",
            "Encerrar o movimento quando a condição de alinhamento deixar de ser satisfeita ou a rotina terminar."
        ),
        lesson = "O sensor não toma decisões sozinho. Ele fornece dados; as condições do programa interpretam esses dados e escolhem o que os motores devem fazer.",
        quiz = listOf(
            ModuleSixQuiz("Qual é a função do sensor de cor nessa programação?", listOf("Fornecer informação sobre a superfície", "Medir a guinada", "Contar voltas do motor", "Controlar a bateria"), 0, "O sensor fornece a leitura da superfície que será usada nas comparações."),
            ModuleSixQuiz("O que o bloco SE permite fazer?", listOf("Executar uma ação quando uma condição é verdadeira", "Medir a rotação do motor", "Zerar a posição relativa", "Alterar fisicamente a cor do piso"), 0, "O bloco SE verifica uma condição e executa os comandos internos quando ela é verdadeira."),
            ModuleSixQuiz("Na lógica descrita, por que o robô continua avançando?", listOf("Para acompanhar a região de referência até a leitura mudar", "Para evitar qualquer leitura do sensor", "Para girar exatamente 90°", "Para contar 360 graus"), 0, "O movimento continua enquanto a leitura ainda corresponde à referência usada para o alinhamento.")
        ),
        trueFalse = listOf(
            Triple("O sensor de cor fornece dados que o programa pode comparar.", true, "A leitura do sensor é utilizada pelas condições para escolher ações."),
            Triple("Uma condição SE pode fazer o programa escolher entre comportamentos diferentes.", true, "A condição controla quais blocos serão executados."),
            Triple("O sensor decide sozinho qual movimento os motores devem executar.", false, "O sensor fornece dados; a lógica do programa interpreta esses dados e comanda os motores.")
        )
    ),
    ModuleSixPart(
        title = "Seguir linha com KP",
        blockPreviews = listOf("event_whenflagclicked", "spike_reflected_light", "operator_subtract", "operator_multiply", "spike_move_speed", "spike_move_steering_start", "control_forever"),
        problem = "Um robô seguidor de linha precisa corrigir a direção continuamente. Quando a leitura do sensor se afasta do valor de referência, o programa calcula uma correção proporcional ao tamanho desse erro.",
        explanation = listOf(
            "Definir a referência" to "O programa define a força de movimento, o valor de KP e a referência de luz refletida. A referência representa a leitura desejada para manter o robô na trajetória configurada.",
            "Calcular o erro" to "O código compara a luz refletida medida pelo sensor com a referência. No exemplo, o erro é a leitura do sensor menos o valor de referência. Se a leitura estiver acima da referência, o erro será positivo; se estiver abaixo, será negativo.",
            "Calcular a correção proporcional" to "O programa multiplica o erro pelo KP. Essa constante determina quanto a correção muda para cada unidade de erro. A variável proporcional resultante é usada como direção do movimento.",
            "Aplicar e repetir" to "O código define a velocidade de movimento e inicia o deslocamento usando a variável proporcional. Como a sequência está dentro de uma repetição contínua, o sensor é lido novamente e a correção é recalculada."
        ),
        values = listOf(
            Triple("30", "Força de movimento", "Valor mostrado no exemplo para a força/velocidade de movimento."),
            Triple("4", "KP", "Constante proporcional utilizada no exemplo do PDF."),
            Triple("50", "Referência de luz refletida", "Valor de referência configurado no exemplo."),
            Triple("Leitura - referência", "Erro", "Diferença entre a leitura atual do sensor e o valor desejado."),
            Triple("Erro × KP", "Correção proporcional", "Quanto maior o erro absoluto, maior tende a ser a correção para o mesmo KP.")
        ),
        logic = listOf(
            "Configurar força, KP e referência de luz refletida.",
            "Ler a luz refletida pelo sensor.",
            "Calcular o erro: leitura menos referência.",
            "Multiplicar o erro por KP para obter a correção proporcional.",
            "Aplicar a correção à direção do movimento.",
            "Repetir a leitura e o cálculo continuamente."
        ),
        lesson = "KP não é uma velocidade nem um valor de sensor: é um ganho que escala a correção conforme o erro. Um KP alto demais pode provocar correções exageradas e oscilações; um KP baixo demais pode deixar a resposta lenta.",
        quiz = listOf(
            ModuleSixQuiz("Como o exemplo calcula o erro?", listOf("Leitura do sensor menos referência", "Referência menos velocidade", "KP dividido pela força", "Ângulo multiplicado por 360"), 0, "O erro é a diferença entre a leitura atual de luz refletida e o valor de referência."),
            ModuleSixQuiz("No exemplo, qual é o valor de KP?", listOf("30", "4", "50", "0"), 1, "O PDF mostra força 30, KP 4 e referência 50."),
            ModuleSixQuiz("Se o erro for 5 e KP for 4, qual será a correção proporcional?", listOf("9", "1", "20", "45"), 2, "Correção = erro × KP; portanto, 5 × 4 = 20."),
            ModuleSixQuiz("O que pode acontecer se o KP for muito alto?", listOf("O robô pode corrigir demais e oscilar", "O sensor passa a medir distância", "O erro sempre vira zero", "O programa deixa de repetir"), 0, "Um ganho alto aumenta a intensidade da resposta e pode fazer o robô passar do ponto e oscilar.")
        ),
        trueFalse = listOf(
            Triple("O erro representa a diferença entre a leitura do sensor e a referência.", true, "O código calcula essa diferença para saber quanto a leitura se afastou do valor desejado."),
            Triple("KP determina a intensidade da correção proporcional.", true, "O ganho KP multiplica o erro e escala o valor usado na correção."),
            Triple("Aumentar KP sempre melhora o desempenho do seguidor de linha.", false, "Um ganho excessivo pode causar oscilações; o valor precisa ser ajustado ao robô e à pista."),
            Triple("O programa recalcula a correção dentro de uma repetição contínua.", true, "A repetição permite atualizar a leitura, o erro e a correção durante o percurso.")
        )
    )
)

@Composable
fun ModuleSixLesson(
    isDark: Boolean,
    alreadyCompleted: Boolean,
    onBack: () -> Unit,
    onCompleted: () -> Unit,
    onGoToChallenges: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("spike_academy_lesson_progress", Context.MODE_PRIVATE)
    }
    val background = if (isDark) Color(0xFF101827) else Color.White
    val panel = if (isDark) Color(0xFF192438) else Color(0xFFF1F7FB)
    val text = if (isDark) Color.White else Color(0xFF172B45)
    val muted = if (isDark) Color(0xFFE0E0E0) else Color(0xFF526174)
    val accent = if (isDark) Color(0xFF42D7E8) else Color(0xFF159CC7)
    val pink = if (isDark) Color(0xFFA855F7) else Color(0xFFE5008A)
    val green = Color(0xFF20A66A)
    val red = Color(0xFFE34B4B)

    var partIndex by remember {
        mutableIntStateOf(if (alreadyCompleted) 6 else prefs.getInt("module6_part", 0).coerceIn(0, 6))
    }
    val quizPassed = remember {
        mutableStateOf(prefs.getStringSet("module6_quiz_passed", emptySet())?.toSet() ?: emptySet())
    }
    val tfPassed = remember {
        mutableStateOf(prefs.getStringSet("module6_tf_passed", emptySet())?.toSet() ?: emptySet())
    }
    var quizIndex by remember(partIndex) { mutableIntStateOf(0) }
    var quizSelection by remember(partIndex) { mutableIntStateOf(-1) }
    var quizChecked by remember(partIndex) { mutableStateOf(false) }
    var tfIndex by remember(partIndex) { mutableIntStateOf(0) }
    var tfSelection by remember(partIndex) { mutableStateOf<Boolean?>(null) }
    var tfChecked by remember(partIndex) { mutableStateOf(false) }

    fun saveProgress() {
        prefs.edit()
            .putInt("module6_part", partIndex)
            .putStringSet("module6_quiz_passed", quizPassed.value)
            .putStringSet("module6_tf_passed", tfPassed.value)
            .apply()
    }

    val part = moduleSixParts.getOrNull(partIndex)
    // Cada mudança de parte cria um novo estado de rolagem no topo.
    val partScrollState = remember(partIndex) { ScrollState(0) }
    LaunchedEffect(partIndex) { partScrollState.scrollTo(0) }
    val partKey = partIndex.toString()
    val quizDone = partKey in quizPassed.value
    val tfDone = partKey in tfPassed.value
    val partDone = quizDone && tfDone

    Column(Modifier.fillMaxSize().background(background)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack) { Text("← VOLTAR", color = accent, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.weight(1f))
                Text("MÓDULO 06", color = muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Text("Introdução à programação prática", color = text, fontSize = 23.sp, fontWeight = FontWeight.Black)
            Text(if (partIndex < 6) "Parte ${partIndex + 1} de 6 · ${part?.title ?: "Conclusão"}" else "Módulo concluído", color = muted, fontSize = 12.sp)
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { if (partIndex == 6) 1f else (partIndex + if (partDone) 1f else 0f) / 6f },
                modifier = Modifier.fillMaxWidth().height(6.dp),
                color = pink,
                trackColor = panel
            )
        }

        Column(
            Modifier.weight(1f).verticalScroll(partScrollState).padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (partIndex == 6) {
                Spacer(Modifier.height(12.dp))
                Card(colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(Modifier.size(64.dp).background(green, RoundedCornerShape(50)), contentAlignment = Alignment.Center) {
                            Text("✓", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Black)
                        }
                        Text("PARABÉNS!", color = green, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Introdução concluída!", color = text, fontSize = 23.sp, fontWeight = FontWeight.Black)
                        Text("Você estudou seis programações práticas e aprendeu a interpretar giros com giroscópio, correção de trajetória, rotação de motores, leitura de cores e controle proporcional.", color = muted, fontSize = 14.sp, lineHeight = 21.sp)
                        Text("Agora é hora de aplicar esse conhecimento. Na aba Desafio, você encontrará atividades para analisar problemas e reconstruir programações importantes para a robótica prática.", color = text, fontSize = 14.sp, lineHeight = 21.sp)
                        Button(onClick = onGoToChallenges, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = accent)) {
                            Text("COMEÇAR OS DESAFIOS", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else if (part != null) {
                LessonSixLabel("CÓDIGO ${partIndex + 1}", pink)
                Text(part.title, color = text, fontSize = 22.sp, fontWeight = FontWeight.Black)
                ModuleSixInfoCard("O problema", part.problem, panel, text, muted, accent)

                LessonSixLabel("PROGRAMAÇÃO COMPLETA", pink)
                Text("Veja o código utilizado nesta etapa e acompanhe a explicação dos blocos.", color = muted, fontSize = 12.sp, lineHeight = 18.sp)
                ModuleSixCodeImage(partIndex = partIndex, isDark = isDark)

                LessonSixLabel("BLOCOS PRINCIPAIS DO PROGRAMA", pink)
                Text("Observe os blocos que formam a lógica desta programação. As prévias são renderizadas a partir dos blocos reais do editor.", color = muted, fontSize = 12.sp, lineHeight = 18.sp)
                part.blockPreviews.forEach { blockType ->
                    ScratchBlockPreview(blockType = blockType, modifier = Modifier.fillMaxWidth().height(54.dp))
                }

                LessonSixLabel("ENTENDENDO A PROGRAMAÇÃO", pink)
                part.explanation.forEachIndexed { index, item ->
                    ModuleSixInfoCard("${index + 1}. ${item.first}", item.second, panel, text, muted, accent)
                }

                LessonSixLabel("ENTENDENDO OS VALORES", pink)
                part.values.forEach { item ->
                    Card(colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(14.dp)) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(item.first, color = accent, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                            Text(item.second, color = text, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(item.third, color = muted, fontSize = 12.sp, lineHeight = 18.sp)
                        }
                    }
                }

                LessonSixLabel("A LÓGICA POR TRÁS DO CÓDIGO", pink)
                part.logic.forEachIndexed { index, item ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                        Box(Modifier.size(28.dp).background(accent.copy(alpha = 0.15f), RoundedCornerShape(9.dp)), contentAlignment = Alignment.Center) {
                            Text("${index + 1}", color = accent, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(item, color = text, fontSize = 13.sp, lineHeight = 19.sp, modifier = Modifier.weight(1f))
                    }
                }
                ModuleSixInfoCard("O que você precisa guardar", part.lesson, panel, text, muted, green)

                LessonSixLabel("QUIZ", pink)
                Text("Confira se você entendeu o código.", color = text, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                if (quizDone) {
                    ModuleSixStatus("Quiz concluído", "Você respondeu corretamente às perguntas desta parte.", green, panel, text, muted)
                } else {
                    val q = part.quiz[quizIndex]
                    Card(colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(16.dp)) {
                        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("PERGUNTA ${quizIndex + 1} DE ${part.quiz.size}", color = pink, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                            Text(q.prompt, color = text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            q.options.forEachIndexed { index, option ->
                                Row(Modifier.fillMaxWidth().clickable(enabled = !quizChecked) { quizSelection = index }.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(selected = quizSelection == index, onClick = { if (!quizChecked) quizSelection = index }, enabled = !quizChecked)
                                    Text(option, color = text, fontSize = 13.sp, lineHeight = 18.sp)
                                }
                            }
                            if (quizChecked) {
                                val correct = quizSelection == q.answer
                                Text(if (correct) "Resposta correta!" else "Ainda não. Tente novamente.", color = if (correct) green else red, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(q.explanation, color = muted, fontSize = 12.sp, lineHeight = 18.sp)
                            }
                            Button(
                                onClick = {
                                    if (!quizChecked) quizChecked = true
                                    else if (quizSelection == q.answer) {
                                        if (quizIndex == part.quiz.lastIndex) {
                                            quizPassed.value = quizPassed.value + partKey
                                            saveProgress()
                                        } else {
                                            quizIndex++
                                            quizSelection = -1
                                            quizChecked = false
                                        }
                                    } else {
                                        quizSelection = -1
                                        quizChecked = false
                                    }
                                },
                                enabled = if (quizChecked) true else quizSelection >= 0,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = accent)
                            ) {
                                Text(if (!quizChecked) "CONFERIR RESPOSTA" else if (quizSelection == q.answer) {
                                    if (quizIndex == part.quiz.lastIndex) "FINALIZAR QUIZ" else "PRÓXIMA PERGUNTA"
                                } else "TENTAR NOVAMENTE", color = Color.White)
                            }
                        }
                    }
                }

                LessonSixLabel("VERDADEIRO OU FALSO", pink)
                Text("Leia cada afirmação e escolha a resposta correta.", color = text, fontSize = 14.sp)
                if (tfDone) {
                    ModuleSixStatus("Atividade concluída", "Você respondeu às afirmações desta parte.", green, panel, text, muted)
                } else {
                    val item = part.trueFalse[tfIndex]
                    Card(colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(16.dp)) {
                        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("AFIRMAÇÃO ${tfIndex + 1} DE ${part.trueFalse.size}", color = pink, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                            Text(item.first, color = text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(onClick = { if (!tfChecked) tfSelection = true }, modifier = Modifier.weight(1f), enabled = !tfChecked, colors = ButtonDefaults.buttonColors(containerColor = if (tfSelection == true) accent else panel)) {
                                    Text("VERDADEIRO", color = if (tfSelection == true) Color.White else text, fontSize = 11.sp)
                                }
                                Button(onClick = { if (!tfChecked) tfSelection = false }, modifier = Modifier.weight(1f), enabled = !tfChecked, colors = ButtonDefaults.buttonColors(containerColor = if (tfSelection == false) accent else panel)) {
                                    Text("FALSO", color = if (tfSelection == false) Color.White else text, fontSize = 11.sp)
                                }
                            }
                            if (tfChecked) {
                                val correct = tfSelection == item.second
                                Text(if (correct) "Você acertou!" else "Resposta incorreta. Tente novamente.", color = if (correct) green else red, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(item.third, color = muted, fontSize = 12.sp, lineHeight = 18.sp)
                            }
                            Button(
                                onClick = {
                                    if (!tfChecked) tfChecked = true
                                    else if (tfSelection == item.second) {
                                        if (tfIndex == part.trueFalse.lastIndex) {
                                            tfPassed.value = tfPassed.value + partKey
                                            saveProgress()
                                        } else {
                                            tfIndex++
                                            tfSelection = null
                                            tfChecked = false
                                        }
                                    } else {
                                        tfSelection = null
                                        tfChecked = false
                                    }
                                },
                                enabled = if (tfChecked) true else tfSelection != null,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = accent)
                            ) {
                                Text(if (!tfChecked) "CONFERIR RESPOSTA" else if (tfSelection == item.second) {
                                    if (tfIndex == part.trueFalse.lastIndex) "FINALIZAR ATIVIDADE" else "PRÓXIMA AFIRMAÇÃO"
                                } else "TENTAR NOVAMENTE", color = Color.White)
                            }
                        }
                    }
                }
                if (partDone) {
                    ModuleSixStatus("Parte concluída", "Você concluiu a explicação, o quiz e o verdadeiro ou falso. A próxima programação está liberada.", green, panel, text, muted)
                } else {
                    Text("Conclua o quiz e o verdadeiro ou falso para liberar a próxima programação.", color = muted, fontSize = 12.sp, lineHeight = 18.sp)
                }
            }
            Spacer(Modifier.height(18.dp))
        }

        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = { if (partIndex > 0) partIndex-- else onBack() }, enabled = true) {
                Text("PARTE ANTERIOR", color = accent)
            }
            if (partIndex < 6) {
                TextButton(
                    onClick = {
                        if (partDone) {
                            partIndex++
                            saveProgress()
                            if (partIndex == 6) {
                                onCompleted()
                                prefs.edit().putInt("module6_part", 6).apply()
                            }
                        }
                    },
                    enabled = partDone
                ) {
                    Text(if (partIndex == 5) "CONCLUIR MÓDULO" else "PRÓXIMA PARTE", color = if (partDone) accent else muted)
                }
            } else {
                TextButton(onClick = onGoToChallenges) { Text("IR PARA DESAFIOS", color = accent, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
private fun ModuleSixCodeImage(partIndex: Int, isDark: Boolean) {
    val codeImages = listOf(
        R.drawable.challenge_giro_direita,
        R.drawable.challenge_giro_esquerda,
        R.drawable.challenge_corrigir_trajetoria,
        R.drawable.challenge_medicao_deslocamento,
        R.drawable.challenge_alinhar_cor,
        R.drawable.challenge_seguir_linha_kp
    )
    val imageBackground = if (isDark) Color(0xFF101827) else Color.White

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = imageBackground),
        shape = RoundedCornerShape(16.dp)
    ) {
        Image(
            painter = androidx.compose.ui.res.painterResource(id = codeImages[partIndex.coerceIn(0, codeImages.lastIndex)]),
            contentDescription = "Código da programação ${partIndex + 1}",
            modifier = Modifier.fillMaxWidth().padding(12.dp).heightIn(max = 620.dp),
            contentScale = ContentScale.Fit
        )
    }
}
@Composable
private fun LessonSixLabel(label: String, color: Color) {
    Text(label, color = color, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.1.sp)
}

@Composable
private fun ModuleSixInfoCard(title: String, body: String, panel: Color, text: Color, muted: Color, accent: Color) {
    Card(colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, color = accent, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
            Text(body, color = text, fontSize = 13.sp, lineHeight = 20.sp)
        }
    }
}

@Composable
private fun ModuleSixStatus(title: String, body: String, accent: Color, panel: Color, text: Color, muted: Color) {
    Card(colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, color = accent, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
            Text(body, color = muted, fontSize = 12.sp, lineHeight = 18.sp)
        }
    }
}
