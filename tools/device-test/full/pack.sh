#!/bin/sh
# Makes the zip the maintainer unpacks on the Windows PC: scripts, mock provider, ready videos, the four APKs.
#   sh tools/device-test/full/pack.sh <media folder> <apks folder> [out.zip]
# <media folder> is docs/testing/mock/.state/media (missing videos are made here; needs ffmpeg once).
set -e
[ $# -ge 2 ] || { echo "usage: pack.sh <media folder> <apks folder> [out.zip]"; exit 2; }
repo=$(cd "$(dirname "$0")/../../.." && pwd)
media=$(cd "$1" && pwd); apks=$(cd "$2" && pwd)
out=${3:-$PWD/ipvio-device-test.zip}
case $out in /*) ;; *) out=$PWD/$out ;; esac
for a in main-debug audit-debug main-bench audit-bench; do
  [ -f "$apks/$a.apk" ] || { echo "missing: $apks/$a.apk"; exit 1; }
done
tmp=$(mktemp -d); trap 'rm -rf "$tmp"' EXIT
python3 "$repo/docs/testing/mock/mock_iptv.py" --make-media --state "$tmp/state" --media "$media"
d=$tmp/ipvio-device-test
mkdir -p "$d/tools/device-test/full" "$d/docs/testing/mock" "$d/media" "$d/apks"
full=$repo/tools/device-test/full
cp "$full/START.cmd" "$full/run.ps1" "$full/README.md" "$d/"
sed -i 's/\r*$/\r/' "$d/START.cmd"   # cmd.exe wants Windows line ends
cp "$full"/*.py "$d/tools/device-test/full/"
cp "$repo/tools/device-test/tv_e2e.py" "$repo/tools/device-test/tv_e2e_scenarios.py" "$d/tools/device-test/"
cp "$repo"/docs/testing/mock/*.py "$d/docs/testing/mock/"
cp "$media"/*.mp4 "$media"/*.mkv "$media"/*.ts "$d/media/"
cp "$apks"/main-debug.apk "$apks"/audit-debug.apk "$apks"/main-bench.apk "$apks"/audit-bench.apk "$d/apks/"
rm -f "$out"
(cd "$tmp" && zip -q -r -n .mp4:.mkv:.ts:.apk "$out" ipvio-device-test)
echo "$out ($(du -h "$out" | cut -f1))"
