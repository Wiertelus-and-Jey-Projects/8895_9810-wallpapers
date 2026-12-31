package org.wiertelusjey.wallpapers.n9.wbgl;

import android.opengl.Matrix;

public abstract class WbglWorld {
    public static final int BOTTOM = 2;
    public static final int FAR = 5;
    public static final int LEFT = 0;
    public static final int NEAR = 4;
    public static final int RIGHT = 1;
    public static final int TOP = 3;
    protected float[] mCoordinates;
    protected float[] mModelMatrix = new float[16];

    public abstract void setupMatrices(WbglShader wbglShader);

    public void setIdentity() {
        Matrix.setIdentityM(this.mModelMatrix, 0);
    }

    public void translate(float f, float f2, float f3) {
        Matrix.translateM(this.mModelMatrix, 0, f, f2, f3);
    }

    public void rotate(float f, float f2, float f3, float f4) {
        Matrix.rotateM(this.mModelMatrix, 0, f, f2, f3, f4);
    }

    public void scale(float f, float f2, float f3) {
        Matrix.scaleM(this.mModelMatrix, 0, f, f2, f3);
    }

    public float[] getCoordinates() {
        return this.mCoordinates;
    }
}
