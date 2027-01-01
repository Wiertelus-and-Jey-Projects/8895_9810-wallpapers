package org.wiertelusjey.wallpapers;

import android.content.Context;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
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
 * Note 10 Reimagined: the Note 10 glass bubble drawn live instead of a video.
 * The whole picture comes from res/raw/n10re_frag.glsl, only the colours differ
 * per edition. It moves on the lock screen and slower on the home screen.
 */
public abstract class N10ReLive extends LiveWallpaper {
    private final String color;
    private static final String[] COLOR_NAMES = {"uBg1", "uBg2", "uBody", "uC1", "uC2", "uC3", "uDeep"};
    /** RGB for each of COLOR_NAMES: background top right, bottom left, inside, 3 film colours, rim. */
    private final float[] colors;
    /** Real 3D glass (raymarched, GLES 3) instead of the 2.5D look. */
    private final boolean glass3d;

    N10ReLive(String color, float... colors) {
        this.color = color;
        this.colors = colors;
        this.glass3d = colors.length == 0;
    }

    public static final class Black extends N10ReLive {
        public Black() { super("black"); }
    }

    public static final class Silver extends N10ReLive {
        public Silver() {
            super("silver",
                    0.975f, 0.978f, 0.99f,  0.78f, 0.8f, 0.89f,  0.965f, 0.995f, 1f,
                    0.45f, 0.88f, 0.96f,  0.5f, 0.93f, 0.8f,  0.93f, 0.7f, 0.9f,
                    0.33f, 0.4f, 0.88f);
        }
    }

    @Override
    String picture() {
        return "n10_re_live_" + color;
    }

    @Override
    boolean supportsAod() {
        return true;
    }

    @Override
    Scene createScene(SurfaceHolder holder) {
        return new BubbleScene(holder);
    }

    private final class BubbleScene implements Scene, GLSurfaceView.Renderer {
        private static final int NONE = 0, BLACK = 1, LOCK = 2, HOME = 3;
        private static final long FRAME_MS = 33L; // cap at ~30 fps
        private static final long ENTER_MS = 1400L;    // bubble swells in on the lock screen
        private static final long HOME_MS = 600L;      // home -> lock
        private static final long UNLOCK_MS = 1400L;   // lock or AOD -> home, as long as the S9
        private static final long FLASH_UP_MS = 250L;
        private static final long FLASH_DOWN_MS = 650L;
        private static final float FLASH = 0.6f;
        private static final float ZOOM_HOME = 1.2f;
        private final float timeWrap = glass3d ? 990f : 1000f; // every motion in the shader repeats after this
        /** While moving, the 3D glass is drawn this much smaller and scaled up. */
        private static final float MOVING_SCALE = 0.55f;
        private static final float AOD_SEC_PER_TICK = 0.6f;
        private final float SPEED = glass3d ? 1f : 1.5f; // shader seconds per real second on the lock screen

        private final Handler handler = new Handler(Looper.getMainLooper());
        private final Surface surface;
        private final float density;
        private final PathInterpolator ease = new PathInterpolator(0.33f, 0f, 0.1f, 1f); // S9 SineInOut90
        private final PathInterpolator easeOut = new PathInterpolator(0.17f, 0f, 0.2f, 1f);

        private int mode = NONE;
        private boolean visible;
        private boolean aodActive;
        private long lastTickMs;
        private boolean entering;
        private long enterStartMs;
        private boolean sweeping;
        private long sweepStartMs, sweepMs;
        private float homeFrom, zoomFrom;
        private boolean flash;

        private volatile float time = 37f; // a nice shape to start with
        private final float HOME_SPEED = SPEED * 0.5f;
        private float speed = SPEED;       // slower on the home screen
        private volatile float in;
        private volatile float zoom = 1f;
        private volatile float boost = 1f;
        private volatile float home;
        private volatile float aod;
        private volatile float alpha;
        private volatile float shiftX, shiftY;

        private final Runnable tick = new Runnable() {
            @Override
            public void run() {
                if (!visible || aodActive || mode == BLACK || mode == NONE) return;
                long now = SystemClock.uptimeMillis();
                float dt = Math.min(0.1f, Math.max(0f, (now - lastTickMs) / 1000f));
                lastTickMs = now;
                time = (time + dt * speed) % timeWrap;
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
                    speed = SPEED + (HOME_SPEED - SPEED) * homeTarget() * e;
                    if (t >= 1f) finishSweep();
                }
                surface.requestRender();
                handler.postDelayed(this, FRAME_MS);
            }
        };

        // GL state
        private int program;
        private int posLoc, texLoc;
        private final int[] uniColors = new int[7];
        private int uniRes, uniDp, uniTime;
        private int uniIn, uniZoom, uniBoost, uniHome, uniAod, uniAlpha, uniShift;
        private int viewW, viewH;
        // 3D glass: the smaller frame and the program that scales it up
        private int blitProgram, blitPos, blitTex, blitFrame;
        private int frameTex, frameBuf, frameW, frameH;
        private long drawMs, drawCount; // TEMP: draw time on the phone
        private final FloatBuffer quadBuf = ByteBuffer.allocateDirect(64)
                .order(ByteOrder.nativeOrder()).asFloatBuffer();

        BubbleScene(SurfaceHolder holder) {
            density = getResources().getDisplayMetrics().density;
            surface = new Surface(N10ReLive.this, holder);
            surface.setEGLContextClientVersion(glass3d ? 3 : 2);
            surface.setPreserveEGLContextOnPause(true);
            surface.setRenderer(this);
            surface.setRenderMode(GLSurfaceView.RENDERMODE_WHEN_DIRTY);
            // v runs down the screen, like the other scenes
            quadBuf.put(new float[] {-1f, -1f, 0f, 1f, 1f, -1f, 1f, 1f, -1f, 1f, 0f, 0f, 1f, 1f, 1f, 0f}).position(0);
        }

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
            speed = mode == HOME ? HOME_SPEED : SPEED;
            sweeping = false;
        }

        private void finishPendingAnims() {
            if (entering) {
                in = 1f;
                entering = false;
            }
            if (sweeping) finishSweep();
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
            entering = false;
            sweeping = false;
            in = 0f;
            home = 0f;
            zoom = 1f;
            boost = 1f;
            alpha = 0f;
            speed = SPEED;
            surface.requestRender();
        }

        @Override
        public void lock() {
            if (mode == LOCK && !aodActive) return;
            int prev = mode;
            mode = LOCK;
            alpha = 1f;
            if (prev == HOME) {
                in = 1f;
                entering = false;
                startSweep(HOME_MS, false);
            } else {
                home = 0f;
                zoom = 1f;
                boost = 1f;
                sweeping = false;
                in = 0f;
                entering = true;
                enterStartMs = SystemClock.uptimeMillis();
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
            in = 1f;
            entering = false;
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
                // The surface still shows the AOD look: whatever comes next must draw anew.
                mode = NONE;
                aod = 0f;
                shiftX = 0f;
                shiftY = 0f;
                return;
            }
            stopTick();
            entering = false;
            sweeping = false;
            aod = 1f;
            in = 1f;
            home = 0f;
            zoom = 1f;
            boost = 1f;
            alpha = 1f;
            shiftX = 0f;
            shiftY = 0f;
            visible(true);
            surface.requestRender();
        }

        @Override
        public void aodTick(int step) {
            if (!aodActive) return;
            // One small step per second, the bubble barely breathes.
            time = (time + AOD_SEC_PER_TICK) % timeWrap;
            // Slowly drift a few px over several minutes against burn-in.
            float angle = step * 0.025f;
            float side = Math.max(1, Math.min(viewW, viewH));
            shiftX = (float) Math.sin(angle) * 8f / side;
            shiftY = (float) Math.cos(angle * 0.7f) * 8f / side;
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
            program = glass3d ? link(R.raw.n10re3_vert, R.raw.n10re_black_frag) : link(R.raw.n9re_vert, R.raw.n10re_frag);
            if (glass3d) {
                blitProgram = link(R.raw.n9re_vert, R.raw.n10re_blit_frag);
                blitPos = GLES20.glGetAttribLocation(blitProgram, "aPos");
                blitTex = GLES20.glGetAttribLocation(blitProgram, "aTex");
                blitFrame = GLES20.glGetUniformLocation(blitProgram, "uFrame");
                int[] ids = new int[1];
                GLES20.glGenTextures(1, ids, 0);
                frameTex = ids[0];
                GLES20.glGenFramebuffers(1, ids, 0);
                frameBuf = ids[0];
                frameW = frameH = 0;
            }

            posLoc = GLES20.glGetAttribLocation(program, "aPos");
            texLoc = GLES20.glGetAttribLocation(program, "aTex");
            uniRes = GLES20.glGetUniformLocation(program, "uRes");
            uniDp = GLES20.glGetUniformLocation(program, "uDp");
            uniTime = GLES20.glGetUniformLocation(program, "uTime");
            for (int i = 0; i < uniColors.length; i++) {
                uniColors[i] = GLES20.glGetUniformLocation(program, COLOR_NAMES[i]);
            }
            uniIn = GLES20.glGetUniformLocation(program, "uIn");
            uniZoom = GLES20.glGetUniformLocation(program, "uZoom");
            uniBoost = GLES20.glGetUniformLocation(program, "uBoost");
            uniHome = GLES20.glGetUniformLocation(program, "uHome");
            uniAod = GLES20.glGetUniformLocation(program, "uAod");
            uniAlpha = GLES20.glGetUniformLocation(program, "uAlpha");
            uniShift = GLES20.glGetUniformLocation(program, "uShift");
            GLES20.glClearColor(0f, 0f, 0f, 1f);
        }

        private int link(int vertRes, int fragRes) {
            int vs = compile(GLES20.GL_VERTEX_SHADER, readRaw(vertRes));
            int fs = compile(GLES20.GL_FRAGMENT_SHADER, readRaw(fragRes));
            int prog = GLES20.glCreateProgram();
            GLES20.glAttachShader(prog, vs);
            GLES20.glAttachShader(prog, fs);
            GLES20.glLinkProgram(prog);
            GLES20.glDeleteShader(vs);
            GLES20.glDeleteShader(fs);
            return prog;
        }

        @Override
        public void onSurfaceChanged(GL10 gl, int width, int height) {
            viewW = width;
            viewH = height;
            if (glass3d) {
                int w = Math.max(1, Math.round(width * MOVING_SCALE));
                int h = Math.max(1, Math.round(height * MOVING_SCALE));
                if (w != frameW || h != frameH) {
                    frameW = w;
                    frameH = h;
                    GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, frameTex);
                    GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 0, GLES20.GL_RGBA, w, h, 0,
                            GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, null);
                    GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
                    GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
                    GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
                    GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
                    GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, frameBuf);
                    GLES20.glFramebufferTexture2D(GLES20.GL_FRAMEBUFFER, GLES20.GL_COLOR_ATTACHMENT0,
                            GLES20.GL_TEXTURE_2D, frameTex, 0);
                    GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0);
                }
            }
        }

        @Override
        public void onDrawFrame(GL10 gl) {
            if (viewW <= 0 || viewH <= 0) return;
            long start = SystemClock.uptimeMillis();
            if (!glass3d || frameW == 0) {
                GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0);
                drawScene(viewW, viewH);
            } else {
                GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, frameBuf);
                drawScene(frameW, frameH);
                GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0);
                GLES20.glViewport(0, 0, viewW, viewH);
                GLES20.glUseProgram(blitProgram);
                GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, frameTex);
                GLES20.glUniform1i(blitFrame, 0);
                drawQuad(blitPos, blitTex);
            }
            if (glass3d) { // TEMP
                GLES20.glFinish();
                drawMs += SystemClock.uptimeMillis() - start;
                if (++drawCount % 30 == 0) {
                    android.util.Log.d("N10Re", drawMs / 30 + " ms");
                    drawMs = 0;
                }
            }
        }

        private void drawScene(int w, int h) {
            GLES20.glViewport(0, 0, w, h);
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);
            GLES20.glUseProgram(program);
            GLES20.glUniform2f(uniRes, w, h);
            GLES20.glUniform1f(uniDp, density);
            GLES20.glUniform1f(uniTime, time);
            for (int i = 0; i < uniColors.length && colors.length > 0; i++) {
                GLES20.glUniform3f(uniColors[i], colors[3 * i], colors[3 * i + 1], colors[3 * i + 2]);
            }
            GLES20.glUniform1f(uniIn, in);
            GLES20.glUniform1f(uniZoom, zoom);
            GLES20.glUniform1f(uniBoost, boost);
            GLES20.glUniform1f(uniHome, home);
            GLES20.glUniform1f(uniAod, aod);
            GLES20.glUniform1f(uniAlpha, alpha);
            GLES20.glUniform2f(uniShift, shiftX, shiftY);
            drawQuad(posLoc, texLoc);
        }

        private void drawQuad(int pos, int tex) {
            GLES20.glEnableVertexAttribArray(pos);
            GLES20.glEnableVertexAttribArray(tex);
            quadBuf.position(0);
            GLES20.glVertexAttribPointer(pos, 2, GLES20.GL_FLOAT, false, 16, quadBuf);
            quadBuf.position(2);
            GLES20.glVertexAttribPointer(tex, 2, GLES20.GL_FLOAT, false, 16, quadBuf);
            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);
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
