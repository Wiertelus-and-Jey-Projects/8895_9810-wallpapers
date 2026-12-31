package org.wiertelusjey.wallpapers.n9.wbgl.object;

import android.opengl.GLES20;
import org.wiertelusjey.wallpapers.n9.wbgl.WbglShader;

public class WbglLight {
    public static final int B = 2;
    public static final int G = 1;
    public static final int R = 0;
    private float[] mDiffuseColor;
    private float[] mLightPos;

    public WbglLight() {
        this.mLightPos = new float[3];
        this.mDiffuseColor = new float[3];
    }

    public WbglLight(float f, float f2, float f3) {
        this.mLightPos = new float[3];
        this.mDiffuseColor = new float[3];
        float[] fArr = this.mLightPos;
        fArr[0] = f;
        fArr[1] = f2;
        fArr[2] = f3;
    }

    public void setDiffuseColor(float f, float f2, float f3) {
        float[] fArr = this.mDiffuseColor;
        fArr[0] = f;
        fArr[1] = f2;
        fArr[2] = f3;
    }

    public void sendParameters(WbglShader wbglShader) {
        if (wbglShader == null) {
            return;
        }
        int i = wbglShader.lightPosHandle;
        if (i >= 0) {
            GLES20.glUniform3fv(i, 1, this.mLightPos, 0);
        }
        int i2 = wbglShader.diffuseColorHandle;
        if (i2 >= 0) {
            GLES20.glUniform3fv(i2, 1, this.mDiffuseColor, 0);
        }
    }
    public WbglLight m97clone() {
        WbglLight wbglLight = new WbglLight();
        int i = 0;
        int i2 = 0;
        while (true) {
            float[] fArr = this.mLightPos;
            if (i2 >= fArr.length) {
                break;
            }
            wbglLight.mLightPos[i2] = fArr[i2];
            i2++;
        }
        while (true) {
            float[] fArr2 = this.mDiffuseColor;
            if (i >= fArr2.length) {
                return wbglLight;
            }
            wbglLight.mDiffuseColor[i] = fArr2[i];
            i++;
        }
    }
}
