package org.wiertelusjey.wallpapers;

import android.content.Context;
import android.view.MotionEvent;
import android.view.SurfaceHolder;

import org.wiertelusjey.wallpapers.n9.DeviceColorBasedData;
import org.wiertelusjey.wallpapers.n9.InfinityWallpaperBlack;
import org.wiertelusjey.wallpapers.n9.InfinityWallpaperBlue;
import org.wiertelusjey.wallpapers.n9.InfinityWallpaperBrown;
import org.wiertelusjey.wallpapers.n9.InfinityWallpaperPurple;
import org.wiertelusjey.wallpapers.n9.InfinityWallpaperSilver;
import org.wiertelusjey.wallpapers.n9.fractal.InfinityMainContainer;
import org.wiertelusjey.wallpapers.n9.wbgl.WbglSurfaceView;

/** The Note 9 wallpaper. Each colour is its own service, as in the original. */
public abstract class N9Live extends LiveWallpaper {
    private final String picture;

    N9Live(String color) {
        picture = "n9_lock_" + color;
    }

    abstract DeviceColorBasedData data();

    public static final class Black extends N9Live {
        public Black() { super("black"); }
        @Override DeviceColorBasedData data() { return InfinityWallpaperBlack.getDeviceData(); }
    }

    public static final class Blue extends N9Live {
        public Blue() { super("blue"); }
        @Override DeviceColorBasedData data() { return InfinityWallpaperBlue.getDeviceData(); }
    }

    public static final class Brown extends N9Live {
        public Brown() { super("brown"); }
        @Override DeviceColorBasedData data() { return InfinityWallpaperBrown.getDeviceData(); }
    }

    public static final class Purple extends N9Live {
        public Purple() { super("purple"); }
        @Override DeviceColorBasedData data() { return InfinityWallpaperPurple.getDeviceData(); }
    }

    public static final class Silver extends N9Live {
        public Silver() { super("silver"); }
        @Override DeviceColorBasedData data() { return InfinityWallpaperSilver.getDeviceData(); }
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
                new InfinityMainContainer(N9Live.this, data());
        private final Surface surface;
        private int mode = -1;

        Fractal(SurfaceHolder holder) {
            surface = new Surface(N9Live.this, container, holder);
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
            container.changeMode(next, next != BLACK);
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
            lock();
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
