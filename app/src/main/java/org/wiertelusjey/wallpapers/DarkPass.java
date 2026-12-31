package org.wiertelusjey.wallpapers;

import android.opengl.GLES20;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/**
 * Post-process pass for the S8, S9, Note 8 and Note 9 renderers.
 * Copies the drawn framebuffer into a reused texture and draws it back
 * through the dark edition shader, restoring every GL state it changes.
 */
public final class DarkPass {
    /** Current fade amount (0 = normal, 1 = dark) for this wallpaper process. */
    public static volatile float amount = 0f;
    /** Black edition: the S8 to Note 9 engines leave their background picture out. */
    public static volatile boolean black;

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
            + "uniform float uAmount;\n"
            + "varying vec2 vTex;\n"
            + DarkEdition.GLSL_FUNC
            + "void main() {\n"
            + "    vec4 c = texture2D(uTex, vTex);\n"
            + "    gl_FragColor = vec4(applyDark(c.rgb, uAmount, gl_FragCoord.xy), c.a);\n"
            + "}\n";

    private static final float[] QUAD = {
        -1f, -1f, 0f, 0f,
         1f, -1f, 1f, 0f,
        -1f,  1f, 0f, 1f,
         1f,  1f, 1f, 1f,
    };

    private int program;
    private int posLoc, texLoc, uniTex, uniAmount;
    private int texture;
    private int texW, texH;
    private int vbo;
    private final int[] tmp = new int[4];
    private final FloatBuffer quad;

    public DarkPass() {
        quad = ByteBuffer.allocateDirect(QUAD.length * 4)
                .order(ByteOrder.nativeOrder()).asFloatBuffer();
        quad.put(QUAD).position(0);
    }

    public void apply(int width, int height) {
        float a = amount;
        if (a <= 0.001f || width <= 0 || height <= 0) return;

        GLES20.glGetIntegerv(GLES20.GL_CURRENT_PROGRAM, tmp, 0);
        int prevProgram = tmp[0];
        GLES20.glGetIntegerv(GLES20.GL_ACTIVE_TEXTURE, tmp, 0);
        int prevActiveTex = tmp[0];
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        GLES20.glGetIntegerv(GLES20.GL_TEXTURE_BINDING_2D, tmp, 0);
        int prevTex0 = tmp[0];
        GLES20.glGetIntegerv(GLES20.GL_ARRAY_BUFFER_BINDING, tmp, 0);
        int prevBuffer = tmp[0];
        GLES20.glGetIntegerv(GLES20.GL_BLEND_SRC_RGB, tmp, 0);
        int prevSrcRgb = tmp[0];
        GLES20.glGetIntegerv(GLES20.GL_BLEND_DST_RGB, tmp, 0);
        int prevDstRgb = tmp[0];
        GLES20.glGetIntegerv(GLES20.GL_BLEND_SRC_ALPHA, tmp, 0);
        int prevSrcAlpha = tmp[0];
        GLES20.glGetIntegerv(GLES20.GL_BLEND_DST_ALPHA, tmp, 0);
        int prevDstAlpha = tmp[0];
        boolean prevBlend = GLES20.glIsEnabled(GLES20.GL_BLEND);
        boolean prevDepth = GLES20.glIsEnabled(GLES20.GL_DEPTH_TEST);
        boolean prevCull = GLES20.glIsEnabled(GLES20.GL_CULL_FACE);

        if (program == 0) init();
        if (texture == 0 || texW != width || texH != height) allocTexture(width, height);

        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texture);
        GLES20.glCopyTexSubImage2D(GLES20.GL_TEXTURE_2D, 0, 0, 0, 0, 0, width, height);

        GLES20.glDisable(GLES20.GL_BLEND);
        GLES20.glDisable(GLES20.GL_DEPTH_TEST);
        GLES20.glDisable(GLES20.GL_CULL_FACE);

        GLES20.glUseProgram(program);
        GLES20.glUniform1i(uniTex, 0);
        GLES20.glUniform1f(uniAmount, a);

        GLES20.glGetVertexAttribiv(posLoc, GLES20.GL_VERTEX_ATTRIB_ARRAY_ENABLED, tmp, 0);
        boolean prevPosEnabled = tmp[0] != 0;
        GLES20.glGetVertexAttribiv(texLoc, GLES20.GL_VERTEX_ATTRIB_ARRAY_ENABLED, tmp, 0);
        boolean prevTexEnabled = tmp[0] != 0;

        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vbo);
        GLES20.glEnableVertexAttribArray(posLoc);
        GLES20.glEnableVertexAttribArray(texLoc);
        GLES20.glVertexAttribPointer(posLoc, 2, GLES20.GL_FLOAT, false, 16, 0);
        GLES20.glVertexAttribPointer(texLoc, 2, GLES20.GL_FLOAT, false, 16, 8);

        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);

        if (!prevPosEnabled) GLES20.glDisableVertexAttribArray(posLoc);
        if (!prevTexEnabled) GLES20.glDisableVertexAttribArray(texLoc);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, prevBuffer);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, prevTex0);
        GLES20.glActiveTexture(prevActiveTex);
        GLES20.glUseProgram(prevProgram);
        GLES20.glBlendFuncSeparate(prevSrcRgb, prevDstRgb, prevSrcAlpha, prevDstAlpha);
        if (prevBlend) GLES20.glEnable(GLES20.GL_BLEND); else GLES20.glDisable(GLES20.GL_BLEND);
        if (prevDepth) GLES20.glEnable(GLES20.GL_DEPTH_TEST); else GLES20.glDisable(GLES20.GL_DEPTH_TEST);
        if (prevCull) GLES20.glEnable(GLES20.GL_CULL_FACE); else GLES20.glDisable(GLES20.GL_CULL_FACE);
    }

    private void init() {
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
        uniAmount = GLES20.glGetUniformLocation(program, "uAmount");

        int[] buf = new int[1];
        GLES20.glGenBuffers(1, buf, 0);
        vbo = buf[0];
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vbo);
        GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, QUAD.length * 4, quad, GLES20.GL_STATIC_DRAW);
    }

    private void allocTexture(int width, int height) {
        if (texture == 0) {
            int[] tex = new int[1];
            GLES20.glGenTextures(1, tex, 0);
            texture = tex[0];
        }
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texture);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_NEAREST);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_NEAREST);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
        // The S8 and Note 8 surfaces have no alpha, and GL refuses to copy such
        // a picture into a texture that has.
        GLES20.glGetIntegerv(GLES20.GL_ALPHA_BITS, tmp, 0);
        int format = tmp[0] > 0 ? GLES20.GL_RGBA : GLES20.GL_RGB;
        GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 0, format, width, height, 0,
                format, GLES20.GL_UNSIGNED_BYTE, null);
        texW = width;
        texH = height;
    }

    private static int compile(int type, String src) {
        int shader = GLES20.glCreateShader(type);
        GLES20.glShaderSource(shader, src);
        GLES20.glCompileShader(shader);
        return shader;
    }
}
