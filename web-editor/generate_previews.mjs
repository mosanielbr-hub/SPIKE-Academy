import { chromium } from 'playwright';
import { mkdir, rm } from 'node:fs/promises';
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
  'data_setvariableto', 'data_changevariableby', 'procedures_call'
];

await rm(outputDir, { recursive: true, force: true });
await mkdir(outputDir, { recursive: true });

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
      window.spikePreviewReady === true &&
      document.querySelector('.blocklyBlockCanvas .blocklyDraggable')
    );

    const block = page.locator('.blocklyBlockCanvas .blocklyDraggable').first();
    const bounds = await block.boundingBox();
    if (!bounds || bounds.width < 2 || bounds.height < 2) {
      throw new Error('Bloco sem dimensões válidas: ' + type);
    }

    await block.screenshot({
      path: resolve(outputDir, 'spike_preview_' + type + '.png'),
      omitBackground: true,
      animations: 'disabled'
    });
    console.log('Prévia gerada:', type, Math.round(bounds.width), 'x', Math.round(bounds.height));
  }
} finally {
  await browser.close();
}
