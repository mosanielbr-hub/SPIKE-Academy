import { chromium } from 'playwright';
import { mkdir, readdir, unlink } from 'node:fs/promises';
import { resolve } from 'node:path';
import { pathToFileURL } from 'node:url';

const root = process.cwd();
const htmlPath = resolve(root, 'dist/index.html');
const outputDir = resolve(root, '../app/src/main/res/drawable-nodpi');
const blockTypes = [
  'spike_motor_run',
  'spike_motor_go_to',
  'spike_motor_start',
  'spike_motor_stop',
  'spike_motor_speed',
  'spike_motor_position',
  'spike_motor_velocity',
  'spike_move',
  'spike_move_start',
  'spike_move_steering',
  'spike_move_steering_start',
  'spike_move_stop',
  'spike_move_speed',
  'spike_move_pair',
  'spike_move_rotation_distance',
  'spike_light_on',
  'spike_light_display',
  'spike_light_text',
  'spike_light_off',
  'spike_light_brightness',
  'spike_light_pixel',
  'spike_light_rotate',
  'spike_light_orientation',
  'spike_hub_light',
  'spike_port_light',
  'event_whenflagclicked',
  'spike_event_color',
  'spike_event_force',
  'spike_event_distance',
  'spike_event_tilted',
  'spike_event_side_up',
  'spike_event_balanced',
  'spike_event_button',
  'spike_event_timer',
  'spike_event_condition',
  'event_whenbroadcastreceived',
  'event_broadcast',
  'event_broadcastandwait',
  'control_wait',
  'control_repeat',
  'control_forever',
  'control_if',
  'control_if_else',
  'control_wait_until',
  'control_repeat_until',
  'control_stop_other',
  'control_stop',
  'spike_color_sensor',
  'spike_color_value',
  'spike_distance',
  'spike_force',
  'spike_reflection_compare',
  'spike_reflected_light',
  'spike_force_pressed',
  'spike_force_pressure',
  'spike_distance_compare',
  'spike_distance_percent',
  'spike_tilt',
  'spike_orientation_up',
  'spike_balanced',
  'spike_gyro_angle',
  'spike_gyro_reset',
  'spike_hub_button_pressed',
  'spike_timer',
  'spike_timer_reset',
  'operator_random',
  'operator_add',
  'operator_subtract',
  'operator_multiply',
  'operator_divide',
  'operator_lt',
  'operator_equals',
  'operator_gt',
  'operator_and',
  'operator_or',
  'operator_not',
  'spike_operator_between',
  'operator_join',
  'operator_letter_of',
  'operator_length',
  'operator_contains',
  'operator_mod',
  'operator_round',
  'operator_mathop',
  'data_variable',
  'data_setvariableto',
  'data_changevariableby',
  'procedures_definition',
  'procedures_call'
];

await mkdir(outputDir, { recursive: true });
// Preserve drawables maintained by the Android app; remove only generated previews.
for (const file of await readdir(outputDir).catch(() => [])) {
  if (/^spike_preview_.*\.png$/.test(file)) {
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

    // Valida o modelo do bloco e o caminho SVG gerado, mas não usa a caixa
    // do <g.blocklyDraggable>: no Chromium headless esse grupo pode reportar
    // 0x0 mesmo quando o path interno possui geometria e o bloco está renderizado.
    await page.waitForFunction(() => {
      const block = window.spikeWorkspace?.getTopBlocks(false)?.[0];
      const size = block?.getHeightWidth?.();
      const path = block?.getSvgRoot?.()?.querySelector('.blocklyPath');
      return block?.type === new URLSearchParams(window.location.search).get('preview') &&
        block?.rendered === true &&
        size && size.width > 2 && size.height > 2 &&
        path && (path.getAttribute('d') || '').length > 20;
    }, { timeout: 15000 }).catch(async () => {
      const diagnostics = await page.evaluate(() => {
        const block = window.spikeWorkspace?.getTopBlocks(false)?.[0];
        const node = block?.getSvgRoot?.() || null;
        const path = node?.querySelector('.blocklyPath');
        const rect = element => {
          const r = element?.getBoundingClientRect();
          return r ? { x:r.x, y:r.y, width:r.width, height:r.height } : null;
        };
        const box = element => {
          const b = element?.getBBox?.();
          return b ? { x:b.x, y:b.y, width:b.width, height:b.height } : null;
        };
        return {
          editorReady: window.spikeEditorReady,
          previewReady: window.spikePreviewReady,
          error: window.spikeEditorError,
          workspace: rect(document.getElementById('workspace')),
          svg: rect(document.querySelector('#workspace .blocklySvg')),
          group: { rect:rect(node), svgBox:box(node), connected:!!node?.isConnected },
          path: { rect:rect(path), svgBox:box(path), d:path?.getAttribute('d')?.slice(0,500) || null },
          model: block ? {
            rendered:block.rendered,
            dimensions:block.getHeightWidth?.() || null,
            position:block.getRelativeToSurfaceXY?.() || null
          } : null
        };
      });
      throw new Error('Bloco Scratch não concluiu a renderização (' + type + '): ' + JSON.stringify(diagnostics));
    });

    // Monta uma cópia isolada do SVG usando as dimensões calculadas pelo
    // próprio BlockSvg. O wrapper HTML tem tamanho explícito e evita depender
    // de getBoundingClientRect() no grupo SVG do Blockly.
    const capture = await page.evaluate(expectedType => {
      const block = window.spikeWorkspace.getTopBlocks(false)[0];
      const size = block?.getHeightWidth?.();
      // Capture the SVG root owned by this exact model block. A global
      // querySelector can return a stale/earlier SVG node after workspace.clear(),
      // causing every generated PNG to contain the same first block.
      const source = block?.getSvgRoot?.();
      if (!block || block.type !== expectedType) {
        throw new Error('Tipo de bloco incorreto: esperado ' + expectedType + ', recebido ' + (block?.type || 'nenhum'));
      }
      if (!source || !(size.width > 2 && size.height > 2)) {
        throw new Error('O Blockly não forneceu SVG/geometria válida para a prévia ' + expectedType + '.');
      }

      const padding = 10;
      const width = Math.ceil(size.width + padding * 2);
      const height = Math.ceil(size.height + padding * 2);
      const wrapper = document.createElement('div');
      wrapper.id = 'spike-preview-capture';
      Object.assign(wrapper.style, {
        position: 'fixed',
        left: '0',
        top: '0',
        width: width + 'px',
        height: height + 'px',
        display: 'block',
        padding: '0',
        margin: '0',
        boxSizing: 'border-box',
        overflow: 'hidden',
        background: 'transparent',
        zIndex: '2147483647',
        pointerEvents: 'none'
      });

      const svg = document.createElementNS('http://www.w3.org/2000/svg', 'svg');
      svg.setAttribute('xmlns', 'http://www.w3.org/2000/svg');
      svg.setAttribute('width', String(width));
      svg.setAttribute('height', String(height));
      svg.setAttribute('viewBox', '0 0 ' + width + ' ' + height);
      svg.style.display = 'block';
      svg.style.overflow = 'hidden';

      const clone = source.cloneNode(true);
      // O SVG do Blockly depende de regras CSS externas. Ao exportar apenas
      // o nó clonado, essas regras podem se perder e produzir áreas pretas,
      // campos sem estilo ou contornos cortados. Incorpore os estilos
      // computados de cada nó antes de rasterizar a prévia.
      const originalNodes = [source, ...source.querySelectorAll('*')];
      const clonedNodes = [clone, ...clone.querySelectorAll('*')];
      originalNodes.forEach((original, index) => {
        const computed = getComputedStyle(original);
        const inline = [];
        for (let i = 0; i < computed.length; i++) {
          const property = computed[i];
          inline.push(property + ':' + computed.getPropertyValue(property) +
            (computed.getPropertyPriority(property) ? ' !important' : ''));
        }
        // O nó raiz .blocklyDraggable recebe do workspace uma matriz CSS
        // com a escala/posição do canvas. Essa transformação é apenas de
        // visualização e não pertence ao desenho intrínseco do bloco.
        // Copiá-la para o PNG reduz o bloco a poucos pixels (o bug visível
        // na biblioteca). Mantemos os estilos dos filhos, mas removemos
        // transformações do workspace no nó raiz e aplicamos somente o
        // deslocamento de recorte abaixo.
        if (index === 0) {
          for (const property of ['transform', 'transform-origin', 'transform-box']) {
            const position = inline.findIndex(rule => rule.startsWith(property + ':'));
            if (position >= 0) inline.splice(position, 1);
          }
        }
        clonedNodes[index].setAttribute('style', inline.join(';'));
      });
      clone.style.removeProperty('transform');
      clone.removeAttribute('transform');
      clone.setAttribute('transform', 'translate(' + padding + ',' + padding + ')');
      svg.appendChild(clone);
      wrapper.appendChild(svg);
      document.body.appendChild(wrapper);
      return { type: block.type, width, height, blockWidth:size.width, blockHeight:size.height, svg: svg.outerHTML };
    }, type);

    // Rasteriza somente o SVG isolado do bloco. A página original contém
    // elementos da interface/toolbox (categorias como MOTORS e MOVEMENT);
    // capturar o wrapper na página original pode incluir artefatos externos
    // dependendo do estado do Blockly. Uma página limpa garante que o PNG
    // contenha exclusivamente o bloco e seu fundo transparente.
    await page.setContent(`<!doctype html><html><head><style>
      html, body { margin:0; padding:0; width:${capture.width}px; height:${capture.height}px; overflow:hidden; background:transparent; }
      svg { display:block; }
    </style></head><body>${capture.svg}</body></html>`, { waitUntil: 'load' });

    const captureElement = page.locator('svg');
    const captureBounds = await captureElement.boundingBox();
    if (!captureBounds || captureBounds.width !== capture.width || captureBounds.height !== capture.height) {
      throw new Error('SVG isolado sem dimensões válidas (' + type + '): ' + JSON.stringify({capture, captureBounds}));
    }

    const outputPath = resolve(outputDir, 'spike_preview_' + type + '.png');
    await captureElement.screenshot({
      path: outputPath,
      omitBackground: true,
      animations: 'disabled',
      scale: 'device'
    });
    const { stat } = await import('node:fs/promises');
    const imageInfo = await stat(outputPath);
    if (imageInfo.size < 150) {
      throw new Error('PNG vazio ou inválido para ' + type + ' (' + imageInfo.size + ' bytes).');
    }
    console.log('Prévia gerada:', type, Math.round(capture.blockWidth), 'x', Math.round(capture.blockHeight), imageInfo.size, 'bytes');
  }
} finally {
  await browser.close();
}
