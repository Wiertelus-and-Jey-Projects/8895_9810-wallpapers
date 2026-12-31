package org.wiertelusjey.wallpapers;

import android.content.Context;
import android.opengl.GLSurfaceView;
import android.view.MotionEvent;
import android.view.SurfaceHolder;

import org.wiertelusjey.wallpapers.n8.GalaxyRenderer;
import org.wiertelusjey.wallpapers.n8.Mode;
import org.wiertelusjey.wallpapers.n8.theme.ThemeFactory;
import org.wiertelusjey.wallpapers.n8.util.VelocityTracker;

/** The Note 8 wallpaper. Each colour is its own service, as in the original. */
public abstract class N8Live extends LiveWallpaper {
    private final int theme;
    private final String picture;

    N8Live(int theme, String color) {
        this.theme = theme;
        picture = "n8_lock_" + color;
    }

    public static final class Black extends N8Live { public Black() { super(0, "black"); } }
    public static final class Gold extends N8Live { public Gold() { super(1, "gold"); } }
    public static final class Blue extends N8Live { public Blue() { super(2, "blue"); } }
    public static final class Orchid extends N8Live { public Orchid() { super(3, "orchid"); } }

    @Override
    String picture() {
        return picture;
    }

    @Override
    boolean supportsAod() {
        return true;
    }

    @Override
    Scene createScene(SurfaceHolder holder) {
        return new Galaxy(holder);
    }

    private final class Galaxy implements Scene {
        private static final int HOME = 0, LOCK = 1;
        private static final float FLICK_SPEED = 1.4f;

        private final GalaxyRenderer renderer;
        private final VelocityTracker tracker = VelocityTracker.getInstance();
        private final Surface surface;
        private Mode mode = Mode.NONE;
        private long down;

        Galaxy(SurfaceHolder holder) {
            surface = new Surface(N8Live.this, holder);
            surface.setEGLContextClientVersion(2);
            surface.setPreserveEGLContextOnPause(true);
            renderer = new GalaxyRenderer(N8Live.this, surface, ThemeFactory.getTheme(N8Live.this, theme));
            surface.setRenderer(renderer);
            surface.setRenderMode(GLSurfaceView.RENDERMODE_WHEN_DIRTY);
        }

        private void sense(boolean on) {
            if (on) renderer.beginSensing();
            else renderer.pauseSensing();
        }

        @Override
        public void visible(boolean visible) {
            renderer.getAnimatorManager().setVisible(visible);
            renderer.onVisibilityChanged(visible);
            if (visible) surface.onResume();
            else surface.onPause();
            sense(visible && (mode == Mode.HOME || mode == Mode.LOCK));
        }

        @Override
        public void black() {
            if (mode == Mode.BLACK) return;
            sense(false);
            change(Mode.BLACK);
            renderer.onScreenBlack();
        }

        @Override
        public void lock() {
            if (mode == Mode.LOCK) return;
            if (mode == Mode.NONE) {
                renderer.hide(HOME);
                renderer.show(LOCK);
                renderer.setLockParticleAlpha();
            }
            change(Mode.LOCK);
            sense(true);
            renderer.onScreenOn(true);
        }

        @Override
        public void home() {
            if (mode == Mode.HOME) return;
            if (mode == Mode.NONE) {
                renderer.show(HOME);
                renderer.setHomeParticleAlpha();
            }
            change(Mode.HOME);
            sense(true);
            renderer.onDeviceUnlocked();
        }

        private void change(Mode next) {
            mode = next;
            renderer.setMode(next);
        }

        @Override
        public void touch(MotionEvent event) {
            if (mode == Mode.BLACK) return;
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    tracker.resetValue(event.getX(), event.getY());
                    down = event.getEventTime();
                    break;
                case MotionEvent.ACTION_MOVE:
                    tracker.addHistory(event.getX(), event.getY());
                    break;
                case MotionEvent.ACTION_UP:
                    float speed = tracker.getLastVelocityX(5);
                    if (event.getEventTime() - down > 80 && Math.abs(speed) > FLICK_SPEED) {
                        renderer.onFlick(speed > 0 ? -1 : 1);
                    }
                    break;
                default:
            }
        }

        @Override
        public void darkChanged() {
            surface.requestRender();
        }

        @Override
        public void aod(boolean active) {
            renderer.setAodShift(0);
            if (!active) return; // stays the lock look, what comes next starts from there
            visible(true);
            black();
            lock();
            sense(false);
        }

        @Override
        public void aodTick(int step) {
            renderer.setAodShift(step);
            surface.requestRender();
        }

        @Override
        public void destroy() {
            sense(false);
            surface.destroy();
            renderer.onDestroy();
        }
    }

    private static final class Surface extends GLSurfaceView {
        // GLSurfaceView asks for the holder in its constructor, before our field is set.
        private static final ThreadLocal<SurfaceHolder> NEXT = new ThreadLocal<>();
        private final SurfaceHolder holder;

        Surface(Context context, SurfaceHolder holder) {
            super(prepare(context, holder));
            this.holder = holder;
        }

        private static Context prepare(Context context, SurfaceHolder holder) {
            NEXT.set(holder);
            return context;
        }

        @Override
        public SurfaceHolder getHolder() {
            return holder != null ? holder : NEXT.get();
        }

        void destroy() {
            onDetachedFromWindow();
        }
    }
}
