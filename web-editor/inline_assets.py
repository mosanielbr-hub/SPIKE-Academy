#!/usr/bin/env python3
"""Inline Vite's JS/CSS bundles so Android WebView doesn't fetch ES modules."""
from pathlib import Path
import re
import sys

dist = Path(sys.argv[1] if len(sys.argv) > 1 else "dist").resolve()
html_path = dist / "index.html"
if not html_path.is_file():
    raise SystemExit(f"index.html ausente: {html_path}")

html = html_path.read_text(encoding="utf-8")
script_match = re.search(
    r"""<script\b(?=[^>]*\bsrc=["']([^"']+\.js(?:\?[^"']*)?)["'])[^>]*>\s*</script>""",
    html,
    flags=re.IGNORECASE,
)
style_match = re.search(
    r"""<link\b(?=[^>]*\bhref=["']([^"']+\.css(?:\?[^"']*)?)["'])[^>]*>""",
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

# Remove the external module tag. Insert the inlined classic script just before </body>
# so #toolbox and #workspace already exist when main.js runs.
html = html[:script_match.start()] + html[script_match.end():]
style_match = re.search(
    r"""<link\b(?=[^>]*\bhref=["']([^"']+\.css(?:\?[^"']*)?)["'])[^>]*>""",
    html,
    flags=re.IGNORECASE,
)
if not style_match:
    raise SystemExit("Tag stylesheet desapareceu durante a transformação.")
html = html[:style_match.start()] + "<style>\n" + css + "\n</style>" + html[style_match.end():]

body_end = html.lower().rfind("</body>")
if body_end < 0:
    raise SystemExit("Tag </body> ausente no HTML final.")
inline_script = "<script>\n" + js + "\n</script>\n"
html = html[:body_end] + inline_script + html[body_end:]

if re.search(r"<script\b[^>]*\bsrc=", html, flags=re.IGNORECASE):
    raise SystemExit("Ainda há script externo no HTML final.")
if re.search(r"""<link\b[^>]*\brel=["']stylesheet["'][^>]*>""", html, flags=re.IGNORECASE):
    raise SystemExit("Ainda há CSS externo no HTML final.")

html_path.write_text(html, encoding="utf-8")
print(f"HTML autocontido criado: {html_path} ({html_path.stat().st_size} bytes)")
print(f"JS embutido: {len(js)} bytes; CSS embutido: {len(css)} bytes")
