package org.wiertelusjey.wallpapers.s9.fractal.shape;

import android.content.Context;
import android.graphics.Rect;
import android.opengl.GLES20;
import org.wiertelusjey.wallpapers.R;
import org.wiertelusjey.wallpapers.s9.wbgl.WbglShader;

public class TriangleShape extends Shape {
    public TriangleShape(Context context, Rect rect, ShapeData shapeData) {
        super(context, rect, shapeData);
    }

    @Override
    protected WbglShader generateShader() {
        return new WbglShader(this.mContext, R.raw.triangle_vert_shader, R.raw.triangle_frag_shader);
    }

    @Override
    protected void drawElementInner() {
        super.drawElementInner();
        GLES20.glDrawElements(4, this.mShapeData.totalFaceIndexCnt, 5123, this.mIndexBuffer);
    }

    @Override
    public void updateShapeData(ShapeData shapeData) {
        this.mShapeData = shapeData;
        generateIndexBuffer(this.mShapeData.faceIndexData);
        generateVertexBuffer(this.mShapeData.faceVertexData);
    }
}
