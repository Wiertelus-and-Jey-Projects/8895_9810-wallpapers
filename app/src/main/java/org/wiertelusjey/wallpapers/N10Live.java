package org.wiertelusjey.wallpapers;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.graphics.SurfaceTexture;
import android.media.MediaPlayer;
import android.opengl.GLES11Ext;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.MotionEvent;
import android.view.SurfaceHolder;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/**
 * The Note 10+ wallpaper, a video as in the original: 15 seconds forward and the
 * same backward. It runs on the lock screen. After unlocking it goes on to the
 * end and rests there, where it looks as at the start.
 */
public abstract class N10Live extends LiveWallpaper {
    private final String color;

    N10Live(String color) {
        this.color = color;
    }

    public static final class Silver extends N10Live { public Silver() { super("silver"); } }
    public static final class Black extends N10Live { public Black() { super("black"); } }

    @Override
    String picture() {
        return "n10_live_" + color;
    }

    @Override
    Scene createScene(SurfaceHolder holder) {
        return new Bubble(holder);
    }

    private final class Bubble implements Scene, GLSurfaceView.Renderer {
        private final Surface surface;
        private MediaPlayer player; // while there is an EGL surface texture
        private final Handler handler = new Handler(Looper.getMainLooper());
        private boolean destroyed;
        private volatile SurfaceTexture videoTex;
        private android.view.Surface videoSurface;
        private boolean prepared;
        private boolean visible;
        private boolean loop;
        /** Nothing left to play until the lock screen comes back. */
        private boolean rests;
        private int position; // when the surface was lost
        private volatile boolean frameAvailable;

        private int program;
        private int posLoc, texLoc, uniTex, uniDark, uniMat;
        private int texture;
        private int viewW, viewH;
        private int videoW = 1, videoH = 1;
        private final float[] stMatrix = new float[16];
        private final float[] quad = new float[16];
        private final FloatBuffer quadBuf = ByteBuffer.allocateDirect(64)
                .order(ByteOrder.nativeOrder()).asFloatBuffer();

        Bubble(SurfaceHolder holder) {
            surface = new Surface(N10Live.this, holder);
            surface.setEGLContextClientVersion(2);
            surface.setPreserveEGLContextOnPause(true);
            surface.setRenderer(this);
            surface.setRenderMode(GLSurfaceView.RENDERMODE_WHEN_DIRTY);
        }

        private void startPlayer() {
            if (player != null || videoSurface == null) return;
            MediaPlayer next = new MediaPlayer();
            player = next;
            try (AssetFileDescriptor video = Packs.video(N10Live.this, "n10_video_" + color)) {
                next.setDataSource(video.getFileDescriptor(), video.getStartOffset(), video.getLength());
                // Not setDisplay: that wants to keep the screen on, which a wallpaper must not.
                next.setSurface(videoSurface);
                next.setVolume(0, 0);
                next.setOnVideoSizeChangedListener((p, w, h) -> {
                    if (w > 0 && h > 0) { videoW = w; videoH = h; }
                });
                next.setOnPreparedListener(p -> {
                    prepared = true;
                    videoW = p.getVideoWidth() > 0 ? p.getVideoWidth() : videoW;
                    videoH = p.getVideoHeight() > 0 ? p.getVideoHeight() : videoH;
                    p.seekTo(position); // also shows the picture when nothing plays
                    update();
                });
                next.setOnCompletionListener(p -> {
                    rests = true;
                    surface.requestRender();
                });
                next.setOnErrorListener((p, what, extra) -> {
                    Log.w("N10Live", "video error " + what + " " + extra);
                    releasePlayer();
                    return true;
                });
                next.prepareAsync();
            } catch (IOException | RuntimeException e) {
                Log.w("N10Live", e);
                releasePlayer();
            }
        }

        private void releasePlayer() {
            if (player == null) return;
            if (prepared) position = rests ? 0 : player.getCurrentPosition();
            prepared = false;
            player.release();
            player = null;
        }

        private void releaseVideoTex() {
            if (videoSurface != null) { videoSurface.release(); videoSurface = null; }
            if (videoTex != null) { videoTex.release(); videoTex = null; }
        }

        private void update() {
            if (!prepared) return;
            player.setLooping(loop);
            boolean play = visible && !rests;
            if (play && !player.isPlaying()) player.start();
            else if (!play && player.isPlaying()) player.pause();
        }

        @Override
        public void visible(boolean visible) {
            this.visible = visible;
            if (visible) {
                surface.onResume();
                surface.requestRender();
            } else {
                surface.onPause();
            }
            update();
        }

        @Override
        public void black() {
            loop = false;
            if (prepared && player.isPlaying()) player.pause();
        }

        @Override
        public void lock() {
            loop = true;
            rests = false;
            update();
        }

        @Override
        public void home() {
            loop = false;
            update();
        }

        @Override
        public void darkChanged() {
            surface.requestRender();
        }

        @Override
        public void touch(MotionEvent event) {}

        @Override
        public void destroy() {
            destroyed = true;
            releasePlayer();
            releaseVideoTex();
            surface.destroy();
        }

        // --- OpenGL ES 2.0 ---

        private static final String VERT =
                "attribute vec2 aPos;\n"
                + "attribute vec2 aTex;\n"
                + "uniform mat4 uTexMatrix;\n"
                + "varying vec2 vTex;\n"
                + "void main() {\n"
                + "    vTex = (uTexMatrix * vec4(aTex, 0.0, 1.0)).xy;\n"
                + "    gl_Position = vec4(aPos, 0.0, 1.0);\n"
                + "}\n";

        private static final String FRAG =
                "#extension GL_OES_EGL_image_external : require\n"
                + "precision highp float;\n"
                + "uniform samplerExternalOES uTex;\n"
                + "uniform float uDark;\n"
                + "varying vec2 vTex;\n"
                + DarkEdition.GLSL_FUNC
                + "void main() {\n"
                + "    vec3 c = texture2D(uTex, vTex).rgb;\n"
                + "    c = applyDark(c, uDark, gl_FragCoord.xy);\n"
                + "    gl_FragColor = vec4(c, 1.0);\n"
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
            uniDark = GLES20.glGetUniformLocation(program, "uDark");
            uniMat = GLES20.glGetUniformLocation(program, "uTexMatrix");
            GLES20.glUseProgram(program);
            GLES20.glUniform1i(uniTex, 0);

            int[] tex = new int[1];
            GLES20.glGenTextures(1, tex, 0);
            texture = tex[0];
            GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, texture);
            GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
            GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
            GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
            GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
            GLES20.glClearColor(0f, 0f, 0f, 1f);

            SurfaceTexture old = videoTex;
            SurfaceTexture next = new SurfaceTexture(texture);
            next.setOnFrameAvailableListener(st -> {
                frameAvailable = true;
                surface.requestRender();
            });
            videoTex = next;
            // The player belongs to the main thread. Not surface.post: this view is in no window.
            handler.post(() -> {
                releasePlayer();
                if (videoSurface != null) videoSurface.release();
                if (old != null) old.release();
                if (destroyed) return;
                videoSurface = new android.view.Surface(next);
                startPlayer();
            });
        }

        @Override
        public void onSurfaceChanged(GL10 gl, int width, int height) {
            viewW = width; viewH = height;
            GLES20.glViewport(0, 0, width, height);
        }

        @Override
        public void onDrawFrame(GL10 gl) {
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);
            if (frameAvailable && videoTex != null) {
                frameAvailable = false;
                try {
                    videoTex.updateTexImage();
                    videoTex.getTransformMatrix(stMatrix);
                } catch (RuntimeException e) {
                    Log.w("N10Live", e);
                }
            }
            if (viewW <= 0 || viewH <= 0 || videoTex == null) return;
            updateQuad();
            GLES20.glUseProgram(program);
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
            GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, texture);
            GLES20.glUniform1i(uniTex, 0);
            GLES20.glUniform1f(uniDark, DarkPass.amount);
            GLES20.glUniformMatrix4fv(uniMat, 1, false, stMatrix, 0);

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
            float tw = videoW, th = videoH;
            float fit = Math.max(vw / (landscape ? th : tw), vh / (landscape ? tw : th));
            float dw = (landscape ? th : tw) * fit;
            float dh = (landscape ? tw : th) * fit;
            // u and v belong to the picture: turned, u runs along the height of the screen.
            float uSpan = landscape ? vh / dh : vw / dw;
            float vSpan = landscape ? vw / dw : vh / dh;
            float u0 = 0.5f - uSpan * 0.5f;
            float u1 = 0.5f + uSpan * 0.5f;
            float v0 = 0.5f - vSpan * 0.5f;
            float v1 = 0.5f + vSpan * 0.5f;
            if (!landscape) {
                quad[0] = -1f; quad[1] = -1f; quad[2] = u0; quad[3] = v0;
                quad[4] =  1f; quad[5] = -1f; quad[6] = u1; quad[7] = v0;
                quad[8] = -1f; quad[9] =  1f; quad[10] = u0; quad[11] = v1;
                quad[12] = 1f; quad[13] =  1f; quad[14] = u1; quad[15] = v1;
            } else {
                // Rotate 90 degrees clockwise so the bubble ends up at the right/lower side.
                quad[0] = -1f; quad[1] = -1f; quad[2] = u0; quad[3] = v1;
                quad[4] =  1f; quad[5] = -1f; quad[6] = u0; quad[7] = v0;
                quad[8] = -1f; quad[9] =  1f; quad[10] = u1; quad[11] = v1;
                quad[12] = 1f; quad[13] =  1f; quad[14] = u1; quad[15] = v0;
            }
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
