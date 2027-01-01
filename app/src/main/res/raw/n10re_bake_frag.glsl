#version 300 es
// One level of the net's hash grid at one moment, one texel per grid node
// (RES.x+1 by RES.y+1). The net then reads it with plain bilinear filtering,
// the same as its own trilinear lookup, with 1 read instead of 8.
precision highp float; precision highp int; precision highp sampler2D;
uniform sampler2D uNet;
uniform int uLevel;
uniform float uT;           // 0..1 through the video
out vec4 fragColor;
const int L=7;
const float RESZ[L]=float[L](14.,22.,34.,53.,82.,128.,200.);
const uint MK[L]=uint[L](4095u,16383u,131071u,262143u,524287u,524287u,524287u);
const uint OF[L]=uint[L](0u,4096u,20480u,151552u,413696u,937984u,1462272u);
uint hsh(uvec3 c){ c*=uvec3(73856093u,19349663u,83492791u); uint h=c.x^c.y^c.z; h^=h>>15; h*=2654435761u; h^=h>>13; return h; }
vec4 cell(uvec3 c,int l){ uint a=(hsh(c)&MK[l])+OF[l]; return texelFetch(uNet,ivec2(int(a&2047u),int(a>>11)),0); }
void main(){
    uvec2 n=uvec2(gl_FragCoord.xy);
    float z=uT*RESZ[uLevel], i=floor(z);
    uvec3 c=uvec3(n,uint(i));
    fragColor=mix(cell(c,uLevel),cell(c+uvec3(0,0,1),uLevel),z-i);
}
