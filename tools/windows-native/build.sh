#!/usr/bin/env bash
# Builds libmpv, FFmpeg and MediaMP's JNI library for Windows x64 with the parts IPTV needs (T-486, W0).
# Runs on a Windows runner in Git Bash; needs JDK 21, the Android SDK (MediaMP's build asks for it) and MSYS2 in C:\msys64.
# Usage: build.sh <work folder> <output folder>
set -euo pipefail

MEDIAMP_TAG=v0.6.0
MEDIAMP_COMMIT=6c2ee8b25798a4355f9482218e70e513dd67c3ad

here=$(cd "$(dirname "$0")" && pwd)
work=$1
out=$2
msys=/c/msys64/usr/bin/bash.exe
mkdir -p "$out"
out=$(cd "$out" && pwd)

echo "::group::MSYS2 update"
# Two passes: the first can replace the MSYS2 runtime itself and then stops.
# All packages move to the same date, a partly updated MSYS2 mixes library versions.
MSYSTEM=UCRT64 "$msys" -lc 'pacman -Syuu --noconfirm' || true
MSYSTEM=UCRT64 "$msys" -lc 'pacman -Syuu --noconfirm'
echo "::endgroup::"

echo "::group::Sources"
git config --global core.autocrlf false
git config --global core.longpaths true
git clone --quiet --depth 1 --branch "$MEDIAMP_TAG" --recurse-submodules --shallow-submodules \
  https://github.com/open-ani/mediamp "$work"
cd "$work"
[ "$(git rev-parse HEAD)" = "$MEDIAMP_COMMIT" ] || { echo "The tag $MEDIAMP_TAG has moved"; exit 1; }
git apply --verbose "$here/mediamp-full-ffmpeg.patch"
echo "jvm.toolchain.version=21" >> local.properties
echo "::endgroup::"

./gradlew --no-daemon --no-configuration-cache :mediamp-mpv:mpvRuntimeJarWindowsX64 \
  -Pkotlin.native.ignoreDisabledTargets=true -Pani.android.abis=x86_64 \
  -Pmediamp.ffmpeg.buildvariant=windows -Pmediamp.mpv.buildvariant=windows

jar=$(ls mediamp-mpv/build/libs/mediamp-mpv-runtime-*windows-x64.jar)
cp "$jar" "$out/ipvio-mpv-runtime-windows-x64.jar"
"$here/record-licences.sh" "$work" "$out"
