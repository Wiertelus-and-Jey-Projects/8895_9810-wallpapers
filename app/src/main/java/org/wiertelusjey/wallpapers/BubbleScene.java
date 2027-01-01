package org.wiertelusjey.wallpapers;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.graphics.SurfaceTexture;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.MediaPlayer;
import android.opengl.GLES11Ext;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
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
 * The S20 bubbles, pre-rendered from bubbles.html because they are ray traced. Each video frame holds
 * the sharp front glass (premultiplied colour), its alpha and the blurred back bubbles:
 *
 *   +-----------+-------+
 *   |           | alpha |
 *   |   front   +-------+
 *   |           | back  |
 *   +-----------+-------+
 *
 * Put together here as in the script (in linear light), so the layers can move apart when the phone tilts.
 */
final class BubbleScene implements LiveWallpaper.Scene, GLSurfaceView.Renderer, SensorEventListener {
    /** How far the layers move at full tilt, in picture widths. */
    private static final float FRONT_SHIFT = .018f, BACK_SHIFT = -.010f;
    /** A little larger than the screen, so the moved layers never show their edge. */
    private static final float ZOOM = 1.04f;
    private static final float TILT = 6f, MAX_TILT = 1f;

    private final Context context;
    private final String video;
    private final S20ReLive.Surface surface;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final SensorManager sensors;
    private final Sensor gyroscope;
    private boolean sensing;
    private volatile float gyroX, gyroY;
    private final float[] tilt = new float[2], tiltVel = new float[2];
    private long last;

    private MediaPlayer player;
    private boolean prepared, visible, destroyed;
    private int position;
    private volatile SurfaceTexture videoTex;
    private android.view.Surface videoSurface;
    private volatile boolean frameAvailable;

    private int program, texture, posLoc, uniMat, uniFront, uniBack, uniEdge, uniScale;
    private int viewW = 1, viewH = 1, videoW = 2160, videoH = 3200;
    private final float[] stMatrix = new float[16];
    private final FloatBuffer quad = ByteBuffer.allocateDirect(32).order(ByteOrder.nativeOrder()).asFloatBuffer()
            .put(new float[] {-1, -1, 1, -1, -1, 1, 1, 1});

    BubbleScene(Context context, SurfaceHolder holder, String video) {
        this.context = context;
        this.video = video;
        sensors = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        gyroscope = sensors != null ? sensors.getDefaultSensor(Sensor.TYPE_GYROSCOPE) : null;
        surface = new S20ReLive.Surface(context, holder);
        surface.setEGLContextClientVersion(2);
        surface.setPreserveEGLContextOnPause(true);
        surface.setRenderer(this);
        surface.setRenderMode(GLSurfaceView.RENDERMODE_WHEN_DIRTY);   // drawn for each video frame
    }

    // --- the video ---

    private void startPlayer() {
        if (player != null || videoSurface == null) return;
        MediaPlayer next = new MediaPlayer();
        player = next;
        try (AssetFileDescriptor fd = Packs.video(context, video)) {
            next.setDataSource(fd.getFileDescriptor(), fd.getStartOffset(), fd.getLength());
            next.setSurface(videoSurface);   // not setDisplay: that keeps the screen on
            next.setVolume(0, 0);
            next.setLooping(true);
            next.setOnPreparedListener(p -> {
                prepared = true;
                if (p.getVideoWidth() > 0) { videoW = p.getVideoWidth(); videoH = p.getVideoHeight(); }
                p.seekTo(position);
                update();
            });
            next.setOnErrorListener((p, what, extra) -> {
                Log.w("BubbleScene", "video error " + what + " " + extra);
                releasePlayer();
                return true;
            });
            next.prepareAsync();
        } catch (IOException | RuntimeException e) {
            Log.w("BubbleScene", e);
            releasePlayer();
        }
    }

    private void releasePlayer() {
        if (player == null) return;
        if (prepared) position = player.getCurrentPosition();
        prepared = false;
        player.release();
        player = null;
    }

    private void update() {
        if (!prepared) return;
        if (visible && !player.isPlaying()) player.start();
        else if (!visible && player.isPlaying()) player.pause();
    }

    // --- Scene ---

    @Override
    public void visible(boolean visible) {
        this.visible = visible;
        if (visible) { surface.onResume(); surface.requestRender(); }
        else surface.onPause();
        sense(visible);
        update();
    }

    private void sense(boolean on) {
        if (on == sensing || gyroscope == null) return;
        sensing = on;
        if (on) sensors.registerListener(this, gyroscope, SensorManager.SENSOR_DELAY_GAME);
        else sensors.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        gyroX = event.values[0];
        gyroY = event.values[1];
    }

    @Override public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    @Override public void black() { sense(false); }
    @Override public void lock() {}
    @Override public void home() {}
    @Override public void touch(MotionEvent event) {}

    @Override
    public void destroy() {
        destroyed = true;
        sense(false);
        releasePlayer();
        if (videoSurface != null) { videoSurface.release(); videoSurface = null; }
        if (videoTex != null) { videoTex.release(); videoTex = null; }
        surface.destroy();
    }

    // --- OpenGL ES 2.0 ---

    private static final String VERT =
            "attribute vec2 aPos;\n"
            + "uniform vec2 uScale;\n"   // screen to picture: cover the screen, a little zoomed
            + "varying vec2 vPic;\n"
            + "void main() {\n"
            + "    vPic = aPos * uScale * 0.5 + 0.5;\n"
            + "    gl_Position = vec4(aPos, 0.0, 1.0);\n"
            + "}\n";

    private static final String FRAG =
            "#extension GL_OES_EGL_image_external : require\n"
            + "precision highp float;\n"
            + "uniform samplerExternalOES uTex;\n"
            + "uniform mat4 uTexMatrix;\n"
            + "uniform vec2 uFront, uBack;\n"   // parallax, in picture units
            + "uniform vec2 uEdge;\n"           // kept away from the region borders (chroma is half size), frame units
            + "varying vec2 vPic;\n"
            + "vec3 at(vec2 f) { return texture2D(uTex, (uTexMatrix * vec4(f, 0.0, 1.0)).xy).rgb; }\n"
            + "void main() {\n"
            + "    vec2 p = clamp(vPic + uFront, 0.0, 1.0), q = clamp(vPic + uBack, 0.0, 1.0);\n"
            + "    vec3 f = at(vec2(clamp(p.x * 2.0 / 3.0, uEdge.x, 2.0 / 3.0 - uEdge.x), clamp(p.y, uEdge.y, 1.0 - uEdge.y)));\n"
            + "    float a = at(vec2(clamp(2.0 / 3.0 + p.x / 3.0, 2.0 / 3.0 + uEdge.x, 1.0 - uEdge.x), clamp(0.5 + p.y * 0.5, 0.5 + uEdge.y, 1.0 - uEdge.y))).g;\n"
            + "    vec3 b = at(vec2(clamp(2.0 / 3.0 + q.x / 3.0, 2.0 / 3.0 + uEdge.x, 1.0 - uEdge.x), clamp(q.y * 0.5, uEdge.y, 0.5 - uEdge.y)));\n"
            // video black can come out a little below 0, and pow() of that is undefined
            + "    vec3 c = pow(max(f, 0.0), vec3(2.2)) + pow(max(b, 0.0), vec3(2.2)) * (1.0 - clamp(a, 0.0, 1.0));\n"
            + "    gl_FragColor = vec4(pow(min(c, vec3(1.0)), vec3(1.0 / 2.2)), 1.0);\n"
            + "}\n";

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        program = GLES20.glCreateProgram();
        GLES20.glAttachShader(program, compile(GLES20.GL_VERTEX_SHADER, VERT));
        GLES20.glAttachShader(program, compile(GLES20.GL_FRAGMENT_SHADER, FRAG));
        GLES20.glLinkProgram(program);
        posLoc = GLES20.glGetAttribLocation(program, "aPos");
        uniMat = GLES20.glGetUniformLocation(program, "uTexMatrix");
        uniFront = GLES20.glGetUniformLocation(program, "uFront");
        uniBack = GLES20.glGetUniformLocation(program, "uBack");
        uniEdge = GLES20.glGetUniformLocation(program, "uEdge");
        uniScale = GLES20.glGetUniformLocation(program, "uScale");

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
        viewW = width;
        viewH = height;
        GLES20.glViewport(0, 0, width, height);
    }

    @Override
    public void onDrawFrame(GL10 gl) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);
        SurfaceTexture st = videoTex;
        if (frameAvailable && st != null) {
            frameAvailable = false;
            try {
                st.updateTexImage();
                st.getTransformMatrix(stMatrix);
            } catch (RuntimeException e) {
                Log.w("BubbleScene", e);
            }
        }
        if (st == null) return;
        long now = SystemClock.uptimeMillis();
        float dt = last == 0 ? 0f : Math.min((now - last) / 1000f, .05f);
        last = now;
        // tilt: a spring driven by the gyroscope, the readings get old between events
        float fade = (float) Math.exp(-dt * 8f);
        gyroX *= fade;
        gyroY *= fade;
        float[] g = {gyroY, -gyroX};
        for (int i = 0; i < 2; i++) {
            tiltVel[i] += (TILT * g[i] - 30f * tilt[i] - 7f * tiltVel[i]) * dt;
            tilt[i] = Math.max(-MAX_TILT, Math.min(MAX_TILT, tilt[i] + tiltVel[i] * dt));
        }

        // the picture (front part of the frame) covers the screen
        float picW = videoW * 2f / 3f, picH = videoH;
        float fit = Math.max(viewW / picW, viewH / picH) * ZOOM;
        float sx = viewW / (picW * fit), sy = viewH / (picH * fit);
        float aspect = picH / picW;   // shifts are in picture widths
        GLES20.glUseProgram(program);
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, texture);
        GLES20.glUniformMatrix4fv(uniMat, 1, false, stMatrix, 0);
        GLES20.glUniform2f(uniScale, sx, sy);
        GLES20.glUniform2f(uniFront, tilt[0] * FRONT_SHIFT, tilt[1] * FRONT_SHIFT / aspect);
        GLES20.glUniform2f(uniBack, tilt[0] * BACK_SHIFT, tilt[1] * BACK_SHIFT / aspect);
        GLES20.glUniform2f(uniEdge, 2f / videoW, 2f / videoH);
        quad.position(0);
        GLES20.glEnableVertexAttribArray(posLoc);
        GLES20.glVertexAttribPointer(posLoc, 2, GLES20.GL_FLOAT, false, 8, quad);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);
    }

    private static int compile(int type, String src) {
        int shader = GLES20.glCreateShader(type);
        GLES20.glShaderSource(shader, src);
        GLES20.glCompileShader(shader);
        int[] ok = new int[1];
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, ok, 0);
        if (ok[0] == 0) Log.w("BubbleScene", GLES20.glGetShaderInfoLog(shader));
        return shader;
    }
}
