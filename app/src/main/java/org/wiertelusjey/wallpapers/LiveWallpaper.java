package org.wiertelusjey.wallpapers;

import android.app.KeyguardManager;
import android.app.WallpaperColors;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.service.wallpaper.WallpaperService;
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
    }

    /** Called after the surface holder is ready. */
    abstract Scene createScene(SurfaceHolder holder);

    /** The picture in assets/thumb with the same colours. */
    abstract String picture();

    @Override
    public Engine onCreateEngine() {
        return new SceneEngine();
    }

    private final class SceneEngine extends Engine {
        private static final long DEMO_MILLIS = 4000;
        private static final long WATCH_MILLIS = 60;

        private final Handler handler = new Handler(Looper.getMainLooper());
        private final Runnable demo = this::demoStep;
        private Scene scene;
        private boolean demoLocked;
        /** The lock screen is leaving, though the system still reports it. */
        private boolean unlocking;
        private final Runnable watch = this::follow;
        private final BroadcastReceiver screen = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (Intent.ACTION_SCREEN_OFF.equals(intent.getAction())) sleep();
                else if (Intent.ACTION_USER_PRESENT.equals(intent.getAction())) unlock();
                else follow();
            }
        };

        @Override
        public void onCreate(SurfaceHolder holder) {
            super.onCreate(holder);
            setTouchEventsEnabled(true);
            scene = createScene(holder);
            if (!isPreview()) {
                IntentFilter filter = new IntentFilter(Intent.ACTION_SCREEN_OFF);
                filter.addAction(Intent.ACTION_SCREEN_ON);
                filter.addAction(Intent.ACTION_USER_PRESENT);
                registerReceiver(screen, filter);
            }
        }

        @Override
        public void onDestroy() {
            handler.removeCallbacksAndMessages(null);
            if (!isPreview()) unregisterReceiver(screen);
            super.onDestroy();
            scene.destroy();
        }

        @Override
        public void onVisibilityChanged(boolean visible) {
            super.onVisibilityChanged(visible);
            scene.visible(visible);
            handler.removeCallbacks(demo);
            handler.removeCallbacks(watch);
            if (!visible) return;
            if (isPreview()) demoStep();
            else follow();
        }

        /** Shows what fits: nothing, the lock screen or the home screen look. */
        private void follow() {
            handler.removeCallbacks(watch);
            if (!getSystemService(PowerManager.class).isInteractive()) {
                sleep();
            } else if (!unlocking && getSystemService(KeyguardManager.class).isKeyguardLocked()) {
                scene.lock();
                // For systems without the early command below. The unlock
                // broadcast comes when the home screen is already there.
                if (isVisible()) handler.postDelayed(watch, WATCH_MILLIS);
            } else {
                scene.home();
            }
        }

        private void sleep() {
            unlocking = false;
            handler.removeCallbacks(watch);
            scene.black();
        }

        private void unlock() {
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

        @Override
        public WallpaperColors onComputeColors() {
            if (android.os.Build.VERSION.SDK_INT < 27) return null;
            try (InputStream in = getAssets().open(Catalog.thumb(picture()))) {
                Bitmap bitmap = BitmapFactory.decodeStream(in);
                return WallpaperColors.fromBitmap(bitmap);
            } catch (IOException e) {
                return null;
            }
        }
    }
}
