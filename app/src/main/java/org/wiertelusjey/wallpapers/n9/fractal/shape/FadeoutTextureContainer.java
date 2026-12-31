package org.wiertelusjey.wallpapers.n9.fractal.shape;

import android.content.Context;
import android.opengl.GLES20;
import org.wiertelusjey.wallpapers.R;
import org.wiertelusjey.wallpapers.n9.fractal.Constants;
import org.wiertelusjey.wallpapers.n9.wbgl.object.WbglTextureContainer;

public class FadeoutTextureContainer extends WbglTextureContainer {
    public static final String HANDLE_FADE_IN_FEATHER = "uFadeInFeather";
    public static final String HANDLE_FADE_IN_START_Z = "uFadeInStartZ";
    public static final String HANDLE_FADE_IN_Z = "uFadeInZ";
    public static final String HANDLE_LIGHT_CENTER_WIDTH = "uLightCenterWidth";
    public static final String HANDLE_LIGHT_FEATHER = "uLightFeather";
    public static final String HANDLE_LIGHT_MAX_RATIO = "uLightMaxRatio";
    public static final String HANDLE_OVER_BRIGHTNESS_ALPHA = "uOverBrightnessAlpha";
    public static final String HANDLE_OVER_BRIGHTNESS_Z = "uOverBrightnessZ";
    protected float mFadeInEndZ;
    private int mFadeInFeatherHandle;
    protected float mFadeInStartZ;
    private int mFadeInStartZHandle;
    protected float mFadeInZ;
    private int mFadeInZHandle;
    private int mLightCenterWidthHandle;
    private int mLightFeatherHandle;
    private int mLightMaxRatioHandle;
    protected float mOverBrightnessAlpha;
    private int mOverBrightnessAlphaHandle;
    protected float mOverBrightnessZ;
    private int mOverBrightnessZHandle;

    public FadeoutTextureContainer(Context context, ShapeData shapeData) {
        this(context, shapeData, true);
    }

    public FadeoutTextureContainer(Context context, ShapeData shapeData, boolean z) {
        super(context, R.raw.n9_single_fade_texture_vert_shader, R.raw.n9_single_fade_texture_frag_shader, shapeData.vertexData, shapeData.indexData);
        this.mOverBrightnessZ = 0.0f;
        this.mOverBrightnessAlpha = 0.0f;
        float[] fArr = shapeData.boundaryData;
        float f = fArr[5];
        this.mFadeInStartZ = f;
        this.mFadeInZ = f;
        this.mFadeInEndZ = fArr[4];
    }

    @Override
    protected void loadHandles() {
        super.loadHandles();
        this.mFadeInFeatherHandle = this.mShader.getHandle(HANDLE_FADE_IN_FEATHER);
        this.mFadeInZHandle = this.mShader.getHandle(HANDLE_FADE_IN_Z);
        this.mFadeInStartZHandle = this.mShader.getHandle(HANDLE_FADE_IN_START_Z);
        this.mLightFeatherHandle = this.mShader.getHandle(HANDLE_LIGHT_FEATHER);
        this.mLightCenterWidthHandle = this.mShader.getHandle(HANDLE_LIGHT_CENTER_WIDTH);
        this.mLightMaxRatioHandle = this.mShader.getHandle(HANDLE_LIGHT_MAX_RATIO);
        this.mOverBrightnessZHandle = this.mShader.getHandle(HANDLE_OVER_BRIGHTNESS_Z);
        this.mOverBrightnessAlphaHandle = this.mShader.getHandle(HANDLE_OVER_BRIGHTNESS_ALPHA);
    }

    public void setFadeInZ(float f) {
        this.mFadeInZ = f;
    }

    public float getFadeInStartZ() {
        return this.mFadeInStartZ;
    }

    public float getFadeInEndZ() {
        return this.mFadeInEndZ - Constants.FADE_IN_FEATHER;
    }

    public void setOverBrightnessZ(float f) {
        this.mOverBrightnessZ = f;
    }

    public void setOverBrightnessAlpha(float f) {
        this.mOverBrightnessAlpha = f;
    }

    @Override
    public void sendParameters() {
        GLES20.glUniform1f(this.mFadeInFeatherHandle, Constants.FADE_IN_FEATHER);
        GLES20.glUniform1f(this.mFadeInZHandle, this.mFadeInZ);
        GLES20.glUniform1f(this.mFadeInStartZHandle, this.mFadeInStartZ);
        GLES20.glUniform1f(this.mLightFeatherHandle, Constants.LIGHT_FEATHER);
        GLES20.glUniform1f(this.mLightCenterWidthHandle, Constants.LIGHT_CENTER_WIDTH);
        GLES20.glUniform1f(this.mLightMaxRatioHandle, Constants.LIGHT_MAX_RATIO);
        GLES20.glUniform1f(this.mOverBrightnessZHandle, this.mOverBrightnessZ);
        GLES20.glUniform1f(this.mOverBrightnessAlphaHandle, this.mOverBrightnessAlpha);
    }
}
