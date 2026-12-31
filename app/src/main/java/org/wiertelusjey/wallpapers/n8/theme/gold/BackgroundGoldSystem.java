package org.wiertelusjey.wallpapers.n8.theme.gold;

import org.wiertelusjey.wallpapers.Tex;


import android.content.Context;
import org.wiertelusjey.wallpapers.n8.GalaxyRenderer;
import org.wiertelusjey.wallpapers.n8.background.BackgroundSystem;

public class BackgroundGoldSystem extends BackgroundSystem {
    private float[][] homeBGColor;
    private float[] homeBGPosition;

    public BackgroundGoldSystem(Context context, GalaxyRenderer galaxyRenderer) {
        super(context, galaxyRenderer);
        this.homeBGPosition = new float[]{0.0f, 355.0f, 740.0f, 1095.0f, 1480.0f, 1717.0f, 1983.0f, 2220.0f, 2457.0f, 2664.0f, 2960.0f};
        this.homeBGColor = new float[][]{new float[]{6.0f, 4.0f, 48.0f}, new float[]{10.0f, 24.0f, 65.0f}, new float[]{21.0f, 36.0f, 72.0f}, new float[]{49.0f, 59.0f, 86.0f}, new float[]{104.0f, 98.0f, 98.0f}, new float[]{128.0f, 114.0f, 99.0f}, new float[]{150.0f, 125.0f, 90.0f}, new float[]{159.0f, 124.0f, 67.0f}, new float[]{157.0f, 116.0f, 59.0f}, new float[]{145.0f, 99.0f, 48.0f}, new float[]{109.0f, 63.0f, 29.0f}};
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
        return "gd_lock_bg.png";
    }

    @Override
    public int getTextureLockId() {
        return Tex.n8_infinity_lockscreen_gold_map;
    }
}
