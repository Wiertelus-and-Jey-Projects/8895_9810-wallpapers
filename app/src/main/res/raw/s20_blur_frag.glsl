#version 300 es
precision highp float;in vec2 uv;uniform sampler2D t;uniform vec2 d;out vec4 o;void main(){vec4 s=texture(t,uv)*.1964;s+=(texture(t,uv+d*1.41)+texture(t,uv-d*1.41))*.2969;s+=(texture(t,uv+d*3.29)+texture(t,uv-d*3.29))*.0945;s+=(texture(t,uv+d*5.18)+texture(t,uv-d*5.18))*.0104;o=s;}
