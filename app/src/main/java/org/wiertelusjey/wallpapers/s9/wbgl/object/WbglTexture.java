package org.wiertelusjey.wallpapers.s9.wbgl.object;

import android.graphics.Bitmap;
import android.graphics.Rect;
import android.opengl.GLES20;
import org.wiertelusjey.wallpapers.s9.fractal.ElementData;
import org.wiertelusjey.wallpapers.s9.wbgl.WbglShader;
import org.wiertelusjey.wallpapers.s9.wbgl.WbglUtils;
import java.nio.FloatBuffer;

public class WbglTexture {
    public static final String HANDLE_TEXTURE_ALPHA_PREFIX = "uTextureAlpha";
    public static final String HANDLE_TEXTURE_CORD_PREFIX = "aTextureCord";
    public static final String HANDLE_TEXTURE_PREFIX = "uTexture";
    public static final String HANDLE_TEXTURE_RECT_PREFIX = "uTextureRect";
    private float[] CORD;
    public float alpha;
    public int alphaHandle;
    public FloatBuffer cordBuffer;
    public int cordHandle;
    public int glId;
    public int glIndex;
    public int handle;
    private String mAlphaHandleName;
    private String mCordHandleName;
    private String mName;
    private boolean mNeedToClear;
    private Rect mObjectRect;
    private String mRectHandleName;
    private String mTextureHandleName;
    private Rect mTextureRect;
    public int rectHandle;
    public int textureHandle;
    public float[] textureRect;

    public WbglTexture(Rect rect, Rect rect2, String str, int i) {
        this(rect, rect2, str, i, false);
    }

    public WbglTexture(Rect rect, Rect rect2, String str, int i, boolean z) {
        this.CORD = new float[]{ElementData.DEFAULT_ROTATION_X, 1.0f, 1.0f, 1.0f, ElementData.DEFAULT_ROTATION_X, ElementData.DEFAULT_ROTATION_X, 1.0f, ElementData.DEFAULT_ROTATION_X};
        this.cordBuffer = null;
        this.mName = "";
        this.mTextureHandleName = "";
        this.mCordHandleName = "";
        this.mRectHandleName = "";
        this.mAlphaHandleName = "";
        this.glId = 0;
        this.glIndex = 0;
        this.alpha = 1.0f;
        this.textureRect = new float[]{ElementData.DEFAULT_ROTATION_X, ElementData.DEFAULT_ROTATION_X, 1.0f, 1.0f};
        this.handle = i;
        init(rect, rect2, str, z);
    }

    public WbglTexture(Rect rect, Rect rect2, String str, Bitmap bitmap) {
        this(rect, rect2, str, bitmap, true);
    }

    public WbglTexture(Rect rect, Rect rect2, String str, Bitmap bitmap, boolean z) {
        this.CORD = new float[]{ElementData.DEFAULT_ROTATION_X, 1.0f, 1.0f, 1.0f, ElementData.DEFAULT_ROTATION_X, ElementData.DEFAULT_ROTATION_X, 1.0f, ElementData.DEFAULT_ROTATION_X};
        this.cordBuffer = null;
        this.mName = "";
        this.mTextureHandleName = "";
        this.mCordHandleName = "";
        this.mRectHandleName = "";
        this.mAlphaHandleName = "";
        this.glId = 0;
        this.glIndex = 0;
        this.alpha = 1.0f;
        this.textureRect = new float[]{ElementData.DEFAULT_ROTATION_X, ElementData.DEFAULT_ROTATION_X, 1.0f, 1.0f};
        this.handle = WbglUtils.createTexture(bitmap);
        init(rect, rect2, str, z);
    }

    private void init(Rect rect, Rect rect2, String str, boolean z) {
        this.mNeedToClear = z;
        this.cordBuffer = WbglUtils.createFloatBuffer(this.CORD);
        updateBoundary(rect, rect2);
        setName(str);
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

    private void updateTextureData() {
        float fWidth = (float) this.mObjectRect.width() / this.mTextureRect.width();
        float fHeight = (float) this.mObjectRect.height() / this.mTextureRect.height();
        float f = this.mTextureRect.left;
        Rect rect = this.mObjectRect;
        float fWidth2 = (f - rect.left) / rect.width();
        float f2 = this.mTextureRect.top;
        Rect rect2 = this.mObjectRect;
        float fHeight2 = (f2 - rect2.top) / rect2.height();
        for (int i = 0; i < 4; i++) {
            int i2 = i * 2;
            this.cordBuffer.put(i2, (this.CORD[i2] - fWidth2) * fWidth);
            int i3 = i2 + 1;
            this.cordBuffer.put(i3, (this.CORD[i3] - fHeight2) * fHeight);
        }
    }

    private void setName(String str) {
        this.mName = str;
        this.mTextureHandleName = HANDLE_TEXTURE_PREFIX + str;
        this.mCordHandleName = HANDLE_TEXTURE_CORD_PREFIX + str;
        this.mRectHandleName = HANDLE_TEXTURE_RECT_PREFIX + str;
        this.mAlphaHandleName = HANDLE_TEXTURE_ALPHA_PREFIX + str;
    }

    public String getName() {
        return this.mName;
    }

    public void loadHandles(WbglShader wbglShader) {
        if (wbglShader == null) {
            return;
        }
        this.textureHandle = wbglShader.loadHandle(this.mTextureHandleName);
        this.cordHandle = wbglShader.loadHandle(this.mCordHandleName);
        this.rectHandle = wbglShader.loadHandle(this.mRectHandleName);
        this.alphaHandle = wbglShader.loadHandle(this.mAlphaHandleName);
    }

    public void clear() {
        this.cordBuffer.clear();
        if (this.mNeedToClear) {
            GLES20.glDeleteTextures(1, new int[]{this.handle}, 0);
        }
    }
}
