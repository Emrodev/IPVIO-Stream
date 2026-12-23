#!/usr/bin/env bash
# Writes what is inside the built libraries: exact sources, FFmpeg's configuration and the licence text of every bundled package.
# Usage: record-licences.sh <MediaMP folder> <output folder>
set -euo pipefail
work=$1
out=$2
msys=/c/msys64/usr/bin/bash.exe
lic="$out/licenses"
mkdir -p "$lic"

cp "$work/LICENSE" "$lic/mediamp-LICENSE.txt"
cp "$work/mediamp-mpv/mpv/Copyright" "$lic/mpv-Copyright.txt"
cp "$work"/mediamp-mpv/mpv/LICENSE.* "$lic/"
cp "$work/mediamp-ffmpeg/ffmpeg/LICENSE.md" "$lic/ffmpeg-LICENSE.md"
cp "$work"/mediamp-ffmpeg/ffmpeg/COPYING.* "$lic/"
cp "$work/mediamp-ffmpeg/dav1d/COPYING" "$lic/dav1d-COPYING.txt"

{
  echo "Native player libraries of IPVIO Stream for Windows x64"
  echo "Licence of the whole: GPL-3.0-or-later (FFmpeg is configured with --enable-gpl --enable-version3)"
  echo
  echo "Built from source:"
  echo "  MediaMP  https://github.com/open-ani/mediamp        $(git -C "$work" rev-parse HEAD) + mediamp-full-ffmpeg.patch"
  echo "  mpv      https://github.com/mpv-player/mpv          $(git -C "$work/mediamp-mpv/mpv" rev-parse HEAD) + MediaMP's patches"
  echo "  FFmpeg   https://github.com/FFmpeg/FFmpeg           $(git -C "$work/mediamp-ffmpeg/ffmpeg" rev-parse HEAD) + MediaMP's patch"
  echo "  dav1d    https://github.com/videolan/dav1d          $(git -C "$work/mediamp-ffmpeg/dav1d" rev-parse HEAD)"
  echo
  echo "Taken from MSYS2 (UCRT64). Sources: https://repo.msys2.org/mingw/sources/"
} > "$out/SOURCES.txt"

packages=""
for dll in "$work"/mediamp-mpv/build/mpv-output/WindowsX64/bin/*.dll; do
  name=$(basename "$dll")
  owner=$(MSYSTEM=UCRT64 "$msys" -lc "pacman -Qqo /ucrt64/bin/$name 2>/dev/null" || true)
  [ -n "$owner" ] && packages="$packages$owner"$'\n'
done
for p in $(echo "$packages" | sort -u); do
  version=$(MSYSTEM=UCRT64 "$msys" -lc "pacman -Q $p")
  licence=$(MSYSTEM=UCRT64 "$msys" -lc "LC_ALL=C pacman -Qi $p" | sed -n 's/^Licenses *: //p')
  echo "  $version  [$licence]" >> "$out/SOURCES.txt"
  short=${p#mingw-w64-ucrt-x86_64-}
  for f in "/c/msys64/ucrt64/share/licenses/$short"/*; do
    [ -f "$f" ] && cp "$f" "$lic/$short-$(basename "$f")"
  done
done

{
  echo
  echo "FFmpeg configuration:"
  sed 's/^/  /' "$work/mediamp-ffmpeg/build/ffmpeg/WindowsX64/.config_stamp"
} >> "$out/SOURCES.txt"
cat "$out/SOURCES.txt"
