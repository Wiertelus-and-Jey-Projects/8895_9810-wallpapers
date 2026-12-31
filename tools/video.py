#!/usr/bin/env python3
"""H.264 video in, smaller H.265 one out: video.py <in> <out> [crf]. Needs PyAV."""
import sys

import av

src, dst = sys.argv[1:3]
source = av.open(src)
video = source.streams.video[0]
target = av.open(dst, "w", options={"movflags": "faststart"})
stream = target.add_stream("libx265", rate=video.average_rate)
stream.width, stream.height, stream.pix_fmt = video.width, video.height, "yuv420p"
# aq-mode 3 spends more on dark and soft parts, where stripes would show.
stream.options = {"preset": "medium", "crf": sys.argv[3] if len(sys.argv) > 3 else "22",
                  "x265-params": "aq-mode=3:keyint=120"}
stream.codec_context.codec_tag = "hvc1"
for frame in source.decode(video):
    frame.pict_type = 0
    target.mux(stream.encode(frame))
target.mux(stream.encode(None))
target.close()
