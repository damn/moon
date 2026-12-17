#!/usr/bin/env bash
# Download the MacVim and fireplace already used on this machine.
#
# MacVim r184 (Vim 9.2.1252) is /Applications/MacVim.app.
# fireplace 5e66509 is ~/.vim/pack/tpope/start/fireplace.
# There is no ~/.vimrc here, and Dropbox (where that vimrc lives) is not
# installed, so this script does not copy personal vim settings.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
APP="$ROOT/vendor/macvim/MacVim.app"
PACK="$ROOT/vendor/vim/pack/tpope/start/fireplace"
DMG_URL="https://github.com/macvim-dev/macvim/releases/download/release-184/MacVim.dmg"
DMG_SUM="9e980b758b3855deb8dca78b05335c85bfd3592a79d5d52ce104b3f20ed4f6e8"
FIRE_REV="5e66509599de92550762cf2681338fc4cd1e71cf"
FIRE_URL="https://github.com/tpope/vim-fireplace.git"

if [[ "$(uname -s)" != "Darwin" ]]; then
  echo "install-vim.sh downloads MacVim. This machine is $(uname -s)." >&2
  exit 1
fi
if ! command -v curl >/dev/null 2>&1; then
  echo "curl is required." >&2
  exit 1
fi
if ! command -v git >/dev/null 2>&1; then
  echo "git is required to fetch fireplace." >&2
  exit 1
fi

if [[ ! -x "$APP/Contents/bin/mvim" ]]; then
  tmpdir="$(mktemp -d)"
  trap 'rm -rf "$tmpdir"' EXIT
  echo "==> downloading MacVim r184"
  curl -fL --retry 3 -o "$tmpdir/MacVim.dmg" "$DMG_URL"
  got="$(shasum -a 256 "$tmpdir/MacVim.dmg" | awk '{print $1}')"
  if [[ "$got" != "$DMG_SUM" ]]; then
    echo "Checksum mismatch for MacVim.dmg" >&2
    echo "expected $DMG_SUM" >&2
    echo "got      $got" >&2
    exit 1
  fi
  echo "==> extracting MacVim.app"
  hdiutil attach -nobrowse -readonly -mountrandom "$tmpdir" -plist "$tmpdir/MacVim.dmg" > "$tmpdir/attach.plist"
  mount="$(python3 - "$tmpdir/attach.plist" <<'PY'
import plistlib, sys
with open(sys.argv[1], "rb") as fh:
    data = plistlib.load(fh)
for ent in data.get("system-entities", []):
    point = ent.get("mount-point")
    if point:
        print(point)
        break
PY
)"
  if [[ -z "$mount" || ! -d "$mount/MacVim.app" ]]; then
    echo "Could not find MacVim.app in the disk image." >&2
    [[ -n "$mount" ]] && hdiutil detach "$mount" >/dev/null || true
    exit 1
  fi
  mkdir -p "$ROOT/vendor/macvim"
  rm -rf "$APP"
  cp -R "$mount/MacVim.app" "$APP"
  hdiutil detach "$mount" >/dev/null
  trap - EXIT
  rm -rf "$tmpdir"
  echo "    $APP"
else
  echo "==> MacVim.app already present"
fi

if [[ ! -d "$PACK/.git" ]]; then
  echo "==> cloning fireplace $FIRE_REV"
  mkdir -p "$(dirname "$PACK")"
  rm -rf "$PACK"
  git clone -- "$FIRE_URL" "$PACK"
  git -C "$PACK" checkout --detach "$FIRE_REV"
else
  echo "==> fireplace already present ($(git -C "$PACK" rev-parse --short HEAD))"
fi

echo
echo "Open the repo with: ./mvim"
