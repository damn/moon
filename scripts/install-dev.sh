#!/usr/bin/env bash
# JDK, Leiningen, and MacVim + fireplace for this repo.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
"$ROOT/scripts/install-jdk.sh"
"$ROOT/scripts/install-lein.sh"
"$ROOT/scripts/install-vim.sh"
echo
echo "Dev tools are inside the repo."
echo "  ./lein version"
echo "  ./lein test"
echo "  ./mvim"
