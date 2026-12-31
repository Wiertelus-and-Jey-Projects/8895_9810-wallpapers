package org.wiertelusjey.wallpapers;

import android.content.Context;
import android.view.MotionEvent;
import android.view.SurfaceHolder;

import org.wiertelusjey.wallpapers.s9.InfinityWallpaperBlack;
import org.wiertelusjey.wallpapers.s9.InfinityWallpaperBlue;
import org.wiertelusjey.wallpapers.s9.InfinityWallpaperGold;
import org.wiertelusjey.wallpapers.s9.InfinityWallpaperOrchid;
import org.wiertelusjey.wallpapers.s9.InfinityWallpaperPurple;
import org.wiertelusjey.wallpapers.s9.fractal.InfinityMainContainer;
import org.wiertelusjey.wallpapers.s9.wbgl.WbglSurfaceView;

/** The S9 wallpaper. Each colour is its own service, as in the original. */
public abstract class S9Live extends LiveWallpaper {
    private final String picture;

    S9Live(String color) {
        picture = "s9_lock_" + color;
    }

    /** Shape, lock and home picture, as in getResId of the colours. */
    abstract int resource(int kind);

    abstract int[][] groups();

    public static final class Violet extends S9Live {
        public Violet() { super("violet"); }
        @Override int resource(int kind) { return InfinityWallpaperBlack.getResId(kind); }
        @Override int[][] groups() { return InfinityWallpaperBlack.getGroupData(); }
    }

    public static final class Blue extends S9Live {
        public Blue() { super("blue"); }
        @Override int resource(int kind) { return InfinityWallpaperBlue.getResId(kind); }
        @Override int[][] groups() { return InfinityWallpaperBlue.getGroupData(); }
    }

    public static final class Gold extends S9Live {
        public Gold() { super("gold"); }
        @Override int resource(int kind) { return InfinityWallpaperGold.getResId(kind); }
        @Override int[][] groups() { return InfinityWallpaperGold.getGroupData(); }
    }

    public static final class Grey extends S9Live {
        public Grey() { super("grey"); }
        @Override int resource(int kind) { return InfinityWallpaperOrchid.getResId(kind); }
        @Override int[][] groups() { return InfinityWallpaperOrchid.getGroupData(); }
    }

    public static final class Purple extends S9Live {
        public Purple() { super("purple"); }
        @Override int resource(int kind) { return InfinityWallpaperPurple.getResId(kind); }
        @Override int[][] groups() { return InfinityWallpaperPurple.getGroupData(); }
    }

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
        return new Fractal(holder);
    }

    private final class Fractal implements Scene {
        private static final int BLACK = 0, LOCK = 2, HOME = 3;

        private final InfinityMainContainer container =
                new InfinityMainContainer(S9Live.this, resource(0), groups(), resource(1), resource(2));
        private final Surface surface;
        private int mode = -1;

        Fractal(SurfaceHolder holder) {
            surface = new Surface(S9Live.this, container, holder);
        }

        @Override
        public void visible(boolean visible) {
            container.onVisibilityChanged(visible);
            if (visible) surface.onResume();
            else surface.onPause();
        }

        private void change(int next) {
            if (mode == next) return;
            mode = next;
            container.changeMode(next);
        }

        @Override public void black() { change(BLACK); }
        @Override public void lock() { change(LOCK); }
        @Override public void home() { change(HOME); }
        @Override public void touch(MotionEvent event) { container.onTouchEvent(event); }

        @Override
        public void darkChanged() {
            surface.requestRender();
        }

        @Override
        public void aod(boolean active) {
            container.setAod(active);
            if (!active) return; // what comes next starts from this look
            visible(true);
            black();
            container.resetProperties();
            mode = 1;
            // The real always-on look of the S9, but at once: a phone that is
            // almost asleep plays the four seconds of fading in much too slowly.
            container.changeMode(1, false);
        }

        @Override
        public void aodTick(int step) {
            container.setAodStep(step);
        }

        @Override
        public void destroy() {
            surface.destroy();
            container.clear();
        }
    }

    private static final class Surface extends WbglSurfaceView {
        // GLSurfaceView asks for the holder in its constructor, before our field is set.
        private static final ThreadLocal<SurfaceHolder> NEXT = new ThreadLocal<>();
        private final SurfaceHolder holder;

        Surface(Context context, InfinityMainContainer container, SurfaceHolder holder) {
            super(prepare(context, holder), container);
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
