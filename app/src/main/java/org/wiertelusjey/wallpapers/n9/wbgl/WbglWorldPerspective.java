package org.wiertelusjey.wallpapers.n9.wbgl;

import android.opengl.GLES20;
import android.opengl.Matrix;

public class WbglWorldPerspective extends WbglWorld {
    private float[] mViewMatrix = new float[16];
    private float[] mProjectionMatrix = new float[16];
    private float[] mMVMatrix = new float[16];
    private float[] mMVPMatrix = new float[16];

    public WbglWorldPerspective(int i, int i2) {
        init(i, i2);
    }

    private void init(int i, int i2) {
        int i3 = (int) ((i2 > i ? i2 : i) * 0.5f);
        int i4 = -i3;
        Matrix.setLookAtM(this.mViewMatrix, 0, 0.0f, 0.0f, i3 * 2, 0.0f, 0.0f, i4 * 3, 0.0f, 1.0f, 0.0f);
        float f = i;
        float f2 = f * (-0.5f);
        float f3 = f * 0.5f;
        float f4 = i2;
        float f5 = (-0.5f) * f4;
        float f6 = f4 * 0.5f;
        float f7 = i3;
        Matrix.frustumM(this.mProjectionMatrix, 0, f2 * 0.5f, f3 * 0.5f, f5 * 0.5f, f6 * 0.5f, f7, i3 * 3);
        this.mCoordinates = new float[]{f2, f3, f5, f6, i4, f7};
    }

    @Override
    public void setupMatrices(WbglShader wbglShader) {
        if (wbglShader == null) {
            return;
        }
        Matrix.setIdentityM(this.mMVMatrix, 0);
        Matrix.setIdentityM(this.mMVPMatrix, 0);
        Matrix.multiplyMM(this.mMVMatrix, 0, this.mViewMatrix, 0, this.mModelMatrix, 0);
        int i = wbglShader.modelMatrixHandle;
        if (i >= 0) {
            GLES20.glUniformMatrix4fv(i, 1, false, this.mMVMatrix, 0);
        }
        Matrix.multiplyMM(this.mMVPMatrix, 0, this.mProjectionMatrix, 0, this.mMVMatrix, 0);
        int i2 = wbglShader.worldMatrixHandle;
        if (i2 >= 0) {
            GLES20.glUniformMatrix4fv(i2, 1, false, this.mMVPMatrix, 0);
        }
    }
}
