# S8 S9 Note Wallpapers

The original wallpapers of the Galaxy S8, S9, S10+, Note 8, Note 9, Note 10+, S20 and S21 Ultra in one Android app, and our own Reimagined ones.

- 27 animated ones with Samsung's own animation: S8 (6), Note 8 (4), S9 (5), Note 9 (5), S10+ (7, including Mix). They change between lock and home screen when unlocking and follow the movement of the device
- Reimagined, our own designs:
  - Note 9 Reimagined (5 colours): thin contour lines on pure black made from Samsung's Note 9 lock picture, zooms in on unlock like the S9; regenerate data and thumbs with `python3 tools/n9_reimagined.py`
  - Note 10 Reimagined (Silver, Black): real 3D glass, drawn live, reacts to tilting and swiping
  - S20 Reimagined: the petal field of the S20 in 3D, drawn live (White, Black). The petals lean when the phone tilts, brush over under a finger, a gust goes over them on unlock, and a shake brings new colours. Plus 12 glass bubble loops in six styles, ray traced on a PC
- 119 pictures: lock screens, home screens, DeX and the extra ones, 2560x2560 or larger
- Dark edition for all live wallpapers and stills (Automatic with dark theme, Always, or Off), and a black edition of the S8 to Note 9 animations: only shapes and particles on black
- Always-on display mode for Note 9 Reimagined, S8, Note 8 and S9 live wallpapers: slowly moving shapes and particles on pure black when the phone supports showing the lock screen wallpaper on AOD
- Phones and tablets, upright and sideways
- Set as home screen, lock screen or both. On a phone, drag the picture to choose the visible part
- No ads, no other libraries. The only permissions are setting the wallpaper and, in the lite version, internet for the downloads
- Android 8.0 and newer

<img src="docs/phone.png" height="420"> <img src="docs/tablet.png" height="420">

## Install

Take the APK from [Releases](../../releases):

- `wallpapers-<version>_lite.apk`, about 55 MB, has the animated wallpapers inside and loads the pictures and bubble videos of a phone when you open it (from the `packs` release here)
- `wallpapers-<version>_full.apk` has everything inside and needs no download

Version 3.0 is signed with a new key. If you have an older version, uninstall it first.

## Build

Needs JDK 17 or newer and the Android SDK (platform 36). Set `ANDROID_HOME`, then:

```
./gradlew assembleFullRelease
```

The APK is in `app/build/outputs/apk/full/release/`. Releases are built by the Release workflow (Actions tab, with a tag like `v3.0`) and signed with the private key in the repository secrets. A build without that key is signed with `app/shared.keystore` from the repo instead; it works, but does not install over an official release.

### Lite version with downloads

`lite` is the same app without the pictures and bubble videos; the files of the animated wallpapers are in both (`app/src/main/assets/anim/`), so those work without a download. It loads the pictures of a phone when somebody wants them, and checks them with the hashes in `packs.json`. The packs are the files of the GitHub release `packs`; their names hold their hash, so new packs never break older apps.

1. `python3 tools/packs.py` after every change in `packs/`. It writes the zips to `build/packs/`
2. `gh release upload packs build/packs/*.zip --clobber`
3. `./gradlew assembleLiteRelease` (another place: `-PpacksUrl=https://server/folder/`)

## Where the pictures come from

| Pictures | File in the system image | Names there |
|---|---|---|
| S8 lock screen | `priv-app/SystemUI/SystemUI.apk` | `keyguard_default_wallpaper*` |
| S8 home, dunes | `priv-app/wallpaper-res/wallpaper-res.apk` | `default_wallpaper*`, `essential_built_in_wallpaper_1..6` |
| S9 lock screen | `system/priv-app/SystemUI/SystemUI.apk` | `keyguard_default_wallpaper*` |
| S9 home, extra | `system/priv-app/wallpaper-res/wallpaper-res.apk` | `default_wallpaper*`, `essential_built_in_wallpaper_1..5` |
| Note 8, Note 9 | same places | same names |
| S10+ | `system/priv-app/wallpaper-res`, `system/priv-app/MultipleWallpaperResource` | `wallpaper_001..006`, `wallpaper_1..10` and colours |
| Note 10+ | `system/priv-app/wallpaper-res` | `wallpaper_001..012`, `video_silver.mp4`, `video_essential.mp4` |

The pictures in `packs/` are JPEG 4:4:4 with quality 95, made with `tools/compress.py` from lossless ones. Soft gradients move by about 1 of 256 steps at most, so there are no stripes. The lossless S8 and S9 ones are in the git history (tag `v1.3`, `app/src/main/assets/full`). The DeX pictures are left out.

The S8 and Note 8 files, except the pink S8 lock screen, are `.qmg`, Samsung's own picture format. They were decoded with the phone's own `libhwui.so` and saved as lossless WebP. `tools/qmg.cpp` is the small program for that; it runs under `qemu-aarch64` with the libraries of the S8 image:

```
clang++ --target=aarch64-linux-android28 -fuse-ld=lld -nostdlib -fno-exceptions \
  -fno-stack-protector -fPIE -pie -O1 -Wl,--dynamic-linker=/system/bin/linker64 \
  -Wl,--allow-shlib-undefined qmg.cpp $LIB/libhwui.so $LIB/libc.so $LIB/libdl.so $LIB/libm.so -o qmg
qemu-aarch64-static -L root -E LD_LIBRARY_PATH=/system/lib64 qmg in.qmg out.rgba 2960
```

`root` holds `system/bin/linker64` and `system/lib64` from the image, `$LIB` is that `lib64` folder. The output is raw RGBA. The last number is the width of the picture.

## The animated ones

`s8/`, `s9/`, `n8/`, `n9/`, `anim/` and `sine/` are Samsung's own code from `com.android.systemui.infinity` in the SystemUI.apk of each phone, decompiled and changed as little as possible, with its textures, shaders and shapes. `LiveWallpaper.java`, the four `*Live.java` and `Gyro.java` are new and connect it to normal Android: Samsung's lock screen sends its own commands for lock and unlock, here the screen and unlock broadcasts are used. The always-on display part is left out.

The Note 8 code is not in the APK but in `oat/arm64/SystemUI.vdex`. `vdexExtractor` gets it out, and `tools/cdex.py` turns its compact dex files into normal ones for jadx.

The S10+ animated ones (`S10Live.java`) reproduce Samsung's `TiltColorController` effect: enter animation (hue, saturation, scale, alpha) on wake to the lock screen and gyroscope-driven hue shift and pan. Mix cycles through `s10_extra_1..10` on each wake.

Note 10 Reimagined (`N10ReLive.java`, `n10re_scene_frag.glsl`) is new: raymarched 3D glass, drawn live. The original Note 10+ videos are no longer in the app.

S20 Reimagined is new too, made from the WebGL demos in `tools/s20/`. The petals (`PetalField.kt`, `PetalRenderer.kt`, `s20_petal_*.glsl`) are `petals.html` ported 1:1 and drawn live; the same seed gives the same petals as the script. The bubbles are ray traced, too slow for a phone, so `tools/s20/render.sh` renders a 20 second loop on the PC's GPU. Each frame holds the front glass, its alpha and the blurred back bubbles; `BubbleScene.java` puts them together so the layers can move apart when the phone tilts.

## Adding a picture

Put it in `packs/<phone>/`, a 480x480 WebP with the same name in `app/src/main/assets/thumb/`, both square, and add the name in `Catalog.java`. Then run `tools/packs.py`.

## Rights

The pictures and the animation code belong to Samsung. This is a private project; ask yourself about the rights before sharing it in public.
