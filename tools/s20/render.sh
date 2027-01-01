#!/bin/zsh
# Renders the S20 bubbles loop with the GPU: render.sh <style 0..5> <out dir> [quality 0..3] [seed]
# 20 s at 60 fps, 1200 packed frames (see BubbleScene.java), then packs/s20/s20_bubbles_<name>[_<seed>].mp4
# Runs a fresh Chromium for every 200 frames (one session runs out of room for the frames after a few hundred),
# skips frames that are already there and goes over the missing ones again, so it can also be run again after a stop.
# A Chromium that hangs (no frame for 90 s) is stopped and its frames are done in the next pass.
cd ${0:A:h}
seed=${4:-1}
# each render has its own page, so renders running side by side do not delete each other's
page=render-$$.html
python3 -I patch.py bubbles.html $page
mkdir -p $2
for pass in 1 2 3 4 5; do
  for ((a = 0; a < 1200; a += 200)); do
    b=$((a + 199))
    missing=0
    for ((k = a; k <= b; k++)); do [ -e $2/$(printf %05d $k).png ] || { missing=1; break; }; done
    [ $missing -eq 0 ] && continue
    port=$((8600 + RANDOM % 300))
    python3 serve.py $port $2 > /dev/null &
    srv=$!
    sleep 0.5
    chromium --headless=new --no-sandbox --enable-gpu --ignore-gpu-blocklist --use-angle=vulkan --enable-features=Vulkan \
      --disable-gpu-watchdog --disable-background-timer-throttling --user-data-dir=$2/.profile \
      "http://127.0.0.1:$port/$page?f=$k-$b&p=$1&q=${3:-3}&seed=$seed&w=1440&h=3200&r=60" >/dev/null 2>&1 &
    cr=$!
    # watchdog: a Chromium that sends no frame for 90 s is stopped, the next pass renders the rest
    last=$(date +%s)
    while kill -0 $srv 2>/dev/null; do
      sleep 5
      newest=$(stat -c %Y $2/*.png(om[1]) 2>/dev/null || echo 0)
      [ $newest -gt $last ] && last=$newest
      (( $(date +%s) - last > 90 )) && { kill $srv; break; }
    done
    kill -9 $cr 2>/dev/null; wait $cr 2>/dev/null
    rm -rf $2/.profile
  done
  [ $(ls $2/*.png 2>/dev/null | wc -l) -eq 1200 ] && break
done
rm -f $page
n=$(ls $2/*.png 2>/dev/null | wc -l)
[ $n -eq 1200 ] || { echo "only $n of 1200 frames, not encoded"; exit 1; }
names=(clear prism neon amber deepsea ice)
out=s20_bubbles_$names[$(($1 + 1))]$([ $seed -ne 1 ] && echo _$seed)
ffmpeg -v error -y -framerate 60 -i $2/%05d.png -vf "scale=out_color_matrix=bt709:out_range=tv,format=yuv420p" -c:v libx265 -preset slow -crf 24 \
  -colorspace bt709 -color_primaries bt709 -color_trc bt709 -color_range tv -tag:v hvc1 \
  -x265-params "keyint=60:log-level=error" -movflags +faststart ../../packs/s20/$out.mp4
echo "$out $(du -h ../../packs/s20/$out.mp4 | cut -f1)"
