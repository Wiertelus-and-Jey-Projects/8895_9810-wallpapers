package org.wiertelusjey.wallpapers.s8.theme.gold;

import android.content.Context;
import org.wiertelusjey.wallpapers.s8.smoke.SmokeSystem;

public class SmokeGoldSystem extends SmokeSystem {
    private final float imageHeight;
    private float[][][] inputColor;
    private float[][] inputPosition;

    @Override
    protected float[][] getInputPosition() {
        return this.inputPosition;
    }

    @Override
    protected float[][][] getInputColor() {
        return this.inputColor;
    }

    @Override
    protected float getInputHeight() {
        return 2960.0f;
    }

    public SmokeGoldSystem(Context context) {
        super(context);
        this.imageHeight = 2960.0f;
        this.inputPosition = new float[][]{new float[]{0.0f, 444.0f, 1036.0f, 1332.0f, 1940.0f, 2960.0f}, new float[]{0.0f, 740.0f, 1332.0f, 1628.0f, 2220.0f, 2960.0f}, new float[]{0.0f, 1036.0f, 1628.0f, 1924.0f, 2516.0f, 2960.0f}};
        this.inputColor = new float[][][]{new float[][]{new float[]{0.0f, 0.0f, 0.0f}, new float[]{0.0f, 0.0f, 0.0f}, new float[]{43.0f, 32.0f, 15.0f}, new float[]{43.0f, 32.0f, 15.0f}, new float[]{0.0f, 0.0f, 0.0f}, new float[]{0.0f, 0.0f, 0.0f}}, new float[][]{new float[]{0.0f, 0.0f, 0.0f}, new float[]{0.0f, 0.0f, 0.0f}, new float[]{43.0f, 32.0f, 15.0f}, new float[]{43.0f, 32.0f, 15.0f}, new float[]{0.0f, 0.0f, 0.0f}, new float[]{0.0f, 0.0f, 0.0f}}, new float[][]{new float[]{0.0f, 0.0f, 0.0f}, new float[]{0.0f, 0.0f, 0.0f}, new float[]{43.0f, 32.0f, 15.0f}, new float[]{43.0f, 32.0f, 15.0f}, new float[]{0.0f, 0.0f, 0.0f}, new float[]{0.0f, 0.0f, 0.0f}}};
    }
}
