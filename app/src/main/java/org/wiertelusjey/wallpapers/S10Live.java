package org.wiertelusjey.wallpapers;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.GLUtils;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.animation.PathInterpolator;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/**
 * The S10+ animated wallpaper with Samsung's tilt effect (TiltColorController):
 * enter animation on lock screen wake, gyroscope hue shift and pan, Mix cycles
 * through s10_extra_1..10 on each wake to the lock screen.
 */
public abstract class S10Live extends LiveWallpaper {
    private final String color;
    private final boolean mix;

    S10Live(String color, boolean mix) {
        this.color = color;
        this.mix = mix;
    }

    public static final class Coral extends S10Live { public Coral() { super("coral", false); } }
    public static final class Purple extends S10Live { public Purple() { super("purple", false); } }
    public static final class Green extends S10Live { public Green() { super("green", false); } }
    public static final class Blue extends S10Live { public Blue() { super("blue", false); } }
    public static final class Orange extends S10Live { public Orange() { super("orange", false); } }
    public static final class Yellow extends S10Live { public Yellow() { super("yellow", false); } }
    public static final class Mix extends S10Live { public Mix() { super("mix", true); } }

    @Override
    String picture() {
        return mix ? "s10_extra_1" : "s10_lock_" + color;
    }

    @Override
    boolean needsPack() {
        return true; // animates the lock pictures
    }

    @Override
    Scene createScene(SurfaceHolder holder) {
        return new TiltScene(holder);
    }

    private final class TiltScene implements Scene, GLSurfaceView.Renderer, SensorEventListener {
        private final PathInterpolator ease = new PathInterpolator(0.17f, 0.17f, 0f, 1f);
        private final Handler handler = new Handler(Looper.getMainLooper());
        private final Gyro gyro = new Gyro();
        private final SensorManager sensors = (SensorManager) getSystemService(SENSOR_SERVICE);
        private final Sensor gyroSensor = Gyro.find(sensors);
        private final Surface surface;

        private static final int NONE = 0, BLACK = 1, LOCK = 2, HOME = 3;
        private int mode = NONE;
        private boolean visible;
        private boolean sensing;
        private boolean gyroAllowed;
        private int mixIndex;
        private volatile Bitmap pendingBitmap;
        /** The picture for the next wake up is loaded or on its way. */
        private boolean mixReady;
        private String shown;

        // Enter animation state (matches TiltColorController)
        private ValueAnimator enterAnim;
        private ValueAnimator alphaAnim;
        private volatile float hue = 0f;
        private volatile float saturation = 1f;
        private volatile float scale = 1f;
        private volatile float alpha = 1f;

        // Gyroscope tilt state
        private float totalRotation;
        private float maxRotation;
        private float tiltStart, tiltCurrent, tiltTarget, tiltDelta;
        private volatile float tiltValue;

        private final Runnable tiltStep = new Runnable() {
            @Override
            public void run() {
                if (!gyroAllowed || (enterAnim != null && enterAnim.isRunning())) return;
                float d = tiltDelta;
                float frac = d == 0f ? 1f : Math.abs((tiltCurrent - tiltStart) / d);
                float step = (Math.max(0.001f, 1f - ease.getInterpolation(frac)) * d) / 20f;
                step = d > 0f ? Math.max(0.001f, step) : Math.min(-0.001f, step);
                if (Math.abs(step) > Math.abs(tiltTarget - tiltCurrent)) {
                    tiltCurrent = tiltTarget;
                } else {
                    tiltCurrent += step;
                }
                tiltValue = tiltCurrent;
                hue = tiltValue * 30f;
                surface.requestRender();
                if (gyroAllowed && tiltCurrent != tiltTarget) {
                    handler.postDelayed(this, 50L);
                }
            }
        };

        // GL state
        private int program;
        private int posLoc, texLoc, uniTex, uniMat, uniAlpha, uniDark;
        private int texture;
        private int texW = 1, texH = 1;
        private int viewW, viewH;
        private final float[] colorMat = new float[9];
        private final float[] quad = new float[16];
        private final FloatBuffer quadBuf = ByteBuffer.allocateDirect(64)
                .order(ByteOrder.nativeOrder()).asFloatBuffer();

        TiltScene(SurfaceHolder holder) {
            surface = new Surface(S10Live.this, holder);
            surface.setEGLContextClientVersion(2);
            surface.setPreserveEGLContextOnPause(true);
            surface.setRenderer(this);
            surface.setRenderMode(GLSurfaceView.RENDERMODE_WHEN_DIRTY);
            load(picture(), null);
        }

        /** Loads a picture for the next frame, then runs something on the main thread. */
        private void load(String name, Runnable then) {
            shown = name;
            new Thread(() -> {
                try (InputStream in = Packs.picture(S10Live.this, name)) {
                    Bitmap bmp = BitmapFactory.decodeStream(in);
                    if (bmp != null) {
                        pendingBitmap = bmp;
                        handler.post(() -> {
                            if (then != null) then.run();
                            surface.requestRender();
                        });
                    }
                } catch (IOException e) {
                    // keep existing texture
                }
            }).start();
        }

        private void nextMix(Runnable then) {
            mixReady = true;
            mixIndex = (mixIndex + 1) % 10;
            load("s10_extra_" + (mixIndex + 1), then);
        }

        @Override
        public void visible(boolean visible) {
            this.visible = visible;
            if (visible) {
                surface.onResume();
                if (mode == HOME || mode == LOCK) resumeSensor();
                surface.requestRender();
            } else {
                // When waking up the wallpaper is often hidden for a moment. The start
                // animation has to run again then, or the picture would stay invisible.
                if (mode == LOCK && alphaAnim != null && enterAnim != null && enterAnim.isRunning()) {
                    mode = NONE;
                    if (mix) mixReady = true; // the same picture, not the next one
                }
                stopTilt();
                stopAnims();
                surface.onPause();
            }
        }

        @Override
        public void black() {
            if (mode == BLACK) return;
            mode = BLACK;
            stopTilt();
            stopAnims();
            hue = -30f;
            saturation = 1.2f;
            scale = 1.1f;
            alpha = 0f;
            tiltValue = 0f;
            if (mix && !mixReady) nextMix(null);
            surface.requestRender();
        }

        @Override
        public void lock() {
            // Called again and again while the lock screen is there.
            if (mode == LOCK || !visible) return;
            mode = LOCK;
            if (mix && !mixReady) nextMix(this::startEnter); // only in the preview, which is never black
            else startEnter();
            mixReady = false;
        }

        @Override
        public void home() {
            if (mode == HOME) return;
            // From the lock screen everything just goes on, also the start animation.
            boolean goOn = mode == LOCK;
            mode = HOME;
            if (goOn) return;
            stopAnims();
            hue = 0f;
            saturation = 1f;
            scale = 1f;
            alpha = 1f;
            if (visible) {
                resumeSensor();
                surface.requestRender();
            }
        }

        @Override
        public void darkChanged() {
            surface.requestRender();
        }

        @Override
        public void touch(MotionEvent event) {}

        @Override
        public void destroy() {
            stopTilt();
            stopAnims();
            surface.destroy();
        }

        private void startEnter() {
            stopTilt();
            stopAnims();
            hue = -30f;
            saturation = 1.2f;
            scale = 1.1f;
            alpha = 0f;
            tiltValue = 0f;
            tiltCurrent = 0f;
            tiltTarget = 0f;

            enterAnim = ValueAnimator.ofFloat(0f, 1f);
            enterAnim.setDuration(1000L);
            enterAnim.setInterpolator(ease);
            enterAnim.addUpdateListener(a -> {
                float t = (float) a.getAnimatedValue();
                hue = -30f + 30f * t;
                saturation = 1.2f - 0.2f * t;
                scale = 1.1f - 0.1f * t;
                surface.requestRender();
            });
            enterAnim.addListener(new AnimatorListenerAdapter() {
                private boolean canceled;
                @Override public void onAnimationCancel(Animator a) { canceled = true; }
                @Override public void onAnimationEnd(Animator a) {
                    if (!canceled && visible) resumeSensor();
                }
            });
            enterAnim.start();

            alphaAnim = ValueAnimator.ofFloat(0f, 1f);
            alphaAnim.setDuration(350L);
            alphaAnim.setInterpolator(ease);
            alphaAnim.addUpdateListener(a -> {
                alpha = (float) a.getAnimatedValue();
                surface.requestRender();
            });
            alphaAnim.start();
            surface.requestRender();
        }

        private void stopAnims() {
            if (enterAnim != null) { enterAnim.cancel(); enterAnim = null; }
            if (alphaAnim != null) { alphaAnim.cancel(); alphaAnim = null; }
        }

        private void resumeSensor() {
            gyroAllowed = true;
            if (!sensing && gyroSensor != null && visible) {
                sensing = true;
                sensors.registerListener(this, gyroSensor, SensorManager.SENSOR_DELAY_UI);
            }
        }

        private void stopTilt() {
            gyroAllowed = false;
            handler.removeCallbacks(tiltStep);
            totalRotation = 0f;
            maxRotation = 0f;
            if (sensing) {
                sensing = false;
                sensors.unregisterListener(this);
            }
        }

        @Override
        public void onAccuracyChanged(Sensor sensor, int accuracy) {}

        @Override
        public void onSensorChanged(SensorEvent event) {
            if (!gyro.due(event)) return;
            float f2 = event.values[1];
            if (!gyroAllowed || !visible || Math.abs(f2) == 0f) return;
            if (enterAnim != null && enterAnim.isRunning()) return;
            totalRotation += f2;
            if (Math.abs(totalRotation) > 160f) {
                totalRotation = totalRotation >= 0f ? -160f : 160f;
                maxRotation = totalRotation;
            } else if (Math.abs(totalRotation) > Math.abs(maxRotation)) {
                maxRotation = totalRotation;
            } else if (maxRotation * totalRotation < 0f) {
                maxRotation = 0f;
            }
            float fMax;
            if (Math.abs(maxRotation) > 10f) {
                float abs = Math.abs(maxRotation);
                fMax = Math.max(-abs, Math.min(abs, totalRotation)) / abs;
            } else {
                fMax = Math.max(-10f, Math.min(10f, totalRotation)) / 10f;
            }
            tiltStart = tiltCurrent;
            tiltTarget = fMax;
            tiltDelta = tiltTarget - tiltStart;
            handler.removeCallbacks(tiltStep);
            handler.post(tiltStep);
        }

        // --- OpenGL ES 2.0 ---

        private static final String VERT =
                "attribute vec2 aPos;\n"
                + "attribute vec2 aTex;\n"
                + "varying vec2 vTex;\n"
                + "void main() {\n"
                + "    vTex = aTex;\n"
                + "    gl_Position = vec4(aPos, 0.0, 1.0);\n"
                + "}\n";

        private static final String FRAG =
                "precision highp float;\n"
                + "uniform sampler2D uTex;\n"
                + "uniform mat3 uColorMat;\n"
                + "uniform float uAlpha;\n"
                + "uniform float uDark;\n"
                + "varying vec2 vTex;\n"
                + DarkEdition.GLSL_FUNC
                + "void main() {\n"
                + "    vec3 c = texture2D(uTex, vTex).rgb;\n"
                + "    c = clamp(uColorMat * c, 0.0, 1.0);\n"
                + "    c = applyDark(c, uDark, gl_FragCoord.xy);\n"
                + "    gl_FragColor = vec4(c * uAlpha, 1.0);\n"
                + "}\n";

        @Override
        public void onSurfaceCreated(GL10 gl, EGLConfig config) {
            int vs = compile(GLES20.GL_VERTEX_SHADER, VERT);
            int fs = compile(GLES20.GL_FRAGMENT_SHADER, FRAG);
            program = GLES20.glCreateProgram();
            GLES20.glAttachShader(program, vs);
            GLES20.glAttachShader(program, fs);
            GLES20.glLinkProgram(program);
            GLES20.glDeleteShader(vs);
            GLES20.glDeleteShader(fs);
            posLoc = GLES20.glGetAttribLocation(program, "aPos");
            texLoc = GLES20.glGetAttribLocation(program, "aTex");
            uniTex = GLES20.glGetUniformLocation(program, "uTex");
            uniMat = GLES20.glGetUniformLocation(program, "uColorMat");
            uniAlpha = GLES20.glGetUniformLocation(program, "uAlpha");
            uniDark = GLES20.glGetUniformLocation(program, "uDark");
            int[] tex = new int[1];
            GLES20.glGenTextures(1, tex, 0);
            texture = tex[0];
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texture);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
            GLES20.glClearColor(0f, 0f, 0f, 1f);
            // After a lost GL context the picture is gone too.
            if (texW > 1 && pendingBitmap == null) handler.post(() -> load(shown, null));
        }

        @Override
        public void onSurfaceChanged(GL10 gl, int width, int height) {
            viewW = width; viewH = height;
            GLES20.glViewport(0, 0, width, height);
        }

        @Override
        public void onDrawFrame(GL10 gl) {
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);
            Bitmap bmp = pendingBitmap;
            if (bmp != null) {
                pendingBitmap = null;
                texW = bmp.getWidth();
                texH = bmp.getHeight();
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texture);
                GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bmp, 0);
                bmp.recycle();
            }
            if (viewW <= 0 || viewH <= 0 || texW <= 1) return;
            updateQuad();
            updateColorMatrix(hue, saturation);

            GLES20.glUseProgram(program);
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texture);
            GLES20.glUniform1i(uniTex, 0);
            GLES20.glUniformMatrix3fv(uniMat, 1, false, colorMat, 0);
            GLES20.glUniform1f(uniAlpha, alpha);
            GLES20.glUniform1f(uniDark, DarkPass.amount);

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
            boolean landscape = viewW > viewH;
            float vw = viewW, vh = viewH;
            float tw = texW, th = texH;
            float fit = Math.max(vw / (landscape ? th : tw), vh / (landscape ? tw : th));
            float dw = (landscape ? th : tw) * fit;
            float dh = (landscape ? tw : th) * fit;
            float s = scale;
            // Pan up to 5% of the short side, limited by the free part.
            float pan = -Math.min(Math.min(vw, vh) * 0.05f, Math.abs(vw - vh) / 2f) * tiltValue / s;
            // u and v belong to the picture: turned, u runs along the height of the screen.
            float uSpan = landscape ? vh / (dh * s) : vw / (dw * s);
            float vSpan = landscape ? vw / (dw * s) : vh / (dh * s);
            float uOff = -pan / (landscape ? dh * s : dw * s);
            float u0 = 0.5f - uSpan * 0.5f + uOff;
            float u1 = 0.5f + uSpan * 0.5f + uOff;
            float v0 = 0.5f - vSpan * 0.5f;
            float v1 = 0.5f + vSpan * 0.5f;

            if (!landscape) {
                quad[0] = -1f; quad[1] = -1f; quad[2] = u0; quad[3] = v1;
                quad[4] =  1f; quad[5] = -1f; quad[6] = u1; quad[7] = v1;
                quad[8] = -1f; quad[9] =  1f; quad[10] = u0; quad[11] = v0;
                quad[12] = 1f; quad[13] =  1f; quad[14] = u1; quad[15] = v0;
            } else {
                // Rotate 90 degrees clockwise so the top swirl ends up on the right side.
                quad[0] = -1f; quad[1] = -1f; quad[2] = u0; quad[3] = v0;
                quad[4] =  1f; quad[5] = -1f; quad[6] = u0; quad[7] = v1;
                quad[8] = -1f; quad[9] =  1f; quad[10] = u1; quad[11] = v0;
                quad[12] = 1f; quad[13] =  1f; quad[14] = u1; quad[15] = v1;
            }
        }

        /** Builds column-major 3x3 matrix for hue rotation * saturation (matches TiltColorController). */
        private void updateColorMatrix(float hueDeg, float sat) {
            float inv = 1f - sat;
            float s00 = 0.213f * inv + sat, s01 = 0.715f * inv, s02 = 0.072f * inv;
            float s10 = 0.213f * inv, s11 = 0.715f * inv + sat, s12 = 0.072f * inv;
            float s20 = 0.213f * inv, s21 = 0.715f * inv, s22 = 0.715f * inv;
            s22 = 0.072f * inv + sat;
            float rad = (Math.min(Math.max(hueDeg, -180f), 180f) / 180f) * (float) Math.PI;
            float c = (float) Math.cos(rad);
            float s = (float) Math.sin(rad);
            float r00 = 0.213f + c * 0.787f - s * 0.213f;
            float r01 = 0.715f - c * 0.715f - s * 0.715f;
            float r02 = 0.072f - c * 0.072f + s * 0.928f;
            float r10 = 0.213f - c * 0.213f + s * 0.143f;
            float r11 = 0.715f + c * 0.285f + s * 0.140f;
            float r12 = 0.072f - c * 0.072f - s * 0.283f;
            float r20 = 0.213f - c * 0.213f - s * 0.787f;
            float r21 = 0.715f - c * 0.715f + s * 0.715f;
            float r22 = 0.072f + c * 0.928f + s * 0.072f;
            // Column-major for GLSL: result = H * S * c
            colorMat[0] = r00 * s00 + r01 * s10 + r02 * s20;
            colorMat[1] = r10 * s00 + r11 * s10 + r12 * s20;
            colorMat[2] = r20 * s00 + r21 * s10 + r22 * s20;
            colorMat[3] = r00 * s01 + r01 * s11 + r02 * s21;
            colorMat[4] = r10 * s01 + r11 * s11 + r12 * s21;
            colorMat[5] = r20 * s01 + r21 * s11 + r22 * s21;
            colorMat[6] = r00 * s02 + r01 * s12 + r02 * s22;
            colorMat[7] = r10 * s02 + r11 * s12 + r12 * s22;
            colorMat[8] = r20 * s02 + r21 * s12 + r22 * s22;
        }

        private static int compile(int type, String src) {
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
