package org.wiertelusjey.wallpapers.s9.fractal.shape;

import android.content.Context;
import android.graphics.Rect;
import android.opengl.GLES20;
import org.wiertelusjey.wallpapers.s9.fractal.ElementData;
import org.wiertelusjey.wallpapers.s9.wbgl.WbglShader;
import org.wiertelusjey.wallpapers.s9.wbgl.object.WbglShape;
import org.wiertelusjey.wallpapers.s9.wbgl.object.WbglTextureContainer;
import java.nio.FloatBuffer;

public class Shape extends WbglShape {
    protected static final String HANDLE_GROUP_ALPHA = "uGroupAlpha";
    protected static final String HANDLE_OVER_BRIGHTNESS = "uOverBrightness";
    protected int mGroupAlphaHandle;
    protected float mOverBrightness;
    protected int mOverBrightnessHandle;
    protected ShapeData mShapeData;
    protected int mType;

    @Override
    protected WbglShader generateShader() {
        return null;
    }

    public Shape(Context context, Rect rect, ShapeData shapeData) {
        this(context, rect, shapeData, 0);
    }

    public Shape(Context context, Rect rect, ShapeData shapeData, int i) {
        super(context, rect);
        this.mType = 0;
        this.mOverBrightness = ElementData.DEFAULT_ROTATION_X;
        this.mType = i;
        this.mGroupAlphaHandle = this.mShader.getHandle(HANDLE_GROUP_ALPHA);
        this.mOverBrightnessHandle = this.mShader.getHandle(HANDLE_OVER_BRIGHTNESS);
        updateShapeData(shapeData);
    }

    @Override
    protected void drawElementInner() {
        GLES20.glUniform1fv(this.mGroupAlphaHandle, 5, this.mShapeData.groupAlpha, 0);
        GLES20.glUniform1f(this.mOverBrightnessHandle, this.mOverBrightness);
    }

    @Override
    protected int[] generateElementSizeList() {
        return new int[]{3, 4, 1, 1, 1};
    }

    @Override
    protected String[] generateElementNameList() {
        return new String[]{WbglTextureContainer.HANDLE_POSITION, "aColor", "aGroup", "aStartTime", "aEndTime"};
    }

    public void updateShapeData(ShapeData shapeData) {
        if (shapeData == null) {
            return;
        }
        this.mShapeData = shapeData;
        generateIndexBuffer(this.mShapeData.faceIndexData);
        generateVertexBuffer(this.mShapeData.vertexData);
    }

    public FloatBuffer getVertexBuffer() {
        return this.mVertexBuffer;
    }

    public void updateGroup(float[] fArr) {
        if (fArr == null || fArr.length != this.mShapeData.totalVertexCnt) {
            return;
        }
        for (int i = 0; i < this.mShapeData.totalVertexCnt; i++) {
            this.mVertexBuffer.put((i * 10) + 7, fArr[i]);
        }
    }

    public void setOverBrightness(float f) {
        this.mOverBrightness = f;
    }
}
