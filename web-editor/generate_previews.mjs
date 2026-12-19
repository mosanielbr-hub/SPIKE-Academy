import { chromium } from 'playwright';
import { mkdir, readdir, unlink } from 'node:fs/promises';
import { resolve } from 'node:path';
import { pathToFileURL } from 'node:url';

const root = process.cwd();
const htmlPath = resolve(root, 'dist/index.html');
const outputDir = resolve(root, '../app/src/main/res/drawable-nodpi');
const blockTypes = [
  'spike_motor_run', 'spike_motor_start', 'spike_motor_stop',
  'spike_motor_speed', 'spike_motor_position', 'spike_motor_velocity',
  'spike_motor_go_to', 'spike_move', 'spike_move_start', 'spike_move_stop',
  'spike_move_speed', 'spike_move_steering', 'spike_move_steering_start',
  'spike_move_pair', 'spike_move_rotation_distance',
  'spike_light_on', 'spike_light_off', 'spike_light_brightness',
  'event_whenflagclicked', 'spike_event_color', 'spike_event_force',
  'spike_event_distance', 'spike_event_tilted', 'spike_event_side_up',
  'spike_event_balanced', 'spike_event_button', 'spike_event_timer',
  'spike_event_condition',
  'control_wait', 'control_repeat', 'control_forever', 'control_if',
  'control_if_else', 'control_wait_until', 'control_repeat_until',
  'spike_color_sensor', 'spike_reflection_compare', 'spike_reflected_light',
  'spike_force_pressed', 'spike_force_pressure', 'spike_distance_compare',
  'spike_distance_percent', 'spike_orientation_up', 'spike_balanced',
  'spike_gyro_angle', 'spike_gyro_reset', 'spike_hub_button_pressed',
  'spike_timer', 'spike_timer_reset', 'spike_color_value', 'spike_distance',
  'spike_force', 'spike_tilt',
  'operator_add', 'operator_subtract', 'operator_multiply', 'operator_divide',
  'operator_lt', 'operator_equals', 'operator_gt', 'operator_and',
  'operator_or', 'operator_not', 'spike_number',
  'spike_variable'
];

await mkdir(outputDir, { recursive: true });
// Preserve drawables maintained by the Android app; remove only generated previews.
for (const file of await readdir(outputDir).catch(() => [])) {
  if (/^spike_preview_.*\\.png$/.test(file)) {
    await unlink(resolve(outputDir, file));
  }
}

const browser = await chromium.launch({ headless: true });
try {
  const page = await browser.newPage({
    viewport: { width: 1200, height: 360 },
    deviceScaleFactor: 2,
    reducedMotion: 'reduce'
  });
  page.setDefaultTimeout(15000);

  for (const type of [...new Set(blockTypes)]) {
    const url = pathToFileURL(htmlPath).href + '?preview=' + encodeURIComponent(type);
    await page.goto(url, { waitUntil: 'load' });
    await page.waitForFunction(() =>
      window.spikeEditorReady === true &&
      window.spikePreviewReady === true &&
      document.querySelector('.blocklyBlockCanvas .blocklyDraggable .blocklyPath')
    );

    // A flag de prévia é definida durante a criação do bloco; aguarde também
    // o Blockly concluir o layout SVG antes de medir/capturar.
    await page.evaluate(async () => {
      const workspaceElement = document.getElementById('workspace');
      const workspace = window.spikeWorkspace;
      // No Chromium headless, o Blockly pode injetar o SVG antes de calcular
      // o tamanho do viewport. Atribuir o viewport e executar svgResize
      // explicitamente evita que o SVG permaneça em 0x0.
      workspaceElement.style.position = 'fixed';
      workspaceElement.style.left = '0';
      workspaceElement.style.top = '0';
      workspaceElement.style.width = window.innerWidth + 'px';
      workspaceElement.style.height = window.innerHeight + 'px';
      workspaceElement.style.display = 'block';
      if (typeof window.setSpikeNativeViewport === 'function') {
        window.setSpikeNativeViewport(window.innerWidth, window.innerHeight);
      }
      if (typeof window.spikeBlocksSvgResize === 'function') {
        window.spikeBlocksSvgResize();
      }
      if (typeof window.spikeFitPreview === 'function') window.spikeFitPreview();
      await new Promise(resolve => requestAnimationFrame(() =>
        requestAnimationFrame(resolve)
      ));
    });

    // O <g.blocklyDraggable> do Scratch Blocks pode reportar 0x0 no
    // Chromium headless mesmo contendo um <path> com geometria válida.
    // A forma visível do bloco é o path; use-o para medir e recortar a captura.
    const blockPath = page.locator('.blocklyBlockCanvas .blocklyDraggable .blocklyPath').first();
    await page.waitForFunction(() => {
      const node = document.querySelector('.blocklyBlockCanvas .blocklyDraggable');
      const path = node?.querySelector('.blocklyPath');
      if (!node || !path) return false;
      const rect = path.getBoundingClientRect();
      const svgBox = path.getBBox?.();
      return rect.width > 2 && rect.height > 2 &&
        svgBox && svgBox.width > 2 && svgBox.height > 2;
    }, { timeout: 15000 }).catch(async () => {
      const diagnostics = await page.evaluate(() => {
        const el = document.querySelector('.blocklyBlockCanvas .blocklyDraggable');
        const path = el?.querySelector('.blocklyPath');
        const svg = document.querySelector('#workspace .blocklySvg');
        const rect = element => {
          const r = element?.getBoundingClientRect();
          return r ? { x:r.x, y:r.y, width:r.width, height:r.height } : null;
        };
        const box = element => {
          const b = element?.getBBox?.();
          return b ? { x:b.x, y:b.y, width:b.width, height:b.height } : null;
        };
        const style = element => element ? {
          display:getComputedStyle(element).display,
          visibility:getComputedStyle(element).visibility,
          opacity:getComputedStyle(element).opacity
        } : null;
        const block = window.spikeWorkspace?.getTopBlocks(false)?.[0];
        const sr = svg?.getBoundingClientRect();
        return {
          editorReady: window.spikeEditorReady,
          previewReady: window.spikePreviewReady,
          error: window.spikeEditorError,
          workspace: rect(document.getElementById('workspace')),
          svg: sr ? { x:sr.x, y:sr.y, width:sr.width, height:sr.height,
            attrWidth:svg.getAttribute('width'), attrHeight:svg.getAttribute('height'),
            viewBox:svg.getAttribute('viewBox') } : null,
          group: { rect:rect(el), svgBox:box(el), styles:style(el) },
          path: { rect:rect(path), svgBox:box(path), styles:style(path),
            d:path?.getAttribute('d')?.slice(0,500) || null },
          model: block ? {
            rendered:block.rendered,
            dimensions:block.getHeightWidth?.() || null,
            position:block.getRelativeToSurfaceXY?.() || null
          } : null
        };
      });
      throw new Error('Prévia sem geometria SVG após layout (' + type + '): ' + JSON.stringify(diagnostics));
    });

    const bounds = await blockPath.boundingBox();
    if (!bounds || bounds.width < 2 || bounds.height < 2) {
      throw new Error('Contorno SVG sem dimensões válidas após layout: ' + type);
    }

    // Captura o viewport recortado pela geometria do contorno. Isso inclui
    // textos/campos que são irmãos do path dentro do grupo do bloco.
    const padding = 3;
    const clip = {
      x: Math.max(0, Math.floor(bounds.x - padding)),
      y: Math.max(0, Math.floor(bounds.y - padding)),
      width: Math.ceil(bounds.width + padding * 2),
      height: Math.ceil(bounds.height + padding * 2)
    };
    await page.screenshot({
      path: resolve(outputDir, 'spike_preview_' + type + '.png'),
      clip,
      omitBackground: true,
      animations: 'disabled'
    });
    console.log('Prévia gerada:', type, Math.round(bounds.width), 'x', Math.round(bounds.height));
  }
} finally {
  await browser.close();
}
