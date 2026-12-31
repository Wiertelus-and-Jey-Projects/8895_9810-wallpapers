package org.wiertelusjey.wallpapers.n9.wbgl.object;

import android.content.Context;
import android.graphics.Rect;
import java.nio.FloatBuffer;

public class WbglRectTextureContainer extends WbglTextureContainer {
    protected Rect mObjectRect;

    @Override
    protected int[] generateElementSizeList() {
        return new int[]{3};
    }

    public WbglRectTextureContainer(Context context, Rect rect, int i, int i2) {
        super(context, i, i2, new float[]{-0.5f, 0.5f, 0.0f, 0.5f, 0.5f, 0.0f, -0.5f, -0.5f, 0.0f, 0.5f, -0.5f, 0.0f}, new short[]{0, 2, 3, 0, 3, 1});
        this.mObjectRect = rect;
        updateVertices();
    }

    private void updateVertices() {
        this.mVertexBuffer.put(0, this.mObjectRect.left);
        this.mVertexBuffer.put(1, this.mObjectRect.top);
        this.mVertexBuffer.put(3, this.mObjectRect.right);
        this.mVertexBuffer.put(4, this.mObjectRect.top);
        this.mVertexBuffer.put(6, this.mObjectRect.left);
        this.mVertexBuffer.put(7, this.mObjectRect.bottom);
        this.mVertexBuffer.put(9, this.mObjectRect.right);
        this.mVertexBuffer.put(10, this.mObjectRect.bottom);
    }

    public WbglRectTextureContainer setPosition(float f, float f2, float f3) {
        setX(f);
        setY(f2);
        setZ(f3);
        return this;
    }

    public WbglRectTextureContainer setX(float f) {
        this.mVertexBuffer.put(0, f);
        this.mVertexBuffer.put(3, this.mObjectRect.width() + f);
        this.mVertexBuffer.put(6, f);
        this.mVertexBuffer.put(9, f + this.mObjectRect.width());
        return this;
    }

    public WbglRectTextureContainer setY(float f) {
        this.mVertexBuffer.put(1, f - this.mObjectRect.height());
        this.mVertexBuffer.put(4, f - this.mObjectRect.height());
        this.mVertexBuffer.put(7, f);
        this.mVertexBuffer.put(10, f);
        return this;
    }

    public WbglRectTextureContainer setZ(float f) {
        this.mVertexBuffer.put(2, f);
        this.mVertexBuffer.put(5, f);
        this.mVertexBuffer.put(8, f);
        this.mVertexBuffer.put(11, f);
        return this;
    }

    public WbglRectTextureContainer setSize(float f, float f2) {
        FloatBuffer floatBuffer = this.mVertexBuffer;
        floatBuffer.put(3, floatBuffer.get(0) + f);
        FloatBuffer floatBuffer2 = this.mVertexBuffer;
        floatBuffer2.put(9, floatBuffer2.get(0) + f);
        FloatBuffer floatBuffer3 = this.mVertexBuffer;
        floatBuffer3.put(7, floatBuffer3.get(1) + f2);
        FloatBuffer floatBuffer4 = this.mVertexBuffer;
        floatBuffer4.put(10, floatBuffer4.get(4) + f2);
        Rect rect = this.mObjectRect;
        rect.right = (int) (rect.left + f);
        rect.bottom = (int) (rect.top + f2);
        return this;
    }

    public WbglRectTextureContainer updateBoundary(Rect rect) {
        this.mObjectRect = rect;
        updateVertices();
        return this;
    }

    @Override
    protected String[] generateElementNameList() {
        return new String[]{"aPosition"};
    }
}
