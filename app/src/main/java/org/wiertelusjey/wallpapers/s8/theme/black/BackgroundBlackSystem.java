package org.wiertelusjey.wallpapers.s8.theme.black;

import org.wiertelusjey.wallpapers.Tex;

import android.content.Context;
import org.wiertelusjey.wallpapers.s8.background.BackgroundSystem;

public class BackgroundBlackSystem extends BackgroundSystem {
    private float[][] homeBGColor;
    private float[] homeBGPosition;

    @Override
    public int getTextureLockId() {
        return Tex.infinity_lockscreen_background;
    }

    @Override
    public float[] getHomeGradientInputPosition() {
        return this.homeBGPosition;
    }

    @Override
    public float[][] getHomeGradientInputColor() {
        return this.homeBGColor;
    }

    @Override
    public float getHomeGridentHeight() {
        return 2960.0f;
    }

    public BackgroundBlackSystem(Context context) {
        super(context);
        this.homeBGPosition = new float[]{0.0f, 592.0f, 1480.0f, 2220.0f, 2960.0f};
        this.homeBGColor = new float[][]{new float[]{2.0f, 6.0f, 40.0f}, new float[]{6.0f, 15.0f, 60.0f}, new float[]{20.0f, 37.0f, 94.0f}, new float[]{47.0f, 63.0f, 107.0f}, new float[]{63.0f, 74.0f, 98.0f}};
    }
}
