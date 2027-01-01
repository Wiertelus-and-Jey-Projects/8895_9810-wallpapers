#version 300 es
// Note 10 Reimagined Black: a glass blob in the dark, inspired by Samsung's Note 10 video.
// Started from Jey's other AI's n10_black_blob_v2.frag; toned down to the original's look:
// nearly black glass, thin rim lines, narrow light bands, a soft blue glow inside.
// uLight = 1: the same glass in a light room, pastel and aqua to the edges, white highlights,
// like Samsung's silver video. In between the dark and the light look are blended (AOD <-> lock).
// uRes = frame size in px, uTime = seconds (30 s loop: 15 s forward, 15 s back).
// Row 0 is the bottom, like the screen. The wallpaper zooms, fades and blends frames later.
// Look: lamps are in studio(), their colours in gel()/silk(), shape in map(), speed in setup().
precision highp float;
uniform vec2 uRes; uniform float uTime;
uniform float uLight;   // 0 = black, 1 = silver
uniform vec2 uSpin;     // extra turn of the glass in radians, from tilting and swiping (y axis, x axis)
out vec4 fragColor;
#define AA 1   // the wallpaper polishes the edges afterwards
const float HALF_LOOP = 15.0;
const vec2  CENTER = vec2(0.99, 0.505);

mat2 rot(float a){ float c=cos(a), s=sin(a); return mat2(c,-s,s,c); }
float pingpong(float t){
    float x = HALF_LOOP - abs(mod(t, 2.0*HALF_LOOP) - HALF_LOOP);
    float k = 0.6, y = HALF_LOOP - x;
    return sqrt(x*x + k*k) - k - sqrt(y*y + k*k) + y;
}
mat3 gR; float gT;
void setup(float t){
    gT = t;
    float a = 0.35+0.115*t, b = 0.55+0.16*t, c = -0.2+0.07*t;
    mat3 X = mat3(1,0,0, 0,cos(a),-sin(a), 0,sin(a),cos(a));
    mat3 Y = mat3(cos(b),0,sin(b), 0,1,0, -sin(b),0,cos(b));
    mat3 Z = mat3(cos(c),-sin(c),0, sin(c),cos(c),0, 0,0,1);
    gR = X*Y*Z;
    // Turned by the phone's movement, in the room: the lamps stay, the reflections slide.
    float sy = uSpin.x, sx = uSpin.y;
    gR = gR*mat3(cos(sy),0,-sin(sy), 0,1,0, sin(sy),0,cos(sy))*mat3(1,0,0, 0,cos(sx),sin(sx), 0,-sin(sx),cos(sx));
}
// soft pebble-cube: p-norm body, twisted, with one waist wave
float map(vec3 p){
    vec3 q = gR*p;
    float tw = 0.55*q.y + 0.25*sin(0.3*gT);
    q.xz = rot(tw)*q.xz;
    q.x += 0.13*sin(2.3*q.y+0.25*gT);
    q.y += 0.11*sin(2.5*q.x-0.21*gT+1.0);
    vec3 s = q/vec3(0.80,0.80,0.72);
    vec3 s2 = s*s; 
    float n = sqrt(sqrt(dot(s2*s2,vec3(1.0))));          // p = 4: flat sides, round corners
    float l = length(s);
    float d = mix(n,l,0.30)*0.80 - 0.775;
    d += 0.035*sin(3.1*q.x+1.7*q.z+0.3*gT);
    // second lobe growing out of the bottom, joined with a waist
    vec3 l2 = p - vec3(0.16+0.12*sin(0.37*gT), -0.60-0.07*sin(0.52*gT+1.2), -0.10);
    float e2 = length(l2/vec3(0.66,0.36,0.55))*0.42-0.42;
    float h = clamp(0.5+0.5*(e2-d)/0.20,0.0,1.0);
    d = mix(e2,d,h)-0.20*h*(1.0-h);
    return d*0.50;
}
vec3 nor(vec3 p){
    vec2 e=vec2(0.002,-0.002);
    return normalize(e.xyy*map(p+e.xyy)+e.yyx*map(p+e.yyx)+e.yxy*map(p+e.yxy)+e.xxx*map(p+e.xxx));
}
float pk(float x,float w){ x/=w; return exp(-x*x); }
// A lamp with a hard edge on one side and a long coloured falloff on the other (HDR, can go far above 1)
//   x<0: outside hard edge.  x>0: falloff; hue runs white > orange > red > pink > violet > blue
vec3 gel(float x, float hard){
    float e = smoothstep(-hard,hard,x);
    float y = x*2.6;                                  // narrow bands, thin lines like the original
    vec3 c = vec3(11.0,3.6,1.1)*exp(-y*y*10.0) + vec3(5.0,5.0,4.5)*exp(-y*y*60.0);
    c += vec3(1.5,0.04,0.05)*pk(y-0.45,0.25);
    c += vec3(0.7,0.03,0.50)*pk(y-0.95,0.28);
    c += vec3(0.10,0.01,0.45)*pk(y-1.45,0.32);
    c += vec3(0.00,0.08,0.30)*pk(y-2.00,0.34);
    c *= e;
    c += vec3(1.6,0.55,0.16)*pk(x+0.16,0.030);      // thin bright line just outside the edge
    c += vec3(0.55,0.05,0.03)*pk(x+0.42,0.10);
    return c;
}
// Brown silk softbox: dim body, blazing thin border on one side
vec3 silk(float x){
    vec3 c = vec3(0.42,0.25,0.17)*exp(-max(1.0-x,0.0)*2.6)*(1.0-smoothstep(0.97,1.03,x));      // body fades inwards, hollow middle
    c += vec3(5.0,4.3,3.5)*pk(x-1.0,0.05);
    c += vec3(1.5,0.50,0.20)*pk(x+0.35,0.035);
    c += vec3(0.75,0.06,0.05)*pk(x-1.30,0.07);
    return c;
}
float along(vec3 r, vec3 m, float w){ float d2=(2.0-2.0*dot(r,normalize(m)))/(w*w); return exp(-d2); }  // chord instead of angle, cheaper
vec3 studio(vec3 r){
    vec3 c = vec3(0.0);
    vec3 q = r + 0.10*sin(2.3*r.yzx+vec3(0.3,1.7,2.9));
    float t=gT;
    // 1 key strip, behind upper left
    { float x=(dot(q,normalize(vec3(0.70,-0.50,0.50)))+0.66+0.05*sin(0.5*t))/0.085;
      c+=gel(x,0.05)*along(r,vec3(-0.50,0.70,-0.25),0.62)*(0.05+0.95*smoothstep(-0.3,0.7,sin(0.60*t-0.4))); }
    // 2 silk, behind left
    { float x=(dot(q,normalize(vec3(0.72,-0.20,0.62)))+0.915)/0.036;
      c+=silk(x)*along(r,vec3(-0.75,0.30,-0.55),0.65)*(0.05+0.95*smoothstep(-0.1,0.7,sin(0.66*t-0.3))); }
    // 3 floor strip
    { float x=-(dot(q,normalize(vec3(0.05,0.82,0.50)))+0.72)/0.060;
      c+=gel(x,0.05)*along(r,vec3(0.0,-0.95,-0.10),0.75)*vec3(1.0,0.92,0.75)*(0.06+0.94*smoothstep(-0.4,0.6,sin(0.60*t+2.7))); }
    // 4 floor silk
    { float x=(dot(q,normalize(vec3(-0.10,0.90,0.40)))+0.93)/0.030;
      c+=silk(x)*along(r,vec3(-0.1,-0.9,-0.4),0.55); }
    // 5 small red lamp
    { vec3 m=normalize(vec3(-0.80,-0.52,-0.05)); float d=length((q-m)*vec3(1.0,1.0,1.8));
      float sd=smoothstep(-0.16,0.16,(q-m).y+0.6*(q-m).x); sd*=sd;
      float on=0.03+0.97*smoothstep(0.0,0.7,sin(0.66*t-1.2));
      c+=(vec3(1.5,0.16,0.10)*(1.0-smoothstep(0.17,0.19,d))*smoothstep(0.03,0.17,d)+vec3(3.0,1.0,0.3)*pk(d-0.185,0.008))*sd*on; }
    // 6 blue panel, out of focus
    { vec3 d=normalize(vec3(-0.36,0.36,0.86)); vec3 u=normalize(cross(vec3(0.3,1,0),d)),v=cross(d,u);
      vec2 k=vec2(dot(q,u)/0.72,dot(q,v)/0.34); k.y+=0.6*k.x*k.x-0.1;
      float s=exp(-2.6*dot(k,k))*step(0.0,dot(r,d)); s=max(s-0.06,0.0);
      c+=mix(vec3(0.0,0.10,1.6),vec3(0.0,0.50,0.85),smoothstep(0.15,-0.7,k.y))*s*(0.35+0.95*smoothstep(-0.5,0.6,sin(0.60*t+1.9))); }
    return c;
}
vec3 film(vec3 x){ return 1.0-exp(-x*0.75); }
// The bright studio: a pale grey-lavender room, lighter to the upper right, with soft pastel glows.
vec3 room(vec3 r){
    vec3 c = mix(vec3(0.76,0.78,0.87), vec3(0.98,0.99,1.0), smoothstep(-0.7,0.8,dot(r,normalize(vec3(0.55,0.55,0.6)))));
    c += vec3(-0.10,0.06,0.08)*along(r,vec3(-0.9,0.2,-0.3),0.7);    // aqua from the left
    c += vec3(0.06,-0.06,0.02)*along(r,vec3(-0.4,-0.8,0.2),0.5);    // pink from below
    c += vec3(-0.06,0.05,-0.02)*along(r,vec3(0.6,-0.6,0.3),0.5);    // mint lower right
    return c;
}
// Behind the glass: light to the upper right, lavender grey to the lower left.
vec3 backdrop(vec2 uv){
    float k = smoothstep(-1.1,0.6,0.55*uv.x+0.8*uv.y);
    return mix(vec3(0.80,0.81,0.88), vec3(0.97,0.98,0.99), k);
}
float lum(vec3 c){ return dot(c,vec3(0.3,0.55,0.15)); }
vec3 darkLook(vec3 c){ return max(film(c)-0.014,0.0)*1.02; }
vec3 shade(vec2 uv){
    vec3 ro=vec3(uv,1.6), rd=vec3(0,0,-1);
    vec3 bg=backdrop(uv)*uLight;
    if(length(uv)>1.25) return bg;
    // Nothing of the glass is further than 1.35 from the middle: start marching there.
    float z=max(0.0,1.6-sqrt(max(1.35*1.35-dot(uv,uv),0.0))),d=1.0;
    float pz=0.0;
    for(int i=0;i<90;i++){ d=map(ro+rd*z); if(d<0.0004||z>3.2) break; pz=z; z+=d; }
    if(d<0.0){ float a=pz,b=z; for(int i=0;i<10;i++){ z=0.5*(a+b); if(map(ro+rd*z)<0.0) b=z; else a=z; } d=0.0; }
    if(z>3.2||d>0.004) return bg;
    vec3 p=ro+rd*z, n=nor(p);
    float ndv=clamp(-dot(n,rd),0.0,1.0);
    float F=0.05+0.95*pow(1.0-ndv,5.0);
    vec3 col=studio(reflect(rd,n));
    // inside the glass: 2 bounces
    vec3 dir=refract(rd,n,1.0/1.33), q=p-n*0.012; float amp=1.0-F; vec3 tint=vec3(0.75,0.40,0.55);
    vec3 acc=vec3(0), exitDir=rd;
    for(int b=0;b<2;b++){
        float s=0.02;
        for(int i=0;i<24;i++){ float di=-map(q+dir*s); if(di<0.0015) break; s+=max(di,0.006); if(s>3.0) break; }
        q+=dir*s; vec3 ni=-nor(q);
        vec3 o=refract(dir,ni,1.33);
        float c0=clamp(-dot(dir,ni),0.0,1.0);
        float f=dot(o,o)<0.01?1.0:0.06+0.94*pow(1.0-c0,5.0);
        if(b==0 && f<1.0) exitDir=o;
        if(f<1.0) acc+=studio(o)*tint*amp*(1.0-f)*0.85;
        amp*=mix(f,1.0,0.25); dir=reflect(dir,ni); q+=ni*0.012;
    }
    col+=acc;
    float g=1.0-ndv;
    float side=0.35+0.65*smoothstep(0.1,0.9,abs(n.y));
    vec3 rim=col;
    rim+=vec3(0.58,0.45,0.36)*pow(g,16.0)*0.6*side;
    rim+=vec3(0.9,0.45,0.25)*pow(g,30.0)*1.6;          // the thin warm outline around the whole blob
    rim+=vec3(0.24,0.10,0.08)*pow(g,8.0)*0.15*side;
    vec3 dark=darkLook(rim*smoothstep(0.0,0.03,ndv));
    if(uLight<=0.0) return dark;
    // Pastel glass: the room seen through it, a soap-film shimmer stronger to the edges,
    // the lamps of the dark studio as white highlights, thin dark lines at the rim.
    float hue = 1.2*ndv + 0.35*sin(2.6*p.x+1.9*p.y-1.3*p.z) + 0.03*gT;
    vec3 irid = 0.5+0.5*cos(6.2832*(hue+vec3(0.0,0.33,0.67)));
    vec3 tintB = mix(vec3(1.0), irid, 0.05+0.22*g*g);
    tintB = mix(tintB, vec3(0.36,0.86,0.88), 0.75*pow(g,2.2));          // aqua towards the edges
    vec3 through = mix(room(exitDir), vec3(1.0), 0.45)*tintB*1.05;       // the glass glows whiter than the room
    vec3 glass = mix(through, room(reflect(rd,n)), F);
    glass += vec3(1.0,1.0,1.02)*clamp(lum(col)*0.55,0.0,1.0);           // highlights where the black one has lines
    glass = mix(glass, vec3(0.16,0.22,0.42), 0.85*pow(g,14.0));          // dark outline
    return mix(dark, clamp(glass,0.0,1.0), uLight);
}
void main(){
    setup(pingpong(uTime));
    vec3 c=vec3(0);
    for(int i=0;i<AA;i++)for(int j=0;j<AA;j++){
        vec2 f=gl_FragCoord.xy+(vec2(i,j)+0.5)/float(AA)-0.5;
        vec2 uv=(vec2(f.x,uRes.y-f.y)-CENTER*uRes)/min(uRes.x,uRes.y); uv.y=-uv.y; // short side: also right on a sideways tablet
        c+=shade(uv);
    }
    c/=float(AA*AA);
    fragColor=vec4(c,1);
}
