#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
# TeX Live avec LuaLaTeX, Noto, FontAwesome5, TikZ, tcolorbox et tabularray.
lualatex --interaction=nonstopmode --halt-on-error rapport.tex
lualatex --interaction=nonstopmode --halt-on-error rapport.tex
if rg -q 'Overfull \\(hbox|vbox)' rapport.log; then
  echo 'Débordement à corriger dans rapport.log' >&2
  exit 1
fi
