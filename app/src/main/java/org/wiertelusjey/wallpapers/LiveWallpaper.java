package org.wiertelusjey.wallpapers;

import android.app.KeyguardManager;
import android.animation.ValueAnimator;
import android.app.WallpaperColors;
import android.app.WallpaperManager;
import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.hardware.display.DisplayManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.provider.Settings;
import android.service.wallpaper.WallpaperService;
import android.view.Display;
import android.view.MotionEvent;
import android.view.SurfaceHolder;

import java.io.IOException;
import java.io.InputStream;

/**
 * Runs a scene as live wallpaper. Samsung's lock screen tells its wallpapers
 * when to change; here that comes from the screen and unlock broadcasts, so it
 * works on any phone.
 */
abstract class LiveWallpaper extends WallpaperService {
    interface Scene {
        void visible(boolean visible);
        void black();
        void lock();
        void home();
        void touch(MotionEvent event);
        void destroy();

        /** New or changed surface. Not needed with a GLSurfaceView, which listens itself. */
        default void surface(SurfaceHolder holder) {}

        default void surfaceGone() {}

        /** Dark edition fade changed (0 = normal, 1 = dark). */
        default void darkChanged() {}

        /** Enters or leaves always-on display mode. */
        default void aod(boolean active) {}

        /** Advances the slow always-on display movement (at most 1/sec). */
        default void aodTick(int step) {}
    }

    /** Whether this wallpaper needs its phone's pack; most animated ones carry their files in the app. */
    boolean needsPack() {
        return false;
    }

    /** Whether this wallpaper has an always-on display mode. */
    boolean supportsAod() {
        return false;
    }

    /** Called after the surface holder is ready. */
    abstract Scene createScene(SurfaceHolder holder);

    /** The picture in assets/thumb with the same colours. */
    abstract String picture();

    private SceneEngine currentEngine;

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (currentEngine != null) currentEngine.syncDark(true);
    }

    @Override
    public Engine onCreateEngine() {
        currentEngine = new SceneEngine();
        return currentEngine;
    }

    private final class SceneEngine extends Engine {
        private static final long DEMO_MILLIS = 4000;
        private static final long WATCH_MILLIS = 50;
        private static final long STAY_MILLIS = 2000;
        private static final long AOD_TICK_MILLIS = 1000;

        private final Handler handler = new Handler(Looper.getMainLooper());
        private final Runnable demo = this::demoStep;
        private Scene scene;
        private boolean demoLocked;
        /** The lock screen is leaving, though the system still reports it. */
        private boolean unlocking;
        private boolean dark;
        private float strength;
        private ValueAnimator darkFade;
        private final Runnable watch = this::follow;
        private boolean deviceLocked;
        private boolean staysOnLockScreen;
        private final Runnable check = this::checkLeft;
        private DisplayManager displayManager;
        private int lastDisplayState = Display.STATE_UNKNOWN;
        private boolean inAod;
        private boolean leftAod;
        private int aodStep;
        private final Runnable aodTicker = new Runnable() {
            @Override
            public void run() {
                if (!inAod) return;
                int state = readDisplayState();
                if (!isAodState(state)) {
                    onDisplayState(state);
                    return;
                }
                scene.aodTick(++aodStep);
                handler.postDelayed(this, AOD_TICK_MILLIS);
            }
        };
        private final DisplayManager.DisplayListener displayListener = new DisplayManager.DisplayListener() {
            @Override public void onDisplayAdded(int displayId) {}
            @Override public void onDisplayRemoved(int displayId) {}

            @Override
            public void onDisplayChanged(int displayId) {
                if (displayId != Display.DEFAULT_DISPLAY) return;
                int state = readDisplayState();
                if (state == lastDisplayState) return;
                lastDisplayState = state;
                onDisplayState(state);
            }
        };
        private final BroadcastReceiver screen = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (Intent.ACTION_SCREEN_OFF.equals(intent.getAction())) {
                    int state = readDisplayState();
                    if (isAodState(state) && canUseAod()) enterAod();
                    else sleep();
                } else if (Intent.ACTION_USER_PRESENT.equals(intent.getAction())) {
                    unlock();
                } else {
                    if (isAwake(readDisplayState())) exitAod();
                    if (!inAod) follow();
                }
            }
        };

        @Override
        public void onCreate(SurfaceHolder holder) {
            super.onCreate(holder);
            setTouchEventsEnabled(true);
            DarkPass.black = isBlack();
            dark = !DarkPass.black && DarkEdition.isDark(LiveWallpaper.this);
            strength = DarkEdition.strength(LiveWallpaper.this, picture());
            DarkPass.amount = dark ? strength : 0f;
            // After "remove" or on a restored phone the pack can be missing.
            scene = !needsPack() || Packs.ready(LiveWallpaper.this, Packs.idOf(picture())) ? createScene(holder) : new Still();
            if (!isPreview()) {
                IntentFilter filter = new IntentFilter(Intent.ACTION_SCREEN_OFF);
                filter.addAction(Intent.ACTION_SCREEN_ON);
                filter.addAction(Intent.ACTION_USER_PRESENT);
                registerReceiver(screen, filter);
                displayManager = (DisplayManager) getSystemService(Context.DISPLAY_SERVICE);
                if (displayManager != null) {
                    lastDisplayState = readDisplayState();
                    displayManager.registerDisplayListener(displayListener, handler);
                }
            }
        }

        @Override
        public void onSurfaceChanged(SurfaceHolder holder, int format, int width, int height) {
            super.onSurfaceChanged(holder, format, width, height);
            scene.surface(holder);
        }

        @Override
        public void onSurfaceDestroyed(SurfaceHolder holder) {
            scene.surfaceGone();
            super.onSurfaceDestroyed(holder);
        }

        @Override
        public void onDestroy() {
            inAod = false;
            handler.removeCallbacksAndMessages(null);
            if (currentEngine == this) currentEngine = null;
            if (darkFade != null) darkFade.cancel();
            if (displayManager != null) displayManager.unregisterDisplayListener(displayListener);
            if (!isPreview()) unregisterReceiver(screen);
            super.onDestroy();
            scene.destroy();
        }

        @Override
        public void onVisibilityChanged(boolean visible) {
            super.onVisibilityChanged(visible);
            if (visible) {
                if (isAwake(readDisplayState())) exitAod();
                if (inAod) return;
                syncDark(false);
                scene.visible(true);
                handler.removeCallbacks(demo);
                handler.removeCallbacks(watch);
                if (isPreview()) demoStep();
                else follow();
                return;
            }
            handler.removeCallbacks(demo);
            handler.removeCallbacks(watch);
            // Keep the GL surface alive while AOD is active, even if the system reports hidden.
            if (inAod) return;
            if (canUseAod() && isAodState(readDisplayState())) {
                enterAod();
                return;
            }
            scene.visible(false);
        }

        private boolean canUseAod() {
            if (isPreview() || !supportsAod() || !AodSetting.isEnabled(LiveWallpaper.this)) return false;
            if (Build.VERSION.SDK_INT >= 34 && (getWallpaperFlags() & WallpaperManager.FLAG_LOCK) == 0) return false;
            return true;
        }

        private int readDisplayState() {
            if (displayManager == null) return Display.STATE_UNKNOWN;
            Display display = displayManager.getDisplay(Display.DEFAULT_DISPLAY);
            return display != null ? display.getState() : Display.STATE_UNKNOWN;
        }

        private boolean isDozeState(int state) {
            return state == Display.STATE_DOZE || state == Display.STATE_DOZE_SUSPEND;
        }

        /**
         * Samsung keeps the display ON for about 4 seconds while its AOD clock
         * moves into place, DOZE only comes after. Show the AOD look already then.
         * If the AOD does not come after all (pocket, schedule), the display goes OFF.
         */
        private boolean aodComing(int state) {
            if (state != Display.STATE_ON || getSystemService(PowerManager.class).isInteractive()) return false;
            ContentResolver resolver = getContentResolver();
            return Settings.System.getInt(resolver, "aod_mode", 0) == 1
                    && Settings.System.getInt(resolver, "aod_tap_to_show_mode", 0) == 0;
        }

        private boolean isAodState(int state) {
            return isDozeState(state) || aodComing(state);
        }

        private boolean isAwake(int state) {
            return state == Display.STATE_ON && !aodComing(state);
        }

        private void onDisplayState(int state) {
            if (isAodState(state)) {
                if (canUseAod()) enterAod();
            } else if (inAod) {
                exitAod();
                if (state == Display.STATE_OFF) sleep();
                else follow();
            }
        }

        private void enterAod() {
            if (inAod) return;
            inAod = true;
            unlocking = false;
            deviceLocked = getSystemService(KeyguardManager.class).isDeviceSecure();
            aodStep = 0;
            handler.removeCallbacks(check);
            handler.removeCallbacks(watch);
            handler.removeCallbacks(aodTicker);
            if (darkFade != null) darkFade.cancel();
            DarkPass.black = true;
            DarkPass.amount = 0f;
            scene.aod(true);
            handler.postDelayed(aodTicker, 100);
        }

        /** Back to the normal look, the caller says which one. */
        private void exitAod() {
            if (!inAod) return;
            inAod = false;
            leftAod = true;
            handler.removeCallbacks(aodTicker);
            DarkPass.black = isBlack();
            dark = !DarkPass.black && DarkEdition.isDark(LiveWallpaper.this);
            DarkPass.amount = dark ? strength : 0f;
            scene.aod(false);
            scene.visible(isVisible());
            scene.darkChanged();
        }

        private boolean isBlack() {
            // The S10+, Note 10+, Note 9 Reimagined and S20 Reimagined do not have a background to leave out.
            return DarkEdition.mode(LiveWallpaper.this) == DarkEdition.BLACK
                    && !picture().startsWith("s10_") && !picture().startsWith("n10_")
                    && !picture().startsWith("n9_re_") && !picture().startsWith("s20_re_");
        }

        private void syncDark(boolean animate) {
            boolean black = isBlack();
            boolean next = !black && DarkEdition.isDark(LiveWallpaper.this);
            if (next == dark && black == DarkPass.black) return;
            DarkPass.black = black;
            dark = next;
            if (darkFade != null) darkFade.cancel();
            if (animate && isVisible()) {
                darkFade = ValueAnimator.ofFloat(DarkPass.amount, next ? strength : 0f);
                darkFade.setDuration(600);
                darkFade.addUpdateListener(a -> {
                    DarkPass.amount = (float) a.getAnimatedValue();
                    scene.darkChanged();
                });
                darkFade.start();
            } else {
                DarkPass.amount = next ? strength : 0f;
                scene.darkChanged();
            }
            if (Build.VERSION.SDK_INT >= 27) notifyColorsChanged();
        }

        /** Shows what fits: nothing, the lock screen or the home screen look. */
        private void follow() {
            handler.removeCallbacks(watch);
            int state = readDisplayState();
            if (!unlocking && isAodState(state) && canUseAod()) {
                enterAod();
                return;
            }
            if (!getSystemService(PowerManager.class).isInteractive()) {
                sleep();
            } else if (!unlocking && getSystemService(KeyguardManager.class).isKeyguardLocked()) {
                if (justAuthenticated()) {
                    unlock();
                    handler.postDelayed(check, STAY_MILLIS);
                    return;
                }
                if (leftAod) scene.black(); // so the start animation runs again
                leftAod = false;
                scene.lock();
                // For systems without the early command below. The unlock
                // broadcast comes when the home screen is already there.
                if (isVisible()) handler.postDelayed(watch, WATCH_MILLIS);
            } else {
                leftAod = false;
                scene.home();
            }
        }

        /**
         * The finger or PIN was just accepted. Phones without the early command
         * (Xiaomi) report this half a second before the lock screen is gone.
         */
        private boolean justAuthenticated() {
            boolean locked = getSystemService(KeyguardManager.class).isDeviceLocked();
            boolean opened = deviceLocked && !locked;
            deviceLocked = locked;
            return opened && !staysOnLockScreen;
        }

        /** Some phones stay on the lock screen after recognising a face. Then that sign is of no use. */
        private void checkLeft() {
            if (!unlocking || !getSystemService(KeyguardManager.class).isKeyguardLocked()) return;
            staysOnLockScreen = true;
            unlocking = false;
            follow();
        }

        private void sleep() {
            unlocking = false;
            leftAod = false;
            // So a finger on the dark screen counts too: it wakes up with the lock open.
            deviceLocked = getSystemService(KeyguardManager.class).isDeviceSecure();
            handler.removeCallbacks(check);
            handler.removeCallbacks(watch);
            scene.black();
        }

        private void unlock() {
            exitAod();
            leftAod = false;
            unlocking = true;
            handler.removeCallbacks(watch);
            scene.home();
        }

        @Override
        public Bundle onCommand(String action, int x, int y, int z, Bundle extras, boolean result) {
            if (!isPreview() && action != null) {
                switch (action) {
                    case "android.wallpaper.keyguardgoingaway": // start of the unlock, newer Android
                    case "ACTION_UNLOCK": // the same from Samsung's lock screen
                        unlock();
                        break;
                    default:
                }
            }
            return super.onCommand(action, x, y, z, extras, result);
        }

        /** The preview changes between both looks. */
        private void demoStep() {
            demoLocked = !demoLocked;
            if (demoLocked) scene.lock();
            else scene.home();
            handler.postDelayed(demo, DEMO_MILLIS);
        }

        @Override
        public void onTouchEvent(MotionEvent event) {
            scene.touch(event);
        }

        /**
         * The system colours its icons and text after this. It must be the home
         * screen look: the clouds of the Note 8 lock screen are bright, but on the
         * home screen the clock stands on a dark sky.
         */
        @Override
        public WallpaperColors onComputeColors() {
            if (Build.VERSION.SDK_INT < 27) return null;
            try (InputStream in = getAssets().open(Catalog.thumb(homePicture()))) {
                Bitmap bitmap = BitmapFactory.decodeStream(in);
                if (dark) bitmap = DarkEdition.apply(bitmap, strength);
                WallpaperColors colors = WallpaperColors.fromBitmap(bitmap);
                boolean brightTop = !DarkPass.black && topLuminance(bitmap) > 0.45f;
                if (Build.VERSION.SDK_INT < 31) {
                    // No way to give the hint here, but without one the text is white.
                    return brightTop ? colors : new WallpaperColors(
                            colors.getPrimaryColor(), colors.getSecondaryColor(), colors.getTertiaryColor());
                }
                int hints = colors.getColorHints() & ~WallpaperColors.HINT_SUPPORTS_DARK_TEXT;
                if (brightTop) hints |= WallpaperColors.HINT_SUPPORTS_DARK_TEXT;
                return new WallpaperColors(colors.getPrimaryColor(), colors.getSecondaryColor(),
                        colors.getTertiaryColor(), hints);
            } catch (IOException e) {
                return null;
            }
        }

        private String homePicture() {
            // The S10+, Note 10+, Note 9 Reimagined and S20 Reimagined show the same thumb on both screens.
            return picture().startsWith("s10_") || picture().startsWith("n10_") || picture().startsWith("n9_re_")
                    || picture().startsWith("s20_re_")
                    ? picture() : picture().replace("_lock_", "_home_");
        }

        /** Brightness behind the status bar. */
        private float topLuminance(Bitmap bitmap) {
            int height = Math.max(1, bitmap.getHeight() / 16);
            float sum = 0;
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < bitmap.getWidth(); x += 4) sum += Color.luminance(bitmap.getPixel(x, y));
            }
            return sum / (height * ((bitmap.getWidth() + 3) / 4));
        }
    }

    /** The small preview picture, for when the pack is not there. */
    private final class Still implements Scene {
        @Override
        public void surface(SurfaceHolder holder) {
            Canvas canvas = holder.lockCanvas();
            if (canvas == null) return;
            try (InputStream in = getAssets().open(Catalog.thumb(picture()))) {
                Bitmap bitmap = BitmapFactory.decodeStream(in);
                int size = Math.max(canvas.getWidth(), canvas.getHeight());
                int left = (canvas.getWidth() - size) / 2, top = (canvas.getHeight() - size) / 2;
                canvas.drawBitmap(bitmap, null, new Rect(left, top, left + size, top + size), new Paint(Paint.FILTER_BITMAP_FLAG));
            } catch (IOException e) {
                canvas.drawColor(Color.BLACK);
            } finally {
                holder.unlockCanvasAndPost(canvas);
            }
        }

        @Override public void visible(boolean visible) {}
        @Override public void black() {}
        @Override public void lock() {}
        @Override public void home() {}
        @Override public void touch(MotionEvent event) {}
        @Override public void destroy() {}
    }
}
