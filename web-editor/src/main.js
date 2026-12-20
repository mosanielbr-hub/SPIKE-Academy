import * as ScratchBlocks from '@scratch/scratch-blocks';
import './style.css';

window.spikeEditorReady = false;
window.spikeEditorError = null;

function showStartupError(error) {
  const message = error instanceof Error ? error.stack || error.message : String(error);
  window.spikeEditorError = message;
  window.spikeEditorReady = false;
  const panel = document.getElementById('startup-error');
  if (panel) {
    panel.hidden = false;
    panel.textContent = 'Não foi possível iniciar o editor de blocos.\n\n' + message;
  }
  console.error('[SPIKE Academy] Falha ao iniciar Scratch Blocks:', message);
}

window.addEventListener('error', event => {
  showStartupError(event.error || event.message || 'Erro JavaScript desconhecido');
});
window.addEventListener('unhandledrejection', event => {
  showStartupError(event.reason || 'Falha assíncrona desconhecida');
});

try {
  const locales = ScratchBlocks.ScratchMsgs?.locales || {};
  const locale = Object.prototype.hasOwnProperty.call(locales, 'pt-br') ? 'pt-br' : 'en';
  if (!ScratchBlocks.ScratchMsgs?.setLocale) {
    throw new Error('A API ScratchMsgs não foi exportada pelo pacote @scratch/scratch-blocks.');
  }
  // Scratch Blocks não aplica as mensagens sozinho. O Scratch GUI faz esta chamada antes de criar o workspace.
  ScratchBlocks.ScratchMsgs.setLocale(locale);

const B = ScratchBlocks.Blocks;
const define = (type, init) => { B[type] = { init }; };
// Campos numéricos usam entrada de texto nativa do WebView (teclado Android).
// FieldNumber abre o numpad interno do Scratch Blocks, que em alguns dispositivos
// não recebe toque/teclado corretamente.
const numericValidator = (min = -999999, max = 999999, precision = 3) => (raw) => {
  const normalized = String(raw).replace(',', '.').trim();
  if (!normalized || !/^-?(?:\d+\.?\d*|\.\d+)$/.test(normalized)) return null;
  const number = Number(normalized);
  if (!Number.isFinite(number)) return null;
  const clamped = Math.min(max, Math.max(min, number));
  return String(Number(clamped.toFixed(precision)));
};
const field = (name, value, min = -100, max = 100, precision = 1) =>
  new ScratchBlocks.FieldTextInput(String(value), numericValidator(min, max, precision));
const dropdown = (items) => new ScratchBlocks.FieldDropdown(items);

define('spike_motor_run', function () {
  this.appendDummyInput().appendField('motor').appendField(dropdown([['A','A'],['B','B'],['C','C'],['D','D'],['E','E'],['F','F']]),'PORT')
    .appendField('executar').appendField(dropdown([['↻','CW'],['↺','CCW']]),'DIR').appendField('por');
  this.appendValueInput('ROTATIONS').setCheck(null);
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#159ED5');
});
define('spike_motor_start', function () {
  this.appendDummyInput().appendField('motor').appendField(dropdown([['A','A'],['B','B'],['C','C'],['D','D'],['E','E'],['F','F']]),'PORT')
    .appendField('iniciar motor').appendField(dropdown([['↻','CW'],['↺','CCW']]),'DIR');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#159ED5');
});
define('spike_motor_stop', function () {
  this.appendDummyInput().appendField('motor').appendField(dropdown([['A','A'],['B','B'],['C','C'],['D','D'],['E','E'],['F','F']]),'PORT').appendField('parar motor');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#159ED5');
});
define('spike_motor_speed', function () {
  this.appendDummyInput().appendField('motor').appendField(dropdown([['A','A'],['B','B'],['C','C'],['D','D'],['E','E'],['F','F']]),'PORT').appendField('definir velocidade para');
  this.appendValueInput('SPEED').setCheck(null).appendField('%');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#159ED5');
});
define('spike_motor_position', function () {
  this.appendDummyInput().appendField('motor').appendField(dropdown([['A','A'],['B','B'],['C','C'],['D','D'],['E','E'],['F','F']]),'PORT').appendField('posição');
  this.setOutput(true,'Number'); this.setColour('#159ED5');
});
define('spike_motor_velocity', function () {
  this.appendDummyInput().appendField('motor').appendField(dropdown([['A','A'],['B','B'],['C','C'],['D','D'],['E','E'],['F','F']]),'PORT').appendField('velocidade');
  this.setOutput(true,'Number'); this.setColour('#159ED5');
});
define('spike_move', function () {
  this.appendDummyInput().appendField('mover').appendField(dropdown([['↑','FORWARD'],['↓','BACKWARD']]),'DIR').appendField('por');
  this.appendValueInput('ROTATIONS').setCheck(null).appendField(dropdown([['rotações','ROTATIONS'],['cm','CM'],['segundos','SECONDS']]),'UNIT');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#E94BB5');
});
define('spike_move_start', function () {
  this.appendDummyInput().appendField('iniciar movimento').appendField(dropdown([['↑','FORWARD'],['↓','BACKWARD']]),'DIR');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#E94BB5');
});
define('spike_move_stop', function () {
  this.appendDummyInput().appendField('parar movimento');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#E94BB5');
});
define('spike_move_speed', function () {
  this.appendDummyInput().appendField('definir velocidade de movimento para');
  this.appendValueInput('SPEED').setCheck(null).appendField('%');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#E94BB5');
});
define('spike_light_on', function () {
  this.appendDummyInput().appendField('ligar matriz').appendField(dropdown([['■','ON'],['●','DOT'],['♥','HEART'],['★','STAR']]),'PATTERN').appendField('por').appendField(field('SECONDS',2,0,999),'SECONDS').appendField('segundos');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#9254DE');
});
define('spike_light_off', function () {
  this.appendDummyInput().appendField('desligar pixels');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#9254DE');
});
define('spike_light_brightness', function () {
  this.appendDummyInput().appendField('definir brilho para').appendField(field('BRIGHTNESS',75,0,100),'BRIGHTNESS').appendField('%');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#9254DE');
});
define('spike_color_sensor', function () {
  this.appendDummyInput().appendField('sensor de cor').appendField(dropdown([['A','A'],['B','B'],['C','C'],['D','D'],['E','E'],['F','F']]),'PORT').appendField('é a cor').appendField(dropdown([['🔴','RED'],['🟡','YELLOW'],['🟢','GREEN'],['🔵','BLUE'],['⚫','BLACK'],['⚪','WHITE']]),'COLOR');
  this.setOutput(true,'Boolean'); this.setColour('#32BBD0');
});
define('spike_color_value', function () {
  this.appendDummyInput().appendField('cor do sensor').appendField(dropdown([['A','A'],['B','B'],['C','C'],['D','D'],['E','E'],['F','F']]),'PORT');
  this.setOutput(true,'Number'); this.setColour('#32BBD0');
});
define('spike_distance', function () {
  this.appendDummyInput().appendField('distância do sensor').appendField(dropdown([['A','A'],['B','B'],['C','C'],['D','D'],['E','E'],['F','F']]),'PORT');
  this.setOutput(true,'Number'); this.setColour('#32BBD0');
});
define('spike_force', function () {
  this.appendDummyInput().appendField('força do sensor').appendField(dropdown([['A','A'],['B','B'],['C','C'],['D','D'],['E','E'],['F','F']]),'PORT');
  this.setOutput(true,'Number'); this.setColour('#32BBD0');
});
define('spike_tilt', function () {
  this.appendDummyInput().appendField('sensor de inclinação').appendField(dropdown([['cima','UP'],['baixo','DOWN'],['esquerda','LEFT'],['direita','RIGHT']]),'DIRECTION');
  this.setOutput(true,'Boolean'); this.setColour('#32BBD0');
});


define('spike_motor_go_to', function () {
  this.appendDummyInput().appendField('motor').appendField(dropdown([['A','A'],['B','B'],['C','C'],['D','D'],['E','E'],['F','F']]),'PORT')
    .appendField('ir pelo caminho mais curto para');
  this.appendValueInput('ANGLE').setCheck(null).appendField('°');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#159ED5');
});
define('spike_move_steering', function () {
  this.appendDummyInput().appendField('mover').appendField('direção:');
  this.appendValueInput('STEERING').setCheck(null);
  this.appendDummyInput().appendField('por');
  this.appendValueInput('AMOUNT').setCheck(null)
    .appendField(dropdown([['rotações','ROTATIONS'],['cm','CM'],['segundos','SECONDS']]),'UNIT');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#E94BB5');
});
define('spike_move_steering_start', function () {
  this.appendDummyInput().appendField('iniciar movimento').appendField('direção:');
  this.appendValueInput('STEERING').setCheck(null);
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#E94BB5');
});
define('spike_move_pair', function () {
  this.appendDummyInput().appendField('definir motores de movimento como')
    .appendField(dropdown([['A + B','AB'],['A + C','AC'],['B + C','BC'],['D + E','DE'],['E + F','EF']]),'PORTS');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#E94BB5');
});
define('spike_move_rotation_distance', function () {
  this.appendDummyInput().appendField('definir 1 rotação do motor a');
  this.appendValueInput('DISTANCE').setCheck(null).appendField('cm');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#E94BB5');
});
define('spike_reflection_compare', function () {
  this.appendDummyInput().appendField('sensor').appendField(dropdown([['A','A'],['B','B'],['C','C'],['D','D'],['E','E'],['F','F']]),'PORT')
    .appendField('reflexo').appendField(dropdown([['<','LT'],['=','EQ'],['>','GT']]),'OP')
    .appendField(field('VALUE',50,0,100),'VALUE').appendField('% ?');
  this.setOutput(true,'Boolean'); this.setColour('#32BBD0');
});
define('spike_reflected_light', function () {
  this.appendDummyInput().appendField('sensor').appendField(dropdown([['A','A'],['B','B'],['C','C'],['D','D'],['E','E'],['F','F']]),'PORT').appendField('luz refletida');
  this.setOutput(true,'Number'); this.setColour('#32BBD0');
});
define('spike_force_pressed', function () {
  this.appendDummyInput().appendField('sensor de força').appendField(dropdown([['A','A'],['B','B'],['C','C'],['D','D'],['E','E'],['F','F']]),'PORT').appendField('é pressionado?');
  this.setOutput(true,'Boolean'); this.setColour('#32BBD0');
});
define('spike_force_pressure', function () {
  this.appendDummyInput().appendField('sensor de força').appendField(dropdown([['A','A'],['B','B'],['C','C'],['D','D'],['E','E'],['F','F']]),'PORT').appendField('pressão em').appendField(dropdown([['%','PERCENT'],['N','NEWTONS']]),'UNIT');
  this.setOutput(true,'Number'); this.setColour('#32BBD0');
});
define('spike_distance_compare', function () {
  this.appendDummyInput().appendField('sensor de distância').appendField(dropdown([['A','A'],['B','B'],['C','C'],['D','D'],['E','E'],['F','F']]),'PORT')
    .appendField('é').appendField(dropdown([['mais perto que','LT'],['mais longe que','GT']]),'OP')
    .appendField(field('DISTANCE',15,0,200),'DISTANCE').appendField('cm?');
  this.setOutput(true,'Boolean'); this.setColour('#32BBD0');
});
define('spike_distance_percent', function () {
  this.appendDummyInput().appendField('sensor de distância').appendField(dropdown([['A','A'],['B','B'],['C','C'],['D','D'],['E','E'],['F','F']]),'PORT').appendField('distância em').appendField(dropdown([['%','PERCENT'],['cm','CM']]),'UNIT');
  this.setOutput(true,'Number'); this.setColour('#32BBD0');
});
define('spike_orientation_up', function () {
  this.appendDummyInput().appendField(dropdown([['parte da frente','FRONT'],['parte de trás','BACK'],['lado esquerdo','LEFT'],['lado direito','RIGHT']]),'SIDE').appendField('está para cima?');
  this.setOutput(true,'Boolean'); this.setColour('#32BBD0');
});
define('spike_balanced', function () {
  this.appendDummyInput().appendField('hub está').appendField(dropdown([['balanceado','BALANCED'],['inclinado','TILTED']]),'STATE').appendField('?');
  this.setOutput(true,'Boolean'); this.setColour('#32BBD0');
});
define('spike_gyro_angle', function () {
  this.appendDummyInput().appendField('sensor de movimento').appendField(dropdown([['arfagem','PITCH'],['rolagem','ROLL'],['guinada','YAW']]),'AXIS').appendField('ângulo');
  this.setOutput(true,'Number'); this.setColour('#32BBD0');
});
define('spike_gyro_reset', function () {
  this.appendDummyInput().appendField('definir o ângulo de guinada como').appendField(field('ANGLE',0,-360,360),'ANGLE');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#32BBD0');
});
define('spike_hub_button_pressed', function () {
  this.appendDummyInput().appendField('botão').appendField(dropdown([['esquerda','LEFT'],['direita','RIGHT'],['centro','CENTER']]),'BUTTON').appendField('é pressionado?');
  this.setOutput(true,'Boolean'); this.setColour('#32BBD0');
});
define('spike_timer', function () {
  this.appendDummyInput().appendField('temporizador');
  this.setOutput(true,'Number'); this.setColour('#32BBD0');
});
define('spike_timer_reset', function () {
  this.appendDummyInput().appendField('redefinir temporizador');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#32BBD0');
});

const eventPort = () => dropdown([['A','A'],['B','B'],['C','C'],['D','D'],['E','E'],['F','F']]);
const eventHat = function () {
  this.setInputsInline(true);
  this.setNextStatement(true, null);
  this.setColour('#F2C500');
  this.hat = 'cap';
  const originalSetStyle = this.setStyle.bind(this);
  this.setStyle = function (styleName) {
    originalSetStyle(styleName);
    this.hat = 'cap';
  };
};
define('spike_event_color', function () {
  this.appendDummyInput().appendField(eventPort(),'PORT').appendField('quando a cor é')
    .appendField(dropdown([['vermelho','RED'],['amarelo','YELLOW'],['verde','GREEN'],['azul','BLUE'],['preto','BLACK'],['branco','WHITE']]),'COLOR');
  eventHat.call(this);
});
define('spike_event_force', function () {
  this.appendDummyInput().appendField(eventPort(),'PORT').appendField('quando pressionado'); eventHat.call(this);
});
define('spike_event_distance', function () {
  this.appendDummyInput().appendField(eventPort(),'PORT').appendField('quando mais perto que');
  this.appendValueInput('DISTANCE').setCheck(null); eventHat.call(this);
});
define('spike_event_tilted', function () {
  this.appendDummyInput().appendField('quando').appendField(dropdown([['inclinado','TILTED'],['não inclinado','LEVEL']]),'STATE'); eventHat.call(this);
});
define('spike_event_side_up', function () {
  this.appendDummyInput().appendField('quando').appendField(dropdown([['parte da frente','FRONT'],['parte de trás','BACK'],['lado esquerdo','LEFT'],['lado direito','RIGHT']]),'SIDE').appendField('está para cima'); eventHat.call(this);
});
define('spike_event_balanced', function () {
  this.appendDummyInput().appendField('quando').appendField(dropdown([['balanceado','BALANCED'],['inclinado','TILTED']]),'STATE'); eventHat.call(this);
});
define('spike_event_button', function () {
  this.appendDummyInput().appendField('quando').appendField(dropdown([['esquerda','LEFT'],['direita','RIGHT'],['centro','CENTER']]),'BUTTON').appendField('botão pressionado'); eventHat.call(this);
});
define('spike_event_timer', function () {
  this.appendDummyInput().appendField('quando temporizador >');
  this.appendValueInput('SECONDS').setCheck(null); eventHat.call(this);
});
define('spike_event_condition', function () {
  this.appendDummyInput().appendField('quando');
  this.appendValueInput('CONDITION').setCheck('Boolean'); eventHat.call(this);
});

define('spike_variable', function () {
  this.appendDummyInput().appendField(new ScratchBlocks.FieldTextInput('variável'), 'NAME');
  this.setOutput(true, 'Number'); this.setColour('#F39C35');
});

define('spike_number', function () {
  this.appendDummyInput().appendField(field('NUMBER', 10, -999999, 999999), 'NUMBER');
  this.setOutput(true, 'Number');
  this.setColour('#00A651');
});

// Blocos numéricos nativos usados pelos blocos padrão do Scratch também precisam
// aceitar digitação pelo teclado Android, não apenas o numpad interno.
define('math_number', function () {
  this.appendDummyInput().appendField(
    new ScratchBlocks.FieldTextInput('1', numericValidator(-999999, 999999, 3)), 'NUM'
  );
  this.setOutput(true, 'Number');
  this.setColour('#00A651');
});
define('math_integer', function () {
  this.appendDummyInput().appendField(
    new ScratchBlocks.FieldTextInput('10', numericValidator(0, 999999, 0)), 'NUM'
  );
  this.setOutput(true, 'Number');
  this.setColour('#00A651');
});

// O bloco padrão control_wait usa um encaixe de valor que pode aparecer vazio
// no flyout. Aqui o tempo é um campo numérico direto, editável por toque.
define('control_wait', function () {
  this.appendDummyInput()
    .appendField('esperar')
    .appendField(field('DURATION', 1, 0, 999), 'DURATION')
    .appendField('s');
  this.setPreviousStatement(true);
  this.setNextStatement(true);
  this.setColour('#FFAB19');
});


define('spike_light_display', function () {
  this.appendDummyInput().appendField('mostrar na matriz').appendField(dropdown([['■','ON'],['●','DOT'],['♥','HEART'],['★','STAR']]),'PATTERN');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#9254DE');
});
define('spike_light_text', function () {
  this.appendDummyInput().appendField('mostrar texto').appendField(new ScratchBlocks.FieldTextInput('Olá'),'TEXT');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#9254DE');
});
define('spike_light_pixel', function () {
  this.appendDummyInput().appendField('definir pixel em')
    .appendField(field('X',1,1,5,0),'X').appendField(',').appendField(field('Y',1,1,5,0),'Y')
    .appendField('a').appendField(field('VALUE',10,0,100),'VALUE');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#9254DE');
});

define('spike_light_orientation', function () {
  this.appendDummyInput().appendField('definir orientação para').appendField(dropdown([['vertical','VERTICAL'],['horizontal','HORIZONTAL']]),'ORIENTATION');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#9254DE');
});
define('spike_operator_between', function () {
  this.appendValueInput('VALUE').setCheck(null);
  this.appendDummyInput().appendField('está entre');
  this.appendValueInput('LOW').setCheck(null);
  this.appendDummyInput().appendField('e');
  this.appendValueInput('HIGH').setCheck(null).appendField('?');
  this.setOutput(true,'Boolean'); this.setColour('#00A651');
});
define('spike_light_rotate', function () {
  this.appendDummyInput().appendField('girar matriz').appendField(dropdown([['90°','90'],['180°','180'],['270°','270']]),'ANGLE');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#9254DE');
});
define('spike_hub_light', function () {
  this.appendDummyInput().appendField('definir luz do botão central como')
    .appendField(dropdown([['vermelho','RED'],['laranja','ORANGE'],['amarelo','YELLOW'],['verde','GREEN'],['azul','BLUE'],['violeta','VIOLET'],['branco','WHITE'],['desligada','OFF']]),'COLOR');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#9254DE');
});
define('spike_port_light', function () {
  this.appendDummyInput().appendField(dropdown([['A','A'],['B','B'],['C','C'],['D','D'],['E','E'],['F','F']]),'PORT')
    .appendField('acender').appendField(dropdown([['○ ○','BOTH'],['○','LEFT'],['●','RIGHT'],['desligar','OFF']]),'STATE');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#9254DE');
});
define('spike_event_receive_message', function () {
  this.appendDummyInput().appendField('quando receber').appendField(new ScratchBlocks.FieldTextInput('mensagem'),'MESSAGE');
  eventHat.call(this);
});
define('spike_event_broadcast', function () {
  this.appendDummyInput().appendField('transmitir').appendField(new ScratchBlocks.FieldTextInput('mensagem'),'MESSAGE');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#FFBF00');
});
define('spike_event_broadcast_wait', function () {
  this.appendDummyInput().appendField('transmitir e esperar').appendField(new ScratchBlocks.FieldTextInput('mensagem'),'MESSAGE');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#FFBF00');
});
define('control_stop_other', function () {
  this.appendDummyInput().appendField('parar outras tarefas').appendField(dropdown([['neste objeto','OTHER'],['todas','ALL']]),'MODE');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#FFAB19');
});
define('control_stop', function () {
  this.appendDummyInput().appendField('parar').appendField(dropdown([['tudo','ALL'],['este script','THIS'],['outros scripts','OTHER']]),'MODE');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#FFAB19');
});
define('operator_random', function () {
  this.appendDummyInput().appendField('número aleatório de').appendField(field('FROM',1,-999999,999999),'FROM').appendField('até').appendField(field('TO',10,-999999,999999),'TO');
  this.setOutput(true,'Number'); this.setColour('#00A651');
});

const scratchBlockColors = {
  motion: { colourPrimary: '#4C97FF', colourSecondary: '#4280D7', colourTertiary: '#3373CC', colourQuaternary: '#3373CC' },
  looks: { colourPrimary: '#9966FF', colourSecondary: '#855CD6', colourTertiary: '#774DCB', colourQuaternary: '#774DCB' },
  sounds: { colourPrimary: '#CF63CF', colourSecondary: '#C94FC9', colourTertiary: '#BD42BD', colourQuaternary: '#BD42BD' },
  control: { colourPrimary: '#FFAB19', colourSecondary: '#EC9C13', colourTertiary: '#CF8B17', colourQuaternary: '#CF8B17' },
  event: { colourPrimary: '#FFBF00', colourSecondary: '#E6AC00', colourTertiary: '#CC9900', colourQuaternary: '#CC9900' },
  sensing: { colourPrimary: '#5CB1D6', colourSecondary: '#47A8D1', colourTertiary: '#2E8EB8', colourQuaternary: '#2E8EB8' },
  pen: { colourPrimary: '#0FBD8C', colourSecondary: '#0DA57A', colourTertiary: '#0B8E69', colourQuaternary: '#0B8E69' },
  operators: { colourPrimary: '#00A651', colourSecondary: '#46B946', colourTertiary: '#389438', colourQuaternary: '#389438' },
  data: { colourPrimary: '#FF8C1A', colourSecondary: '#FF8000', colourTertiary: '#DB6E00', colourQuaternary: '#DB6E00' },
  data_lists: { colourPrimary: '#FF661A', colourSecondary: '#FF5500', colourTertiary: '#E64D00', colourQuaternary: '#E64D00' },
  more: { colourPrimary: '#FF6680', colourSecondary: '#FF4D6A', colourTertiary: '#FF3355', colourQuaternary: '#FF3355' },
  text: '#252B36',
  workspace: '#F7F8FA',
  toolboxHover: '#4C97FF',
  toolboxSelected: '#E9EEF2',
  toolboxText: '#575E75',
  toolbox: '#FFFFFF',
  flyout: '#F0F1F4',
  scrollbar: '#B8BEC8',
  scrollbarHover: '#9AA4B2',
  textField: '#FFFFFF',
  textFieldText: '#575E75',
  insertionMarker: '#16A5D5',
  insertionMarkerOpacity: 0.3,
  dragShadowOpacity: 0.6,
  stackGlow: '#FFF200',
  stackGlowSize: 4,
  stackGlowOpacity: 1,
  replacementGlow: '#FFFFFF',
  replacementGlowSize: 2,
  replacementGlowOpacity: 1,
  colourPickerStroke: '#FFFFFF',
  fieldShadow: 'rgba(255, 255, 255, 0.3)',
  dropDownShadow: 'rgba(0, 0, 0, .3)',
  numPadBackground: '#547AB2',
  numPadBorder: '#435F91',
  numPadActiveBackground: '#435F91',
  numPadText: 'white',
  valueReportBackground: '#FFFFFF',
  valueReportBorder: '#AAAAAA',
  menuHover: 'rgba(0, 0, 0, 0.2)'
};

// Scratch Blocks uses these four-value category palettes to generate a selected/hover block style.
// Passing no Theme causes its renderer to derive selected colors from Blockly's Classic theme,
// which does not define Scratch's colourTertiary and fails during renderer initialization.
const scratchTheme = new ScratchBlocks.Theme('default', scratchBlockColors);

const toolbox = document.getElementById('toolbox');
const workspaceElement = document.getElementById('workspace');
if (!toolbox || !workspaceElement) {
  throw new Error('Elementos #toolbox ou #workspace não encontrados no HTML.');
}

// Falhar antes do inject com a lista exata de tipos inexistentes evita um canvas vazio sem diagnóstico.
const missingBlockTypes = [...toolbox.querySelectorAll('block[type]')]
  .map(element => element.getAttribute('type'))
  .filter(type => type && !ScratchBlocks.Blocks[type]);
if (missingBlockTypes.length) {
  throw new Error('Tipos de bloco não registrados: ' + [...new Set(missingBlockTypes)].join(', '));
}

const workspace = ScratchBlocks.inject(workspaceElement, {
  toolbox,
  theme: scratchTheme,
  scratchTheme: 'classic',
  media: './media/',
  sounds: false,
  comments: false,
  collapse: false,
  disable: false,
  readOnly: false,
  scrollbars: true,
  trashcan: true,
  zoom: { controls: true, wheel: true, startScale: 0.9, maxScale: 1.7, minScale: 0.45, scaleSpeed: 1.15 },
});

window.spikeWorkspace = workspace;

// The Scratch variable category requires an application-provided prompt handler.
ScratchBlocks.ScratchVariables.setPromptHandler((message, defaultValue, callback, title) => {
  const value = window.prompt(title || message, defaultValue || '');
  callback(value == null ? '' : value, [], {});
});

// Provide the host callback required by Scratch's custom procedure flyout.
function openSpikeProcedureEditor(mutation, postEditCallback) {
  const overlay = document.createElement('div');
  overlay.className = 'spike-procedure-overlay';
  overlay.innerHTML = `<section class="spike-procedure-dialog" role="dialog" aria-modal="true" aria-label="Fazer um bloco">
    <header><span>Fazer um bloco</span><button type="button" class="spike-procedure-close" aria-label="Fechar">×</button></header>
    <div class="spike-procedure-preview-wrap">
      <div class="spike-procedure-preview">
        <input class="spike-procedure-name" value="" placeholder="nome do bloco" maxlength="48" aria-label="Nome do bloco">
        <div class="spike-procedure-preview-args"></div>
      </div>
    </div>
    <div class="spike-procedure-options">
      <button type="button" data-kind="string"><b class="spike-procedure-icon-number">●</b><strong>Adicionar uma entrada</strong><span>número ou texto</span></button>
      <button type="button" data-kind="boolean"><b class="spike-procedure-icon-boolean">◆</b><strong>Adicionar uma entrada</strong><span>booleano</span></button>
      <button type="button" data-kind="label"><b class="spike-procedure-icon-label">text</b><strong>Adicionar um rótulo</strong><span>texto</span></button>
    </div>
    <footer><button type="button" data-action="cancel">CANCELAR</button><button type="button" data-action="save">SALVAR</button></footer>
  </section>`;
  document.body.appendChild(overlay);

  // Define o layout crítico diretamente no elemento. Em alguns WebViews Android,
  // o CSS externo do painel pode não ser recalculado corretamente após o teclado
  // redimensionar a viewport; o fundo escurecido aparecia, mas o painel não.
  Object.assign(overlay.style, {
    position: 'fixed',
    inset: '0',
    zIndex: '2147483000',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    padding: '12px',
    boxSizing: 'border-box',
    background: 'rgba(12, 18, 29, .58)',
    visibility: 'visible',
    opacity: '1'
  });
  const dialog = overlay.querySelector('.spike-procedure-dialog');
  Object.assign(dialog.style, {
    position: 'relative',
    zIndex: '1',
    display: 'flex',
    flexDirection: 'column',
    flex: '0 1 920px',
    width: 'min(920px, calc(100vw - 24px))',
    height: 'min(520px, calc(100vh - 24px))',
    minHeight: '360px',
    maxHeight: 'calc(100vh - 24px)',
    overflow: 'hidden',
    boxSizing: 'border-box',
    background: '#FFFFFF',
    color: '#30343B',
    borderRadius: '12px',
    boxShadow: '0 12px 40px rgba(0,0,0,.35)',
    visibility: 'visible',
    opacity: '1'
  });

  const args = [];
  const previewArgs = overlay.querySelector('.spike-procedure-preview-args');
  const nameInput = overlay.querySelector('.spike-procedure-name');
  const close = () => overlay.remove();
  let seq = 0;

  const addArgument = (kind) => {
    const id = 'spike_arg_' + Date.now() + '_' + (++seq);
    const chip = document.createElement('span');
    chip.className = 'spike-procedure-argument-chip' + (kind === 'boolean' ? ' is-boolean' : kind === 'label' ? ' is-label' : '');
    const input = document.createElement('input');
    input.type = 'text';
    input.maxLength = 24;
    input.value = kind === 'label' ? 'texto' : 'entrada';
    input.setAttribute('aria-label', kind === 'label' ? 'Texto do rótulo' : 'Nome da entrada');
    const remove = document.createElement('button');
    remove.type = 'button';
    remove.className = 'spike-procedure-remove-argument';
    remove.textContent = '×';
    remove.setAttribute('aria-label', 'Remover item');
    chip.append(input, remove);
    previewArgs.appendChild(chip);

    const item = { id, kind, input, chip };
    args.push(item);
    remove.addEventListener('click', () => {
      const index = args.indexOf(item);
      if (index >= 0) args.splice(index, 1);
      chip.remove();
    });
    input.focus();
    input.select();
  };

  overlay.querySelectorAll('[data-kind]').forEach(button => {
    button.addEventListener('click', () => addArgument(button.dataset.kind));
  });
  overlay.querySelector('.spike-procedure-close').addEventListener('click', close);
  overlay.querySelector('[data-action="cancel"]').addEventListener('click', close);
  overlay.addEventListener('click', event => {
    if (event.target === overlay) close();
  });
  overlay.querySelector('[data-action="save"]').addEventListener('click', () => {
    const name = nameInput.value.trim();
    if (!name) {
      nameInput.focus();
      return;
    }
    const names = [], ids = [], defaults = [];
    let code = name;
    args.forEach(argument => {
      const value = argument.input.value.trim();
      if (!value) return;
      if (argument.kind === 'label') {
        code += ' ' + value;
      } else {
        code += argument.kind === 'boolean' ? ' %b' : ' %s';
        names.push(value);
        ids.push(argument.id);
        defaults.push(argument.kind === 'boolean' ? 'false' : '');
      }
    });
    mutation.setAttribute('proccode', code);
    mutation.setAttribute('argumentids', JSON.stringify(ids));
    mutation.setAttribute('argumentnames', JSON.stringify(names));
    mutation.setAttribute('argumentdefaults', JSON.stringify(defaults));
    mutation.setAttribute('warp', 'false');
    mutation.querySelectorAll('arg').forEach(node => node.remove());
    args.forEach(argument => {
      if (argument.kind !== 'label' && argument.input.value.trim()) {
        const node = document.createElement('arg');
        node.setAttribute('name', argument.input.value.trim());
        node.setAttribute('type', argument.kind === 'boolean' ? 'boolean' : 'string');
        node.setAttribute('id', argument.id);
        mutation.appendChild(node);
      }
    });
    close();
    // Mantém o fluxo oficial do Scratch para criar a definição e os blocos de chamada.
    postEditCallback(mutation);
    ScratchBlocks.renderManagement.finishQueuedRenders().then(() => {
      const currentToolbox = workspace.getToolbox();
      currentToolbox?.refreshSelection?.();
      currentToolbox?.forceRerender?.();
    }).catch(error => {
      console.error('[SPIKE Academy] Não foi possível atualizar Meus Blocos:', error);
    });
  });

  // Não abrir o teclado automaticamente: em WebViews Android isso pode
  // redimensionar a viewport antes do primeiro frame e ocultar o painel.
  // O usuário toca no campo quando quiser digitar.
}
ScratchBlocks.ScratchProcedures.externalProcedureDefCallback = (mutation, postEditCallback) => openSpikeProcedureEditor(mutation, postEditCallback);
workspace.registerToolboxCategoryCallback('VARIABLE', (targetWorkspace) => {
  const items = ScratchBlocks.ScratchVariables.getVariablesCategory(targetWorkspace);
  return items.filter(item => {
    const type = item.getAttribute?.('type');
    if (['data_showvariable', 'data_hidevariable'].includes(type)) return false;
    if (type?.startsWith('data_') &&
        !['data_variable', 'data_setvariableto', 'data_changevariableby'].includes(type)) return false;
    if (item.tagName?.toLowerCase() === 'button') {
      const label = (item.getAttribute('text') || '').toLocaleLowerCase('pt-BR');
      if (label.includes('lista')) return false;
    }
    return true;
  });
});
// Mantém o fluxo nativo do Scratch Blocks para a categoria de procedimentos.
// A criação é encaminhada pelo próprio ScratchProcedures para o callback externo
// definido acima, que abre o editor personalizado.
workspace.registerToolboxCategoryCallback('PROCEDURE', (targetWorkspace) => {
  return ScratchBlocks.ScratchProcedures.getProceduresCategory(targetWorkspace);
});

// A categoria PROCEDURE é registrada depois do inject(). Reconstrói a toolbox
// após o primeiro layout do WebView, sem depender de eventos de variáveis.
function refreshProcedureCategory() {
  const currentToolbox = workspace.getToolbox();
  currentToolbox?.forceRerender?.();
}
requestAnimationFrame(() => requestAnimationFrame(refreshProcedureCategory));
window.addEventListener('load', () => setTimeout(refreshProcedureCategory, 80), { once: true });

window.setSpikeTheme = (mode) => {
  const dark = mode === 'dark' || mode === true;
  document.body.classList.toggle('spike-dark', dark);
  const colors = {...scratchBlockColors,
    // No tema claro, texto escuro evita letras brancas sobre superfícies claras.
    text: dark ? '#FFFFFF' : '#252B36',
    numPadText: dark ? '#FFFFFF' : '#252B36',
    workspace: dark ? '#171D2A' : '#F7F8FA',
    toolbox: dark ? '#202A3A' : '#FFFFFF',
    toolboxSelected: dark ? '#35445B' : '#E9EEF2',
    toolboxText: dark ? '#E5EAF3' : '#575E75',
    flyout: dark ? '#252F40' : '#F0F1F4',
    scrollbar: dark ? '#59677D' : '#B8BEC8',
    scrollbarHover: dark ? '#7888A0' : '#9AA4B2',
    textField: dark ? '#303B4E' : '#FFFFFF',
    textFieldText: dark ? '#F4F7FC' : '#575E75',
    valueReportBackground: dark ? '#303B4E' : '#FFFFFF',
    valueReportBorder: dark ? '#65748B' : '#AAAAAA',
    menuHover: dark ? 'rgba(255,255,255,0.12)' : 'rgba(0,0,0,0.2)',
    fieldShadow: dark ? 'rgba(0,0,0,0.35)' : 'rgba(255,255,255,0.3)',
    dropDownShadow: dark ? 'rgba(0,0,0,0.55)' : 'rgba(0,0,0,.3)'
  };
  workspace.setTheme(new ScratchBlocks.Theme(dark ? 'spike-dark' : 'spike-light', colors));
  return dark;
};
window.setSpikeTheme(window.matchMedia?.('(prefers-color-scheme: dark)').matches ? 'dark' : 'light');

window.getSpikeBlockCount = () => workspace.getAllBlocks(false).length;
window.clearSpikeWorkspace = () => workspace.clear();
window.validateSpikeLessonProgram = (profile = 'lesson1') => {
  const top = workspace.getTopBlocks(true);
  const chain = (block, expected) => {
    let current = block;
    for (const type of expected) {
      if (!current || current.type !== type) return false;
      current = current.getNextBlock();
    }
    return current === null;
  };
  const directChild = (block, type) => block?.inputList?.some(input => input.connection?.targetBlock()?.type === type) || false;
  // Os blocos numéricos do editor usam campos diferentes conforme a origem:
  // blocos personalizados usam NUMBER; blocos Scratch math_number/math_integer usam NUM.
  const numericValue = block => {
    if (!block) return NaN;
    const raw = block.getFieldValue('NUMBER') ?? block.getFieldValue('NUM');
    return Number(raw);
  };
  const event = top.find(block => block.type === 'event_whenflagclicked');
  const profiles = {
    lesson1: () => {
      const expected = ['event_whenflagclicked','spike_motor_speed','spike_motor_start','control_wait','spike_motor_stop'];
      const start = top.find(block => block.type === expected[0]);
      return chain(start, expected);
    },
    first_mission: () => {
      if (!chain(event, ['event_whenflagclicked','spike_motor_go_to','spike_motor_stop'])) return false;
      const turn = event.getNextBlock();
      const angle = turn.getInputTargetBlock('ANGLE');
      return turn.getFieldValue('PORT') === 'A' && Number(angle?.getFieldValue('NUMBER')) === 180;
    },
    motors: () => {
      if (!chain(event, ['event_whenflagclicked','spike_move_pair','spike_move_steering','spike_move_stop'])) return false;
      const pair = event.getNextBlock();
      const move = pair.getNextBlock();
      const steering = move.getInputTargetBlock('STEERING');
      const amount = move.getInputTargetBlock('AMOUNT');
      return pair.getFieldValue('PORTS') === 'AB' &&
        Number(steering?.getFieldValue('NUMBER')) === 0 &&
        Number(amount?.getFieldValue('NUMBER')) === 2 &&
        move.getFieldValue('UNIT') === 'ROTATIONS';
    },
    sensors: () => {
      // Lição 03 ainda não ensina estruturas condicionais: usa evento do sensor.
      if (!chain(top.find(block => block.type === 'spike_event_color'), ['spike_event_color','spike_move_stop'])) return false;
      const trigger = top.find(block => block.type === 'spike_event_color');
      return trigger.getFieldValue('PORT') === 'A' && trigger.getFieldValue('COLOR') === 'BLACK';
    },
    control: () => {
      if (!chain(event, ['event_whenflagclicked','control_repeat'])) return false;
      const repeat = event.getNextBlock();
      const count = repeat.inputList.map(input => input.connection?.targetBlock())
        .find(child => ['math_integer', 'math_number', 'spike_number'].includes(child?.type));
      const action = repeat.getInputTargetBlock('SUBSTACK');
      return numericValue(count) === 4 &&
        chain(action, ['spike_motor_go_to','spike_motor_stop']) &&
        action.getFieldValue('PORT') === 'A' &&
        numericValue(action.getInputTargetBlock('ANGLE')) === 180;
    },
    challenge: () => {
      const all = workspace.getAllBlocks(false);
      const roots = workspace.getTopBlocks(true);
      const supportedRoots = roots.some(block =>
        ['event_whenflagclicked', 'procedures_definition', 'spike_procedure_definition'].includes(block.type)
      );
      const connected = all.filter(block => block.getParent() || roots.includes(block)).length;
      const hasControl = all.some(block => block.type.startsWith('control_') || block.type.includes('repeat'));
      const hasAction = all.some(block =>
        block.type.startsWith('spike_move_') || block.type.startsWith('spike_motor_') ||
        block.type.includes('movement') || block.type.includes('motor')
      );
      const fail = reason => {
        window.spikeLessonValidationError = reason;
        return false;
      };
      if (!roots.length || !supportedRoots) return fail('Comece com “quando o programa iniciar” ou uma definição de função.');
      if (all.length < 5 || connected < 5) return fail('O programa ainda está incompleto. Conecte os blocos principais da atividade.');
      if (!hasControl) return fail('Inclua a estrutura de repetição ou condição usada pela programação.');
      if (!hasAction) return fail('Inclua pelo menos um bloco de movimento dos motores.');
      window.spikeLessonValidationError = '';
      return true;
    },
    data: () => {
      // Validação da missão de variáveis baseada nos blocos realmente conectados.
      // O diagnóstico fica disponível para depuração no WebView.
      const fail = reason => {
        window.spikeLessonValidationError = reason;
        console.warn('[SPIKE Academy] Lição 05:', reason);
        return false;
      };
      const input = (block, ...names) => {
        for (const name of names) {
          const child = block?.getInputTargetBlock?.(name);
          if (child) return child;
        }
        return null;
      };
      const numberFrom = block => {
        if (!block) return NaN;
        const raw = block.getFieldValue?.('NUMBER') ?? block.getFieldValue?.('NUM') ??
          block.getFieldValue?.('VALUE');
        const parsed = Number(String(raw ?? '').replace(',', '.'));
        return Number.isFinite(parsed) ? parsed : NaN;
      };
      const numericInput = block => {
        const direct = input(block, 'VALUE', 'NUM', 'NUMBER');
        if (direct) return numberFrom(direct);
        for (const item of block?.inputList || []) {
          const child = item.connection?.targetBlock?.();
          if (child && ['math_number', 'math_integer', 'spike_number'].includes(child.type)) {
            return numberFrom(child);
          }
        }
        return NaN;
      };
      const variableFrom = block => {
        const field = block?.getField?.('VARIABLE');
        const variableModel = field?.getVariable?.() || field?.getVariableModel?.();
        const id = block?.getFieldValue?.('VARIABLE');
        const model = variableModel || workspace.getVariableById?.(String(id ?? ''));
        const name = model?.name || model?.getName?.() || field?.getText?.() || id || '';
        return String(name).trim().toLocaleLowerCase('pt-BR');
      };

      if (!event) return fail('Não encontrei o bloco “quando iniciar”.');
      const setValue = event.getNextBlock();
      if (setValue?.type !== 'data_setvariableto') {
        return fail('Depois de “quando iniciar”, conecte “alterar alertas para 0”.');
      }
      const loop = setValue.getNextBlock();
      if (loop?.type !== 'control_forever') {
        return fail('Conecte “para sempre” logo depois da inicialização da variável.');
      }

      const conditional = input(loop, 'SUBSTACK', 'DO');
      if (conditional?.type !== 'control_if' && conditional?.type !== 'control_if_else') {
        return fail('Coloque um bloco “se” dentro de “para sempre”.');
      }

      const compare = input(conditional, 'CONDITION', 'IF0');
      const update = input(conditional, 'SUBSTACK', 'DO');
      if (!compare) return fail('A condição do bloco “se” está vazia.');
      if (!update) return fail('Coloque “adicionar 1 a alertas” dentro do bloco “se”.');

      let sensor = null;
      let threshold = NaN;
      if (compare.type === 'operator_lt') {
        sensor = input(compare, 'OPERAND1');
        threshold = numberFrom(input(compare, 'OPERAND2'));
      } else if (compare.type === 'spike_distance_compare') {
        sensor = compare;
        threshold = Number(String(compare.getFieldValue('DISTANCE') ?? '').replace(',', '.'));
        if (compare.getFieldValue('OP') !== 'LT') {
          return fail('A comparação precisa ser “menor que”.');
        }
      } else {
        return fail('Use o operador “menor que” na condição do sensor.');
      }

      if (compare.type === 'operator_lt') {
        if (sensor?.type !== 'spike_distance') {
          return fail('Conecte a leitura de distância do sensor na primeira entrada do comparador.');
        }
        if (sensor.getFieldValue('PORT') !== 'A') {
          return fail('Selecione a porta A no sensor de distância.');
        }
      } else if (sensor.getFieldValue('PORT') !== 'A') {
        return fail('Selecione a porta A no sensor de distância.');
      }
      if (threshold !== 15) return fail('Configure a comparação para distância menor que 15 cm.');

      if (variableFrom(setValue) !== 'alertas') {
        return fail('A variável inicializada precisa se chamar “alertas”.');
      }
      if (numericInput(setValue) !== 0) {
        return fail('Defina o valor inicial de “alertas” como 0.');
      }
      if (update.type !== 'data_changevariableby') {
        return fail('Use “adicionar 1 a alertas” dentro da condição.');
      }
      if (variableFrom(update) !== 'alertas') {
        return fail('O bloco de adição precisa atualizar a variável “alertas”.');
      }
      if (numericInput(update) !== 1) {
        return fail('Configure o bloco de adição para somar exatamente 1.');
      }

      const stop = update.getNextBlock();
      if (stop?.type !== 'spike_move_stop') {
        return fail('Conecte “parar movimento” logo depois de adicionar 1 a alertas.');
      }

      window.spikeLessonValidationError = '';
      return true;
    }
  };
  return (profiles[profile] || profiles.lesson1)();
};

workspace.addChangeListener((event) => {
  window.parent?.postMessage({ type: 'spike-block-count', count: workspace.getAllBlocks(false).length }, '*');
  const variableEvents = [
    ScratchBlocks.Events.VAR_CREATE,
    ScratchBlocks.Events.VAR_RENAME,
    ScratchBlocks.Events.VAR_DELETE
  ];
  if (variableEvents.includes(event.type)) {
    requestAnimationFrame(() => workspace.getToolbox()?.forceRerender?.());
  }
});

const startBlock = workspace.newBlock('event_whenflagclicked');
startBlock.initSvg();
startBlock.render();

// Modo de prévia: cria um bloco Scratch real, sem toolbox nem controles do editor.
const previewType = new URLSearchParams(window.location.search).get('preview');
let previewBlock = null;
if (previewType) {
  if (!ScratchBlocks.Blocks[previewType]) {
    throw new Error('Bloco de prévia não registrado: ' + previewType);
  }
  // Os blocos data_* precisam de um modelo de variável para exibir
  // corretamente o campo dropdown nas imagens estáticas da biblioteca.
  if (previewType.startsWith('data_')) workspace.createVariable('variavel');
  document.body.classList.add('spike-block-preview');
  workspace.clear();
  previewBlock = workspace.newBlock(previewType);
  previewBlock.initSvg();
  previewBlock.render();
  previewBlock.setMovable(false);
  previewBlock.setDeletable(false);
  const previewStyle = document.createElement('style');
  previewStyle.textContent = `
    html, body { width:100%; height:100%; min-width:0; min-height:0; margin:0; overflow:hidden; background:transparent!important; }
    body { display:block!important; touch-action:none; }
    #toolbox, .blocklyToolboxDiv, .blocklyFlyout, .blocklyTrash, .blocklyZoom,
    .blocklyScrollbarHorizontal, .blocklyScrollbarVertical { display:none!important; }
    #workspace { position:absolute!important; inset:0!important; width:100%!important; height:100%!important; min-width:0!important; min-height:0!important; background:transparent!important; overflow:hidden!important; }
    .blocklySvg { background:transparent!important; overflow:hidden!important; }
    .blocklyMainBackground, .blocklyBlockCanvas, .blocklyBubbleCanvas { pointer-events:none!important; }
    .blocklyBlockCanvas { visibility:visible!important; opacity:1!important; }
  `;
  document.head.appendChild(previewStyle);
  window.spikePreviewReady = true;
}

function fitSpikePreviewBlock() {
  if (!previewBlock || !window.spikePreviewReady) return;
  const rect = workspaceElement.getBoundingClientRect();
  if (rect.width < 2 || rect.height < 2) return;
  const dimensions = previewBlock.getHeightWidth?.();
  if (!dimensions || !dimensions.width || !dimensions.height) return;
  const padding = 5;
  const fitScale = Math.min(
    (rect.width - padding * 2) / dimensions.width,
    (rect.height - padding * 2) / dimensions.height,
    1.0
  );
  if (!Number.isFinite(fitScale) || fitScale <= 0) return;
  workspace.setScale(fitScale);
  const viewWidth = rect.width / fitScale;
  const viewHeight = rect.height / fitScale;
  const x = Math.max(0, (viewWidth - dimensions.width) / 2);
  const y = Math.max(0, (viewHeight - dimensions.height) / 2);
  const current = previewBlock.getRelativeToSurfaceXY();
  previewBlock.moveBy(x - current.x, y - current.y);
  previewBlock.render();
}
// Android WebView can report DOM-ready before the AndroidView has its final
// measured size. Blockly caches the SVG dimensions during inject(), so a
// workspace created at 0x0 stays visually blank until svgResize is called.
let resizeFrame = 0;
let lastWorkspaceSize = '';
function resizeSpikeWorkspace() {
  if (resizeFrame) cancelAnimationFrame(resizeFrame);
  resizeFrame = requestAnimationFrame(() => {
    resizeFrame = 0;
    const rect = workspaceElement.getBoundingClientRect();
    if (rect.width <= 0 || rect.height <= 0) return;
    const sizeKey = Math.round(rect.width) + 'x' + Math.round(rect.height);
    if (sizeKey === lastWorkspaceSize) return;
    lastWorkspaceSize = sizeKey;

    // Let Scratch Blocks update its own SVG and coordinate metrics. Do not
    // rewrite SVG width/height attributes or call cleanUp() on every resize:
    // cleanUp() rearranges top-level blocks and can move them unexpectedly.
    if (typeof ScratchBlocks.svgResize === 'function') {
      ScratchBlocks.svgResize(workspace);
    }
    if (typeof workspace.resize === 'function') workspace.resize();
    if (previewBlock) requestAnimationFrame(fitSpikePreviewBlock);
    console.info('[SPIKE Academy] Workspace redimensionado pelo Blockly:', sizeKey);
  });
}

if (typeof ResizeObserver !== 'undefined') {
  const resizeObserver = new ResizeObserver(resizeSpikeWorkspace);
  resizeObserver.observe(workspaceElement);
}
window.addEventListener('resize', resizeSpikeWorkspace);
window.addEventListener('orientationchange', () => setTimeout(resizeSpikeWorkspace, 150));
window.addEventListener('load', resizeSpikeWorkspace);
setTimeout(resizeSpikeWorkspace, 0);
setTimeout(resizeSpikeWorkspace, 100);
setTimeout(resizeSpikeWorkspace, 500);
setTimeout(resizeSpikeWorkspace, 1200);

// Native Android supplies the measured WebView size. Do not rely on vh/%
// because this embedded WebView has reported a zero CSS viewport height.
window.setSpikeNativeViewport = (width, height) => {
  const w = Number(width);
  const h = Number(height);
  if (!(w > 0 && h > 0)) return false;
  workspaceElement.style.width = w + 'px';
  workspaceElement.style.height = h + 'px';
  resizeSpikeWorkspace();
  console.info('[SPIKE Academy] Viewport nativo aplicado:', w, 'x', h, 'CSS px');
  return true;
};

// Permite ao gerador headless forçar uma nova medição do SVG mesmo quando
// o ResizeObserver já registrou as mesmas dimensões do viewport.
window.spikeBlocksSvgResize = () => {
  lastWorkspaceSize = '';
  resizeSpikeWorkspace();
};
window.spikeFitPreview = fitSpikePreviewBlock;

window.spikeEditorDiagnostics = () => {
  const styles = (element) => element ? {
    display: getComputedStyle(element).display,
    visibility: getComputedStyle(element).visibility,
    opacity: getComputedStyle(element).opacity,
    position: getComputedStyle(element).position
  } : null;
  const rect = workspaceElement.getBoundingClientRect();
  const svg = workspaceElement.querySelector('.blocklySvg');
  const svgRect = svg?.getBoundingClientRect();
  const toolboxDiv = document.querySelector('.blocklyToolbox');
  const toolboxRect = toolboxDiv?.getBoundingClientRect();
  const blockCanvas = workspaceElement.querySelector('.blocklyBlockCanvas');
  const renderedBlockNodes = blockCanvas ? [...blockCanvas.querySelectorAll('.blocklyDraggable')] : [];
  const renderedBlocks = renderedBlockNodes.length;
  const firstBlockNode = renderedBlockNodes[0] || null;
  const firstBlockRect = firstBlockNode?.getBoundingClientRect();
  const firstBlockCenterHit = firstBlockRect && firstBlockRect.width > 0 && firstBlockRect.height > 0
    ? document.elementFromPoint(firstBlockRect.x + firstBlockRect.width / 2, firstBlockRect.y + firstBlockRect.height / 2)
    : null;
  const firstBlock = firstBlockNode ? {
    rect: { x: Math.round(firstBlockRect.x), y: Math.round(firstBlockRect.y), width: Math.round(firstBlockRect.width), height: Math.round(firstBlockRect.height), right: Math.round(firstBlockRect.right), bottom: Math.round(firstBlockRect.bottom) },
    transform: firstBlockNode.getAttribute('transform'),
    styles: styles(firstBlockNode),
    centerHit: firstBlockCenterHit ? { tag: firstBlockCenterHit.tagName, className: String(firstBlockCenterHit.getAttribute('class') || ''), id: firstBlockCenterHit.id || '' } : null,
    pathFill: firstBlockNode.querySelector('.blocklyPath')?.getAttribute('fill') || getComputedStyle(firstBlockNode.querySelector('.blocklyPath') || firstBlockNode).fill,
    pathOpacity: firstBlockNode.querySelector('.blocklyPath')?.getAttribute('fill-opacity') || getComputedStyle(firstBlockNode.querySelector('.blocklyPath') || firstBlockNode).fillOpacity,
    svgMarkup: firstBlockNode.outerHTML.slice(0, 900)
  } : null;
  const firstModelBlock = workspace.getTopBlocks(false)[0] || null;
  const firstModelXY = firstModelBlock?.getRelativeToSurfaceXY?.() || null;
  const blockCanvasTransform = blockCanvas?.getAttribute('transform') || null;
  const flyout = document.querySelector('.blocklyFlyout');
  const flyoutRect = flyout?.getBoundingClientRect();
  return {
    ready: window.spikeEditorReady,
    workspace: { width: Math.round(rect.width), height: Math.round(rect.height), styles: styles(workspaceElement) },
    svg: svg ? {
      width: Math.round(svgRect.width), height: Math.round(svgRect.height),
      attrWidth: svg.getAttribute('width'), attrHeight: svg.getAttribute('height'),
      viewBox: svg.getAttribute('viewBox'), styles: styles(svg)
    } : null,
    toolbox: toolboxDiv ? {
      width: Math.round(toolboxRect.width), height: Math.round(toolboxRect.height),
      styles: styles(toolboxDiv), childCount: toolboxDiv.children.length,
      text: toolboxDiv.innerText?.slice(0,120)
    } : null,
    flyout: flyout ? { width: Math.round(flyoutRect.width), height: Math.round(flyoutRect.height), styles: styles(flyout) } : null,
    blocks: workspace.getAllBlocks(false).length,
    topBlocks: workspace.getTopBlocks(false).length,
    renderedBlocks,
    firstBlock,
    firstModelXY: firstModelXY ? { x: firstModelXY.x, y: firstModelXY.y } : null,
    blockCanvasTransform,
    blockCanvasRect: blockCanvas ? (() => { const r = blockCanvas.getBoundingClientRect(); return { x: Math.round(r.x), y: Math.round(r.y), width: Math.round(r.width), height: Math.round(r.height) }; })() : null,
    workspaceMetrics: workspace.getMetrics ? workspace.getMetrics() : null,
    svgResizeAvailable: typeof ScratchBlocks.svgResize === 'function',
    toolboxApi: workspace.getToolbox ? (() => { const t = workspace.getToolbox(); return t ? { constructor: t.constructor?.name, htmlDiv: !!t.getHtmlDiv?.(), visible: t.isVisible?.() } : null; })() : 'getToolbox API unavailable',
    blockCanvasStyles: styles(blockCanvas),
    viewport: { innerWidth: window.innerWidth, innerHeight: window.innerHeight, visualWidth: window.visualViewport?.width || 0, visualHeight: window.visualViewport?.height || 0, dpr: window.devicePixelRatio },
    workspaceLayout: { offsetWidth: workspaceElement.offsetWidth, offsetHeight: workspaceElement.offsetHeight, clientWidth: workspaceElement.clientWidth, clientHeight: workspaceElement.clientHeight, cssWidth: getComputedStyle(workspaceElement).width, cssHeight: getComputedStyle(workspaceElement).height, top: getComputedStyle(workspaceElement).top, bottom: getComputedStyle(workspaceElement).bottom },
    body: { width: document.body.clientWidth, height: document.body.clientHeight, scrollWidth: document.body.scrollWidth, scrollHeight: document.body.scrollHeight }
  };
};

window.spikeEditorReady = true;
document.body.classList.add('spike-editor-ready');
resizeSpikeWorkspace();
console.info('[SPIKE Academy] Scratch Blocks iniciado. Blocos registrados:', Object.keys(ScratchBlocks.Blocks).length);

} catch (error) {
  showStartupError(error);
}
