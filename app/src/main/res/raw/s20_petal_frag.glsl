#version 300 es
precision highp float; precision highp sampler2DShadow;
in vec3 vN, vCol, vW, vDeep; in vec2 vG; in float vAO, vR; in vec4 vSh;
uniform sampler2DShadow uShadow; uniform vec3 uL, uBgA, uBgB; uniform float uMix, uUseSh, uNight; uniform vec2 uRes;
out vec4 o;
float h1(float n){ return fract(sin(n)*43758.5453); }
float n1(float x){ float i=floor(x),f=x-i; f=f*f*(3.0-2.0*f); return mix(h1(i),h1(i+1.0),f); }
vec3 lin(vec3 c){ return c*c*(c*0.305+0.682)+c*0.0125; }
void main(){
    vec3 N=normalize(vN); if(!gl_FrontFacing) N=-N;
    float x=vG.x, v=vG.y;
    // fine veins along the petal, faded out when they get smaller than a pixel
    float q=x*17.0+vR*50.0+0.6*sin(v*5.0+vR*9.0), fw=fwidth(q);
    float ve=(n1(q)*0.7+n1(q*2.3)*0.3-0.5)*clamp(1.3-fw*1.1,0.0,1.0);
    float sh=1.0;
    if(uUseSh>0.5){ vec3 s=vSh.xyz*0.5+0.5; s.z-=0.0030; sh=0.0;
        float a=6.283*fract(52.9829189*fract(dot(gl_FragCoord.xy,vec2(0.06711056,0.00583715)))); mat2 R=mat2(cos(a),sin(a),-sin(a),cos(a))*(7.0/1024.0);
        for(int i=0;i<8;i++){ float k=float(i)+0.5,b=k*2.39996; sh+=texture(uShadow,vec3(s.xy+R*(vec2(cos(b),sin(b))*sqrt(k/8.0)),s.z)); } sh*=0.125; }
    float nl=dot(N,uL), dif=smoothstep(-0.25,1.0,nl);             // very soft light, like paper
    float root=smoothstep(0.0,0.95,v);
    float ao=vAO*(0.30+0.70*root);
    vec3 alb=vCol*(1.0+0.38*ve);
    float li=ao*(0.22+0.88*mix(0.18,1.0,sh)*dif);
    vec3 deep=vDeep*(0.30+0.70*alb)+alb*alb*0.06;                   // shadows go to the palette's own dark colour, never grey
    vec3 c=mix(deep,alb*(0.44+0.82*li),smoothstep(0.02,0.74,li));
    c+=alb*0.10*smoothstep(0.80,1.0,v)*li;                        // slightly lighter tips
    c=max(mix(vec3(dot(c,vec3(0.3,0.6,0.1))),c,1.38),0.0);          // richer mid tones, like the original
    vec3 bg=lin(mix(uBgA,uBgB,clamp(uMix*1.3-0.15,0.0,1.0)));
    float fog=clamp(-(vW.z+0.32)*0.46+smoothstep(0.10,1.05,vW.y)*0.40,0.0,1.0); fog=fog*fog*(3.0-2.0*fog);
    c=mix(c,bg,fog*0.97);
    c=c*1.06/(1.0+0.10*c);
    o=vec4(pow(c,vec3(1.0/2.2)),1.0);
}
