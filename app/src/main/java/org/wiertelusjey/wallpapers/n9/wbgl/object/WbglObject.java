package org.wiertelusjey.wallpapers.n9.wbgl.object;

import android.content.Context;
import android.opengl.GLES20;
import org.wiertelusjey.wallpapers.n9.wbgl.WbglShader;
import org.wiertelusjey.wallpapers.n9.wbgl.WbglUtils;
import org.wiertelusjey.wallpapers.n9.wbgl.WbglWorld;
import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;

public abstract class WbglObject {
    public static final String HANDLE_GLOBAL_ALPHA = "uGlobalAlpha";
    public static final String HANDLE_WITH_BLENDING = "uWithBlending";
    protected Context mContext;
    protected int[] mElementHandles;
    protected String[] mElementNameList;
    protected int[] mElementSizeList;
    protected float mGlobalAlpha;
    protected int mGlobalAlphaHandle;
    protected ShortBuffer mIndexBuffer;
    protected int mIndexCnt;
    protected WbglLight mLight;
    protected boolean mNeedToReleaseShader;
    protected WbglShader mShader;
    protected int mStrideSize;
    protected int mTotalElementSize;
    protected FloatBuffer mVertexBuffer;
    protected boolean mWithBlending;
    protected int mWithBlendingHandle;

    protected abstract void drawElementInner();

    protected int[] generateElementSizeList() {
        return new int[]{3};
    }

    protected abstract WbglShader generateShader();

    public WbglObject(Context context) {
        this(context, -1, -1, null);
    }

    public WbglObject(Context context, WbglShader wbglShader) {
        this(context, -1, -1, wbglShader);
    }

    public WbglObject(Context context, int i, int i2) {
        this(context, i, i2, null);
    }

    public WbglObject(Context context, int i, int i2, WbglShader wbglShader) {
        this.mShader = null;
        this.mNeedToReleaseShader = true;
        this.mVertexBuffer = null;
        this.mIndexBuffer = null;
        this.mIndexCnt = 0;
        this.mElementSizeList = null;
        this.mElementNameList = null;
        this.mTotalElementSize = 0;
        this.mStrideSize = 0;
        this.mGlobalAlpha = 1.0f;
        this.mWithBlending = true;
        this.mContext = context;
        if (wbglShader != null) {
            this.mNeedToReleaseShader = false;
            init(wbglShader);
        } else if (i == -1 || i2 == -1) {
            init();
        } else {
            init(new WbglShader(context, i, i2));
        }
        calculateSize();
    }

    protected void init() {
        init(generateShader());
    }

    protected void init(WbglShader wbglShader) {
        this.mShader = wbglShader;
        this.mElementSizeList = generateElementSizeList();
        this.mElementNameList = generateElementNameList();
        this.mElementHandles = new int[this.mElementNameList.length];
        loadHandles();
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
        this.mGlobalAlphaHandle = this.mShader.loadHandle(HANDLE_GLOBAL_ALPHA);
        this.mWithBlendingHandle = this.mShader.loadHandle(HANDLE_WITH_BLENDING);
    }

    protected String[] generateElementNameList() {
        return new String[]{"aPosition"};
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

    public void generateIndexBuffer(short[] sArr) {
        if (sArr == null) {
            return;
        }
        this.mIndexBuffer = WbglUtils.createShortBuffer(sArr);
        this.mIndexCnt = sArr.length;
    }

    public void generateVertexBuffer(float[] fArr) {
        if (fArr == null) {
            return;
        }
        this.mVertexBuffer = WbglUtils.createFloatBuffer(fArr);
    }

    public void updateVertexBuffer(float[] fArr, int i, int i2) {
        FloatBuffer floatBuffer = this.mVertexBuffer;
        if (floatBuffer == null) {
            return;
        }
        floatBuffer.position(i);
        this.mVertexBuffer.put(fArr, i, i2);
        this.mVertexBuffer.position(0);
    }

    public void setVertexBufferData(int i, float f) {
        FloatBuffer floatBuffer = this.mVertexBuffer;
        if (floatBuffer == null) {
            return;
        }
        floatBuffer.put(i, f);
    }

    public float getVertexBufferData(int i) {
        FloatBuffer floatBuffer = this.mVertexBuffer;
        if (floatBuffer == null) {
            return 0.0f;
        }
        return floatBuffer.get(i);
    }

    public void drawElements(WbglWorld wbglWorld) {
        WbglShader wbglShader;
        if (this.mVertexBuffer == null || this.mElementSizeList == null || this.mElementNameList == null || (wbglShader = this.mShader) == null) {
            return;
        }
        wbglShader.useProgram();
        wbglWorld.setupMatrices(this.mShader);
        int i = this.mGlobalAlphaHandle;
        if (i >= 0) {
            GLES20.glUniform1f(i, this.mGlobalAlpha);
        }
        if (this.mWithBlending) {
            GLES20.glUniform1i(this.mWithBlendingHandle, 1);
        } else {
            GLES20.glUniform1i(this.mWithBlendingHandle, 0);
        }
        WbglLight wbglLight = this.mLight;
        if (wbglLight != null) {
            wbglLight.sendParameters(this.mShader);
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

    public WbglShader getShader() {
        return this.mShader;
    }

    public void clear() {
        if (this.mNeedToReleaseShader) {
            this.mShader.releaseShader();
        }
        FloatBuffer floatBuffer = this.mVertexBuffer;
        if (floatBuffer != null) {
            floatBuffer.clear();
        }
        ShortBuffer shortBuffer = this.mIndexBuffer;
        if (shortBuffer != null) {
            shortBuffer.clear();
        }
    }

    public void setGlobalAlpha(float f) {
        this.mGlobalAlpha = f;
    }

    public void setWithBlending(boolean z) {
        this.mWithBlending = z;
    }

    public float getGlobalAlpha() {
        return this.mGlobalAlpha;
    }

    public void setLight(WbglLight wbglLight) {
        this.mLight = wbglLight;
    }

    public WbglLight getLight() {
        return this.mLight;
    }
}
