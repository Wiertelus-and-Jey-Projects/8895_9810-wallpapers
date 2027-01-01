package org.wiertelusjey.wallpapers;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.GLUtils;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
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
 * Note 9 Reimagined: glowing contour lines derived from the Note 9 lock picture.
 * Our own design; runs in a single GLES 2.0 pass with a precomputed 16-bit field.
 */
public abstract class N9ReLive extends LiveWallpaper {
    private final String color;

    N9ReLive(String color) {
        this.color = color;
    }

    public static final class Black extends N9ReLive { public Black() { super("black"); } }
    public static final class Blue extends N9ReLive { public Blue() { super("blue"); } }
    public static final class Brown extends N9ReLive { public Brown() { super("brown"); } }
    public static final class Purple extends N9ReLive { public Purple() { super("purple"); } }
    public static final class Silver extends N9ReLive { public Silver() { super("silver"); } }

    @Override
    String picture() {
        return "n9_re_lock_" + color;
    }

    @Override
    boolean supportsAod() {
        return true;
    }

    @Override
    Scene createScene(SurfaceHolder holder) {
        return new ContourScene(holder);
    }

    private final class ContourScene implements Scene, GLSurfaceView.Renderer {
        private static final int NONE = 0, BLACK = 1, LOCK = 2, HOME = 3;
        private static final long FRAME_MS = 33L; // cap at ~30 fps
        private static final long REVEAL_MS = 1200L;
        private static final long HOME_MS = 600L;      // home -> lock
        private static final long UNLOCK_MS = 1400L;   // lock or AOD -> home, as long as the S9
        private static final long FLASH_UP_MS = 250L;
        private static final long FLASH_DOWN_MS = 650L;
        private static final float FLASH = 0.6f;       // lines brighten briefly on unlock
        private static final float ZOOM_HOME = 1.2f;
        private static final float REVEAL_HIDDEN = -0.06f;
        private static final float REVEAL_SHOWN = 1.06f;
        private static final float PHASE_PER_SEC = 1f / 20f; // one contour step in ~20 s
        private static final float AOD_PHASE_PER_TICK = 1f / 80f;

        private final Handler handler = new Handler(Looper.getMainLooper());
        private final Surface surface;
        private final float density;

        private int mode = NONE;
        private boolean visible;
        private boolean aodActive;
        private long lastTickMs;
        private long animStartMs;
        private boolean revealing;
        // lock <-> home: zoom and dim together, unlocking also flashes
        private final PathInterpolator ease = new PathInterpolator(0.33f, 0f, 0.1f, 1f); // S9 SineInOut90
        private boolean sweepingHome;
        private long sweepStartMs, sweepMs;
        private float homeFrom, zoomFrom;
        private boolean flash;

        private volatile float phase;
        private volatile float zoom = 1f;
        private volatile float boost = 1f;
        private volatile float reveal = REVEAL_HIDDEN;
        private volatile float home;
        private volatile float aod;
        private volatile float alpha;
        private volatile float shiftX;
        private volatile float shiftY;

        private final Runnable tick = new Runnable() {
            @Override
            public void run() {
                if (!visible || aodActive || mode == BLACK || mode == NONE) return;
                long now = SystemClock.uptimeMillis();
                float dt = Math.min(0.1f, Math.max(0f, (now - lastTickMs) / 1000f));
                lastTickMs = now;

                phase = wrap(phase + PHASE_PER_SEC * dt, 1f);

                if (revealing) {
                    float t = (now - animStartMs) / (float) REVEAL_MS;
                    if (t >= 1f) {
                        reveal = REVEAL_SHOWN;
                        revealing = false;
                    } else {
                        reveal = REVEAL_HIDDEN + (REVEAL_SHOWN - REVEAL_HIDDEN) * t;
                    }
                }
                if (sweepingHome) {
                    long ms = now - sweepStartMs;
                    float t = Math.min(1f, ms / (float) sweepMs);
                    float e = ease.getInterpolation(t);
                    home = homeFrom + (homeTarget() - homeFrom) * e;
                    zoom = zoomFrom + (zoomTarget() - zoomFrom) * e;
                    boost = flash ? 1f + FLASH * flashCurve(ms) : 1f;
                    if (t >= 1f) finishSweep();
                }
                surface.requestRender();
                handler.postDelayed(this, FRAME_MS);
            }
        };

        // GL state
        private int program;
        private int posLoc, texLoc;
        private int uniColor, uniField, uniFieldSize, uniTexPerPx, uniDp;
        private int uniPhase, uniReveal, uniHome, uniAod, uniAlpha, uniZoom, uniBoost, uniShift;
        private int colorTex, fieldTex;
        private int fieldW = 1, fieldH = 1;
        private int viewW, viewH;
        private float texPerPx = 1f;
        private final float[] quad = new float[16];
        private final FloatBuffer quadBuf = ByteBuffer.allocateDirect(64)
                .order(ByteOrder.nativeOrder()).asFloatBuffer();

        ContourScene(SurfaceHolder holder) {
            density = getResources().getDisplayMetrics().density;
            surface = new Surface(N9ReLive.this, holder);
            surface.setEGLContextClientVersion(2);
            surface.setPreserveEGLContextOnPause(true);
            surface.setRenderer(this);
            surface.setRenderMode(GLSurfaceView.RENDERMODE_WHEN_DIRTY);
        }

        private static float wrap(float v, float mod) {
            v %= mod;
            return v < 0f ? v + mod : v;
        }

        private void startTick() {
            handler.removeCallbacks(tick);
            if (!visible || aodActive || mode == BLACK || mode == NONE) return;
            lastTickMs = SystemClock.uptimeMillis();
            handler.postDelayed(tick, FRAME_MS);
        }

        private void stopTick() {
            handler.removeCallbacks(tick);
        }

        private float homeTarget() {
            return mode == HOME ? 1f : 0f;
        }

        private float zoomTarget() {
            return mode == HOME ? ZOOM_HOME : 1f;
        }

        /** Quick rise, slower fall back to normal. */
        private static float flashCurve(long ms) {
            if (ms < FLASH_UP_MS) return ms / (float) FLASH_UP_MS;
            return Math.max(0f, 1f - (ms - FLASH_UP_MS) / (float) FLASH_DOWN_MS);
        }

        private void startSweep(long ms, boolean withFlash) {
            homeFrom = home;
            zoomFrom = zoom;
            sweepMs = ms;
            flash = withFlash;
            sweepStartMs = SystemClock.uptimeMillis();
            sweepingHome = true;
        }

        private void finishSweep() {
            home = homeTarget();
            zoom = zoomTarget();
            boost = 1f;
            sweepingHome = false;
        }

        private void finishPendingAnims() {
            if (revealing) {
                reveal = REVEAL_SHOWN;
                revealing = false;
            }
            if (sweepingHome) finishSweep();
        }

        @Override
        public void visible(boolean visible) {
            this.visible = visible;
            if (visible) {
                surface.onResume();
                surface.requestRender();
                if (!aodActive) startTick();
            } else {
                stopTick();
                finishPendingAnims();
                surface.onPause();
            }
        }

        @Override
        public void black() {
            if (mode == BLACK && !aodActive) return;
            mode = BLACK;
            stopTick();
            revealing = false;
            sweepingHome = false;
            reveal = REVEAL_HIDDEN;
            home = 0f;
            zoom = 1f;
            boost = 1f;
            alpha = 0f;
            surface.requestRender();
        }

        @Override
        public void lock() {
            if (mode == LOCK && !aodActive) return;
            int prev = mode;
            mode = LOCK;
            alpha = 1f;
            if (prev == HOME) {
                reveal = REVEAL_SHOWN;
                revealing = false;
                startSweep(HOME_MS, false);
            } else {
                home = 0f;
                zoom = 1f;
                boost = 1f;
                sweepingHome = false;
                reveal = REVEAL_HIDDEN;
                revealing = true;
                animStartMs = SystemClock.uptimeMillis();
            }
            if (visible && !aodActive) {
                surface.requestRender();
                startTick();
            }
        }

        @Override
        public void home() {
            if (mode == HOME && !aodActive) return;
            mode = HOME;
            alpha = 1f;
            reveal = REVEAL_SHOWN;
            revealing = false;
            // From the lock screen, the AOD (NONE) or a dark screen: zoom in like the S9.
            startSweep(UNLOCK_MS, true);
            if (visible && !aodActive) {
                surface.requestRender();
                startTick();
            }
        }

        @Override
        public void aod(boolean active) {
            aodActive = active;
            if (!active) {
                // The surface still shows the AOD lines: whatever comes next must draw anew.
                mode = NONE;
                aod = 0f;
                shiftX = 0f;
                shiftY = 0f;
                return;
            }
            stopTick();
            revealing = false;
            sweepingHome = false;
            aod = 1f;
            home = 0f;
            zoom = 1f;
            boost = 1f;
            reveal = REVEAL_SHOWN;
            alpha = 1f;
            shiftX = 0f;
            shiftY = 0f;
            visible(true);
            surface.requestRender();
        }

        @Override
        public void aodTick(int step) {
            if (!aodActive) return;
            // Barely moving: one step per second, so every step must be tiny.
            phase = wrap(phase + AOD_PHASE_PER_TICK, 1f);
            // Slowly drift up to ~8 px over several minutes against burn-in.
            float angle = step * 0.025f;
            float px = 8f * density / Math.max(density, 1f);
            if (viewW > 0 && viewH > 0) {
                shiftX = (float) Math.sin(angle) * px * texPerPx / Math.max(fieldW, 1);
                shiftY = (float) Math.cos(angle * 0.7f) * px * texPerPx / Math.max(fieldH, 1);
            }
            surface.requestRender();
        }

        @Override public void touch(MotionEvent event) {}

        @Override
        public void destroy() {
            stopTick();
            surface.destroy();
        }

        // --- OpenGL ES 2.0 ---

        @Override
        public void onSurfaceCreated(GL10 gl, EGLConfig config) {
            int vs = compile(GLES20.GL_VERTEX_SHADER, readRaw(R.raw.n9re_vert));
            int fs = compile(GLES20.GL_FRAGMENT_SHADER, readRaw(R.raw.n9re_frag));
            program = GLES20.glCreateProgram();
            GLES20.glAttachShader(program, vs);
            GLES20.glAttachShader(program, fs);
            GLES20.glLinkProgram(program);
            GLES20.glDeleteShader(vs);
            GLES20.glDeleteShader(fs);

            posLoc = GLES20.glGetAttribLocation(program, "aPos");
            texLoc = GLES20.glGetAttribLocation(program, "aTex");
            uniColor = GLES20.glGetUniformLocation(program, "uColor");
            uniField = GLES20.glGetUniformLocation(program, "uField");
            uniFieldSize = GLES20.glGetUniformLocation(program, "uFieldSize");
            uniTexPerPx = GLES20.glGetUniformLocation(program, "uTexPerPx");
            uniDp = GLES20.glGetUniformLocation(program, "uDp");
            uniPhase = GLES20.glGetUniformLocation(program, "uPhase");
            uniReveal = GLES20.glGetUniformLocation(program, "uReveal");
            uniHome = GLES20.glGetUniformLocation(program, "uHome");
            uniAod = GLES20.glGetUniformLocation(program, "uAod");
            uniAlpha = GLES20.glGetUniformLocation(program, "uAlpha");
            uniZoom = GLES20.glGetUniformLocation(program, "uZoom");
            uniBoost = GLES20.glGetUniformLocation(program, "uBoost");
            uniShift = GLES20.glGetUniformLocation(program, "uShift");

            int[] tex = new int[2];
            GLES20.glGenTextures(2, tex, 0);
            colorTex = tex[0];
            fieldTex = tex[1];
            loadTexture(colorTex, "n9_re_" + color + "_col", GLES20.GL_LINEAR, false);
            loadTexture(fieldTex, "n9_re_" + color + "_fld", GLES20.GL_NEAREST, true);
            GLES20.glClearColor(0f, 0f, 0f, 1f);
        }

        private void loadTexture(int texId, String name, int filter, boolean isField) {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inPremultiplied = false;
            opts.inScaled = false;
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            Bitmap bmp;
            try (InputStream in = Packs.picture(N9ReLive.this, name)) {
                bmp = BitmapFactory.decodeStream(in, null, opts);
            } catch (IOException e) {
                return;
            }
            if (bmp == null) return;
            if (isField) {
                fieldW = bmp.getWidth();
                fieldH = bmp.getHeight();
            }
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texId);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, filter);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, filter);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
            GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bmp, 0);
            bmp.recycle();
        }

        @Override
        public void onSurfaceChanged(GL10 gl, int width, int height) {
            viewW = width;
            viewH = height;
            GLES20.glViewport(0, 0, width, height);
            updateQuad();
        }

        @Override
        public void onDrawFrame(GL10 gl) {
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);
            if (viewW <= 0 || viewH <= 0 || fieldW <= 1) return;

            GLES20.glUseProgram(program);
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, colorTex);
            GLES20.glUniform1i(uniColor, 0);

            GLES20.glActiveTexture(GLES20.GL_TEXTURE1);
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, fieldTex);
            GLES20.glUniform1i(uniField, 1);

            GLES20.glUniform2f(uniFieldSize, fieldW, fieldH);
            GLES20.glUniform1f(uniTexPerPx, texPerPx);
            GLES20.glUniform1f(uniDp, density);
            GLES20.glUniform1f(uniPhase, phase);
            GLES20.glUniform1f(uniReveal, reveal);
            GLES20.glUniform1f(uniHome, home);
            GLES20.glUniform1f(uniAod, aod);
            GLES20.glUniform1f(uniAlpha, alpha);
            GLES20.glUniform1f(uniZoom, zoom);
            GLES20.glUniform1f(uniBoost, boost);
            GLES20.glUniform2f(uniShift, shiftX, shiftY);

            quadBuf.position(0);
            quadBuf.put(quad).position(0);
            GLES20.glEnableVertexAttribArray(posLoc);
            GLES20.glEnableVertexAttribArray(texLoc);
            quadBuf.position(0);
            GLES20.glVertexAttribPointer(posLoc, 2, GLES20.GL_FLOAT, false, 16, quadBuf);
            quadBuf.position(2);
            GLES20.glVertexAttribPointer(texLoc, 2, GLES20.GL_FLOAT, false, 16, quadBuf);
            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);
        }

        private void updateQuad() {
            if (viewW <= 0 || viewH <= 0 || fieldW <= 1) return;
            float vw = viewW, vh = viewH;
            float tw = fieldW, th = fieldH;
            float fit = Math.max(vw / tw, vh / th);
            float dw = tw * fit;
            float dh = th * fit;
            texPerPx = 1f / fit;
            float uSpan = vw / dw;
            float vSpan = vh / dh;
            float u0 = 0.5f - uSpan * 0.5f;
            float u1 = 0.5f + uSpan * 0.5f;
            float v0 = 0.5f - vSpan * 0.5f;
            float v1 = 0.5f + vSpan * 0.5f;
            quad[0] = -1f; quad[1] = -1f; quad[2] = u0; quad[3] = v1;
            quad[4] =  1f; quad[5] = -1f; quad[6] = u1; quad[7] = v1;
            quad[8] = -1f; quad[9] =  1f; quad[10] = u0; quad[11] = v0;
            quad[12] = 1f; quad[13] =  1f; quad[14] = u1; quad[15] = v0;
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
            int shader = GLES20.glCreateShader(type);
            GLES20.glShaderSource(shader, src);
            GLES20.glCompileShader(shader);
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
