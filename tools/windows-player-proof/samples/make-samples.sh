#!/usr/bin/env bash
# Makes the clips of the player proof with ffmpeg (needs libx264 and libx265). Nothing is downloaded, so there are no rights to ask for.
# Usage: make-samples.sh <output folder>
set -euo pipefail
here=$(cd "$(dirname "$0")" && pwd)
mkdir -p "$1/hls" "$1/dash"
out=$(cd "$1" && pwd)
seconds=${SAMPLE_SECONDS:-20}
ff=(ffmpeg -hide_banner -loglevel error -y)

# A test picture and a bar that crosses it at constant speed: any stutter is easy to see
picture() { # size, frames per second
  echo "testsrc2=size=$1:rate=$2:duration=$seconds[a];color=white:size=$((${1%x*} / 80))x${1#*x}:rate=$2:duration=$seconds[b];[a][b]overlay=x='mod(t*W/4\,W)':y=0,format=yuv420p"
}
tones=(-f lavfi -i "sine=frequency=440:sample_rate=48000:duration=$seconds" -f lavfi -i "sine=frequency=880:sample_rate=48000:duration=$seconds")
languages=(-metadata:s:a:0 language=eng -metadata:s:a:1 language=deu)

ts() {
  "${ff[@]}" -filter_complex "$(picture 1920x1080 50)[v]" "${tones[@]}" -map '[v]' -map 0:a -map 1:a \
    -c:v libx264 -preset veryfast -b:v 6M -maxrate 7M -bufsize 7M -g 50 -c:a:0 aac -b:a:0 128k -c:a:1 ac3 -b:a:1 192k \
    "${languages[@]}" -f mpegts "$out/ts-h264.ts"
}
adaptive() {
  "${ff[@]}" -filter_complex "$(picture 1280x720 25)[v]" "${tones[@]}" -map '[v]' -map 0:a \
    -c:v libx264 -preset veryfast -b:v 3M -g 50 -sc_threshold 0 -c:a aac -b:a 128k "$out/both.mp4"
  "${ff[@]}" -i "$out/both.mp4" -c copy -f hls -hls_time 4 -hls_playlist_type vod -hls_segment_filename "$out/hls/part%03d.ts" "$out/hls/index.m3u8"
  (cd "$out/dash" && "${ff[@]}" -i "$out/both.mp4" -c copy -f dash -seg_duration 4 index.mpd)
  rm "$out/both.mp4"
}
interlaced() {
  # 50 pictures per second become 25 frames of two fields, upper field first, as broadcast 1080i
  "${ff[@]}" -filter_complex "$(picture 1920x1080 50),interlace=scan=tff:lowpass=0[v]" "${tones[@]}" -map '[v]' -map 0:a \
    -c:v libx264 -preset veryfast -flags +ildct+ilme -x264-params tff=1 -b:v 8M -g 25 -c:a mp2 -b:a 192k -f mpegts "$out/interlaced-1080i.ts"
}
subtitles() {
  python3 "$here/make_subtitles.py" "$out/text.sup" "$seconds"
  "${ff[@]}" -filter_complex "$(picture 1280x720 50)[v]" "${tones[@]}" -map '[v]' -map 0:a \
    -c:v libx264 -preset veryfast -b:v 4M -g 50 -c:a aac -b:a 128k -f mpegts "$out/picture.ts"
  # In one step with the picture ffmpeg gives every subtitle the time of the end
  "${ff[@]}" -i "$out/text.sup" -c:s dvbsub -f mpegts "$out/text.ts"
  "${ff[@]}" -i "$out/picture.ts" -i "$out/text.ts" -map 0 -map 1 -c copy -metadata:s:s:0 language=eng -f mpegts "$out/dvb-subtitles.ts"
  python3 "$here/make_teletext.py" "$out/text.ts" "$seconds"
  "${ff[@]}" -i "$out/picture.ts" -i "$out/text.ts" -map 0 -map 1 -c copy -metadata:s:s:0 language=eng -f mpegts "$out/teletext.ts"
  rm "$out/text.sup" "$out/text.ts" "$out/picture.ts"
}
uhd() {
  "${ff[@]}" -filter_complex "$(picture 3840x2160 50),format=yuv420p10le[v]" "${tones[@]}" -map '[v]' -map 0:a \
    -c:v libx265 -preset ultrafast -x265-params log-level=error:keyint=50 -b:v 16M -c:a aac -b:a 128k -f mpegts "$out/hevc-4k.ts"
}

for part in ${SAMPLE_PARTS:-ts adaptive interlaced subtitles uhd}; do "$part"; done
du -sh "$out"/*
