#!/usr/bin/env bash
# Download Leiningen 2.12.0 into this repo and fill m2/repository
# with the jars project.clj asks for.
#
# Requires: curl, and either vendor/jdk or java on PATH.
# Leaves nothing in ~/.lein or on PATH.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
VER="2.12.0"
DEST="$ROOT/vendor/leiningen"
JAR="$DEST/leiningen-${VER}-standalone.jar"
SUM="b721a573af631784f27ccb52e719e6d1287d9d3951ad56d316d38f7ecfa81aa2"
JAR_URL="https://github.com/technomancy/leiningen/releases/download/${VER}/leiningen-${VER}-standalone.jar"
BIN_URL="https://raw.githubusercontent.com/technomancy/leiningen/${VER}/bin"

# shellcheck source=use-jdk.sh
source "$ROOT/scripts/use-jdk.sh"
if ! command -v java >/dev/null 2>&1; then
  echo "A JDK is required. From the repo root, run:" >&2
  echo "  ./scripts/install-jdk.sh" >&2
  exit 1
fi
if ! command -v curl >/dev/null 2>&1; then
  echo "curl is required to download Leiningen." >&2
  exit 1
fi

mkdir -p "$DEST/bin" "$DEST/home"

jar_ok() {
  [[ -f "$JAR" ]] || return 1
  local got
  got="$(shasum -a 256 "$JAR" | awk '{print $1}')"
  [[ "$got" == "$SUM" ]]
}

if jar_ok; then
  echo "==> Leiningen jar already present"
else
  echo "==> downloading $JAR_URL"
  rm -f "$JAR" "$JAR.partial"
  curl -fL --retry 3 -o "$JAR.partial" "$JAR_URL"
  mv "$JAR.partial" "$JAR"
  if ! jar_ok; then
    echo "Checksum mismatch for $JAR" >&2
    echo "expected $SUM" >&2
    rm -f "$JAR"
    exit 1
  fi
fi

fetch_bin() {
  local name="$1"
  local dest="$DEST/bin/$name"
  if [[ -f "$dest" ]]; then
    echo "==> $name already present"
    return
  fi
  echo "==> downloading $name"
  curl -fL --retry 3 -o "$dest" "$BIN_URL/$name"
}

fetch_bin lein
fetch_bin lein.bat
chmod +x "$DEST/bin/lein" "$ROOT/lein" "$ROOT/scripts/install-lein.sh"

echo "==> resolving dependencies into $ROOT/m2/repository"
cd "$ROOT"
"$ROOT/lein" deps

echo
echo "Leiningen ${VER} is inside this repo."
echo "  launcher   $ROOT/lein"
echo "  jar        $JAR"
echo "  libraries  $ROOT/m2/repository"
echo
echo "Try: ./lein version"
du -sh "$JAR" "$ROOT/m2/repository"
