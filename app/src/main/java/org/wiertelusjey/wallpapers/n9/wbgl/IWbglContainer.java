package org.wiertelusjey.wallpapers.n9.wbgl;

import android.view.MotionEvent;
import org.wiertelusjey.wallpapers.n9.fractal.Renderable;
import javax.microedition.khronos.opengles.GL10;

public interface IWbglContainer {
    void onDrawFrame(GL10 gl10);

    void onSurfaceChanged(GL10 gl10, int i, int i2);

    boolean onTouchEvent(MotionEvent motionEvent);

    void onVisibilityChanged(int i);

    void setRenderable(Renderable renderable);
}
