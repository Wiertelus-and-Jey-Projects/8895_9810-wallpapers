"""Compact dex (Android 9) to plain dex, only the classes that match."""
import struct,sys,re,zlib,hashlib
src,dst,pat=sys.argv[1:]; b=open(src,'rb').read(); u4=lambda o:struct.unpack_from('<I',b,o)[0]; u2=lambda o:struct.unpack_from('<H',b,o)[0]
assert b[:4]==b'cdex'
sig=['ss','so','ts','to','ps','po','fs','fo','ms','mo','cs','co','ds','do']; H=dict(zip(sig,struct.unpack_from('<14I',b,0x38))); D=H['do']
print({k:hex(v) for k,v in H.items()}, len(b))
def uleb(o):
    r=s=0
    while 1:
        x=b[o]; o+=1; r|=(x&127)<<s; s+=7
        if x<128: return r,o
def enc(v):
    r=b''
    while 1:
        x=v&127; v>>=7
        if v: r+=bytes([x|128])
        else: return r+bytes([x])
def string(i):
    o=D+u4(H['so']+4*i); _,o=uleb(o); return b[o:b.index(0,o)].decode('utf8','replace')
typ=lambda i:string(u4(H['to']+4*i))
head=max(H['co']+32*H['cs'],0x70)
keep=[i for i in range(H['cs']) if re.search(pat,typ(u4(H['co']+32*i)))]
print(len(keep),'classes')
main=bytearray(b[:head]); ND=(head+15)&~15; main+=bytes(ND-head); data=bytearray(b[D:]); 
def al():
    while len(data)%4: data.append(0)
def code(o):
    o+=D; f=u2(o); c=u2(o+2); n=c>>5; r,i,ou,t=f>>12&15,f>>8&15,f>>4&15,f&15; p=o
    if c&31:
        if c&16: p-=2; n+=u2(p); p-=2; n+=u2(p)<<16
        if c&1: p-=2; r+=u2(p)
        if c&2: p-=2; i+=u2(p)
        if c&4: p-=2; ou+=u2(p)
        if c&8: p-=2; t+=u2(p)
    r+=i; al(); at=len(data); ins=b[o+4:o+4+2*n]
    data.extend(struct.pack('<4HII',r,i,ou,t,0,n)+ins)
    if t:
        if n&1: data.extend(b'\0\0')
        q=(o+4+2*n+3)&~3; h=q+8*t; e=h; cnt,e=uleb(e)
        for _ in range(cnt):
            x=s=0
            while 1:
                y=b[e]; e+=1; x|=(y&127)<<s; s+=7
                if y<128: break
            if y&64: x-=1<<s
            for _ in range(abs(x)): _,e=uleb(e); _,e=uleb(e)
            if x<=0: _,e=uleb(e)
        data.extend(b[q:e])
    return ND+at
for i in range(H['ss']): struct.pack_into('<I',main,H['so']+4*i,ND+u4(H['so']+4*i))
for i in range(H['ps']):
    o=H['po']+12*i+8
    if u4(o): struct.pack_into('<I',main,o,ND+u4(o))
defs=b''
for i in keep:
    d=list(struct.unpack_from('<8I',b,H['co']+32*i)); d[3]=d[3] and ND+d[3]; d[5]=0; d[7]=d[7] and ND+d[7]
    if d[6]:
        o=D+d[6]; n=[]; 
        for _ in range(4): v,o=uleb(o); n.append(v)
        out=b''.join(map(enc,n))
        for k in range(n[0]+n[1]):
            a,o=uleb(o); f,o=uleb(o); out+=enc(a)+enc(f)
        for k in range(n[2]+n[3]):
            a,o=uleb(o); f,o=uleb(o); c,o=uleb(o); out+=enc(a)+enc(f)+enc(code(c) if c else 0)
        d[6]=ND+len(data); data+=out
    defs+=struct.pack('<8I',*d)
main[H['co']:H['co']+len(defs)]=defs
al(); mo=ND+len(data); data+=struct.pack('<I',1)+struct.pack('<HHII',0,0,1,0)
main[:8]=b'dex\n039\0'; out=main+data
struct.pack_into('<IIIIII',out,0x20,len(out),0x70,0x12345678,0,0,mo); struct.pack_into('<I',out,0x60,len(keep)); struct.pack_into('<II',out,0x68,len(data),ND)
out[12:32]=hashlib.sha1(out[32:]).digest(); struct.pack_into('<I',out,8,zlib.adler32(bytes(out[12:]))); open(dst,'wb').write(out)
