# Makes render.html from bubbles.html: the canvas holds a packed frame,
# front layers (2-3) premultiplied colour | their alpha (top) and layers 0-1 over the background (bottom), both half size.
import sys
s = open(sys.argv[1]).read()
def rep(a, b, n=1):
    global s
    assert s.count(a) == n, (a, s.count(a)); s = s.replace(a, b)
rep("let R=[],z=0,", "let W=1440,H=3200,R=[],z=0,")
rep("const size=()=>{[cv.width,cv.height]=sizes[z];", "const size=()=>{[W,H]=sizes[z];cv.width=W*3/2;cv.height=H;")
rep("const w=cv.width,h=cv.height,a=h/w", "const w=W,h=H,a=h/w")
rep("g.viewport(0,0,dst?dst.w:cv.width,dst?dst.h:cv.height)", "g.viewport(...(dst?[0,0,dst.w,dst.h]:VP))")
rep("l.b*cv.width/cv.height", "l.b*W/H")
rep("l.b*.25*cv.width/cv.height", "l.b*.25*W/H")
rep("const E=g.createVertexArray();let big=null;", "const E=g.createVertexArray();let big=null,VP=[0,0,1,1],BK=null,FR=null;\nconst PA=prog('#version 300 es\\nprecision highp float;in vec2 uv;uniform sampler2D t;out vec4 o;void main(){o=vec4(vec3(clamp(texture(t,uv).a,0.,1.)),1);}');")
rep("let A=R[4],B=R[5];", "let A=R[4],B=R[5];if(!BK||BK.w!=W>>1){BK=fbo(W>>1,H>>1);FR=fbo(W,H)}g.bindFramebuffer(g.FRAMEBUFFER,FR.f);g.clearColor(0,0,0,0);g.clear(g.COLOR_BUFFER_BIT);")
rep("LY.forEach((l,L)=>{const q=place", "LY.forEach((l,L)=>{if(L==2)full(PC,A,BK);const q=place")
rep("  full(PC,src,A,true)});\n full(PF,A,null)};", "  full(PC,src,A,true);if(L>=2)full(PC,src,FR,true)});\n VP=[0,0,W,H];full(PF,FR,null);VP=[W,H>>1,W>>1,H>>1];full(PA,FR,null);VP=[W,0,W>>1,H>>1];full(PF,BK,null)};")
rep("await log('ms '", "const di=g.getExtension('WEBGL_debug_renderer_info');await log((di?g.getParameter(di.UNMASKED_RENDERER_WEBGL):'?')+' ms '")
# a frame upload that fails is tried again instead of ending the render
rep("await fetch('/f?'", "await rf('/f?'")
rep("const E=g.createVertexArray();", "const rf=async(u,o)=>{for(let i=0;;i++){try{return await fetch(u,o)}catch(e){if(i>8)throw e;await new Promise(r=>setTimeout(r,1000))}}};\nconst E=g.createVertexArray();")
open(sys.argv[2], "w").write(s)
