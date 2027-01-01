package org.wiertelusjey.wallpapers;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.opengl.GLES30;
import android.opengl.GLSurfaceView;
import android.os.Build;
import android.os.SystemClock;
import android.util.Log;
import android.view.Choreographer;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.SurfaceHolder;
import android.view.animation.PathInterpolator;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/**
 * Note 10 Reimagined: a glass blob in the dark, inspired by Samsung's Note 10
 * video but real 3D (raymarched in res/raw/n10re_scene_frag.glsl), so no video.
 *
 * Raymarching the glass for every pixel of every screen frame is too much, so
 * it draws 60 frames per second of the animation at about half size, a slice
 * per screen frame, and polishes each into a frame of twice the size (smooth
 * edges, no stairs). The screen then shows a blend of the two frames around the
 * current moment at the full refresh rate.
 */
public abstract class N10ReLive extends LiveWallpaper {
    private final String color;

    N10ReLive(String color) {
        this.color = color;
    }

    public static final class Silver extends N10ReLive {
        public Silver() { super("silver"); }
    }

    public static final class Black extends N10ReLive {
        public Black() { super("black"); }
    }

    @Override
    String picture() {
        return "n10_re_live_" + color;
    }

    @Override
    boolean supportsAod() {
        return true; // silver shows the dark look there
    }

    /** Silver: the same glass in a light room, like Samsung's silver video; dark on the AOD. */
    private boolean bright() {
        return "silver".equals(color);
    }

    @Override
    Scene createScene(SurfaceHolder holder) {
        return new GlassScene(holder);
    }

    private final class GlassScene implements Scene, GLSurfaceView.Renderer, Choreographer.FrameCallback, SensorEventListener {
        private static final int NONE = 0, BLACK = 1, LOCK = 2, HOME = 3;
        private static final long ENTER_MS = 1400L;    // fades in on the lock screen
        private static final long HOME_MS = 600L;      // home -> lock
        private static final long UNLOCK_MS = 1400L;   // lock or AOD -> home, as long as the S9
        private static final long FLASH_UP_MS = 250L;
        private static final long FLASH_DOWN_MS = 650L;
        private static final float FLASH = 0.6f;
        private static final float ZOOM_HOME = 1.2f;
        private static final float LOCK_SPEED = 1f;    // animation seconds per real second
        private static final float HOME_SPEED = 0.5f;
        /** Animation time between two drawn frames. */
        private static final double STEP = 1.0 / 60.0; // the video has 60 fps
        /** 15 s forward, 15 s back, so frame numbers repeat after this many. */
        private static final long LOOP_FRAMES = 1800;
        /** The AOD is a still picture: only the burn-in drift moves it, once a minute. */
        private static final int AOD_DRIFT_TICKS = 60;
        /** Out of the AOD the glass starts moving again within this time. */
        private static final long RESUME_MS = 900L;
        /** Like the S8 and S9: the glass turns with the phone and after a swipe, then springs back. */
        private static final float SPRING = 6f;          // pull back to the middle
        private static final float DAMPING = 4.9f;       // critical: back without swinging
        private static final float TILT = 1.8f;          // turning the phone at 1 rad/s turns the glass about 0.3 rad
        private static final float MAX_SPIN = 0.7f;
        private static final float FLICK_SPEED = 1200f;  // px/s to count as a swipe
        private static final float FLICK_KICK = 2.6f;    // about 20 degrees, like the S9
        /** Silver: from the dark look (AOD, screen just on) to the light room. */
        private static final long LIGHT_MS = 1400L;
        /** Drawn this wide across the short side, then polished to twice that (the full screen of most phones). */
        private static final int SCENE_SIDE = 640;

        private final Surface surface;
        private final PathInterpolator ease = new PathInterpolator(0.33f, 0f, 0.1f, 1f); // S9 SineInOut90
        private final PathInterpolator easeOut = new PathInterpolator(0.17f, 0f, 0.2f, 1f);

        // Main thread
        private int mode = NONE;
        private boolean visible;
        private boolean aodActive;
        private boolean running;
        private long lastFrameNanos;
        private boolean entering;
        private long enterStartMs;
        private boolean sweeping;
        private long sweepStartMs, sweepMs;
        private float homeFrom, zoomFrom;
        private boolean flash;
        private float in, home, boost = 1f, alpha;
        /** Leaving the AOD: the still picture comes to life, no fade from black. */
        private boolean fromAod;
        private long resumeStartMs;
        private final SensorManager sensors = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        private final Sensor gyroscope = sensors != null ? sensors.getDefaultSensor(Sensor.TYPE_GYROSCOPE) : null;
        private boolean sensing;
        private float gyroX, gyroY;           // rad/s, the latest reading
        private float spinVelX, spinVelY;
        private VelocityTracker swipe;
        private boolean lightUp;
        private long lightStartMs;
        private float lightFrom;

        // Read by the GL thread
        private volatile double time = 37.0; // a nice shape to start with
        private volatile float speed = LOCK_SPEED;
        private volatile float zoom = 1f;
        private volatile float level;
        private volatile float shiftX, shiftY;
        private volatile boolean aodFrame;
        /** 0 = the dark look, 1 = the light room (silver only). */
        private volatile float light;
        private volatile float spinX, spinY;
        /** Set when the drawn frames no longer fit (AOD look): the GL thread draws anew. */
        private volatile boolean flushFrames;

        // GL thread
        private int sceneProgram, sceneRes, sceneTime, sceneLight;
        private float decodingLight, decodingSpinX, decodingSpinY;
        private int sceneSpin;
        private int cleanProgram, cleanFrame, cleanStep, cleanOut;
        private int showProgram, showA, showB, showMix, showZoom, showShift, showLevel;
        private int rawTex, rawBuf;
        private final int[] frameTex = new int[3], frameBuf = new int[3];
        private final long[] frameKey = {-1, -1, -1};
        private long decoding = -1;
        private int decodedRows;
        private int frameW, frameH, outW, outH, viewW, viewH;
        private long lastDrawNanos;
        private long statStart, statDraws, statFrames; // TEMP
        private final FloatBuffer quadBuf = ByteBuffer.allocateDirect(64)
                .order(ByteOrder.nativeOrder()).asFloatBuffer();

        GlassScene(SurfaceHolder holder) {
            surface = new Surface(N10ReLive.this, holder);
            surface.setEGLContextClientVersion(3);
            surface.setPreserveEGLContextOnPause(true);
            surface.setRenderer(this);
            surface.setRenderMode(GLSurfaceView.RENDERMODE_WHEN_DIRTY);
            // v runs down the screen
            quadBuf.put(new float[] {-1f, -1f, 0f, 1f, 1f, -1f, 1f, 1f, -1f, 1f, 0f, 0f, 1f, 1f, 1f, 0f}).position(0);
        }

        // --- Lock, home, AOD (main thread) ---

        private float homeTarget() {
            return mode == HOME ? 1f : 0f;
        }

        private float zoomTarget() {
            return mode == HOME ? ZOOM_HOME : 1f;
        }

        /** Quick rise, slower fall back to normal. */
        private float flashCurve(long ms) {
            if (ms < FLASH_UP_MS) return ms / (float) FLASH_UP_MS;
            return Math.max(0f, 1f - (ms - FLASH_UP_MS) / (float) FLASH_DOWN_MS);
        }

        private void updateLevel() {
            level = in * alpha * boost * (1f - 0.15f * home);
        }

        private void startSweep(long ms, boolean withFlash) {
            homeFrom = home;
            zoomFrom = zoom;
            sweepMs = ms;
            flash = withFlash;
            sweepStartMs = SystemClock.uptimeMillis();
            sweeping = true;
        }

        private void finishSweep() {
            home = homeTarget();
            zoom = zoomTarget();
            boost = 1f;
            speed = mode == HOME ? HOME_SPEED : LOCK_SPEED;
            sweeping = false;
        }

        /** Silver: the light comes on, from wherever it is. */
        private void startLightUp() {
            if (!bright() || light >= 1f) return;
            lightFrom = light;
            lightStartMs = SystemClock.uptimeMillis();
            lightUp = true;
        }

        private void finishPendingAnims() {
            if (lightUp) {
                light = 1f;
                lightUp = false;
            }
            if (entering) {
                in = 1f;
                entering = false;
            }
            if (sweeping) finishSweep();
            updateLevel();
        }

        /** Every screen frame while something is to be seen. */
        @Override
        public void doFrame(long nanos) {
            if (!running) return;
            float dt = lastFrameNanos == 0 ? 0f : Math.min(0.1f, (nanos - lastFrameNanos) / 1e9f);
            lastFrameNanos = nanos;
            long now = SystemClock.uptimeMillis();
            float resume = Math.min(1f, (now - resumeStartMs) / (float) RESUME_MS);
            time += dt * speed * ease.getInterpolation(resume);
            if (lightUp) {
                float t = Math.min(1f, (now - lightStartMs) / (float) LIGHT_MS);
                light = lightFrom + (1f - lightFrom) * ease.getInterpolation(t);
                if (t >= 1f) lightUp = false;
            }
            // Tilt and swipe: a spring driven by the gyroscope.
            float fade = (float) Math.exp(-dt * 8f);   // readings get old between events
            gyroX *= fade;
            gyroY *= fade;
            spinVelX += (TILT * gyroY - SPRING * spinX - DAMPING * spinVelX) * dt;
            spinVelY += (TILT * gyroX - SPRING * spinY - DAMPING * spinVelY) * dt;
            spinX = Math.max(-MAX_SPIN, Math.min(MAX_SPIN, spinX + spinVelX * dt));
            spinY = Math.max(-MAX_SPIN, Math.min(MAX_SPIN, spinY + spinVelY * dt));
            // The burn-in drift of the AOD goes back to the middle.
            float back = (float) Math.exp(-dt * 4f);
            shiftX *= back;
            shiftY *= back;
            if (entering) {
                float t = Math.min(1f, (now - enterStartMs) / (float) ENTER_MS);
                in = easeOut.getInterpolation(t);
                if (t >= 1f) entering = false;
            }
            if (sweeping) {
                long ms = now - sweepStartMs;
                float t = Math.min(1f, ms / (float) sweepMs);
                float e = ease.getInterpolation(t);
                home = homeFrom + (homeTarget() - homeFrom) * e;
                zoom = zoomFrom + (zoomTarget() - zoomFrom) * e;
                boost = flash ? 1f + FLASH * flashCurve(ms) : 1f;
                speed = LOCK_SPEED + (HOME_SPEED - LOCK_SPEED) * homeTarget() * e;
                if (t >= 1f) finishSweep();
            }
            updateLevel();
            surface.requestRender();
            Choreographer.getInstance().postFrameCallback(this);
        }

        private void start() {
            if (!visible || aodActive || mode == BLACK || mode == NONE || running) return;
            running = true;
            sense(true);
            lastFrameNanos = 0;
            Choreographer.getInstance().postFrameCallback(this);
        }

        private void stop() {
            running = false;
            sense(false);
            Choreographer.getInstance().removeFrameCallback(this);
        }

        @Override
        public void surface(SurfaceHolder holder) {
            // Ask for the full refresh rate, the blend is cheap.
            if (Build.VERSION.SDK_INT >= 30) {
                try {
                    holder.getSurface().setFrameRate(120f, android.view.Surface.FRAME_RATE_COMPATIBILITY_DEFAULT);
                } catch (RuntimeException e) {
                    // not allowed here, the system rate is fine too
                }
            }
        }

        @Override
        public void visible(boolean visible) {
            this.visible = visible;
            if (visible) {
                surface.onResume();
                surface.requestRender();
                start();
            } else {
                stop();
                finishPendingAnims();
                surface.onPause();
            }
        }

        @Override
        public void black() {
            if (mode == BLACK && !aodActive) return;
            mode = BLACK;
            fromAod = false;
            lightUp = false;
            light = 0f;
            stop();
            entering = false;
            sweeping = false;
            in = 0f;
            home = 0f;
            zoom = 1f;
            boost = 1f;
            alpha = 0f;
            speed = LOCK_SPEED;
            updateLevel();
            surface.requestRender();
        }

        @Override
        public void lock() {
            if (mode == LOCK && !aodActive) return;
            int prev = mode;
            fromAod = prev == NONE && fromAod;
            mode = LOCK;
            alpha = 1f;
            if (prev == HOME) {
                in = 1f;
                entering = false;
                startSweep(HOME_MS, false);
            } else if (fromAod || bright()) {
                // The AOD picture is already there: it just starts to move. Silver also comes
                // out of the dark look instead of fading in from black, so no white flash.
                in = 1f;
                entering = false;
                home = 0f;
                zoom = 1f;
                boost = 1f;
                speed = LOCK_SPEED;
                sweeping = false;
                resumeStartMs = SystemClock.uptimeMillis();
            } else {
                home = 0f;
                zoom = 1f;
                boost = 1f;
                speed = LOCK_SPEED;
                sweeping = false;
                in = 0f;
                entering = true;
                enterStartMs = SystemClock.uptimeMillis();
            }
            startLightUp();
            updateLevel();
            if (visible && !aodActive) {
                surface.requestRender();
                start();
            }
        }

        @Override
        public void home() {
            if (mode == HOME && !aodActive) return;
            fromAod = mode == NONE && fromAod;
            mode = HOME;
            alpha = 1f;
            in = 1f;
            entering = false;
            // From the lock screen, the AOD (NONE) or a dark screen: zoom in like the S9.
            if (fromAod) resumeStartMs = SystemClock.uptimeMillis();
            startSweep(UNLOCK_MS, !bright()); // a flash on white only blinds
            startLightUp();
            updateLevel();
            if (visible && !aodActive) {
                surface.requestRender();
                start();
            }
        }

        @Override
        public void aod(boolean active) {
            aodActive = active;
            aodFrame = active;
            if (!active) {
                // The surface still shows the AOD picture: lock or home carry on from it.
                mode = NONE;
                fromAod = true;
                return;
            }
            stop();
            entering = false;
            sweeping = false;
            in = 1f;
            home = 0f;
            zoom = 1f;
            boost = 1f;
            alpha = 1f;
            shiftX = 0f;
            shiftY = 0f;
            spinX = spinY = spinVelX = spinVelY = 0f; // the AOD picture in its normal pose
            // On a drawn frame: it is drawn once, the drift only moves it.
            time = Math.floor(time / STEP) * STEP;
            if (light > 0f) {
                lightUp = false;
                light = 0f;         // silver: the dark look on the AOD
                flushFrames = true;
            }
            updateLevel();
            visible(true);
            surface.requestRender();
        }

        @Override
        public void aodTick(int step) {
            if (!aodActive || step % AOD_DRIFT_TICKS != 0) return;
            // Drift a few px over an hour against burn-in.
            float angle = step / AOD_DRIFT_TICKS * 0.6f;
            float side = Math.max(1, Math.min(viewW, viewH));
            shiftX = (float) Math.sin(angle) * 8f / side;
            shiftY = (float) Math.cos(angle * 0.7f) * 8f / side;
            surface.requestRender();
        }

        private void sense(boolean on) {
            if (on == sensing || gyroscope == null) return;
            sensing = on;
            if (on) {
                sensors.registerListener(this, gyroscope, SensorManager.SENSOR_DELAY_GAME);
            } else {
                sensors.unregisterListener(this);
                gyroX = gyroY = 0f;
            }
        }

        @Override
        public void onSensorChanged(SensorEvent event) {
            gyroX = event.values[0];
            gyroY = event.values[1];
        }

        @Override public void onAccuracyChanged(Sensor sensor, int accuracy) {}

        /** A quick sideways swipe turns the glass on, like the S9. */
        @Override
        public void touch(MotionEvent event) {
            if (!running) return;
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    if (swipe != null) swipe.recycle();
                    swipe = VelocityTracker.obtain();
                    swipe.addMovement(event);
                    break;
                case MotionEvent.ACTION_MOVE:
                    if (swipe != null) swipe.addMovement(event);
                    break;
                case MotionEvent.ACTION_UP:
                    if (swipe == null) break;
                    swipe.addMovement(event);
                    swipe.computeCurrentVelocity(1000);
                    float vx = swipe.getXVelocity();
                    if (Math.abs(vx) > FLICK_SPEED && Math.abs(vx) > 2f * Math.abs(swipe.getYVelocity())) {
                        spinVelX += Math.signum(vx) * FLICK_KICK;
                    }
                    swipe.recycle();
                    swipe = null;
                    break;
                case MotionEvent.ACTION_CANCEL:
                    if (swipe != null) swipe.recycle();
                    swipe = null;
                    break;
                default:
            }
        }

        @Override
        public void destroy() {
            stop();
            surface.destroy();
        }

        // --- OpenGL ES 3.0 (GL thread) ---

        @Override
        public void onSurfaceCreated(GL10 gl, EGLConfig config) {
            sceneProgram = link(R.raw.n10re_scene_frag);
            sceneRes = GLES30.glGetUniformLocation(sceneProgram, "uRes");
            sceneTime = GLES30.glGetUniformLocation(sceneProgram, "uTime");
            sceneLight = GLES30.glGetUniformLocation(sceneProgram, "uLight");
            sceneSpin = GLES30.glGetUniformLocation(sceneProgram, "uSpin");
            cleanProgram = link(R.raw.n10re_clean_frag);
            cleanFrame = GLES30.glGetUniformLocation(cleanProgram, "uFrame");
            cleanStep = GLES30.glGetUniformLocation(cleanProgram, "uStep");
            cleanOut = GLES30.glGetUniformLocation(cleanProgram, "uOut");
            showProgram = link(R.raw.n10re_show_frag);
            showA = GLES30.glGetUniformLocation(showProgram, "uA");
            showB = GLES30.glGetUniformLocation(showProgram, "uB");
            showMix = GLES30.glGetUniformLocation(showProgram, "uMix");
            showZoom = GLES30.glGetUniformLocation(showProgram, "uZoom");
            showShift = GLES30.glGetUniformLocation(showProgram, "uShift");
            showLevel = GLES30.glGetUniformLocation(showProgram, "uLevel");

            int[] ids = new int[4];
            GLES30.glGenTextures(4, ids, 0);
            rawTex = ids[0];
            System.arraycopy(ids, 1, frameTex, 0, 3);
            GLES30.glGenFramebuffers(4, ids, 0);
            rawBuf = ids[0];
            System.arraycopy(ids, 1, frameBuf, 0, 3);
            frameW = frameH = 0;
            GLES30.glClearColor(0f, 0f, 0f, 1f);
        }

        private void setFilter(int filter) {
            GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MIN_FILTER, filter);
            GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MAG_FILTER, filter);
            GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_S, GLES30.GL_CLAMP_TO_EDGE);
            GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_T, GLES30.GL_CLAMP_TO_EDGE);
        }

        private void makeTarget(int tex, int buf, int w, int h) {
            GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, tex);
            GLES30.glTexImage2D(GLES30.GL_TEXTURE_2D, 0, GLES30.GL_RGBA8, w, h, 0,
                    GLES30.GL_RGBA, GLES30.GL_UNSIGNED_BYTE, null);
            setFilter(GLES30.GL_LINEAR);
            GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, buf);
            GLES30.glFramebufferTexture2D(GLES30.GL_FRAMEBUFFER, GLES30.GL_COLOR_ATTACHMENT0,
                    GLES30.GL_TEXTURE_2D, tex, 0);
        }

        @Override
        public void onSurfaceChanged(GL10 gl, int width, int height) {
            viewW = width;
            viewH = height;
            float scale = Math.min(1f, SCENE_SIDE / (float) Math.max(1, Math.min(width, height)));
            int w = Math.max(1, Math.round(width * scale));
            int h = Math.max(1, Math.round(height * scale));
            if (w == frameW && h == frameH) return;
            frameW = w;
            frameH = h;
            outW = Math.min(width, w * 2);
            outH = Math.min(height, h * 2);
            makeTarget(rawTex, rawBuf, w, h);
            for (int i = 0; i < 3; i++) {
                makeTarget(frameTex[i], frameBuf[i], outW, outH);
                frameKey[i] = -1;
            }
            decoding = -1;
            GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, 0);
        }

        private int slotOf(long key) {
            for (int i = 0; i < 3; i++) if (frameKey[i] == key) return i;
            return -1;
        }

        /**
         * Draws more rows of frame number key, at most rows of them. When the
         * frame is complete, takes the grain out into a free slot.
         * Returns its slot then, else -1.
         */
        private int decode(long key, int rows, long keepA, long keepB) {
            if (decoding != key) {
                decoding = key;
                decodedRows = 0;
                decodingLight = light; // the same for every slice of a frame
                decodingSpinX = spinX;
                decodingSpinY = spinY;
            }
            int n = Math.min(rows, frameH - decodedRows);
            GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, rawBuf);
            GLES30.glViewport(0, 0, frameW, frameH);
            GLES30.glEnable(GLES30.GL_SCISSOR_TEST);
            GLES30.glScissor(0, decodedRows, frameW, n);
            GLES30.glUseProgram(sceneProgram);
            GLES30.glUniform2f(sceneRes, frameW, frameH);
            GLES30.glUniform1f(sceneTime, (float) ((key % LOOP_FRAMES) * STEP));
            GLES30.glUniform1f(sceneLight, decodingLight);
            GLES30.glUniform2f(sceneSpin, decodingSpinX, decodingSpinY);
            drawQuad(sceneProgram);
            GLES30.glDisable(GLES30.GL_SCISSOR_TEST);
            decodedRows += n;
            if (decodedRows < frameH) return -1;

            // The oldest frame that is not needed (time only goes forward).
            int slot = -1;
            for (int i = 0; i < 3; i++) {
                boolean kept = frameKey[i] >= 0 && (frameKey[i] == keepA || frameKey[i] == keepB);
                if (!kept && (slot < 0 || frameKey[i] < frameKey[slot])) slot = i;
            }
            GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, frameBuf[slot]);
            GLES30.glViewport(0, 0, outW, outH);
            GLES30.glUseProgram(cleanProgram);
            GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, rawTex);
            GLES30.glUniform1i(cleanFrame, 0);
            GLES30.glUniform2f(cleanStep, 1f / frameW, 1f / frameH);
            GLES30.glUniform2f(cleanOut, outW, outH);
            drawQuad(cleanProgram);
            frameKey[slot] = key;
            decoding = -1;
            statFrames++;
            return slot;
        }

        private int ensure(long key, long keep) {
            int slot = slotOf(key);
            return slot >= 0 ? slot : decode(key, frameH, keep, -1);
        }

        @Override
        public void onDrawFrame(GL10 gl) {
            if (frameW == 0) return;
            if (flushFrames) {
                flushFrames = false;
                for (int i = 0; i < 3; i++) frameKey[i] = -1;
                decoding = -1;
            }
            long start = System.nanoTime();
            float drawDt = lastDrawNanos == 0 ? 0.03f : Math.min(0.1f, (start - lastDrawNanos) / 1e9f);
            lastDrawNanos = start;

            double frames = time / STEP;
            long keyA = (long) Math.floor(frames);
            float mix = (float) (frames - keyA);
            if (mix > 0.999f) { keyA++; mix = 0f; }
            if (aodFrame || mix < 0.001f) mix = 0f;

            int a = ensure(keyA, keyA + 1);
            int b = mix > 0f ? ensure(keyA + 1, keyA) : a;
            if (!aodFrame) {
                // The next frame, a slice at a time, done before it is needed.
                long next = keyA + 2;
                if (slotOf(next) < 0) {
                    float framesPerDraw = drawDt * speed / (float) STEP;
                    int rows = (int) Math.ceil(frameH * framesPerDraw * 1.4f) + 4;
                    decode(next, Math.max(8, Math.min(frameH, rows)), keyA, keyA + 1);
                }
            }

            GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, 0);
            GLES30.glViewport(0, 0, viewW, viewH);
            GLES30.glUseProgram(showProgram);
            GLES30.glActiveTexture(GLES30.GL_TEXTURE0);
            GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, frameTex[a]);
            GLES30.glUniform1i(showA, 0);
            GLES30.glActiveTexture(GLES30.GL_TEXTURE1);
            GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, frameTex[b]);
            GLES30.glUniform1i(showB, 1);
            GLES30.glActiveTexture(GLES30.GL_TEXTURE0);
            GLES30.glUniform1f(showMix, mix);
            GLES30.glUniform1f(showZoom, zoom);
            GLES30.glUniform2f(showShift, shiftX, shiftY);
            GLES30.glUniform1f(showLevel, level);
            drawQuad(showProgram);

            // TEMP: how it runs on the phone
            statDraws++;
            if (start - statStart > 2_000_000_000L) {
                float secs = (start - statStart) / 1e9f;
                if (statStart != 0) {
                    Log.d("N10Re", String.format("%.0f draws/s, %.0f scene frames/s, %dx%d",
                            statDraws / secs, statFrames / secs, frameW, frameH));
                }
                statStart = start;
                statDraws = statFrames = 0;
            }
        }

        private void drawQuad(int program) {
            int pos = GLES30.glGetAttribLocation(program, "aPos");
            int tex = GLES30.glGetAttribLocation(program, "aTex");
            GLES30.glEnableVertexAttribArray(pos);
            GLES30.glEnableVertexAttribArray(tex);
            quadBuf.position(0);
            GLES30.glVertexAttribPointer(pos, 2, GLES30.GL_FLOAT, false, 16, quadBuf);
            quadBuf.position(2);
            GLES30.glVertexAttribPointer(tex, 2, GLES30.GL_FLOAT, false, 16, quadBuf);
            GLES30.glDrawArrays(GLES30.GL_TRIANGLE_STRIP, 0, 4);
        }

        private int link(int fragRes) {
            int vs = compile(GLES30.GL_VERTEX_SHADER, readRaw(R.raw.n10re3_vert));
            int fs = compile(GLES30.GL_FRAGMENT_SHADER, readRaw(fragRes));
            int prog = GLES30.glCreateProgram();
            GLES30.glAttachShader(prog, vs);
            GLES30.glAttachShader(prog, fs);
            GLES30.glLinkProgram(prog);
            int[] ok = new int[1];
            GLES30.glGetProgramiv(prog, GLES30.GL_LINK_STATUS, ok, 0);
            if (ok[0] == 0) Log.e("N10Re", "link: " + GLES30.glGetProgramInfoLog(prog));
            GLES30.glDeleteShader(vs);
            GLES30.glDeleteShader(fs);
            return prog;
        }

        private String readRaw(int resId) {
            try (InputStream in = getResources().openRawResource(resId);
                 ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buf = new byte[4096];
                for (int n; (n = in.read(buf)) > 0; ) out.write(buf, 0, n);
                return out.toString("UTF-8");
            } catch (IOException e) {
                throw new IllegalStateException(e);
            }
        }

        private int compile(int type, String src) {
            int shader = GLES30.glCreateShader(type);
            GLES30.glShaderSource(shader, src);
            GLES30.glCompileShader(shader);
            int[] ok = new int[1];
            GLES30.glGetShaderiv(shader, GLES30.GL_COMPILE_STATUS, ok, 0);
            if (ok[0] == 0) Log.e("N10Re", "compile: " + GLES30.glGetShaderInfoLog(shader));
            return shader;
        }
    }

    private static final class Surface extends GLSurfaceView {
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
