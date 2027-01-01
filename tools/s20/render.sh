#!/bin/zsh
# Renders the S20 bubbles loop with the GPU: render.sh <style 0..5> <out dir> [quality 0..3] [first frame, to resume]
# 20 s at 60 fps, 1200 packed frames (see BubbleScene.java), then packs/s20/s20_bubbles_<name>.mp4
cd ${0:A:h}
python3 -I patch.py bubbles.html render.html
port=$((8600 + RANDOM % 300))
python3 serve.py $port $2 &
srv=$!
sleep 0.5
chromium --headless=new --no-sandbox --enable-gpu --ignore-gpu-blocklist --use-angle=vulkan --enable-features=Vulkan \
  --disable-gpu-watchdog --disable-background-timer-throttling --user-data-dir=$2/.profile \
  "http://127.0.0.1:$port/render.html?f=${4:-0}-1199&p=$1&q=${3:-3}&w=1440&h=3200&r=60" >/dev/null 2>&1 &
cr=$!
wait $srv
kill $cr 2>/dev/null; wait $cr 2>/dev/null
rm -rf render.html $2/.profile
n=$(ls $2/*.png 2>/dev/null | wc -l)
[ $n -eq 1200 ] || { echo "only $n of 1200 frames, not encoded"; exit 1; }
names=(clear prism neon amber deepsea ice)
ffmpeg -v error -y -framerate 60 -i $2/%05d.png -c:v libx265 -preset slow -crf 24 -vf "scale=out_color_matrix=bt709:out_range=tv,format=yuv420p" -colorspace bt709 -color_primaries bt709 -color_trc bt709 -color_range tv -tag:v hvc1 \
  -x265-params "keyint=60:log-level=error" -movflags +faststart ../../packs/s20/s20_bubbles_$names[$(($1 + 1))].mp4
