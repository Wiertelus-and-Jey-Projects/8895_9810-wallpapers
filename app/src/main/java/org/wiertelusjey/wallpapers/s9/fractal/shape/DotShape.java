package org.wiertelusjey.wallpapers.s9.fractal.shape;

import android.content.Context;
import android.graphics.Rect;
import android.opengl.GLES20;
import org.wiertelusjey.wallpapers.R;
import org.wiertelusjey.wallpapers.s9.wbgl.WbglShader;

public class DotShape extends Shape {
    private static final String HANDLE_DOT_SIZE_RATIO = "uPointSizeRatio";
    private static final String HANDLE_NEAR = "uNear";
    private float mDotSizeRatio;
    private int mDotSizeRatioHandle;
    private float mNear;
    private int mNearHandle;

    public DotShape(Context context, Rect rect, float f, ShapeData shapeData, float f2) {
        super(context, rect, shapeData);
        this.mNearHandle = this.mShader.getHandle(HANDLE_NEAR);
        this.mNear = f;
        this.mDotSizeRatioHandle = this.mShader.getHandle(HANDLE_DOT_SIZE_RATIO);
        this.mDotSizeRatio = f2;
    }

    @Override
    protected WbglShader generateShader() {
        return new WbglShader(this.mContext, R.raw.dot_vert_shader, R.raw.dot_frag_shader);
    }

    @Override
    protected void drawElementInner() {
        super.drawElementInner();
        GLES20.glUniform1f(this.mDotSizeRatioHandle, this.mDotSizeRatio);
        GLES20.glUniform1f(this.mNearHandle, this.mNear);
        GLES20.glDrawArrays(0, 0, this.mShapeData.totalVertexCnt);
    }

    public void setNear(float f) {
        this.mNear = f;
    }

    public void setDotSizeRatio(float f) {
        this.mDotSizeRatio = f;
    }
}
