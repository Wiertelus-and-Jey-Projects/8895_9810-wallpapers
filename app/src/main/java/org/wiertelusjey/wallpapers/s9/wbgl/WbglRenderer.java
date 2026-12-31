package org.wiertelusjey.wallpapers.s9.wbgl;

import android.content.Context;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import org.wiertelusjey.wallpapers.DarkPass;
import org.wiertelusjey.wallpapers.s9.fractal.ElementData;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class WbglRenderer implements GLSurfaceView.Renderer {
    private Context mContext;
    private IWbglContainer mMainContainer;
    private DarkPass darkPass; // Added: dark edition post-process
    private int width, height; // Added:

    public WbglRenderer(Context context, IWbglContainer iWbglContainer) {
        this.mContext = null;
        this.mMainContainer = null;
        this.mContext = context;
        this.mMainContainer = iWbglContainer;
    }

    @Override
    public void onSurfaceCreated(GL10 gl10, EGLConfig eGLConfig) {
        GLES20.glEnable(3042);
        GLES20.glBlendFunc(770, 771);
        GLES20.glClearColor(ElementData.DEFAULT_ROTATION_X, ElementData.DEFAULT_ROTATION_X, ElementData.DEFAULT_ROTATION_X, ElementData.DEFAULT_ROTATION_X);
        this.darkPass = new DarkPass(); // Added: reset handles on new EGL context
    }

    @Override
    public void onSurfaceChanged(GL10 gl10, int i, int i2) {
        GLES20.glViewport(0, 0, i, i2);
        this.width = i; this.height = i2; // Added:
        IWbglContainer iWbglContainer = this.mMainContainer;
        if (iWbglContainer != null) {
            iWbglContainer.onSurfaceChanged(gl10, i, i2);
        }
    }

    @Override
    public void onDrawFrame(GL10 gl10) {
        GLES20.glClearColor(ElementData.DEFAULT_ROTATION_X, ElementData.DEFAULT_ROTATION_X, ElementData.DEFAULT_ROTATION_X, 1.0f);
        GLES20.glClear(16384);
        IWbglContainer iWbglContainer = this.mMainContainer;
        if (iWbglContainer != null) {
            iWbglContainer.onDrawFrame(gl10);
        }
        if (this.darkPass != null) this.darkPass.apply(this.width, this.height); // Added: dark edition
    }
}
