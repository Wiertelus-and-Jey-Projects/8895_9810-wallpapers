package org.wiertelusjey.wallpapers.s9.wbgl.object;

import android.content.Context;
import android.graphics.Rect;
import android.opengl.GLES20;
import android.util.Log;
import org.wiertelusjey.wallpapers.s9.fractal.ElementData;
import org.wiertelusjey.wallpapers.s9.wbgl.WbglConstants;
import org.wiertelusjey.wallpapers.s9.wbgl.WbglShader;
import org.wiertelusjey.wallpapers.s9.wbgl.WbglUtils;
import org.wiertelusjey.wallpapers.s9.wbgl.WbglWorld;
import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;

public class WbglTextureContainer implements IWbglObject {
    public static final String HANDLE_GLOBAL_ALPHA = "uGlobalAlpha";
    public static final String HANDLE_POSITION = "aPosition";
    public static final int MAX_TEXTURE_CNT = 15;
    protected Context mContext;
    private int mGlobalAlphaHandle;
    protected Rect mObjectRect;
    private int mPositionHandle;
    protected WbglShader mShader;
    protected float[] VERTICES = {-0.5f, 0.5f, ElementData.DEFAULT_ROTATION_X, 0.5f, 0.5f, ElementData.DEFAULT_ROTATION_X, -0.5f, -0.5f, ElementData.DEFAULT_ROTATION_X, 0.5f, -0.5f, ElementData.DEFAULT_ROTATION_X};
    protected short[] INDICES = {0, 1, 3, 0, 3, 2};
    protected FloatBuffer mVertexBuffer = null;
    protected ShortBuffer mIndexBuffer = null;
    protected float mGlobalAlpha = 1.0f;
    protected WbglTexture[] mTextureList = new WbglTexture[15];
    protected int mCurTextureCnt = 0;

    public WbglTextureContainer(Context context, Rect rect, int i, int i2) {
        this.mShader = null;
        this.mContext = context;
        this.mObjectRect = rect;
        this.mShader = new WbglShader(this.mContext, i, i2);
        this.mPositionHandle = this.mShader.getHandle(HANDLE_POSITION);
        this.mGlobalAlphaHandle = this.mShader.getHandle("uGlobalAlpha");
        initVertices();
    }

    private void initVertices() {
        FloatBuffer floatBuffer = this.mVertexBuffer;
        if (floatBuffer == null) {
            float[] fArr = this.VERTICES;
            Rect rect = this.mObjectRect;
            int i = rect.left;
            fArr[0] = i;
            int i2 = rect.bottom;
            fArr[1] = i2;
            int i3 = rect.right;
            fArr[3] = i3;
            fArr[4] = i2;
            fArr[6] = i;
            int i4 = rect.top;
            fArr[7] = i4;
            fArr[9] = i3;
            fArr[10] = i4;
            this.mVertexBuffer = WbglUtils.createFloatBuffer(fArr);
        } else {
            floatBuffer.put(0, this.mObjectRect.left);
            this.mVertexBuffer.put(1, this.mObjectRect.bottom);
            this.mVertexBuffer.put(3, this.mObjectRect.right);
            this.mVertexBuffer.put(4, this.mObjectRect.bottom);
            this.mVertexBuffer.put(6, this.mObjectRect.left);
            this.mVertexBuffer.put(7, this.mObjectRect.top);
            this.mVertexBuffer.put(9, this.mObjectRect.right);
            this.mVertexBuffer.put(10, this.mObjectRect.top);
        }
        if (this.mIndexBuffer == null) {
            this.mIndexBuffer = WbglUtils.createShortBuffer(this.INDICES);
        }
    }

    public void addTexture(WbglTexture wbglTexture) {
        if (this.mCurTextureCnt >= 15) {
        }
        if (wbglTexture == null) {
            return;
        }
        WbglTexture[] wbglTextureArr = this.mTextureList;
        int i = this.mCurTextureCnt;
        wbglTextureArr[i] = wbglTexture;
        int glTextureId = WbglUtils.getGlTextureId(i);
        wbglTexture.glIndex = this.mCurTextureCnt;
        wbglTexture.glId = glTextureId;
        wbglTexture.loadHandles(this.mShader);
        this.mCurTextureCnt++;
    }

    public void setGlobalAlpha(float f) {
        this.mGlobalAlpha = f;
    }

    public float getGlobalAlpha() {
        return this.mGlobalAlpha;
    }

    public WbglTextureContainer setPosition(float f, float f2, float f3) {
        setX(f);
        setY(f2);
        setZ(f3);
        return this;
    }

    public WbglTextureContainer setX(float f) {
        this.mVertexBuffer.put(0, f);
        this.mVertexBuffer.put(3, this.mObjectRect.width() + f);
        this.mVertexBuffer.put(6, f);
        this.mVertexBuffer.put(9, f + this.mObjectRect.width());
        return this;
    }

    public WbglTextureContainer setY(float f) {
        this.mVertexBuffer.put(1, f - this.mObjectRect.height());
        this.mVertexBuffer.put(4, f - this.mObjectRect.height());
        this.mVertexBuffer.put(7, f);
        this.mVertexBuffer.put(10, f);
        return this;
    }

    public WbglTextureContainer setZ(float f) {
        this.mVertexBuffer.put(2, f);
        this.mVertexBuffer.put(5, f);
        this.mVertexBuffer.put(8, f);
        this.mVertexBuffer.put(11, f);
        return this;
    }

    public WbglTextureContainer setSize(float f, float f2) {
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

    public WbglTextureContainer updateBoundary(Rect rect) {
        this.mObjectRect = rect;
        initVertices();
        return this;
    }

    @Override
    public void drawElements(WbglWorld wbglWorld) {
        this.mShader.useProgram();
        wbglWorld.setupMatrices(this.mShader.worldMatrixHandle);
        GLES20.glUniform1f(this.mGlobalAlphaHandle, this.mGlobalAlpha);
        GLES20.glEnableVertexAttribArray(this.mPositionHandle);
        for (int i = 0; i < this.mCurTextureCnt; i++) {
            WbglTexture[] wbglTextureArr = this.mTextureList;
            if (wbglTextureArr[i] != null) {
                GLES20.glUniform4fv(wbglTextureArr[i].rectHandle, 1, wbglTextureArr[i].textureRect, 0);
                WbglTexture[] wbglTextureArr2 = this.mTextureList;
                GLES20.glUniform1f(wbglTextureArr2[i].alphaHandle, wbglTextureArr2[i].alpha);
                GLES20.glActiveTexture(this.mTextureList[i].glId);
                GLES20.glBindTexture(3553, this.mTextureList[i].handle);
                WbglTexture[] wbglTextureArr3 = this.mTextureList;
                GLES20.glUniform1i(wbglTextureArr3[i].textureHandle, wbglTextureArr3[i].glIndex);
                GLES20.glEnableVertexAttribArray(this.mTextureList[i].cordHandle);
                WbglTexture[] wbglTextureArr4 = this.mTextureList;
                GLES20.glVertexAttribPointer(wbglTextureArr4[i].cordHandle, 2, 5126, false, 0, (Buffer) wbglTextureArr4[i].cordBuffer);
            }
        }
        GLES20.glVertexAttribPointer(this.mPositionHandle, 3, 5126, false, 0, (Buffer) this.mVertexBuffer);
        GLES20.glDrawElements(4, 6, 5123, this.mIndexBuffer);
        GLES20.glBindTexture(3553, 0);
        for (int i2 = 0; i2 < this.mCurTextureCnt; i2++) {
            GLES20.glDisableVertexAttribArray(this.mTextureList[i2].cordHandle);
        }
        GLES20.glDisableVertexAttribArray(this.mPositionHandle);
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
        for (int i = 0; i < this.mCurTextureCnt; i++) {
            this.mTextureList[i].clear();
            this.mTextureList[i] = null;
        }
        this.mCurTextureCnt = 0;
    }
}
