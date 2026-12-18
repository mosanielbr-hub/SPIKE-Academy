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
const field = (name, value, min = -100, max = 100, precision = 1) =>
  new ScratchBlocks.FieldNumber(value, min, max, precision);
const dropdown = (items) => new ScratchBlocks.FieldDropdown(items);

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

define('spike_number', function () {
  this.appendDummyInput().appendField(field('NUMBER', 10, -999999, 999999), 'NUMBER');
  this.setOutput(true, 'Number');
  this.setColour('#159B58');
});

const scratchBlockColors = {
  motion: { colourPrimary: '#4C97FF', colourSecondary: '#4280D7', colourTertiary: '#3373CC', colourQuaternary: '#3373CC' },
  looks: { colourPrimary: '#9966FF', colourSecondary: '#855CD6', colourTertiary: '#774DCB', colourQuaternary: '#774DCB' },
  sounds: { colourPrimary: '#CF63CF', colourSecondary: '#C94FC9', colourTertiary: '#BD42BD', colourQuaternary: '#BD42BD' },
  control: { colourPrimary: '#FFAB19', colourSecondary: '#EC9C13', colourTertiary: '#CF8B17', colourQuaternary: '#CF8B17' },
  event: { colourPrimary: '#FFBF00', colourSecondary: '#E6AC00', colourTertiary: '#CC9900', colourQuaternary: '#CC9900' },
  sensing: { colourPrimary: '#5CB1D6', colourSecondary: '#47A8D1', colourTertiary: '#2E8EB8', colourQuaternary: '#2E8EB8' },
  pen: { colourPrimary: '#0FBD8C', colourSecondary: '#0DA57A', colourTertiary: '#0B8E69', colourQuaternary: '#0B8E69' },
  operators: { colourPrimary: '#59C059', colourSecondary: '#46B946', colourTertiary: '#389438', colourQuaternary: '#389438' },
  data: { colourPrimary: '#FF8C1A', colourSecondary: '#FF8000', colourTertiary: '#DB6E00', colourQuaternary: '#DB6E00' },
  data_lists: { colourPrimary: '#FF661A', colourSecondary: '#FF5500', colourTertiary: '#E64D00', colourQuaternary: '#E64D00' },
  more: { colourPrimary: '#FF6680', colourSecondary: '#FF4D6A', colourTertiary: '#FF3355', colourQuaternary: '#FF3355' },
  text: '#FFFFFF',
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
workspace.registerToolboxCategoryCallback(
  'VARIABLE',
  ScratchBlocks.ScratchVariables.getVariablesCategory
);
window.getSpikeBlockCount = () => workspace.getAllBlocks(false).length;
window.clearSpikeWorkspace = () => workspace.clear();
window.validateSpikeLessonProgram = () => {
  const expected = [
    'event_whenflagclicked',
    'spike_motor_speed',
    'spike_motor_start',
    'control_wait',
    'spike_motor_stop'
  ];
  const start = workspace.getTopBlocks(true).find(block => block.type === expected[0]);
  if (!start) return false;
  let current = start;
  for (const type of expected) {
    if (!current || current.type !== type) return false;
    current = current.getNextBlock();
  }
  return current === null;
};

workspace.addChangeListener(() => {
  window.parent?.postMessage({ type: 'spike-block-count', count: workspace.getAllBlocks(false).length }, '*');
});

const startBlock = workspace.newBlock('event_whenflagclicked');
startBlock.initSvg();
startBlock.render();
workspace.cleanUp();

// Android WebView can report DOM-ready before the AndroidView has its final
// measured size. Blockly caches the SVG dimensions during inject(), so a
// workspace created at 0x0 stays visually blank until svgResize is called.
let resizeFrame = 0;
function resizeSpikeWorkspace() {
  if (resizeFrame) cancelAnimationFrame(resizeFrame);
  resizeFrame = requestAnimationFrame(() => {
    resizeFrame = 0;
    const rect = workspaceElement.getBoundingClientRect();
    if (rect.width <= 0 || rect.height <= 0) return;
    // Do not set height:100% inline here. #workspace is a flex item whose
    // height is allocated by the parent body; a percentage height on this
    // flex child resolves to 0 in Android WebView in this layout.
    workspaceElement.style.width = '100%';
    workspaceElement.style.removeProperty('height');
    if (typeof ScratchBlocks.svgResize === 'function') {
      ScratchBlocks.svgResize(workspace);
    }
    workspace.cleanUp();
    const svg = workspaceElement.querySelector('.blocklySvg');
    if (svg) {
      svg.style.width = '100%';
      svg.style.height = '100%';
      svg.setAttribute('width', String(Math.round(rect.width)));
      svg.setAttribute('height', String(Math.round(rect.height)));
    }
    console.info('[SPIKE Academy] Workspace dimensionado:', rect.width, 'x', rect.height);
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
  workspaceElement.style.position = 'fixed';
  workspaceElement.style.top = '0';
  workspaceElement.style.left = '0';
  workspaceElement.style.right = 'auto';
  workspaceElement.style.bottom = 'auto';
  workspaceElement.style.width = w + 'px';
  workspaceElement.style.height = h + 'px';
  if (typeof ScratchBlocks.svgResize === 'function') {
    ScratchBlocks.svgResize(workspace);
  }
  workspace.cleanUp();
  console.info('[SPIKE Academy] Viewport nativo aplicado:', w, 'x', h, 'CSS px');
  return true;
};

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
