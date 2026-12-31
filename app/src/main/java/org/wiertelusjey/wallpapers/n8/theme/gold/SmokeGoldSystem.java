package org.wiertelusjey.wallpapers.n8.theme.gold;

import android.content.Context;
import org.wiertelusjey.wallpapers.n8.GalaxyRenderer;
import org.wiertelusjey.wallpapers.n8.smoke.SmokeSystem;

public class SmokeGoldSystem extends SmokeSystem {
    private final float imageHeight;
    private float[][][] inputColor;
    private float[][] inputPosition;

    public SmokeGoldSystem(Context context, GalaxyRenderer galaxyRenderer) {
        super(context, galaxyRenderer);
        this.imageHeight = 2960.0f;
        this.inputPosition = new float[][]{new float[]{0.0f, 1095.0f, 2960.0f}, new float[]{0.0f, 1095.0f, 2960.0f}, new float[]{0.0f, 1095.0f, 2960.0f}};
        this.inputColor = new float[][][]{new float[][]{new float[]{63.0f, 46.0f, 24.0f}, new float[]{0.0f, 0.0f, 0.0f}, new float[]{0.0f, 0.0f, 0.0f}}, new float[][]{new float[]{63.0f, 46.0f, 24.0f}, new float[]{0.0f, 0.0f, 0.0f}, new float[]{0.0f, 0.0f, 0.0f}}, new float[][]{new float[]{63.0f, 46.0f, 24.0f}, new float[]{0.0f, 0.0f, 0.0f}, new float[]{0.0f, 0.0f, 0.0f}}};
    }

    @Override
    protected float[][][] getInputColor() {
        return this.inputColor;
    }

    @Override
    protected float getInputHeight() {
        return 2960.0f;
    }

    @Override
    protected float[][] getInputPosition() {
        return this.inputPosition;
    }
}
