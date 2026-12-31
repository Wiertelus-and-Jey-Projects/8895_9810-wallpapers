package org.wiertelusjey.wallpapers.n8.tangram;

import org.wiertelusjey.wallpapers.R;

import android.content.Context;
import android.opengl.GLES20;
import android.opengl.Matrix;
import org.wiertelusjey.wallpapers.n8.GalaxyRenderer;
import org.wiertelusjey.wallpapers.n8.common.VertexArray;

public class TangramObjectMergedLayer implements TangramObjectInterface {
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
    Context context;
    private int program;
    GalaxyRenderer renderer;
    int resourceId;
    int textureId;
    float tx;
    float ty;
    float tz;
    private int uAlphaLocation;
    private int uMatrixLocation;
    private int uTextureUnitLocation;
    private final VertexArray vertexArray;
    private final float[] viewMatrix = new float[STRIDE];
    private final float[] viewProjectionMatrix = new float[STRIDE];
    float sx = 1.0f;
    float sy = 1.0f;
    float alpha = 1.0f;

    public TangramObjectMergedLayer(Context context, GalaxyRenderer galaxyRenderer, int i, float f, float f2, float f3, float f4, boolean z, float f5, float f6, float f7, float f8, float f9, float f10) {
        this.context = context;
        this.resourceId = i;
        this.renderer = galaxyRenderer;
        float f11 = f / f3;
        float f12 = f2 / f4;
        if (z) {
            this.vertexArray = new VertexArray(new float[]{0.0f, 0.0f, (f7 + (f6 / 2.0f)) / f9, (f8 + (f5 / 2.0f)) / f10, (-1.0f) * f11, (-1.0f) * f12, f7 / f9, f8 / f10, 1.0f * f11, (-1.0f) * f12, f7 / f9, (f8 + f5) / f10, 1.0f * f11, 1.0f * f12, (f6 + f7) / f9, (f8 + f5) / f10, (-1.0f) * f11, 1.0f * f12, (f6 + f7) / f9, f8 / f10, (-1.0f) * f11, (-1.0f) * f12, f7 / f9, f8 / f10});
        } else {
            this.vertexArray = new VertexArray(new float[]{0.0f, 0.0f, (f7 + (f5 / 2.0f)) / f9, (f8 + (f6 / 2.0f)) / f10, (-1.0f) * f11, (-1.0f) * f12, f7 / f9, (f8 + f6) / f10, 1.0f * f11, (-1.0f) * f12, (f5 + f7) / f9, (f8 + f6) / f10, 1.0f * f11, 1.0f * f12, (f5 + f7) / f9, f8 / f10, (-1.0f) * f11, 1.0f * f12, f7 / f9, f8 / f10, (-1.0f) * f11, (-1.0f) * f12, f7 / f9, (f8 + f6) / f10});
        }
    }

    @Override
    public void changeSize(float f, float f2) {
    }

    @Override
    public void createProgram() {
        this.textureId = this.renderer.getResourceManager().loadTexture(this.resourceId);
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
        GLES20.glDeleteTextures(1, new int[]{this.textureId}, 0);
        GLES20.glDeleteProgram(this.program);
        this.program = 0;
        this.textureId = 0;
    }

    @Override
    public void draw(float[] fArr) {
        if (this.program == 0) {
            return;
        }
        GLES20.glUseProgram(this.program);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, this.textureId);
        GLES20.glUniform1i(this.uTextureUnitLocation, 0);
        GLES20.glUniform1f(this.uAlphaLocation, this.alpha);
        this.vertexArray.setVertexAttribPointer(0, this.aPositionLocation, 2, STRIDE);
        this.vertexArray.setVertexAttribPointer(2, this.aTextureCoordinatesLocation, 2, STRIDE);
        Matrix.setIdentityM(this.viewMatrix, 0);
        Matrix.translateM(this.viewMatrix, 0, this.tx, -this.ty, this.tz);
        Matrix.scaleM(this.viewMatrix, 0, this.sx, this.sy, 1.0f);
        Matrix.multiplyMM(this.viewProjectionMatrix, 0, fArr, 0, this.viewMatrix, 0);
        GLES20.glUniformMatrix4fv(this.uMatrixLocation, 1, false, this.viewProjectionMatrix, 0);
        GLES20.glDrawArrays(6, 0, 6);
    }

    public void draw(float[] fArr, int i) {
        GLES20.glUseProgram(this.program);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, i);
        GLES20.glUniform1i(this.uTextureUnitLocation, 0);
        GLES20.glUniform1f(this.uAlphaLocation, this.alpha);
        this.vertexArray.setVertexAttribPointer(0, this.aPositionLocation, 2, STRIDE);
        this.vertexArray.setVertexAttribPointer(2, this.aTextureCoordinatesLocation, 2, STRIDE);
        Matrix.setIdentityM(this.viewMatrix, 0);
        Matrix.translateM(this.viewMatrix, 0, this.tx, -this.ty, this.tz);
        Matrix.scaleM(this.viewMatrix, 0, this.sx, this.sy, 1.0f);
        Matrix.multiplyMM(this.viewProjectionMatrix, 0, fArr, 0, this.viewMatrix, 0);
        GLES20.glUniformMatrix4fv(this.uMatrixLocation, 1, false, this.viewProjectionMatrix, 0);
        GLES20.glDrawArrays(6, 0, 6);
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

    @Override
    public void setTranslation(float f, float f2, float f3) {
        this.tx = f;
        this.ty = f2;
        this.tz = f3;
    }
}
