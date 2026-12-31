package org.wiertelusjey.wallpapers.n9.wbgl.object;

import android.content.Context;
import android.opengl.GLES20;
import android.util.Log;
import org.wiertelusjey.wallpapers.n9.wbgl.WbglConstants;
import org.wiertelusjey.wallpapers.n9.wbgl.WbglShader;
import org.wiertelusjey.wallpapers.n9.wbgl.WbglUtils;
import java.nio.Buffer;

public class WbglTextureContainer extends WbglObject {
    public static final int MAX_TEXTURE_CNT = 15;
    protected int mCurTextureCnt;
    protected WbglTexture[] mTextureList;

    @Override
    protected WbglShader generateShader() {
        return null;
    }

    protected void sendParameters() {
    }

    public WbglTextureContainer(Context context, int i, int i2, float[] fArr, short[] sArr) {
        super(context, i, i2);
        this.mTextureList = new WbglTexture[15];
        this.mCurTextureCnt = 0;
        generateVertexBuffer(fArr);
        generateIndexBuffer(sArr);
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

    @Override
    protected int[] generateElementSizeList() {
        return new int[]{3, 3};
    }

    @Override
    protected String[] generateElementNameList() {
        return new String[]{"aPosition", "aNormal"};
    }

    @Override
    protected void drawElementInner() {
        sendParameters();
        for (int i = 0; i < this.mCurTextureCnt; i++) {
            WbglTexture[] wbglTextureArr = this.mTextureList;
            if (wbglTextureArr[i] != null && wbglTextureArr[i].handle >= 0) {
                wbglTextureArr[i].sendParameters();
                WbglTexture[] wbglTextureArr2 = this.mTextureList;
                GLES20.glUniform1f(wbglTextureArr2[i].alphaHandle, wbglTextureArr2[i].alpha);
                GLES20.glActiveTexture(this.mTextureList[i].glId);
                GLES20.glBindTexture(3553, this.mTextureList[i].handle);
                WbglTexture[] wbglTextureArr3 = this.mTextureList;
                GLES20.glUniform1i(wbglTextureArr3[i].textureHandle, wbglTextureArr3[i].glIndex);
                GLES20.glEnableVertexAttribArray(this.mTextureList[i].coordHandle);
                this.mTextureList[i].coordBuffer.position(0);
                WbglTexture[] wbglTextureArr4 = this.mTextureList;
                GLES20.glVertexAttribPointer(wbglTextureArr4[i].coordHandle, 2, 5126, false, 0, (Buffer) wbglTextureArr4[i].coordBuffer);
            }
        }
        GLES20.glDrawElements(4, this.mIndexCnt, 5123, this.mIndexBuffer);
        GLES20.glBindTexture(3553, 0);
        for (int i2 = 0; i2 < this.mCurTextureCnt; i2++) {
            GLES20.glDisableVertexAttribArray(this.mTextureList[i2].coordHandle);
        }
    }

    @Override
    public void clear() {
        super.clear();
        for (int i = 0; i < this.mCurTextureCnt; i++) {
            this.mTextureList[i].clear();
            this.mTextureList[i] = null;
        }
        this.mCurTextureCnt = 0;
    }
}
