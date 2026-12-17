#!/usr/bin/env bash
# Download a pinned Temurin JDK 25 into vendor/jdk.
#
# This Mac's system Java is Oracle JDK 25.0.5.0.3, installed by a pkg into
# /Library/Java/JavaVirtualMachines/jdk-25.jdk. /usr/bin/java is Apple's stub.
# Oracle's installer has no stable scriptable URL. This script downloads the
# matching public Temurin 25.0.5 build instead and leaves the system JDK alone.
#
# Pinned for macOS Intel (x86_64) only.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
DEST="$ROOT/vendor/jdk"
URL="https://github.com/adoptium/temurin25-binaries/releases/download/jdk-25.0.5%2B8/OpenJDK25U-jdk_x64_mac_hotspot_25.0.5_8.tar.gz"
SUM="32cd4d2151c91aa00d0fc911edfd05245ed40fa6b1aa894d5f35c928cd67a59d"

if [[ "$(uname -s)" != "Darwin" || "$(uname -m)" != "x86_64" ]]; then
  echo "install-jdk.sh downloads the macOS Intel JDK. This machine is $(uname -s) $(uname -m)." >&2
  exit 1
fi
if ! command -v curl >/dev/null 2>&1; then
  echo "curl is required to download the JDK." >&2
  exit 1
fi

if [[ -x "$DEST/bin/java" ]]; then
  echo "==> JDK already present ($("$DEST/bin/java" -version 2>&1 | head -1))"
  exit 0
fi

tmpdir="$(mktemp -d)"
trap 'rm -rf "$tmpdir"' EXIT

echo "==> downloading Temurin JDK 25.0.5+8"
curl -fL --retry 3 -o "$tmpdir/jdk.tar.gz" "$URL"
got="$(shasum -a 256 "$tmpdir/jdk.tar.gz" | awk '{print $1}')"
if [[ "$got" != "$SUM" ]]; then
  echo "Checksum mismatch for the JDK tarball" >&2
  echo "expected $SUM" >&2
  echo "got      $got" >&2
  exit 1
fi

mkdir -p "$tmpdir/extract"
tar -xzf "$tmpdir/jdk.tar.gz" -C "$tmpdir/extract"
java_bin="$(find "$tmpdir/extract" -path '*/bin/java' -type f -print -quit)"
if [[ -z "$java_bin" ]]; then
  echo "Downloaded JDK archive has no bin/java." >&2
  exit 1
fi
home="$(cd "$(dirname "$java_bin")/.." && pwd)"

rm -rf "$DEST"
mkdir -p "$ROOT/vendor"
mv "$home" "$DEST"

echo "==> installed"
"$DEST/bin/java" -version
echo "    $DEST"
