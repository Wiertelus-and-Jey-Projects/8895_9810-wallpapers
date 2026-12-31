package org.wiertelusjey.wallpapers.s9.wbgl.object;

import android.content.Context;
import android.graphics.Rect;
import android.opengl.GLES20;
import org.wiertelusjey.wallpapers.s9.fractal.ElementData;
import org.wiertelusjey.wallpapers.s9.wbgl.WbglShader;
import org.wiertelusjey.wallpapers.s9.wbgl.WbglUtils;
import org.wiertelusjey.wallpapers.s9.wbgl.WbglWorld;
import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;

public abstract class WbglShape implements IWbglObject {
    public static final String HANDLE_GLOBAL_ALPHA = "uGlobalAlpha";
    protected Context mContext;
    private int[] mElementHandles;
    private int mGlobalAlphaHandle;
    protected Rect mShapeSize;
    protected WbglShader mShader = null;
    protected FloatBuffer mVertexBuffer = null;
    protected ShortBuffer mIndexBuffer = null;
    protected int[] mElementSizeList = null;
    protected String[] mElementNameList = null;
    protected int mTotalElementSize = 0;
    protected int mStrideSize = 0;
    protected float mGlobalAlpha = 1.0f;

    protected abstract void drawElementInner();

    protected abstract WbglShader generateShader();

    public WbglShape(Context context, Rect rect) {
        this.mContext = context;
        this.mShapeSize = rect;
        init();
        calculateSize();
    }

    protected void init() {
        this.mShader = generateShader();
        this.mElementSizeList = generateElementSizeList();
        this.mElementNameList = generateElementNameList();
        this.mElementHandles = new int[this.mElementNameList.length];
        loadHandles();
    }

    protected int[] generateElementSizeList() {
        return new int[]{3, 4};
    }

    protected String[] generateElementNameList() {
        return new String[]{WbglTextureContainer.HANDLE_POSITION, "aColor"};
    }

    protected void loadHandles() {
        String[] strArr = this.mElementNameList;
        int length = strArr.length;
        int i = 0;
        int i2 = 0;
        while (i < length) {
            this.mElementHandles[i2] = this.mShader.loadHandle(strArr[i]);
            i++;
            i2++;
        }
        this.mGlobalAlphaHandle = this.mShader.loadHandle("uGlobalAlpha");
    }

    protected void calculateSize() {
        int i = 0;
        while (true) {
            int[] iArr = this.mElementSizeList;
            if (i < iArr.length) {
                this.mTotalElementSize += iArr[i];
                i++;
            } else {
                this.mStrideSize = this.mTotalElementSize * 4;
                return;
            }
        }
    }

    public WbglShape generateIndexBuffer(short[] sArr) {
        this.mIndexBuffer = WbglUtils.createShortBuffer(sArr);
        return this;
    }

    public WbglShape generateVertexBuffer(float[] fArr) {
        this.mVertexBuffer = WbglUtils.createFloatBuffer(fArr);
        return this;
    }

    public WbglShape updateVertexBuffer(float[] fArr, int i, int i2) {
        FloatBuffer floatBuffer = this.mVertexBuffer;
        if (floatBuffer == null) {
            return this;
        }
        floatBuffer.position(i);
        this.mVertexBuffer.put(fArr, i, i2);
        this.mVertexBuffer.position(0);
        return this;
    }

    public WbglShape setVertexBufferData(int i, float f) {
        FloatBuffer floatBuffer = this.mVertexBuffer;
        if (floatBuffer == null) {
            return this;
        }
        floatBuffer.put(i, f);
        return this;
    }

    public float getVertexBufferData(int i) {
        FloatBuffer floatBuffer = this.mVertexBuffer;
        return floatBuffer == null ? ElementData.DEFAULT_ROTATION_X : floatBuffer.get(i);
    }

    public void setGlobalAlpha(float f) {
        this.mGlobalAlpha = f;
    }

    public float getGlobalAlpha() {
        return this.mGlobalAlpha;
    }

    @Override
    public void drawElements(WbglWorld wbglWorld) {
        WbglShader wbglShader;
        if (this.mVertexBuffer == null || this.mElementSizeList == null || this.mElementNameList == null || (wbglShader = this.mShader) == null) {
            return;
        }
        wbglShader.useProgram();
        wbglWorld.setupMatrices(this.mShader.worldMatrixHandle);
        int i = this.mGlobalAlphaHandle;
        if (i >= 0) {
            GLES20.glUniform1f(i, this.mGlobalAlpha);
        }
        int i2 = 0;
        for (int i3 = 0; i3 < this.mElementSizeList.length; i3++) {
            int i4 = this.mElementHandles[i3];
            if (i4 >= 0) {
                this.mVertexBuffer.position(i2);
                GLES20.glVertexAttribPointer(i4, this.mElementSizeList[i3], 5126, false, this.mStrideSize, (Buffer) this.mVertexBuffer);
                GLES20.glEnableVertexAttribArray(i4);
                this.mVertexBuffer.position(0);
                i2 += this.mElementSizeList[i3];
            }
        }
        drawElementInner();
        for (int i5 = 0; i5 < this.mElementSizeList.length; i5++) {
            int i6 = this.mElementHandles[i5];
            if (i6 >= 0) {
                GLES20.glDisableVertexAttribArray(i6);
            }
        }
    }

    @Override
    public WbglShader getShader() {
        return this.mShader;
    }

    @Override
    public void clear() {
        this.mShader.releaseShader();
        this.mVertexBuffer.clear();
        this.mIndexBuffer.clear();
    }

    public void setShapeSize(Rect rect) {
        this.mShapeSize.set(rect);
    }
}
