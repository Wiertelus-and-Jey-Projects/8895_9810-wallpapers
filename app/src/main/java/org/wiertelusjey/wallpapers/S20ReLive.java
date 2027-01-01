package org.wiertelusjey.wallpapers;

import android.content.Context;
import android.opengl.GLSurfaceView;
import android.view.MotionEvent;
import android.view.SurfaceHolder;

/**
 * S20 Reimagined: the petals of the S20's white video, drawn live in 3D by PetalRenderer.
 * White has the violet petals of the original, Black the same field at night.
 */
public abstract class S20ReLive extends LiveWallpaper {
    private final String color;
    private final int palette;

    S20ReLive(String color, int palette) {
        this.color = color;
        this.palette = palette;
    }

    public static final class White extends S20ReLive { public White() { super("white", PetalRenderer.VIOLET); } }
    public static final class Black extends S20ReLive { public Black() { super("black", PetalRenderer.NIGHT); } }

    @Override
    String picture() {
        return "s20_re_live_" + color;
    }

    @Override
    Scene createScene(SurfaceHolder holder) {
        return new Petals(holder);
    }

    private final class Petals implements Scene {
        private final PetalRenderer renderer = new PetalRenderer(S20ReLive.this, palette, 1);
        private final Surface surface;

        Petals(SurfaceHolder holder) {
            surface = new Surface(S20ReLive.this, holder);
            surface.setEGLContextClientVersion(3);
            surface.setEGLConfigChooser(PetalRenderer.CONFIG);
            surface.setPreserveEGLContextOnPause(true);
            surface.setRenderer(renderer);
            surface.setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
        }

        @Override
        public void visible(boolean visible) {
            // onPause stops the render thread, so nothing is drawn while hidden
            if (visible) surface.onResume();
            else surface.onPause();
        }

        @Override
        public void black() {}

        @Override
        public void lock() {}

        @Override
        public void home() {}

        @Override
        public void touch(MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                case MotionEvent.ACTION_MOVE:
                    renderer.touch(event.getX(), event.getY(), true);
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    renderer.touch(event.getX(), event.getY(), false);
                    break;
                default:
            }
        }

        @Override
        public void destroy() {
            surface.destroy();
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
