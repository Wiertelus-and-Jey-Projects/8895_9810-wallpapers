# S8 + S9 Wallpapers

The original wallpapers of the Galaxy S8/S8+ (Exynos 8895) and S9/S9+ (Exynos 9810) in one small Android app.

- 41 pictures: 22 from the S8, 19 from the S9, with the lock screen, home screen, extra and DeX ones
- 11 animated ones: 6 from the S8 (stripes and floating particles) and 5 from the S9 (moving shapes). They change between lock and home screen when unlocking and follow the movement of the device
- Full size and lossless: S8 2960x2960, S9 2560x2560, DeX 1920x1920
- Phones and tablets, upright and sideways
- Set as home screen, lock screen or both. On a phone, drag the picture to choose the visible part
- No internet, no ads, no other libraries. The only permission is setting the wallpaper
- Android 8.0 and newer

<img src="docs/phone.png" height="420"> <img src="docs/tablet.png" height="420">

## Install

Take the APK from [Releases](../../releases). It has about 320 MB, because the soft gradients would get visible stripes with normal compression.

## Build

Needs JDK 17 or newer and the Android SDK (platform 36). Set `ANDROID_HOME`, then:

```
./gradlew assembleRelease
```

The APK is in `app/build/outputs/apk/release/`. The signing key `app/shared.keystore` is in the repo on purpose, so everybody's builds can update each other. If this repo or the app ever becomes public, make a new private key first.

## Where the pictures come from

| Pictures | File in the system image | Names there |
|---|---|---|
| S8 lock screen | `priv-app/SystemUI/SystemUI.apk` | `keyguard_default_wallpaper*` |
| S8 home, dunes, DeX | `priv-app/wallpaper-res/wallpaper-res.apk` | `default_wallpaper*`, `essential_built_in_wallpaper_1..6`, `dex_wallpaper_1..4` |
| S9 lock screen | `system/priv-app/SystemUI/SystemUI.apk` | `keyguard_default_wallpaper*` |
| S9 home, extra, DeX | `system/priv-app/wallpaper-res/wallpaper-res.apk` | `default_wallpaper*`, `essential_built_in_wallpaper_1..5`, `dex_wallpaper_1..4` |

The S9 files are unchanged. The S8 files, except the pink lock screen, are `.qmg`, Samsung's own picture format. They were decoded with the phone's own `libhwui.so` and saved as lossless WebP. `tools/qmg.cpp` is the small program for that; it runs under `qemu-aarch64` with the libraries of the S8 image:

```
clang++ --target=aarch64-linux-android28 -fuse-ld=lld -nostdlib -fno-exceptions \
  -fno-stack-protector -fPIE -pie -O1 -Wl,--dynamic-linker=/system/bin/linker64 \
  -Wl,--allow-shlib-undefined qmg.cpp $LIB/libhwui.so $LIB/libc.so $LIB/libdl.so $LIB/libm.so -o qmg
qemu-aarch64-static -L root -E LD_LIBRARY_PATH=/system/lib64 qmg in.qmg out.rgba 2960
```

`root` holds `system/bin/linker64` and `system/lib64` from the image, `$LIB` is that `lib64` folder. The output is raw RGBA. The last number is the width of the picture.

## The animated ones

`s8/`, `s9/`, `anim/` and `sine/` are Samsung's own code from `com.android.systemui.infinity` in both SystemUI.apk, decompiled and changed as little as possible, with its textures, shaders and shapes. `LiveWallpaper.java`, `S8Live.java`, `S9Live.java` and `Gyro.java` are new and connect it to normal Android: Samsung's lock screen sends its own commands for lock and unlock, here the screen and unlock broadcasts are used. The always-on display part is left out.

## Adding a picture

Put the full picture in `app/src/main/assets/full/`, a 480x480 one with the same name in `assets/thumb/`, both square and `.webp`, and add the name in `Catalog.java`.

## Rights

The pictures and the animation code belong to Samsung. This is a private project; ask yourself about the rights before sharing it in public.
