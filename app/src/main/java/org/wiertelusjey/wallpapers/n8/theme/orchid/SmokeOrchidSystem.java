package org.wiertelusjey.wallpapers.n8.theme.orchid;

import android.content.Context;
import org.wiertelusjey.wallpapers.n8.GalaxyRenderer;
import org.wiertelusjey.wallpapers.n8.smoke.SmokeSystem;

public class SmokeOrchidSystem extends SmokeSystem {
    private final float imageHeight;
    private float[][][] inputColor;
    private float[][] inputPosition;

    public SmokeOrchidSystem(Context context, GalaxyRenderer galaxyRenderer) {
        super(context, galaxyRenderer);
        this.imageHeight = 2960.0f;
        this.inputPosition = new float[][]{new float[]{0.0f, 1095.0f, 2960.0f}, new float[]{0.0f, 1095.0f, 2960.0f}, new float[]{0.0f, 1095.0f, 2960.0f}};
        this.inputColor = new float[][][]{new float[][]{new float[]{46.0f, 0.0f, 64.0f}, new float[]{0.0f, 0.0f, 0.0f}, new float[]{0.0f, 0.0f, 0.0f}}, new float[][]{new float[]{46.0f, 0.0f, 64.0f}, new float[]{0.0f, 0.0f, 0.0f}, new float[]{0.0f, 0.0f, 0.0f}}, new float[][]{new float[]{46.0f, 0.0f, 64.0f}, new float[]{0.0f, 0.0f, 0.0f}, new float[]{0.0f, 0.0f, 0.0f}}};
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
