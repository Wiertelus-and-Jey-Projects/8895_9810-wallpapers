package org.wiertelusjey.wallpapers.n9.wbgl;

import android.opengl.GLES20;
import android.opengl.Matrix;
import android.renderscript.Matrix4f;

public class WbglWorldOrthographic extends WbglWorld {
    private float[] mOrghoMatrix;
    private float[] mWorldMatrix = new float[16];

    public WbglWorldOrthographic(int i, int i2) {
        init(i, i2);
    }

    private void init(int i, int i2) {
        int i3 = i2 > i ? i2 : i;
        float f = i;
        float f2 = f * (-0.5f);
        float f3 = f * 0.5f;
        float f4 = i2;
        float f5 = (-0.5f) * f4;
        float f6 = f4 * 0.5f;
        Matrix4f matrix4f = new Matrix4f();
        float f7 = i3;
        float f8 = -i3;
        matrix4f.loadOrtho(f2, f3, f5, f6, f7, f8);
        this.mOrghoMatrix = matrix4f.getArray();
        this.mCoordinates = new float[]{f2, f3, f5, f6, f7, f8};
    }

    @Override
    public void setupMatrices(WbglShader wbglShader) {
        Matrix.setIdentityM(this.mWorldMatrix, 0);
        Matrix.multiplyMM(this.mWorldMatrix, 0, this.mModelMatrix, 0, this.mOrghoMatrix, 0);
        int i = wbglShader.worldMatrixHandle;
        if (i >= 0) {
            GLES20.glUniformMatrix4fv(i, 1, false, this.mWorldMatrix, 0);
        }
    }

    @Override
    public float[] getCoordinates() {
        return this.mCoordinates;
    }
}
