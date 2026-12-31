package org.wiertelusjey.wallpapers.n8.theme.blue;

import org.wiertelusjey.wallpapers.Tex;


import android.content.Context;
import org.wiertelusjey.wallpapers.n8.GalaxyRenderer;
import org.wiertelusjey.wallpapers.n8.background.BackgroundSystem;

public class BackgroundBlueSystem extends BackgroundSystem {
    private float[][] homeBGColor;
    private float[] homeBGPosition;

    public BackgroundBlueSystem(Context context, GalaxyRenderer galaxyRenderer) {
        super(context, galaxyRenderer);
        this.homeBGPosition = new float[]{0.0f, 385.0f, 740.0f, 1154.0f, 1480.0f, 1806.0f, 1924.0f, 2279.0f, 2634.0f, 2960.0f};
        this.homeBGColor = new float[][]{new float[]{4.0f, 5.0f, 26.0f}, new float[]{2.0f, 7.0f, 50.0f}, new float[]{8.0f, 49.0f, 103.0f}, new float[]{39.0f, 97.0f, 149.0f}, new float[]{70.0f, 115.0f, 156.0f}, new float[]{89.0f, 126.0f, 157.0f}, new float[]{91.0f, 127.0f, 156.0f}, new float[]{88.0f, 121.0f, 150.0f}, new float[]{65.0f, 100.0f, 134.0f}, new float[]{41.0f, 70.0f, 105.0f}};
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
        return "bl_lock_bg.png";
    }

    @Override
    public int getTextureLockId() {
        return Tex.n8_infinity_lockscreen_blue_map;
    }
}
