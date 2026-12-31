package org.wiertelusjey.wallpapers.s9.wbgl;

import android.opengl.GLES20;
import android.opengl.Matrix;
import org.wiertelusjey.wallpapers.s9.fractal.ElementData;

public class WbglWorldPerspective extends WbglWorld {
    private float[] mViewMatrix = new float[16];
    private float[] mProjectionMatrix = new float[16];
    private float[] mMVPMatrix = new float[16];

    public WbglWorldPerspective(int i, int i2) {
        init(i, i2);
    }

    private void init(int i, int i2) {
        int i3 = (int) ((i2 > i ? i2 : i) * 0.5f);
        Matrix.setLookAtM(this.mViewMatrix, 0, ElementData.DEFAULT_ROTATION_X, ElementData.DEFAULT_ROTATION_X, i3 * 2, ElementData.DEFAULT_ROTATION_X, ElementData.DEFAULT_ROTATION_X, -1.0f, ElementData.DEFAULT_ROTATION_X, 1.0f, ElementData.DEFAULT_ROTATION_X);
        float f = i;
        float f2 = f * (-0.5f);
        float f3 = f * 0.5f;
        float f4 = i2;
        float f5 = (-0.5f) * f4;
        float f6 = f4 * 0.5f;
        float f7 = i3;
        Matrix.frustumM(this.mProjectionMatrix, 0, f2 * 0.5f, f3 * 0.5f, f5 * 0.5f, f6 * 0.5f, f7, i3 * 3);
        this.mCoordinates = new float[]{f2, f3, f5, f6, -i3, f7};
    }

    @Override
    public void setupMatrices(int i) {
        Matrix.setIdentityM(this.mMVPMatrix, 0);
        Matrix.multiplyMM(this.mMVPMatrix, 0, this.mViewMatrix, 0, this.mModelMatrix, 0);
        float[] fArr = this.mMVPMatrix;
        Matrix.multiplyMM(fArr, 0, this.mProjectionMatrix, 0, fArr, 0);
        if (i >= 0) {
            GLES20.glUniformMatrix4fv(i, 1, false, this.mMVPMatrix, 0);
        }
    }
}
