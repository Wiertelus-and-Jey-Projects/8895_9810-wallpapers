package org.wiertelusjey.wallpapers.n9.wbgl.object;

import android.graphics.Bitmap;
import android.graphics.Rect;
import android.opengl.GLES20;
import org.wiertelusjey.wallpapers.n9.wbgl.WbglShader;

public class WbglRectTexture extends WbglTexture {
    public static final String HANDLE_TEXTURE_RECT_PREFIX = "uTextureRect";
    private Rect mObjectRect;
    private String mRectHandleName;
    protected Rect mTextureRect;
    public int rectHandle;
    public float[] textureRect;

    public WbglRectTexture(String str, Rect rect, Rect rect2, int i) {
        this(str, rect, rect2, i, false);
    }

    public WbglRectTexture(String str, Rect rect, Rect rect2, int i, boolean z) {
        super(str, i, (float[]) null, z);
        this.textureRect = new float[]{0.0f, 0.0f, 1.0f, 1.0f};
        init(rect, rect2);
    }

    public WbglRectTexture(String str, Rect rect, Rect rect2, Bitmap bitmap) {
        this(str, rect, rect2, bitmap, true);
    }

    public WbglRectTexture(String str, Rect rect, Rect rect2, Bitmap bitmap, boolean z) {
        super(str, bitmap, (float[]) null, z);
        this.textureRect = new float[]{0.0f, 0.0f, 1.0f, 1.0f};
        init(rect, rect2);
    }

    private void init(Rect rect, Rect rect2) {
        updateBoundary(rect, rect2);
    }

    public void updateBoundary(Rect rect, Rect rect2) {
        this.mObjectRect = rect;
        this.mTextureRect = rect2;
        updateTextureData();
    }

    public void updateObjectBoundary(Rect rect) {
        this.mObjectRect = rect;
        updateTextureData();
    }

    public void updateTextureBoundary(Rect rect) {
        this.mTextureRect = rect;
        updateTextureData();
    }

    public void setPosition(int i, int i2) {
        int iWidth = this.mTextureRect.width();
        int iHeight = this.mTextureRect.height();
        Rect rect = this.mTextureRect;
        rect.right = iWidth + i;
        rect.bottom = iHeight + i2;
        rect.left = i;
        rect.top = i2;
        updateTextureData();
    }

    public int getX() {
        return this.mTextureRect.left;
    }

    public int getY() {
        return this.mTextureRect.top;
    }

    public void setSize(int i, int i2) {
        Rect rect = this.mTextureRect;
        rect.right = rect.left + i;
        rect.bottom = rect.top + i2;
        updateTextureData();
    }

    public int getWidth() {
        return this.mTextureRect.height();
    }

    public int getHeight() {
        return this.mTextureRect.height();
    }

    protected void updateTextureData() {
        float fAbs = Math.abs(this.mObjectRect.width());
        float fAbs2 = Math.abs(this.mObjectRect.height());
        float fAbs3 = Math.abs(this.mTextureRect.width());
        float fAbs4 = Math.abs(this.mTextureRect.height());
        float f = fAbs / fAbs3;
        float f2 = fAbs2 / fAbs4;
        float f3 = ((fAbs - fAbs3) / fAbs) / 2.0f;
        float f4 = ((fAbs2 - fAbs4) / fAbs2) / 2.0f;
        for (int i = 0; i < 4; i++) {
            int i2 = i * 2;
            this.coordBuffer.put(i2, (this.mCoordinates[i2] - f3) * f);
            int i3 = i2 + 1;
            this.coordBuffer.put(i3, (this.mCoordinates[i3] - f4) * f2);
        }
    }

    @Override
    protected void setName(String str) {
        super.setName(str);
        this.mRectHandleName = HANDLE_TEXTURE_RECT_PREFIX + str;
    }

    @Override
    public void loadHandles(WbglShader wbglShader) {
        super.loadHandles(wbglShader);
        if (wbglShader == null) {
            return;
        }
        this.rectHandle = wbglShader.loadHandle(this.mRectHandleName);
    }

    @Override
    public void sendParameters() {
        GLES20.glUniform4fv(this.rectHandle, 1, this.textureRect, 0);
    }
}
