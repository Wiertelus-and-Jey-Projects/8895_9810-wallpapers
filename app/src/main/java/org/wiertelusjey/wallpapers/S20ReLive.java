package org.wiertelusjey.wallpapers;

import android.content.Context;
import android.content.SharedPreferences;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.opengl.GLSurfaceView;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.SurfaceHolder;

/**
 * S20 Reimagined: the petals of the S20's white video, drawn live in 3D by PetalRenderer.
 * White has the violet petals of the original, Black the same field at night.
 * The glass bubbles of the black video are ray traced, too slow for a phone, so they are
 * a pre-rendered video (BubbleScene); more styles can come with downloadable packs.
 */
public abstract class S20ReLive extends LiveWallpaper {
    private final String color;
    /** PetalRenderer palette, or BUBBLES. */
    private final int palette;
    private static final int BUBBLES = -1;

    S20ReLive(String color, int palette) {
        this.color = color;
        this.palette = palette;
    }

    public static final class White extends S20ReLive { public White() { super("white", PetalRenderer.VIOLET); } }
    public static final class Black extends S20ReLive { public Black() { super("black", PetalRenderer.NIGHT); } }
    public static final class Bubbles extends S20ReLive { public Bubbles() { super("bubbles", BUBBLES); } }

    @Override
    String picture() {
        return "s20_re_live_" + color;
    }

    @Override
    Scene createScene(SurfaceHolder holder) {
        if (palette == BUBBLES) return new BubbleScene(this, holder, "s20_bubbles_clear");
        return new Petals(holder);
    }

    private final class Petals implements Scene, SensorEventListener {
        // the colours last chosen with a double tap stay
        private final SharedPreferences prefs = getSharedPreferences("s20_re", MODE_PRIVATE);
        private final PetalRenderer renderer = new PetalRenderer(S20ReLive.this, prefs.getInt(color, palette), 1);
        private final GestureDetector taps = new GestureDetector(S20ReLive.this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDoubleTap(MotionEvent e) {
                // next colours, spreading out from the finger
                if (renderer.next(e.getX(), e.getY())) prefs.edit().putInt(color, renderer.getTarget()).apply();
                return true;
            }
        });
        private final Surface surface;
        private final SensorManager sensors = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        private final Sensor gyroscope = sensors != null ? sensors.getDefaultSensor(Sensor.TYPE_GYROSCOPE) : null;
        private boolean sensing;
        private boolean locked;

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
            sense(visible);
        }

        private void sense(boolean on) {
            if (on == sensing || gyroscope == null) return;
            sensing = on;
            if (on) sensors.registerListener(this, gyroscope, SensorManager.SENSOR_DELAY_GAME);
            else sensors.unregisterListener(this);
        }

        @Override
        public void onSensorChanged(SensorEvent event) {
            renderer.gyro(event.values[0], event.values[1]);
        }

        @Override
        public void onAccuracyChanged(Sensor sensor, int accuracy) {}

        @Override
        public void black() {
            locked = true;
            sense(false);
        }

        @Override
        public void lock() {
            locked = true;
        }

        @Override
        public void home() {
            // unlocked: a faint stroke through the petals
            if (locked) renderer.brush();
            locked = false;
        }

        @Override
        public void touch(MotionEvent event) {
            taps.onTouchEvent(event);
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
            sense(false);
            surface.destroy();
        }
    }

    static final class Surface extends GLSurfaceView {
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
