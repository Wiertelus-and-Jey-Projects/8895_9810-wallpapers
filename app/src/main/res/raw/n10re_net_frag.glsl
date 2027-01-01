#version 300 es
// Note 10 Reimagined Black: Samsung's black Note 10 video, 1:1, stored in a tiny neural net
// (hash-grid features in packs/n10/n10_re_net.bin, weights in res/raw/n10re_weights.bin).
// Made by Jey's other AI as n10_1to1.frag; here the grid comes ready for one moment,
// the dead units are gone and the picture covers the screen.
// uL0..uL6: the grid levels at this moment, from n10re_bake_frag.glsl, bilinear, clamp.
// uRes = frame size in px. Writes the frame upside down (row 0 = bottom of the video).
precision highp float; precision highp int; precision highp sampler2D;
uniform sampler2D uL0, uL1, uL2, uL3, uL4, uL5, uL6; uniform vec2 uRes; 
out vec4 fragColor;
const int L=7;
const vec3 RES[L]=vec3[L](vec3(10.,21.,14.),vec3(18.,38.,22.),vec3(33.,69.,34.),vec3(60.,126.,53.),vec3(109.,230.,82.),vec3(198.,418.,128.),vec3(360.,760.,200.));
const float SC[L]=float[L](6.828,11.33,9.985,9.857,9.471,6.645,4.524);

// The weights of the net, from res/raw/n10re_weights.bin (float32, in this order,
// std140 = column by column). A uniform block, not const arrays: those end up in
// slow per-pixel memory on phone GPUs.
layout(std140) uniform Weights {
    mat4 A[56];
    vec4 Ab[8];
    mat4 B[24];
    vec4 Bb[3];
    mat4 C[3];
    vec4 Cb[1];
};

vec4 lv(sampler2D s,vec2 p,int l){
    vec2 n=RES[l].xy+1.0;
    return (texture(s,(p*RES[l].xy+0.5)/n)*2.0-1.0)*SC[l];
}
vec3 net(vec2 p){
    vec4 x[L];
    x[0]=lv(uL0,p,0); x[1]=lv(uL1,p,1); x[2]=lv(uL2,p,2); x[3]=lv(uL3,p,3);
    x[4]=lv(uL4,p,4); x[5]=lv(uL5,p,5); x[6]=lv(uL6,p,6);
    vec4 h[8]; for(int o=0;o<8;o++){ vec4 s=Ab[o]; for(int k=0;k<L;k++) s+=A[o*L+k]*x[k]; h[o]=max(s,0.0); }
    // Only the 12 units of the second layer that ever fire: the other 20 are always 0.
    vec4 s=Cb[0]; for(int o=0;o<3;o++){ vec4 t=Bb[o]; for(int k=0;k<8;k++) t+=B[o*8+k]*h[k]; s+=C[o]*max(t,0.0); }
    return s.rgb;
}
void main(){
    vec2 uv=vec2(gl_FragCoord.x,uRes.y-gl_FragCoord.y)/uRes;
    // The video is 1440 x 3040: cover the screen with it, cut off what is left over.
    float va=1440.0/3040.0, sa=uRes.x/uRes.y;
    if(sa<va) uv.x=0.5+(uv.x-0.5)*sa/va; else uv.y=0.5+(uv.y-0.5)*va/sa;
    vec3 c=clamp(net(uv),0.0,1.0);
    c*=smoothstep(0.010,0.030,max(c.r,max(c.g,c.b)));              // true black for OLED
    fragColor=vec4(c,1.0);
}
