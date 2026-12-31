package org.wiertelusjey.wallpapers.n8.tangram;

import org.wiertelusjey.wallpapers.R;

import android.content.Context;
import android.opengl.GLES20;
import android.opengl.Matrix;
import org.wiertelusjey.wallpapers.n8.GalaxyRenderer;
import org.wiertelusjey.wallpapers.n8.common.MatrixHelper;
import org.wiertelusjey.wallpapers.n8.common.VertexArray;

public class TangramObjectFBO implements TangramObjectInterface {
    protected static final String A_POSITION = "a_Position";
    protected static final String A_TEXTURE_COORDINATES = "a_TextureCoordinates";
    private static final int POSITION_COMPONENT_COUNT = 2;
    private static final int STRIDE = 16;
    private static final int TEXTURE_COORDINATES_COMPONENT_COUNT = 2;
    private static final int TOTAL_COMPONENT_COUNT = 4;
    protected static final String U_ALPHA = "u_Alpha";
    protected static final String U_MATRIX = "u_Matrix";
    protected static final String U_TEXTURE_UNIT = "u_TextureUnit";
    private int aPositionLocation;
    private int aTextureCoordinatesLocation;
    float beforeH;
    float beforeW;
    Context context;
    int fboH;
    int fboW;
    private int program;
    GalaxyRenderer renderer;
    private int textureId;
    float tx;
    float ty;
    float tz;
    private int uAlphaLocation;
    private int uMatrixLocation;
    private int uTextureUnitLocation;
    private final VertexArray vertexArray;
    private final float[] viewMatrix = new float[STRIDE];
    private final float[] viewProjectionMatrix = new float[STRIDE];
    public final float[] fboViewProjectionMatrix = new float[STRIDE];
    float sx = 1.0f;
    float sy = 1.0f;
    float alpha = 1.0f;
    int[] frame_buffer = new int[1];
    int[] colour_texture = new int[1];
    float plusScaleX = 1.0f;
    float plusScaleY = 1.0f;

    public TangramObjectFBO(Context context, GalaxyRenderer galaxyRenderer, float f, float f2, float f3, float f4) {
        this.context = context;
        this.renderer = galaxyRenderer;
        float f5 = f / f3;
        float f6 = f2 / f4;
        this.beforeW = f;
        this.beforeH = f2;
        this.vertexArray = new VertexArray(new float[]{0.0f, 0.0f, 0.5f, 0.5f, (-1.0f) * f5, (-1.0f) * f6, 0.0f, 1.0f, 1.0f * f5, (-1.0f) * f6, 1.0f, 1.0f, 1.0f * f5, 1.0f * f6, 1.0f, 0.0f, (-1.0f) * f5, 1.0f * f6, 0.0f, 0.0f, (-1.0f) * f5, (-1.0f) * f6, 0.0f, 1.0f});
    }

    @Override
    public void changeSize(float f, float f2) {
    }

    int createFrameBuffer(int i, int i2) {
        this.fboW = i;
        this.fboH = i2;
        MatrixHelper.perspectiveM(this.fboViewProjectionMatrix, 45.0f, (float) i / i2, 4.9f, 5.0f);
        GLES20.glGenFramebuffers(1, this.frame_buffer, 0);
        GLES20.glGenTextures(1, this.colour_texture, 0);
        GLES20.glBindTexture(3553, this.colour_texture[0]);
        GLES20.glTexImage2D(3553, 0, 6408, i, i2, 0, 6408, 5121, null);
        GLES20.glTexParameteri(3553, 10241, 9729);
        GLES20.glTexParameteri(3553, 10240, 9729);
        GLES20.glBindTexture(3553, 0);
        GLES20.glTexImage2D(3553, 0, 6402, i, i2, 0, 6402, 5123, null);
        GLES20.glTexParameteri(3553, 10241, 9729);
        GLES20.glTexParameteri(3553, 10240, 9729);
        GLES20.glBindTexture(3553, 0);
        GLES20.glBindFramebuffer(36160, this.frame_buffer[0]);
        GLES20.glFramebufferTexture2D(36160, 36064, 3553, this.colour_texture[0], 0);
        if (GLES20.glCheckFramebufferStatus(36160) == 36053) {
            return this.frame_buffer[0];
        }
        return -1;
    }

    @Override
    public void createProgram() {
        this.program = this.renderer.getResourceManager().loadProgram(R.raw.n8_alpha_texture_vertex_shader, R.raw.n8_alpha_texture_fragment_shader);
        GLES20.glUseProgram(this.program);
        this.uTextureUnitLocation = GLES20.glGetUniformLocation(this.program, U_TEXTURE_UNIT);
        this.uAlphaLocation = GLES20.glGetUniformLocation(this.program, U_ALPHA);
        this.uMatrixLocation = GLES20.glGetUniformLocation(this.program, U_MATRIX);
        this.aPositionLocation = GLES20.glGetAttribLocation(this.program, A_POSITION);
        this.aTextureCoordinatesLocation = GLES20.glGetAttribLocation(this.program, A_TEXTURE_COORDINATES);
        this.vertexArray.setVertexAttribPointer(0, this.aPositionLocation, 2, STRIDE);
        this.vertexArray.setVertexAttribPointer(2, this.aTextureCoordinatesLocation, 2, STRIDE);
    }

    @Override
    public void destroyProgram() {
    }

    @Override
    public void draw(float[] fArr) {
        draw(fArr, this.textureId);
    }

    public void draw(float[] fArr, int i) {
        if (this.program == 0) {
            return;
        }
        GLES20.glUseProgram(this.program);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, i);
        GLES20.glUniform1i(this.uTextureUnitLocation, 0);
        GLES20.glUniform1f(this.uAlphaLocation, this.alpha);
        this.vertexArray.setVertexAttribPointer(0, this.aPositionLocation, 2, STRIDE);
        this.vertexArray.setVertexAttribPointer(2, this.aTextureCoordinatesLocation, 2, STRIDE);
        Matrix.setIdentityM(this.viewMatrix, 0);
        Matrix.translateM(this.viewMatrix, 0, this.tx, this.ty, this.tz);
        Matrix.scaleM(this.viewMatrix, 0, this.plusScaleX, this.plusScaleY, 1.0f);
        Matrix.multiplyMM(this.viewProjectionMatrix, 0, fArr, 0, this.viewMatrix, 0);
        GLES20.glUniformMatrix4fv(this.uMatrixLocation, 1, false, this.viewProjectionMatrix, 0);
        GLES20.glDrawArrays(6, 0, 6);
    }

    public int getFboH() {
        return this.fboH;
    }

    public int getFboW() {
        return this.fboW;
    }

    @Override
    public void setAlpha(float f) {
        this.alpha = f;
    }

    @Override
    public void setScale(float f, float f2) {
        this.sx = f;
        this.sy = f2;
    }

    public void setTextureId(int i) {
        this.textureId = i;
    }

    @Override
    public void setTranslation(float f, float f2, float f3) {
        this.tx = f;
        this.ty = f2;
        this.tz = f3;
    }
}
