#!/bin/zsh
# Works off a job list together with other copies: queue.sh <jobs file> <vulkan device, e.g. 1002:73df>
# Each line of the jobs file: <style> <seed>. Several copies can share one GPU: most of the time per frame
# is the PNG on the CPU. Not the Intel iGPU: its driver renders the shader as stripes.
cd ${0:A:h}
names=(clear prism neon amber deepsea ice)
while true; do
  job=$(flock $1 zsh -c "head -1 $1; sed -i 1d $1")
  [ -z "$job" ] && break
  p=${job% *}; seed=${job#* }
  MESA_VK_DEVICE_SELECT=$2 ./render.sh $p ~/FW/bubbles/$names[$((p + 1))]_$seed 3 $seed 2>&1 | tail -1
done
