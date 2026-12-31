package org.wiertelusjey.wallpapers.s9.wbgl;

import android.app.ActivityManager;
import android.content.Context;
import android.content.pm.ConfigurationInfo;
import android.opengl.GLSurfaceView;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;

public class WbglSurfaceView extends GLSurfaceView {
    private Context mContext;
    private IWbglContainer mMainContainer;
    private WbglRenderer mRenderer;

    public WbglSurfaceView(Context context, IWbglContainer iWbglContainer) {
        super(context);
        this.mContext = null;
        this.mMainContainer = null;
        this.mRenderer = null;
        this.mContext = context;
        this.mMainContainer = iWbglContainer;
        if (detectOpenGLES20()) {
            setEGLContextClientVersion(2);
            setEGLConfigChooser(8, 8, 8, 8, 16, 0);
            setPreserveEGLContextOnPause(true);
            IWbglContainer iWbglContainer2 = this.mMainContainer;
            if (iWbglContainer2 != null) {
                iWbglContainer2.setSurfaceView(this);
            }
            this.mRenderer = new WbglRenderer(this.mContext, iWbglContainer);
            setRenderer(this.mRenderer);
            setRenderMode(0);
            getHolder().setFormat(1);
            return;
        }
        Log.e(WbglConstants.TAG, "this machine does not support OpenGL ES2.0");
    }

    @Override
    public boolean onTouchEvent(MotionEvent motionEvent) {
        IWbglContainer iWbglContainer = this.mMainContainer;
        if (iWbglContainer == null) {
            return true;
        }
        iWbglContainer.onTouchEvent(motionEvent);
        return true;
    }

    private boolean detectOpenGLES20() {
        ConfigurationInfo deviceConfigurationInfo = ((ActivityManager) this.mContext.getSystemService("activity")).getDeviceConfigurationInfo();
        return deviceConfigurationInfo != null && deviceConfigurationInfo.reqGlEsVersion >= 131072;
    }

    @Override
    protected void onVisibilityChanged(View view, int i) {
        super.onVisibilityChanged(view, i);
        IWbglContainer iWbglContainer = this.mMainContainer;
        if (iWbglContainer != null) {
            iWbglContainer.onVisibilityChanged(i);
        }
    }
}
