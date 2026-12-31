package org.wiertelusjey.wallpapers.n8.theme.orchid;

import org.wiertelusjey.wallpapers.Tex;


import android.content.Context;
import org.wiertelusjey.wallpapers.n8.GalaxyRenderer;
import org.wiertelusjey.wallpapers.n8.background.BackgroundSystem;

public class BackgroundOrchidSystem extends BackgroundSystem {
    private float[][] homeBGColor;
    private float[] homeBGPosition;

    public BackgroundOrchidSystem(Context context, GalaxyRenderer galaxyRenderer) {
        super(context, galaxyRenderer);
        this.homeBGPosition = new float[]{0.0f, 355.0f, 740.0f, 1095.0f, 1480.0f, 1776.0f, 1953.0f, 2072.0f, 2220.0f, 2368.0f, 2516.0f, 2664.0f, 2960.0f};
        this.homeBGColor = new float[][]{new float[]{10.0f, 8.0f, 27.0f}, new float[]{27.0f, 21.0f, 52.0f}, new float[]{53.0f, 42.0f, 87.0f}, new float[]{81.0f, 63.0f, 113.0f}, new float[]{111.0f, 87.0f, 132.0f}, new float[]{136.0f, 107.0f, 141.0f}, new float[]{145.0f, 115.0f, 138.0f}, new float[]{149.0f, 116.0f, 134.0f}, new float[]{145.0f, 111.0f, 123.0f}, new float[]{138.0f, 105.0f, 116.0f}, new float[]{123.0f, 94.0f, 106.0f}, new float[]{110.0f, 84.0f, 99.0f}, new float[]{84.0f, 66.0f, 84.0f}};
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
        return "oc_lock_bg.png";
    }

    @Override
    public int getTextureLockId() {
        return Tex.n8_infinity_lockscreen_orchid_map;
    }
}
