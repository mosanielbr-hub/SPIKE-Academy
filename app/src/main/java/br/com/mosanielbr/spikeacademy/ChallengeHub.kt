package br.com.mosanielbr.spikeacademy

import android.app.Activity
import android.content.pm.ActivityInfo
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class ChallengeBlockInfo(val block: String, val role: String)
private data class ChallengeQuestion(val prompt: String, val options: List<String>, val answer: Int, val explanation: String)
private data class SpikeChallenge(
    val id: String, val title: String, val source: String, val images: List<Int>,
    val goal: String, val blocks: List<ChallengeBlockInfo>, val hint: String,
    val expected: List<String>, val quiz: List<ChallengeQuestion>
)

private val spikeChallenges = listOf(
    SpikeChallenge("giro_direita", "Girar à direita", "", listOf(R.drawable.challenge_giro_direita),
        "Faça o robô girar aproximadamente 88° para a direita usando a leitura do giroscópio, em vez de depender apenas de um tempo fixo.",
        listOf(ChallengeBlockInfo("quando o programa iniciar", "Dispara a sequência quando o usuário inicia o programa."), ChallengeBlockInfo("definir o ângulo de guinada como 0", "Cria uma referência angular conhecida antes do giro."), ChallengeBlockInfo("repita até que", "Mantém o movimento enquanto o ângulo ainda não atingiu o alvo."), ChallengeBlockInfo("ângulo de guinada", "Fornece a orientação atual medida pelo Hub."), ChallengeBlockInfo("iniciar movimento com velocidades opostas", "Gera rotação no próprio eixo."), ChallengeBlockInfo("parar de mover", "Encerra o giro quando a condição é satisfeita.")),
        "Monte nesta ordem: evento de início, zerar guinada, repetição condicionada ao ângulo, iniciar movimento com velocidades opostas e parar ao final.",
        listOf("event","sen_yaw","ctl_repeat_until","sen_yaw","mov_iniciar","mov_parar"),
        listOf(ChallengeQuestion("Por que zerar a guinada antes do giro?", listOf("Para criar uma referência inicial", "Para aumentar a potência", "Para desligar o giroscópio"),0,"A referência em 0° permite medir apenas o giro desta manobra."),ChallengeQuestion("O que encerra a rotação?",listOf("Um tempo fixo", "A condição angular e o bloco de parada", "A leitura de cor"),1,"A repetição acompanha o ângulo e, ao atingir o alvo, o robô para."))),
    SpikeChallenge("giro_esquerda", "Girar à esquerda", "", listOf(R.drawable.challenge_giro_esquerda),
        "Reproduza o giro para a esquerda, usando o giroscópio como realimentação e o alvo angular positivo do código.",
        listOf(ChallengeBlockInfo("evento de início", "Inicia a programação."),ChallengeBlockInfo("zerar guinada", "Define o ponto de partida da medição."),ChallengeBlockInfo("repetição até o ângulo", "Verifica continuamente se o alvo foi alcançado."),ChallengeBlockInfo("movimento com velocidades opostas", "Faz o robô girar sobre o próprio eixo."),ChallengeBlockInfo("parar de mover", "Finaliza a manobra.")),
        "A estrutura é equivalente ao giro à direita, mas o sentido e o sinal do alvo angular são invertidos.",
        listOf("event","sen_yaw","ctl_repeat_until","sen_yaw","mov_iniciar","mov_parar"),
        listOf(ChallengeQuestion("O que muda em relação ao giro à direita?",listOf("O sensor utilizado", "O sentido e o sinal do alvo", "A necessidade de parar"),1,"O giroscópio continua sendo usado; inverte-se o sentido da rotação e o alvo."),ChallengeQuestion("Por que os motores recebem velocidades opostas?",listOf("Para girar no próprio eixo", "Para andar em linha reta", "Para medir distância"),0,"Um lado avança enquanto o outro recua."))),
    SpikeChallenge("graus_contabilizados", "Medir deslocamento", "", listOf(R.drawable.challenge_medicao_deslocamento),
        "Monte a lógica que usa a posição relativa do motor para contabilizar o giro da roda e controlar o deslocamento.",
        listOf(ChallengeBlockInfo("definir motores de movimento", "Seleciona as portas que movimentam a base."),ChallengeBlockInfo("definir posição relativa", "Zera a referência angular do motor escolhido."),ChallengeBlockInfo("posição relativa do motor", "Lê quantos graus o eixo girou desde a referência."),ChallengeBlockInfo("comparação com o alvo", "Verifica se a rotação necessária foi alcançada."),ChallengeBlockInfo("parar de mover", "Encerra o deslocamento.")),
        "Primeiro selecione os motores e zere a posição relativa. Depois use a leitura de posição numa condição de repetição e finalize parando o movimento.",
        listOf("event","mov_motores","mot_path","ctl_repeat_until","mot_posicao","mov_parar"),
        listOf(ChallengeQuestion("Qual dado é usado para contabilizar o deslocamento?",listOf("Posição angular do motor", "Cor detectada", "Temperatura do Hub"),0,"A posição relativa registra os graus de rotação do eixo."),ChallengeQuestion("Por que zerar a posição relativa?",listOf("Para mudar a cor", "Para iniciar a contagem de um ponto conhecido", "Para desligar o motor"),1,"Assim a contagem representa apenas o movimento atual."))),
    SpikeChallenge("andar_reto_1", "Corrigir trajetória", "", listOf(R.drawable.challenge_corrigir_trajetoria),
        "Reconstrua o controle que mantém o robô em linha reta corrigindo o desvio angular medido pelo giroscópio.",
        listOf(ChallengeBlockInfo("definir motores A e B", "Configura as portas da base."),ChallengeBlockInfo("zerar guinada", "Estabelece a direção desejada como referência."),ChallengeBlockInfo("posição relativa do motor", "Pode limitar o trecho percorrido."),ChallengeBlockInfo("comparar ângulo", "Detecta o desvio em relação à direção inicial."),ChallengeBlockInfo("multiplicar por -1", "Inverte o sinal do erro para corrigir o sentido."),ChallengeBlockInfo("ajustar movimento", "Aplica a correção na velocidade dos lados.")),
        "A ideia central é medir o erro angular, inverter seu sinal quando necessário e aplicar uma correção diferencial entre os motores.",
        listOf("event","mov_motores","sen_yaw","sen_angle","op_mul","mov_iniciar","mov_parar"),
        listOf(ChallengeQuestion("O que representa o erro angular?",listOf("A diferença entre direção atual e referência", "A distância até um obstáculo", "A cor do piso"),0,"O erro mostra quanto o robô desviou da orientação desejada."),ChallengeQuestion("Qual o efeito de multiplicar o erro por -1?",listOf("Inverter o sentido da correção", "Zerar os motores", "Aumentar a leitura do sensor"),0,"A inversão faz a correção atuar no sentido oposto ao desvio."))),
    SpikeChallenge("alinhar_vermelho", "Alinhar pela cor", "", listOf(R.drawable.challenge_alinhar_cor),
        "Monte a lógica que compara as leituras dos sensores de cor e ajusta o movimento para alinhar o robô sobre a faixa vermelha.",
        listOf(ChallengeBlockInfo("definir sensores/variáveis", "Guarda as leituras usadas na comparação."),ChallengeBlockInfo("é a cor?", "Compara a cor lida pelo sensor com vermelho."),ChallengeBlockInfo("se / senão", "Escolhe a correção conforme o sensor detecta a faixa."),ChallengeBlockInfo("iniciar movimento com velocidades diferentes", "Corrige a posição lateral do robô."),ChallengeBlockInfo("parar de mover", "Encerra quando o alinhamento termina.")),
        "A programação usa leituras de dois sensores. Compare ambas com vermelho e crie ramos condicionais para corrigir a direção.",
        listOf("event","sen_color_is","ctl_repeat_until","ctl_if_else","mov_iniciar","mov_parar"),
        listOf(ChallengeQuestion("Qual é a função da comparação de cor?",listOf("Identificar se o sensor está sobre vermelho", "Medir a velocidade", "Zerar o giroscópio"),0,"A condição verifica a cor observada por cada sensor."),ChallengeQuestion("Por que usar velocidades diferentes nos motores?",listOf("Para corrigir o alinhamento", "Para calibrar o RGB", "Para desligar o Hub"),0,"A diferença de velocidade desloca e orienta a base lateralmente."))),
    SpikeChallenge("seguir_linha_kp", "Seguir linha", "", listOf(R.drawable.challenge_seguir_linha_kp, R.drawable.challenge_seguir_linha_dois_sensores),
        "Reconstrua o seguidor de linha proporcional: leitura refletida, cálculo do erro, ganho KP e correção diferencial dos motores.",
        listOf(ChallengeBlockInfo("definir velocidade base", "Determina a velocidade de avanço."),ChallengeBlockInfo("definir KP", "Ajusta a intensidade da resposta ao erro."),ChallengeBlockInfo("luz refletida", "Lê a intensidade luminosa medida pelo sensor."),ChallengeBlockInfo("subtração", "Calcula erro entre leitura e referência."),ChallengeBlockInfo("multiplicação por KP", "Converte o erro em correção proporcional."),ChallengeBlockInfo("ajuste dos motores", "Aplica a correção para manter o sensor sobre a linha.")),
        "Calcule erro = referência − leitura (ou a convenção indicada no código), multiplique por KP e use a correção nos dois lados com sinais opostos.",
        listOf("event","var_set","sen_reflected","op_sub","op_mul","mov_iniciar","ctl_forever"),
        listOf(ChallengeQuestion("O que KP controla?",listOf("A intensidade da correção proporcional", "A cor da linha", "A porta USB"),0,"KP multiplica o erro e determina o tamanho da correção."),ChallengeQuestion("O que acontece se KP for muito alto?",listOf("A correção pode ficar agressiva e oscilar", "O sensor deixa de ler", "A bateria aumenta"),0,"Ganho excessivo pode provocar correções bruscas e oscilações."))),
    SpikeChallenge("pid_completo", "Seguir linha com PID completo", "", listOf(R.drawable.challenge_pid_completo),
        "Reconstrua o controlador PID completo para seguir a linha. O programa calcula o erro entre as leituras dos sensores, acumula o erro na integral, calcula a variação do erro pela derivada e combina os três termos com KP, KI e KD para corrigir o movimento.",
        listOf(
            ChallengeBlockInfo("quando o programa iniciar", "Dispara a execução do controlador."),
            ChallengeBlockInfo("definir motores A+B", "Seleciona os motores de movimento do robô."),
            ChallengeBlockInfo("inicializar erro, integral e derivada", "Prepara as variáveis usadas pelo controlador."),
            ChallengeBlockInfo("calcular erro", "Obtém a diferença entre as leituras de luz refletida dos sensores."),
            ChallengeBlockInfo("calcular integral", "Acumula o erro ao longo das iterações para compensar desvios persistentes."),
            ChallengeBlockInfo("calcular derivada", "Calcula a diferença entre o erro atual e o erro anterior, indicando a velocidade da variação."),
            ChallengeBlockInfo("combinar KP, KI e KD", "Soma as parcelas proporcional, integral e derivativa para gerar a correção."),
            ChallengeBlockInfo("iniciar movimento", "Aplica a correção PID aos motores para manter o robô sobre a linha."),
            ChallengeBlockInfo("atualizar erro anterior", "Guarda o erro atual para a próxima iteração da derivada.")
        ),
        "Monte o laço contínuo nesta ordem: leia os sensores, calcule erro = leitura F − leitura D, atualize integral = integral + erro × 0,5, calcule derivada = erro − lastError, gere correção = KP × erro + KI × integral + KD × derivada, aplique a correção ao movimento e atualize lastError = erro.",
        listOf("event","mov_motores","ctl_forever","sen_reflected","op_sub","var_set","op_add","op_mul","var_set","op_sub","op_add","mov_iniciar","var_set"),
        listOf(
            ChallengeQuestion("Qual é a função da parcela integral?", listOf("Acumular erros ao longo do tempo", "Medir diretamente a velocidade do motor", "Substituir a leitura dos sensores"),0,"A integral soma o erro ao longo das iterações e ajuda a corrigir desvios persistentes."),
            ChallengeQuestion("Como a derivada é calculada neste exemplo?", listOf("Erro atual menos erro anterior", "Leitura esquerda mais leitura direita", "KP multiplicado pela integral"),0,"A derivada representa a variação do erro entre duas iterações."),
            ChallengeQuestion("Quais termos formam a saída do PID?", listOf("KP × erro + KI × integral + KD × derivada", "Erro + velocidade + distância", "KP + KI + KD sem os sinais"),0,"A correção combina as parcelas proporcional, integral e derivativa, cada uma ponderada pelo seu ganho.")
        )),
    SpikeChallenge("codigo_sumo_2", "Buscar oponente", "", listOf(R.drawable.challenge_buscar_oponente),
        "Reconstrua a busca do oponente com movimento em curva e leitura do sensor ultrassônico até detectar um alvo próximo.",
        listOf(ChallengeBlockInfo("definir motores", "Configura a base."),ChallengeBlockInfo("variáveis velocidade e ratio", "Controlam a intensidade e a proporção do giro."),ChallengeBlockInfo("iniciar movimento", "Faz o robô varrer a arena."),ChallengeBlockInfo("distância ultrassônica", "Mede a distância até o oponente."),ChallengeBlockInfo("menor que 15 cm", "Define o limiar de detecção."),ChallengeBlockInfo("parar de mover", "Interrompe a busca ao encontrar o oponente.")),
        "Use variáveis para velocidade e ratio, movimente em curva e mantenha a busca até a distância do ultrassônico ficar abaixo de 15 cm.",
        listOf("event","mov_motores","var_set","var_set","mov_iniciar","ctl_repeat_until","sen_distance_is","mov_parar"),
        listOf(ChallengeQuestion("O que o ratio altera?",listOf("A proporção entre as rodas durante a curva", "A distância do sensor", "A cor do LED"),0,"O ratio controla o quanto a roda interna reduz a velocidade."),ChallengeQuestion("Qual condição encerra a busca descrita?",listOf("Oponente a menos de 15 cm", "Três linhas detectadas", "Ângulo em 90°"),0,"A leitura ultrassônica abaixo do limiar indica o oponente próximo."))),
    SpikeChallenge("contador_vermelho", "Contar detecções", "", listOf(R.drawable.challenge_contar_deteccoes),
        "Faça o robô contar as detecções de uma cor e finalizar quando atingir três ocorrências.",
        listOf(ChallengeBlockInfo("variável contador", "Armazena quantas vezes a cor foi detectada."),ChallengeBlockInfo("repetição", "Mantém o robô procurando a cor."),ChallengeBlockInfo("sensor é a cor?", "Detecta a ocorrência desejada."),ChallengeBlockInfo("adicionar 1", "Incrementa o contador a cada detecção válida."),ChallengeBlockInfo("contador = 3", "Verifica se o limite foi alcançado."),ChallengeBlockInfo("parar", "Finaliza a execução.")),
        "Inicialize o contador em zero, procure a cor em um laço e incremente apenas quando a condição de cor for verdadeira. Pare ao chegar a três.",
        listOf("event","var_set","ctl_repeat_until","sen_color_is","var_change","op_eq","mov_parar"),
        listOf(ChallengeQuestion("Quando o contador deve aumentar?",listOf("Quando a cor desejada for detectada", "A cada milissegundo", "Quando o motor parar"),0,"O incremento deve ocorrer somente após uma detecção válida."),ChallengeQuestion("Qual valor encerra a contagem do exemplo?",listOf("1", "2", "3"),2,"O material descreve a parada após três detecções."))),
    SpikeChallenge("andar_reto_angulo", "Andar reto com ângulo", "", listOf(R.drawable.challenge_reto_angulo),
        "Reproduza a função que alterna a correção de movimento usando o sinal do ângulo do giroscópio, mantendo a orientação próxima da referência.",
        listOf(ChallengeBlockInfo("definir função", "Agrupa a lógica para reutilização."),ChallengeBlockInfo("definir velocidade", "Configura a velocidade de avanço."),ChallengeBlockInfo("ângulo de guinada", "Lê o desvio angular atual."),ChallengeBlockInfo("multiplicar por -1", "Inverte o sinal para alternar a correção."),ChallengeBlockInfo("iniciar movimento", "Aplica a correção aos motores.")),
        "O material pede zerar a guinada antes de chamar a função. A lógica alterna o sinal do ângulo entre valores positivos e negativos.",
        listOf("custom_function","mov_velocidade","sen_angle","op_mul","mov_iniciar"),
        listOf(ChallengeQuestion("O que deve ser feito antes de usar esse método?",listOf("Zerar a guinada", "Desligar os motores", "Calibrar o ultrassônico"),0,"A referência angular precisa começar em zero."),ChallengeQuestion("Qual o papel da multiplicação por -1?",listOf("Alternar o sinal da correção", "Somar rotações", "Ler a cor"),0,"Ela inverte o sinal do ângulo para alternar a correção."))),
    SpikeChallenge("andar_reto_angulo_segundos", "Andar reto por tempo", "", listOf(R.drawable.challenge_reto_tempo),
        "Monte a função que mantém o deslocamento corrigido pelo ângulo durante uma duração determinada.",
        listOf(ChallengeBlockInfo("definir função", "Cria um procedimento reutilizável."),ChallengeBlockInfo("definir duração", "Determina por quanto tempo o robô deve se deslocar."),ChallengeBlockInfo("redefinir temporizador", "Inicia a medição do tempo da tarefa."),ChallengeBlockInfo("ângulo de guinada", "Fornece o erro angular durante o movimento."),ChallengeBlockInfo("correção e movimento", "Ajusta a trajetória enquanto o tempo não termina."),ChallengeBlockInfo("parar", "Encerra a movimentação.")),
        "Combine temporizador, leitura angular e correção dentro de uma repetição condicionada ao tempo.",
        listOf("custom_function","sen_timer_reset","ctl_repeat_until","sen_angle","op_mul","mov_iniciar","mov_parar"),
        listOf(ChallengeQuestion("Para que serve o temporizador?",listOf("Limitar a duração do movimento", "Medir a cor", "Contar graus do motor"),0,"O temporizador define quando a função deve terminar."),ChallengeQuestion("O que deve ocorrer enquanto o tempo não terminou?",listOf("Ler o ângulo e corrigir o movimento", "Ignorar o giroscópio", "Parar imediatamente"),0,"A correção angular continua ativa durante o intervalo."))),
    SpikeChallenge("curvar_com_angulo", "Curvar com ângulo", "", listOf(R.drawable.challenge_curvar_angulo),
        "Reconstrua a função de curva que mantém os motores girando até o giroscópio alcançar o ângulo desejado.",
        listOf(ChallengeBlockInfo("definir função e parâmetros", "Recebe o ângulo-alvo e a velocidade."),ChallengeBlockInfo("definir velocidade", "Configura a intensidade do giro."),ChallengeBlockInfo("ângulo de guinada", "Mede o quanto o robô já girou."),ChallengeBlockInfo("comparar com alvo", "Verifica se o ângulo solicitado foi alcançado."),ChallengeBlockInfo("movimentar motores", "Executa a curva no sentido escolhido."),ChallengeBlockInfo("parar", "Finaliza a curva.")),
        "A condição de repetição deve comparar o ângulo atual com o alvo recebido pela função. Ao alcançar o alvo, pare os motores.",
        listOf("custom_function","mov_velocidade","sen_yaw","ctl_repeat_until","sen_angle","mov_iniciar","mov_parar"),
        listOf(ChallengeQuestion("Qual é a referência usada para encerrar a curva?",listOf("Ângulo-alvo do giroscópio", "Cor vermelha", "Tempo de 1 segundo fixo"),0,"A função acompanha o ângulo até atingir o valor solicitado."),ChallengeQuestion("Por que transformar a curva em função?",listOf("Reutilizar a lógica com diferentes parâmetros", "Eliminar o sensor", "Aumentar o tamanho do código"),0,"A função permite chamar a mesma lógica com outros ângulos e velocidades."))),
    SpikeChallenge("pid_dinamico", "Velocidade adaptativa", "", listOf(R.drawable.challenge_pid_dinamico),
        "Monte a lógica que reduz a velocidade disponível conforme a intensidade da correção PID, usando a variável KM como fator de frenagem.",
        listOf(ChallengeBlockInfo("velocidade máxima", "Define o limite superior de velocidade."),ChallengeBlockInfo("valor absoluto da correção", "Considera a magnitude do ajuste sem depender do sinal."),ChallengeBlockInfo("multiplicar por KM", "Controla quanto a correção reduz a velocidade."),ChallengeBlockInfo("subtração", "Calcula velocidade máxima menos a parcela de frenagem."),ChallengeBlockInfo("definir velocidade", "Aplica a velocidade dinâmica calculada."),ChallengeBlockInfo("iniciar movimento", "Executa o deslocamento com o ajuste.")),
        "Calcule velocidade dinâmica = velocidade máxima − (|correção PID| × KM). A variável KM determina a intensidade da redução.",
        listOf("event","var_set","op_abs","op_mul","op_sub","mov_velocidade","mov_iniciar"),
        listOf(ChallengeQuestion("Por que usar valor absoluto da correção?",listOf("Para medir a intensidade sem considerar o sinal", "Para inverter o sensor", "Para zerar o PID"),0,"A magnitude da correção determina a redução, independentemente do lado."),ChallengeQuestion("O que KM controla?",listOf("A força da frenagem dinâmica", "A cor detectada", "O ângulo inicial"),0,"KM define quanto a correção reduz a velocidade.")))
)

@Composable
fun ChallengeHubScreen(isDark: Boolean, onOpenChallenge: (String) -> Unit, modifier: Modifier = Modifier) {
    val bg = if (isDark) Color(0xFF101827) else Color.White
    val text = if (isDark) Color.White else Color(0xFF172B45)
    val muted = if (isDark) Color(0xFFAAB8CC) else Color(0xFF65758B)
    val panel = if (isDark) Color(0xFF192438) else Color(0xFFF1F7FB)
    val accent = if (isDark) Color(0xFF42D7E8) else Color(0xFF159CC7)
    Column(modifier.fillMaxSize().background(bg).verticalScroll(rememberScrollState()).padding(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 96.dp)) {
        Text("SPIKE ACADEMY", color = accent, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(12.dp))
        Text("Desafios de programação", color = text, fontSize = 26.sp, fontWeight = FontWeight.Black)
        Text("Reconstrua códigos reais, consulte as dicas e teste seu entendimento.", color = muted, fontSize = 14.sp, lineHeight = 20.sp)
        Spacer(Modifier.height(18.dp))
        Text("${spikeChallenges.size} ATIVIDADES", color = accent, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(10.dp))
        spikeChallenges.forEachIndexed { index, challenge ->
            Card(Modifier.fillMaxWidth().padding(bottom = 9.dp).clickable { onOpenChallenge(challenge.id) }, colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(16.dp)) {
                Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = accent.copy(alpha = .15f), shape = RoundedCornerShape(12.dp)) { Text("%02d".format(index + 1), Modifier.padding(horizontal = 12.dp, vertical = 10.dp), color = accent, fontWeight = FontWeight.Black) }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(challenge.title, color = text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("→", color = accent, fontSize = 20.sp)
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
fun ChallengeActivityScreen(challengeId: String, isDark: Boolean, onBack: () -> Unit) {
    val challenge = spikeChallenges.firstOrNull { it.id == challengeId } ?: run { onBack(); return }
    val bg = if (isDark) Color(0xFF101827) else Color.White
    val panel = if (isDark) Color(0xFF192438) else Color(0xFFF1F7FB)
    val text = if (isDark) Color.White else Color(0xFF172B45)
    val muted = if (isDark) Color(0xFFAAB8CC) else Color(0xFF526174)
    val accent = if (isDark) Color(0xFF42D7E8) else Color(0xFF159CC7)
    val activity = LocalContext.current as? Activity
    var showHint by remember(challengeId) { mutableStateOf(false) }
    var editorOpen by remember(challengeId) { mutableStateOf(false) }
    var quizOpen by remember(challengeId) { mutableStateOf(false) }
    var verified by remember(challengeId) { mutableStateOf(false) }
    var quizIndex by remember(challengeId) { mutableIntStateOf(0) }
    var selected by remember(challengeId) { mutableIntStateOf(-1) }
    var quizChecked by remember(challengeId) { mutableStateOf(false) }
    var quizFinished by remember(challengeId) { mutableStateOf(false) }
    var message by remember(challengeId) { mutableStateOf("") }

    BackHandler(enabled = editorOpen) { editorOpen = false }

    SideEffect {
        activity?.requestedOrientation = if (editorOpen) ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE else ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
    }

    if (editorOpen) {
        SpikeEditorWorkspace(
            isDark = isDark,
            objective = challenge.goal,
            hintText = challenge.hint,
            validationProfile = "challenge",
            onExit = { editorOpen = false },
            onVerify = { correct ->
                if (correct) {
                    verified = true
                    editorOpen = false
                    quizOpen = true
                } else {
                    message = "A programação ainda está incompleta. Revise a estrutura indicada pelo editor."
                }
            }
        )
        return
    }
    Column(Modifier.fillMaxSize().background(bg)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("← VOLTAR AOS DESAFIOS", color = accent, fontWeight = FontWeight.Bold, fontSize = 11.sp) }
            Spacer(Modifier.weight(1f))
            Text("ATIVIDADE", color = muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(challenge.title, color = text, fontSize = 23.sp, fontWeight = FontWeight.Black)
            Text("OBJETIVO", color = accent, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
            Text(challenge.goal, color = text, fontSize = 14.sp, lineHeight = 21.sp)
            Text("PROGRAMAÇÃO ORIGINAL", color = accent, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
            // Transparent code images reveal the active app theme behind them.
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = bg),
                shape = RoundedCornerShape(14.dp)
            ) {
                challenge.images.forEachIndexed { imageIndex, imageRes ->
                    val imageTitle = if (challenge.images.size > 1) {
                        if (imageIndex == 0) "${challenge.title} — 1 sensor" else "${challenge.title} — 2 sensores"
                    } else challenge.title
                    ChallengeCodeImage(imageRes, imageTitle, isDark)
                }
            }
            Text("O QUE CADA BLOCO FAZ", color = accent, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
            challenge.blocks.forEachIndexed { i, item ->
                Card(colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(12.dp)) {
                    Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${i + 1}. ${item.block}", color = accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(item.role, color = text, fontSize = 12.sp, lineHeight = 18.sp)
                    }
                }
            }
            OutlinedButton(onClick = { showHint = !showHint }, modifier = Modifier.fillMaxWidth()) { Text(if (showHint) "OCULTAR DICA" else "VER DICA", color = accent) }
            if (showHint) Card(colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(12.dp)) {
                Text(challenge.hint, Modifier.padding(14.dp), color = text, fontSize = 13.sp, lineHeight = 20.sp)
            }
            if (message.isNotBlank()) Text(message, color = Color(0xFFE34B4B), fontSize = 12.sp)
            if (verified && !quizFinished) Text("Programação correta! Agora responda ao quiz para concluir.", color = Color(0xFF20A66A), fontWeight = FontWeight.Bold)
            if (quizOpen && !quizFinished) {
                val q = challenge.quiz[quizIndex]
                Card(colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("QUIZ · ${quizIndex + 1}/${challenge.quiz.size}", color = accent, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                        Text(q.prompt, color = text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        q.options.forEachIndexed { i, option ->
                            Row(Modifier.fillMaxWidth().clickable(enabled = !quizChecked) { selected = i }, verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected == i, onClick = { if (!quizChecked) selected = i }, enabled = !quizChecked)
                                Text(option, color = text, fontSize = 12.sp)
                            }
                        }
                        if (quizChecked) Text(q.explanation, color = muted, fontSize = 12.sp, lineHeight = 18.sp)
                        Button(onClick = {
                            if (!quizChecked) quizChecked = true
                            else if (selected == q.answer) {
                                if (quizIndex == challenge.quiz.lastIndex) quizFinished = true
                                else { quizIndex++; selected = -1; quizChecked = false }
                            } else { selected = -1; quizChecked = false }
                        }, enabled = if (quizChecked) true else selected >= 0, modifier = Modifier.fillMaxWidth()) {
                            Text(if (!quizChecked) "CONFERIR" else if (selected == q.answer) "PRÓXIMA" else "TENTAR NOVAMENTE")
                        }
                    }
                }
            }
            if (quizFinished) Card(colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("DESAFIO CONCLUÍDO!", color = Color(0xFF20A66A), fontWeight = FontWeight.Black)
                    Text("Você reproduziu a programação e respondeu ao quiz.", color = text, fontSize = 13.sp)
                    Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("VOLTAR AOS DESAFIOS") }
                }
            }
            Spacer(Modifier.height(18.dp))
        }
        if (!quizOpen && !quizFinished) Button(onClick = { editorOpen = true; message = "" }, modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp)) {
            Text("ABRIR ÁREA DE PROGRAMAÇÃO")
        }
    }
}

@Composable
private fun ChallengeCodeImage(imageRes: Int, title: String, isDark: Boolean) {
    val imageBackground = if (isDark) Color(0xFF101827) else Color.White
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(imageBackground)
            .padding(horizontal = 12.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = androidx.compose.ui.res.painterResource(id = imageRes),
            contentDescription = "Programação: $title",
            modifier = Modifier.fillMaxWidth().heightIn(min = 90.dp, max = 620.dp),
            contentScale = ContentScale.Fit
        )
    }
}