#!/usr/bin/env python3
"""Inline Vite's single-file JS/CSS bundles so Android WebView needs no ES-module fetch."""
from pathlib import Path
import re
import sys

dist = Path(sys.argv[1] if len(sys.argv) > 1 else "dist").resolve()
html_path = dist / "index.html"
if not html_path.is_file():
    raise SystemExit(f"index.html ausente: {html_path}")

html = html_path.read_text(encoding="utf-8")

script_match = re.search(
    r'<script\\b(?=[^>]*\\bsrc=["\\']([^"\\']+\\.js(?:\\?[^"\\']*)?)["\\'])[^>]*>\\s*</script>',
    html,
    flags=re.IGNORECASE,
)
style_match = re.search(
    r'<link\\b(?=[^>]*\\bhref=["\\']([^"\\']+\\.css(?:\\?[^"\\']*)?)["\\'])[^>]*>',
    html,
    flags=re.IGNORECASE,
)
if not script_match or not style_match:
    raise SystemExit("Não foi possível localizar o bundle JS e o CSS gerados pelo Vite.")

js_path = (dist / script_match.group(1).split("?", 1)[0]).resolve()
css_path = (dist / style_match.group(1).split("?", 1)[0]).resolve()
if dist not in js_path.parents or dist not in css_path.parents:
    raise SystemExit("O bundle saiu da pasta dist; caminho recusado.")
if not js_path.is_file() or not css_path.is_file():
    raise SystemExit(f"Bundle ausente: JS={js_path.exists()}, CSS={css_path.exists()}")

js = js_path.read_text(encoding="utf-8")
css = css_path.read_text(encoding="utf-8")
if "</script" in js.lower():
    raise SystemExit("O bundle contém fechamento de script HTML e não pode ser embutido com segurança.")

html = html[:script_match.start()] + "<script>\\n" + js + "\\n</script>" + html[script_match.end():]
# Re-find the stylesheet after the script replacement, then inline it.
style_match = re.search(
    r'<link\\b(?=[^>]*\\bhref=["\\']([^"\\']+\\.css(?:\\?[^"\\']*)?)["\\'])[^>]*>',
    html,
    flags=re.IGNORECASE,
)
if not style_match:
    raise SystemExit("Tag stylesheet desapareceu durante a transformação.")
html = html[:style_match.start()] + "<style>\\n" + css + "\\n</style>" + html[style_match.end():]

if re.search(r'<script\\b[^>]*\\bsrc=', html, flags=re.IGNORECASE):
    raise SystemExit("Ainda há script externo no HTML final.")
if re.search(r'<link\\b[^>]*\\brel=["\\']stylesheet["\\'][^>]*>', html, flags=re.IGNORECASE):
    raise SystemExit("Ainda há CSS externo no HTML final.")

html_path.write_text(html, encoding="utf-8")
print(f"HTML autocontido criado: {html_path} ({html_path.stat().st_size} bytes)")
print(f"JS embutido: {len(js)} bytes; CSS embutido: {len(css)} bytes")
