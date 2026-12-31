package org.wiertelusjey.wallpapers.n8.theme.black;

import android.content.Context;
import org.wiertelusjey.wallpapers.n8.GalaxyRenderer;
import org.wiertelusjey.wallpapers.n8.smoke.SmokeSystem;

public class SmokeBlackSystem extends SmokeSystem {
    private final float imageHeight;
    private float[][][] inputColor;
    private float[][] inputPosition;

    public SmokeBlackSystem(Context context, GalaxyRenderer galaxyRenderer) {
        super(context, galaxyRenderer);
        this.imageHeight = 2960.0f;
        this.inputPosition = new float[][]{new float[]{0.0f, 1095.0f, 2960.0f}, new float[]{0.0f, 1095.0f, 2960.0f}, new float[]{0.0f, 1095.0f, 2960.0f}};
        this.inputColor = new float[][][]{new float[][]{new float[]{51.0f, 70.0f, 79.0f}, new float[]{0.0f, 0.0f, 0.0f}, new float[]{0.0f, 0.0f, 0.0f}}, new float[][]{new float[]{51.0f, 70.0f, 79.0f}, new float[]{0.0f, 0.0f, 0.0f}, new float[]{0.0f, 0.0f, 0.0f}}, new float[][]{new float[]{51.0f, 70.0f, 79.0f}, new float[]{0.0f, 0.0f, 0.0f}, new float[]{0.0f, 0.0f, 0.0f}}};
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
