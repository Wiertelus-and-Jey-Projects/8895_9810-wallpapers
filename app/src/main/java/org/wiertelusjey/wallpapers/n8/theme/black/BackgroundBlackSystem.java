package org.wiertelusjey.wallpapers.n8.theme.black;

import org.wiertelusjey.wallpapers.Tex;


import android.content.Context;
import org.wiertelusjey.wallpapers.n8.GalaxyRenderer;
import org.wiertelusjey.wallpapers.n8.background.BackgroundSystem;

public class BackgroundBlackSystem extends BackgroundSystem {
    private float[][] homeBGColor;
    private float[] homeBGPosition;

    public BackgroundBlackSystem(Context context, GalaxyRenderer galaxyRenderer) {
        super(context, galaxyRenderer);
        this.homeBGPosition = new float[]{0.0f, 355.0f, 710.0f, 1095.0f, 1480.0f, 1746.0f, 1924.0f, 2072.0f, 2250.0f, 2427.0f, 2605.0f, 2960.0f};
        this.homeBGColor = new float[][]{new float[]{19.0f, 19.0f, 29.0f}, new float[]{21.0f, 24.0f, 42.0f}, new float[]{41.0f, 46.0f, 63.0f}, new float[]{65.0f, 72.0f, 88.0f}, new float[]{99.0f, 99.0f, 114.0f}, new float[]{125.0f, 119.0f, 132.0f}, new float[]{139.0f, 127.0f, 143.0f}, new float[]{145.0f, 128.0f, 145.0f}, new float[]{140.0f, 125.0f, 146.0f}, new float[]{129.0f, 117.0f, 146.0f}, new float[]{108.0f, 106.0f, 134.0f}, new float[]{60.0f, 69.0f, 92.0f}};
    }

    @Override
    public float[][] getHomeGradientInputColor() {
        return this.homeBGColor;
    }

    @Override
    public float[] getHomeGradientInputPosition() {
        return this.homeBGPosition;
    }

    @Override
    public float getHomeGridentHeight() {
        return 2960.0f;
    }

    @Override
    public String getLockBgFileName() {
        return "bk_lock_bg.png";
    }

    @Override
    public int getTextureLockId() {
        return Tex.n8_infinity_lockscreen_black_map;
    }
}
