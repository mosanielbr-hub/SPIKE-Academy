import * as ScratchBlocks from '@scratch/scratch-blocks';
import './style.css';

const B = ScratchBlocks.Blocks;
const define = (type, init) => { B[type] = { init }; };
const field = (name, value, min = -100, max = 100, precision = 1) =>
  new ScratchBlocks.FieldNumber(value, min, max, precision);
const dropdown = (items) => new ScratchBlocks.FieldDropdown(items);
const statement = (label, name = 'SUBSTACK') => {
  this.appendDummyInput().appendField(label);
  this.appendStatementInput(name);
};

define('spike_motor_run', function () {
  this.appendDummyInput().appendField('motor').appendField(dropdown([['A','A'],['B','B'],['C','C'],['D','D'],['E','E'],['F','F']]),'PORT')
    .appendField('executar').appendField(dropdown([['↻','CW'],['↺','CCW']]),'DIR')
    .appendField('por').appendField(field('POWER',50,0,100),'POWER').appendField('%');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#0F9ED5');
});
define('spike_motor_start', function () {
  this.appendDummyInput().appendField('motor').appendField(dropdown([['A','A'],['B','B'],['C','C'],['D','D'],['E','E'],['F','F']]),'PORT').appendField('iniciar motor');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#0F9ED5');
});
define('spike_motor_stop', function () {
  this.appendDummyInput().appendField('motor').appendField(dropdown([['A','A'],['B','B'],['C','C'],['D','D'],['E','E'],['F','F']]),'PORT').appendField('parar motor');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#0F9ED5');
});
define('spike_motor_speed', function () {
  this.appendDummyInput().appendField('motor').appendField(dropdown([['A','A'],['B','B'],['C','C'],['D','D'],['E','E'],['F','F']]),'PORT').appendField('definir velocidade para').appendField(field('SPEED',75,0,100),'SPEED').appendField('%');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#0F9ED5');
});
define('spike_motor_position', function () {
  this.appendDummyInput().appendField('motor').appendField(dropdown([['A','A'],['B','B'],['C','C'],['D','D'],['E','E'],['F','F']]),'PORT').appendField('posição');
  this.setOutput(true,'Number'); this.setColour('#0F9ED5');
});
define('spike_motor_velocity', function () {
  this.appendDummyInput().appendField('motor').appendField(dropdown([['A','A'],['B','B'],['C','C'],['D','D'],['E','E'],['F','F']]),'PORT').appendField('velocidade');
  this.setOutput(true,'Number'); this.setColour('#0F9ED5');
});
define('spike_move', function () {
  this.appendDummyInput().appendField('mover').appendField(dropdown([['↑','FORWARD'],['↓','BACKWARD']]),'DIR').appendField('por').appendField(field('ROTATIONS',10,0,10000),'ROTATIONS').appendField(dropdown([['rotações','ROTATIONS'],['cm','CM'],['segundos','SECONDS']]),'UNIT');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#D94AB8');
});
define('spike_move_start', function () {
  this.appendDummyInput().appendField('iniciar movimento').appendField(dropdown([['↑','FORWARD'],['↓','BACKWARD']]),'DIR');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#D94AB8');
});
define('spike_move_stop', function () {
  this.appendDummyInput().appendField('parar movimento');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#D94AB8');
});
define('spike_move_speed', function () {
  this.appendDummyInput().appendField('definir velocidade de movimento para').appendField(field('SPEED',50,0,100),'SPEED').appendField('%');
  this.setPreviousStatement(true); this.setNextStatement(true); this.setColour('#D94AB8');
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

define('spike_variable', function () {
  this.appendDummyInput().appendField(new ScratchBlocks.FieldTextInput('variável'), 'NAME');
  this.setOutput(true, 'Number'); this.setColour('#F39C35');
});

const toolbox = document.getElementById('toolbox');
const workspace = ScratchBlocks.inject(document.getElementById('workspace'), {
  toolbox,
  media: './media/',
  sounds: false,
  comments: false,
  collapse: false,
  disable: false,
  readOnly: false,
  scrollbars: true,
  trashcan: true,
  zoom: { controls: true, wheel: true, startScale: 0.9, maxScale: 1.7, minScale: 0.45, scaleSpeed: 1.15 },
  colours: { workspace: '#F7F8FA', toolbox: '#FFFFFF', flyout: '#F0F1F4', scrollbar: '#B8BEC8', insertionMarker: '#16A5D5', insertionMarkerOpacity: 0.3, scrollbarOpacity: 0.5, cursor: '#111827' }
});
window.spikeWorkspace = workspace;
window.getSpikeBlockCount = () => workspace.getAllBlocks(false).length;
window.clearSpikeWorkspace = () => workspace.clear();
workspace.addChangeListener(() => {
  window.parent?.postMessage({ type: 'spike-block-count', count: workspace.getAllBlocks(false).length }, '*');
});
workspace.newBlock('event_whenflagclicked').initSvg();
workspace.getAllBlocks(false)[0].render();
workspace.cleanUp();
setTimeout(() => ScratchBlocks.svgResize(workspace), 100);
window.addEventListener('resize', () => ScratchBlocks.svgResize(workspace));
