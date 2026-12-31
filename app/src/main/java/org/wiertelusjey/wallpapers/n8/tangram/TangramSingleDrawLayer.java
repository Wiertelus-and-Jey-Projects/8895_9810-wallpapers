package org.wiertelusjey.wallpapers.n8.tangram;

import org.wiertelusjey.wallpapers.R;

import android.content.Context;
import android.opengl.GLES20;
import android.opengl.Matrix;
import org.wiertelusjey.wallpapers.n8.GalaxyRenderer;
import org.wiertelusjey.wallpapers.n8.common.VertexArray;

public class TangramSingleDrawLayer implements TangramObjectInterface {
    protected static final String A_POSITION = "a_Position";
    protected static final String A_TEXTURE_COORDINATES = "a_TextureCoordinates";
    protected static final String A_TEXTURE_COORDINATES_MASK = "a_TextureCoordinatesMask";
    private static final int POSITION_COMPONENT_COUNT = 2;
    private static final int STRIDE = 24;
    private static final int TEXTURE_COORDINATES_COMPONENT_COUNT = 2;
    private static final int TEXTURE_COORDINATES_COMPONENT_COUNT_MASK = 2;
    private static final int TOTAL_COMPONENT_COUNT = 6;
    protected static final String U_ALPHA = "u_Alpha";
    protected static final String U_MATRIX = "u_Matrix";
    protected static final String U_TEXTURE_UNIT = "u_TextureUnit";
    private int aPositionLocation;
    private int aTextureCoordinatesLocation;
    private int aTextureCoordinatesLocationMask;
    float canvasW;
    Context context;
    float hFix;
    float hFixm;
    float height;
    float imageH;
    float imageHm;
    float imageMapRatioH;
    float imageMapRatioW;
    float imageW;
    float imageWm;
    float mapH;
    float mapW;
    float mask_imageH;
    float mask_imageW;
    float maskheight;
    float maskwidth;
    float moveXValue;
    float moveYValue;
    private int program;
    GalaxyRenderer renderer;
    int resourceId;
    int textureId;
    float tx;
    float ty;
    float tz;
    private int uAlphaLocation;
    private int uMaskMoveXLocation;
    private int uMaskMoveYLocation;
    private int uMatrixLocation;
    private int uTextureUnitLocation;
    private final VertexArray vertexArray;
    float wFix;
    float wFixm;
    float width;
    private final float[] viewMatrix = new float[16];
    private final float[] viewProjectionMatrix = new float[16];
    float sx = 1.0f;
    float sy = 1.0f;
    float alpha = 1.0f;
    float beforeMoveX = 0.0f;
    float beforeMoveY = 0.0f;
    float minMove = 1.0E-5f;

    public TangramSingleDrawLayer(Context context, GalaxyRenderer galaxyRenderer, int i, float f, float f2, float f3, float f4, boolean z, float f5, float f6, float f7, float f8, float f9, float f10, float f11, float f12, boolean z2, float f13, float f14, float f15, float f16, float f17, float f18, float f19, float f20) {
        this.context = context;
        this.resourceId = i;
        this.renderer = galaxyRenderer;
        this.canvasW = f3;
        this.mapW = f17;
        this.mapH = f18;
        this.maskwidth = f9;
        this.maskheight = f10;
        this.mask_imageW = f13;
        this.mask_imageH = f14;
        this.width = f;
        this.height = f2;
        this.wFix = f / f3;
        this.hFix = f2 / f4;
        this.imageW = f5;
        this.imageH = f6;
        this.wFixm = f9 / f11;
        this.hFixm = f10 / f12;
        this.imageWm = f13;
        this.imageHm = f14;
        this.imageMapRatioW = f9 / f13;
        this.imageMapRatioH = f10 / f14;
        this.moveXValue = f19;
        this.moveYValue = f20;
        if (!z && !z2) {
            this.vertexArray = new VertexArray(new float[]{0.0f, 0.0f, (f7 + (this.imageW / 2.0f)) / f17, (f8 + (this.imageH / 2.0f)) / f18, (f15 + (this.imageWm / 2.0f)) / f17, (f16 + (this.imageHm / 2.0f)) / f18, this.wFix * (-1.0f), this.hFix * (-1.0f), f7 / f17, (f8 + this.imageH) / f18, (f15 / f17) + ((((f9 - f) / 2.0f) / this.imageMapRatioW) / f17), ((f16 + this.imageHm) / f18) - ((((f10 - f2) / 2.0f) / this.imageMapRatioH) / f18), this.wFix * 1.0f, this.hFix * (-1.0f), (this.imageW + f7) / f17, (f8 + this.imageH) / f18, ((this.imageWm + f15) / f17) - ((((f9 - f) / 2.0f) / this.imageMapRatioW) / f17), ((f16 + this.imageHm) / f18) - ((((f10 - f2) / 2.0f) / this.imageMapRatioH) / f18), this.wFix * 1.0f, this.hFix * 1.0f, (this.imageW + f7) / f17, f8 / f18, ((this.imageWm + f15) / f17) - ((((f9 - f) / 2.0f) / this.imageMapRatioW) / f17), (f16 / f18) + ((((f10 - f2) / 2.0f) / this.imageMapRatioH) / f18), this.wFix * (-1.0f), this.hFix * 1.0f, f7 / f17, f8 / f18, (f15 / f17) + ((((f9 - f) / 2.0f) / this.imageMapRatioW) / f17), (f16 / f18) + ((((f10 - f2) / 2.0f) / this.imageMapRatioH) / f18), this.wFix * (-1.0f), (-1.0f) * this.hFix, f7 / f17, (f8 + this.imageH) / f18, (f15 / f17) + ((((f9 - f) / 2.0f) / this.imageMapRatioW) / f17), ((f16 + this.imageHm) / f18) - ((((f10 - f2) / 2.0f) / this.imageMapRatioH) / f18)});
        } else {
            if (z || !z2) {
                if (z && !z2) {
                    this.imageW = f6;
                    this.imageH = f5;
                    this.vertexArray = new VertexArray(new float[]{0.0f, 0.0f, (f7 + (this.imageW / 2.0f)) / f17, (f8 + (this.imageH / 2.0f)) / f18, (f15 + (this.imageWm / 2.0f)) / f17, (f16 + (this.imageHm / 2.0f)) / f18, this.wFix * (-1.0f), this.hFix * (-1.0f), f7 / f17, f8 / f18, (f15 / f17) + ((((f9 - f) / 2.0f) / this.imageMapRatioW) / f17), ((f16 + this.imageHm) / f18) - ((((f10 - f2) / 2.0f) / this.imageMapRatioH) / f18), this.wFix * 1.0f, this.hFix * (-1.0f), f7 / f17, (f8 + this.imageH) / f18, ((this.imageWm + f15) / f17) - ((((f9 - f) / 2.0f) / this.imageMapRatioW) / f17), ((f16 + this.imageHm) / f18) - ((((f10 - f2) / 2.0f) / this.imageMapRatioH) / f18), this.wFix * 1.0f, this.hFix * 1.0f, (this.imageW + f7) / f17, (f8 + this.imageH) / f18, ((this.imageWm + f15) / f17) - ((((f9 - f) / 2.0f) / this.imageMapRatioW) / f17), (f16 / f18) + ((((f10 - f2) / 2.0f) / this.imageMapRatioH) / f18), this.wFix * (-1.0f), this.hFix * 1.0f, (this.imageW + f7) / f17, f8 / f18, (f15 / f17) + ((((f9 - f) / 2.0f) / this.imageMapRatioW) / f17), (f16 / f18) + ((((f10 - f2) / 2.0f) / this.imageMapRatioH) / f18), this.wFix * (-1.0f), (-1.0f) * this.hFix, f7 / f17, f8 / f18, (f15 / f17) + ((((f9 - f) / 2.0f) / this.imageMapRatioW) / f17), ((f16 + this.imageHm) / f18) - ((((f10 - f2) / 2.0f) / this.imageMapRatioH) / f18)});
                    return;
                } else {
                    this.imageW = f6;
                    this.imageH = f5;
                    this.imageWm = f14;
                    this.imageHm = f13;
                    this.vertexArray = new VertexArray(new float[]{0.0f, 0.0f, (f7 + (this.imageW / 2.0f)) / f17, (f8 + (this.imageH / 2.0f)) / f18, (f15 + (this.imageWm / 2.0f)) / f17, (f16 + (this.imageHm / 2.0f)) / f18, this.wFix * (-1.0f), this.hFix * (-1.0f), f7 / f17, (f8 + this.imageH) / f18, (f15 / f17) + ((((f9 - f) / 2.0f) / this.imageMapRatioW) / f17), (f16 / f18) + ((((f10 - f2) / 2.0f) / this.imageMapRatioH) / f18), this.wFix * 1.0f, this.hFix * (-1.0f), (this.imageW + f7) / f17, (f8 + this.imageH) / f18, (f15 / f17) + ((((f9 - f) / 2.0f) / this.imageMapRatioW) / f17), ((f16 + this.imageHm) / f18) - ((((f10 - f2) / 2.0f) / this.imageMapRatioH) / f18), this.wFix * 1.0f, this.hFix * 1.0f, (this.imageW + f7) / f17, f8 / f18, ((this.imageWm + f15) / f17) - ((((f9 - f) / 2.0f) / this.imageMapRatioW) / f17), ((f16 + this.imageHm) / f18) - ((((f10 - f2) / 2.0f) / this.imageMapRatioH) / f18), this.wFix * (-1.0f), this.hFix * 1.0f, f7 / f17, f8 / f18, ((this.imageWm + f15) / f17) - ((((f9 - f) / 2.0f) / this.imageMapRatioW) / f17), (f16 / f18) + ((((f10 - f2) / 2.0f) / this.imageMapRatioH) / f18), this.wFix * (-1.0f), (-1.0f) * this.hFix, f7 / f17, (f8 + this.imageH) / f18, (f15 / f17) + ((((f9 - f) / 2.0f) / this.imageMapRatioW) / f17), (f16 / f18) + ((((f10 - f2) / 2.0f) / this.imageMapRatioH) / f18)});
                    return;
                }
            }
            this.imageWm = f14;
            this.imageHm = f13;
            this.vertexArray = new VertexArray(new float[]{0.0f, 0.0f, (f7 + (this.imageW / 2.0f)) / f17, (f8 + (this.imageH / 2.0f)) / f18, (f15 + (this.imageWm / 2.0f)) / f17, (f16 + (this.imageHm / 2.0f)) / f18, this.wFix * (-1.0f), this.hFix * (-1.0f), f7 / f17, (f8 + this.imageH) / f18, (f15 / f17) + ((((f9 - f) / 2.0f) / this.imageMapRatioW) / f17), (f16 / f18) + ((((f10 - f2) / 2.0f) / this.imageMapRatioH) / f18), this.wFix * 1.0f, this.hFix * (-1.0f), (this.imageW + f7) / f17, (f8 + this.imageH) / f18, (f15 / f17) + ((((f9 - f) / 2.0f) / this.imageMapRatioW) / f17), ((f16 + this.imageHm) / f18) - ((((f10 - f2) / 2.0f) / this.imageMapRatioH) / f18), this.wFix * 1.0f, this.hFix * 1.0f, (this.imageW + f7) / f17, f8 / f18, ((this.imageWm + f15) / f17) - ((((f9 - f) / 2.0f) / this.imageMapRatioW) / f17), ((f16 + this.imageHm) / f18) - ((((f10 - f2) / 2.0f) / this.imageMapRatioH) / f18), this.wFix * (-1.0f), this.hFix * 1.0f, f7 / f17, f8 / f18, ((this.imageWm + f15) / f17) - ((((f9 - f) / 2.0f) / this.imageMapRatioW) / f17), (f16 / f18) + ((((f10 - f2) / 2.0f) / this.imageMapRatioH) / f18), this.wFix * (-1.0f), (-1.0f) * this.hFix, f7 / f17, (f8 + this.imageH) / f18, (f15 / f17) + ((((f9 - f) / 2.0f) / this.imageMapRatioW) / f17), (f16 / f18) + ((((f10 - f2) / 2.0f) / this.imageMapRatioH) / f18)});
        }
    }

    @Override
    public void changeSize(float f, float f2) {
    }

    @Override
    public void createProgram() {
        this.textureId = this.renderer.getResourceManager().loadTexture(this.resourceId);
        this.program = this.renderer.getResourceManager().loadProgram(R.raw.n8_single_draw_vertex_shader, R.raw.n8_single_draw_fragment_shader);
        GLES20.glUseProgram(this.program);
        this.uTextureUnitLocation = GLES20.glGetUniformLocation(this.program, U_TEXTURE_UNIT);
        this.uAlphaLocation = GLES20.glGetUniformLocation(this.program, U_ALPHA);
        this.uMatrixLocation = GLES20.glGetUniformLocation(this.program, U_MATRIX);
        this.aPositionLocation = GLES20.glGetAttribLocation(this.program, A_POSITION);
        this.aTextureCoordinatesLocation = GLES20.glGetAttribLocation(this.program, A_TEXTURE_COORDINATES);
        this.aTextureCoordinatesLocationMask = GLES20.glGetAttribLocation(this.program, A_TEXTURE_COORDINATES_MASK);
        this.uMaskMoveXLocation = GLES20.glGetUniformLocation(this.program, "u_MaskMoveX");
        this.uMaskMoveYLocation = GLES20.glGetUniformLocation(this.program, "u_MaskMoveY");
        this.vertexArray.setVertexAttribPointer(0, this.aPositionLocation, 2, STRIDE);
        this.vertexArray.setVertexAttribPointer(2, this.aTextureCoordinatesLocation, 2, STRIDE);
        this.vertexArray.setVertexAttribPointer(4, this.aTextureCoordinatesLocationMask, 2, STRIDE);
    }

    @Override
    public void destroyProgram() {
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
        float f = this.tx * this.moveXValue;
        float f2 = this.ty * this.moveYValue;
        GLES20.glUniform1f(this.uMaskMoveXLocation, f);
        GLES20.glUniform1f(this.uMaskMoveYLocation, f2);
        this.beforeMoveX = f;
        this.beforeMoveY = f2;
        this.vertexArray.setVertexAttribPointer(0, this.aPositionLocation, 2, STRIDE);
        this.vertexArray.setVertexAttribPointer(2, this.aTextureCoordinatesLocation, 2, STRIDE);
        this.vertexArray.setVertexAttribPointer(4, this.aTextureCoordinatesLocationMask, 2, STRIDE);
        Matrix.setIdentityM(this.viewMatrix, 0);
        Matrix.translateM(this.viewMatrix, 0, this.tx, -this.ty, this.tz);
        Matrix.scaleM(this.viewMatrix, 0, this.sx, this.sy, 1.0f);
        Matrix.multiplyMM(this.viewProjectionMatrix, 0, fArr, 0, this.viewMatrix, 0);
        GLES20.glUniformMatrix4fv(this.uMatrixLocation, 1, false, this.viewProjectionMatrix, 0);
        GLES20.glDrawArrays(TOTAL_COMPONENT_COUNT, 0, TOTAL_COMPONENT_COUNT);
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
