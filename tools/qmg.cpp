// Decodes a Samsung .qmg picture with the phone's own Skia (libhwui, Android 9).
extern "C" { int printf(const char*,...); void* malloc(unsigned long); void* fopen(const char*,const char*); unsigned long fwrite(const void*,unsigned long,unsigned long,void*); int fclose(void*); [[noreturn]] void exit(int);
[[noreturn]] void __libc_init(void*,void(*)(),int(*)(int,char**,char**),void const*); }
struct P { void* p; ~P() {} };
struct Info { void* cs; int w, h, ct, at; };
P fromFile(const char*) asm("_ZN6SkData16MakeFromFileNameEPKc");
P makeCodec(P, void*) asm("_ZN7SkCodec12MakeFromDataE5sk_spI6SkDataEP16SkPngChunkReader");
int getPixels(void*, const Info&, void*, unsigned long, const void*) asm("_ZN7SkCodec9getPixelsERK11SkImageInfoPvmPKNS_7OptionsE");
int main(int c, char** v, char**) {
  if (c < 4) return 2;
  int s = 0; for (char* q = v[3]; *q; q++) s = s * 10 + *q - '0';
  P codec = makeCodec(fromFile(v[1]), nullptr);
  if (!codec.p) { printf("no codec\n"); return 1; }
  Info i{nullptr, s, s, 4, 2};
  unsigned char* px = (unsigned char*)malloc((unsigned long)s * s * 4);
  int r = getPixels(codec.p, i, px, s * 4ul, nullptr);
  printf("result %d\n", r); if (r) return 1;
  void* f = fopen(v[2], "w"); fwrite(px, s * 4ul, s, f); fclose(f); return 0;
}
struct Ctors { void (**a)(), (**b)(), (**c)(); };
static void (*none[])() = {(void(*)())-1, 0};
static const Ctors ct{none, none, none};
extern "C" void start2(void* sp) { __libc_init(sp, nullptr, main, &ct); }
asm(".globl _start\n_start: mov x0, sp\n b start2\n");
