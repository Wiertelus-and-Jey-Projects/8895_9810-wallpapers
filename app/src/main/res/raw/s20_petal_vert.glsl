#version 300 es
// One petal, drawn thousands of times. aG = position on the petal: x across (-1..1), y along (0 root .. 1 tip).
precision highp float;
layout(location=0) in vec2 aG;
layout(location=1) in vec4 iP;   // root xyz, length
layout(location=2) in vec4 iN;   // outward normal of the ball, random 0..1
layout(location=3) in vec4 iT;   // direction the petal leans to, lean angle
layout(location=4) in vec4 iC;   // colour slot A, slot B, mix, baked ambient shadow
layout(location=5) in vec4 iS;   // width, bend, twist, random 0..1
uniform mat4 uVP, uShadowVP; uniform float uTime, uMix; uniform vec3 uColA[11], uColB[11]; uniform vec4 uTouch; uniform vec3 uWave; uniform float uN; uniform vec2 uTilt, uDrag, uGust;
out vec3 vN, vCol, vW, vDeep; out vec2 vG; out float vAO, vR; out vec4 vSh;
vec3 lin(vec3 c){ return c*c*(c*0.305+0.682)+c*0.0125; }
void main(){
    vec3 n=iN.xyz, t=iT.xyz; float r=iN.w, len=iP.w;
    // wind: slow wave through the whole field plus a little of its own
    float w=sin(uTime*0.55+iP.x*3.0-iP.y*2.2+iP.z*2.0)*0.085+sin(uTime*0.9+r*6.283)*0.035;
    float lean=iT.w+w;
    float big=iS.x>0.045?0.0:1.0;   // big dark filling petals stay put
    // finger brushes the petals over along the stroke (uDrag), a little away from the finger
    vec2 d=iP.xy-uTouch.xy; float k=big*uTouch.z*exp(-dot(d,d)*26.0);
    vec3 push=vec3(normalize(d+1e-4)*0.45+uDrag,0.0); push-=n*dot(push,n);
    t=normalize(t+push*k*2.0+1e-5*n); t=normalize(t-n*dot(t,n)); lean+=k*0.35;
    // unlock: a gust sweeps up over the whole field, uGust = (front y, strength)
    float gk=big*uGust.y*exp(-(iP.y-uGust.x)*(iP.y-uGust.x)*9.0);
    vec3 gu=vec3(0.15,1.0,0.0); gu-=n*dot(gu,n); t=normalize(t+gu*gk*1.6+1e-5*n); t=normalize(t-n*dot(t,n)); lean+=gk*0.5;
    // tilt: the petals lean the way the phone turns
    vec3 tl=vec3(uTilt,0.0)*big; tl-=n*dot(tl,n); t=normalize(t+tl*1.6); lean+=length(tl)*0.25;
    float bend=iS.y, v=aG.y, a1=lean+bend*v;
    vec3 P=(n*(sin(a1)-sin(lean))+t*(cos(lean)-cos(a1)))/bend*len;      // arc, bending outwards
    vec3 T=n*cos(a1)+t*sin(a1), N=n*sin(a1)-t*cos(a1), S=cross(T,N);
    float tw=iS.z*v, ct=cos(tw), st=sin(tw); vec3 S2=S*ct+N*st; N=N*ct-S*st; S=S2;
    float tip=clamp((v-0.72)/0.28,0.0,1.0);
    float wid=mix(0.62,1.0,smoothstep(0.0,0.75,v))*sqrt(max(1.0-tip*tip*0.985,0.0));
    float x=aG.x*wid*iS.x, cup=(0.10+0.16*iS.w)*(1.0-0.5*v);
    P+=S*x+N*(cup*x*x/iS.x);
    float rip=sin(v*5.0+r*20.0)*0.025*aG.x; P+=N*rip*iS.x;
    vN=normalize(N-S*(2.0*cup*x/iS.x+rip*1.3)); vG=vec2(aG.x*wid,v);
    vec3 W=iP.xyz+P; vW=W; vR=r;
    float m=clamp(uMix*2.2-length(iP.xy-uWave.xy)*0.55-r*0.25,0.0,1.0); m=m*m*(3.0-2.0*m);   // new colours spread out from uWave
    int A=int(iC.x), B=int(iC.y);
    vec3 col=mix(mix(lin(uColA[A]),lin(uColB[A]),m),mix(lin(uColA[B]),lin(uColB[B]),m),iC.z);
    col*=0.90+0.20*iS.w;
    vDeep=mix(lin(uColA[10]),lin(uColB[10]),m);
    vCol=col; vAO=iC.w; vSh=uShadowVP*vec4(W+vN*0.004,1.0);
    gl_Position=uVP*vec4(W,1.0);
    // No clipping: front petals are stored sorted front to back (see order() in the script) and each one gets its
    // own thin slice of the depth buffer. So a petal is always completely in front of or behind its neighbour.
    if(uN>0.0) gl_Position.z=((float(gl_InstanceID)+0.5-clamp((W.z-iP.z)*1.3,-0.45,0.45))/uN*2.0-1.0)*0.99;
}
