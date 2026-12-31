package org.wiertelusjey.wallpapers.n9.fractal;

import org.wiertelusjey.wallpapers.DarkPass;
import android.content.Context;
import android.graphics.Rect;
import android.opengl.GLES20;
import android.util.Log;
import org.wiertelusjey.wallpapers.R;
import org.wiertelusjey.wallpapers.n9.DeviceColorBasedData;
import org.wiertelusjey.wallpapers.n9.fractal.shape.FadeoutTextureContainer;
import org.wiertelusjey.wallpapers.n9.fractal.shape.LineShape;
import org.wiertelusjey.wallpapers.n9.fractal.shape.ShapeData;
import org.wiertelusjey.wallpapers.n9.fractal.shape.ShapeDataGenerator;
import org.wiertelusjey.wallpapers.n9.wbgl.WbglConstants;
import org.wiertelusjey.wallpapers.n9.wbgl.WbglShader;
import org.wiertelusjey.wallpapers.n9.wbgl.WbglUtils;
import org.wiertelusjey.wallpapers.n9.wbgl.WbglWorld;
import org.wiertelusjey.wallpapers.n9.wbgl.WbglWorldOrthographic;
import org.wiertelusjey.wallpapers.n9.wbgl.WbglWorldPerspective;
import org.wiertelusjey.wallpapers.n9.wbgl.object.WbglLight;
import org.wiertelusjey.wallpapers.n9.wbgl.object.WbglObject;
import org.wiertelusjey.wallpapers.n9.wbgl.object.WbglRectTexture;
import org.wiertelusjey.wallpapers.n9.wbgl.object.WbglRectTextureContainer;
import org.wiertelusjey.wallpapers.n9.wbgl.object.WbglTexture;
import org.wiertelusjey.wallpapers.n9.wbgl.object.WbglTextureContainer;

public class ElementData {
    private static final float MODELING_DEVICE_HEIGHT = 2960.0f;
    public float homeShapeAlpha;
    public float lockOverBrightnessAlpha;
    public float lockOverBrightnessZ;
    public float lockRotateY;
    public float lockRotateZ;
    public float lockShapeAlpha;
    public float lockShapeFadeInZ;
    public float lockShapeScale;
    public volatile int aodStep; // Added: seconds on the always-on display
    private float[] mAodAlphas;
    private LineShape[] mAodShapes;
    private float mBaseScale;
    private WbglShader mCommonAodShader;
    private Context mContext;
    private DeviceColorBasedData mDeviceData;
    private int mHeight;
    private WbglTextureContainer mHomeBgContainer;
    private FadeoutTextureContainer mLockShape;
    private float mOverBrightnessZStep;
    private int mWidth;
    private Object mDrawLock = new Object();
    private int mOldMode = 0;
    private int mCurMode = 0;
    private WbglWorld mAodWorld = null;
    private WbglWorld mLockWorld = null;
    private WbglWorld mHomeWorld = null;

    private void initAodElements() {
    }

    public void resetRotation() {
    }
    public void setLockOverBrightnessZ(float f) {
        this.lockOverBrightnessZ = f;
        FadeoutTextureContainer fadeoutTextureContainer = this.mLockShape;
        if (fadeoutTextureContainer != null) {
            fadeoutTextureContainer.setOverBrightnessZ(f);
        }
    }
    public void setLockOverBrightnessAlpha(float f) {
        this.lockOverBrightnessAlpha = f;
        FadeoutTextureContainer fadeoutTextureContainer = this.mLockShape;
        if (fadeoutTextureContainer != null) {
            fadeoutTextureContainer.setOverBrightnessAlpha(f);
        }
    }
    public void setLockShapeFadeInZ(float f) {
        this.lockShapeFadeInZ = f;
        FadeoutTextureContainer fadeoutTextureContainer = this.mLockShape;
        if (fadeoutTextureContainer != null) {
            fadeoutTextureContainer.setFadeInZ(f);
        }
    }
    public void setLockShapeAlpha(float f) {
        this.lockShapeAlpha = f;
    }
    public void setLockShapeScale(float f) {
        this.lockShapeScale = f;
    }
    public void setLockRotateY(float f) {
        this.lockRotateY = f;
        FadeoutTextureContainer fadeoutTextureContainer = this.mLockShape;
        if (fadeoutTextureContainer != null) {
            fadeoutTextureContainer.setOverBrightnessZ(this.mOverBrightnessZStep * Math.abs(Constants.TILT_ANGLE + f));
        }
    }
    public void setLockRotateZ(float f) {
        this.lockRotateZ = f;
    }
    public void setHomeShapeAlpha(float f) {
        this.homeShapeAlpha = f;
    }

    public ElementData(Context context, int i, int i2, DeviceColorBasedData deviceColorBasedData) {
        this.mContext = context;
        this.mWidth = i;
        this.mHeight = i2;
        this.mDeviceData = deviceColorBasedData;
        initElements();
    }

    public void initElements() {
        synchronized (this.mDrawLock) {
            this.mBaseScale = getShapeSizeRatio();
            clear();
            initAodElements();
            initLockElements();
            initHomeElements();
            resetProperties();
        }
    }

    private void initLockElements() {
        DeviceColorBasedData deviceColorBasedData = this.mDeviceData;
        if (deviceColorBasedData == null || deviceColorBasedData.lockShapeResId < 0 || deviceColorBasedData.lockBgResId < 0) {
            return;
        }
        if (Constants.WORLD_TYPE == 0) {
            this.mLockWorld = new WbglWorldOrthographic(this.mWidth, this.mHeight);
        } else {
            this.mLockWorld = new WbglWorldPerspective(this.mWidth, this.mHeight);
        }
        ShapeData shapeData = ShapeDataGenerator.parseData(this.mContext, this.mDeviceData.lockShapeResId).get(0);
        this.mLockShape = new FadeoutTextureContainer(this.mContext, shapeData);
        this.mLockShape.addTexture(new WbglTexture("Orig", WbglUtils.loadBitmap(this.mContext, this.mDeviceData.lockBgResId), shapeData.textureCoordData, true));
        FadeoutTextureContainer fadeoutTextureContainer = this.mLockShape;
        fadeoutTextureContainer.setLight(new WbglLight(0.0f, 0.0f, fadeoutTextureContainer.getFadeInStartZ()));
        this.mOverBrightnessZStep = (this.mLockShape.getFadeInStartZ() - this.mLockShape.getFadeInEndZ()) / (Constants.TILT_ANGLE * 2.0f);
    }

    private void initHomeElements() {
        DeviceColorBasedData deviceColorBasedData = this.mDeviceData;
        if (deviceColorBasedData == null || deviceColorBasedData.homeBgResId < 0) {
            return;
        }
        this.mHomeWorld = new WbglWorldOrthographic(this.mWidth, this.mHeight);
        this.mHomeWorld.setIdentity();
        float f = this.mWidth * 0.5f;
        float f2 = this.mHeight * 0.5f;
        Rect rect = new Rect((int) (-f), (int) f2, (int) f, (int) (-f2));
        Rect rect2 = new Rect(0, 0, this.mWidth, this.mHeight);
        this.mHomeBgContainer = new WbglRectTextureContainer(this.mContext, rect, R.raw.n9_single_texture_vert_shader, R.raw.n9_single_texture_frag_shader);
        this.mHomeBgContainer.addTexture(new WbglRectTexture("Orig", rect2, rect2, WbglUtils.loadBitmap(this.mContext, this.mDeviceData.homeBgResId)));
    }

    public void changeMode(int i) {
        this.mOldMode = this.mCurMode;
        this.mCurMode = i;
    }

    public void wakeAod() {
        resetRotation();
    }

    private float getShapeSizeRatio() {
        // Changed from the original (height only): on a wide screen the square picture ended inside of it.
        float f = Math.max(this.mWidth, this.mHeight) / MODELING_DEVICE_HEIGHT;
        if (f > 0.0f) {
            return f;
        }
        return 1.0f;
    }

    public void updateScreenSize(int i, int i2) {
        this.mWidth = i;
        this.mHeight = i2;
        initElements();
    }

    public void drawElements() {
        synchronized (this.mDrawLock) {
            boolean z = false;
            if (this.mOldMode == 2 && this.mCurMode == 3) {
                z = true;
            }
            if (z) {
                GLES20.glEnable(3042);
                GLES20.glBlendFunc(770, 771);
            }
            GLES20.glEnable(2929);
            if (this.mLockWorld != null && this.mLockShape != null) {
                float f = this.mBaseScale * this.lockShapeScale;
                this.mLockWorld.setIdentity();
                float step = this.aodStep;
                // Not pixels here: 1 is half of the screen.
                this.mLockWorld.translate((float) Math.sin(step * 0.01) * 0.008f, (float) Math.sin(step * 0.008) * 0.008f, 0.0f);
                this.mLockWorld.rotate(this.lockRotateY + (float) Math.sin(step * 0.015) * 6.0f, 0.0f, 1.0f, 0.0f);
                this.mLockWorld.rotate(this.lockRotateZ, 0.0f, 0.0f, 1.0f);
                this.mLockWorld.scale(f, f, f);
                this.mLockShape.setWithBlending(z);
                drawShape(this.mLockShape, this.mLockWorld, this.lockShapeAlpha);
            }
            GLES20.glDisable(2929);
            if (this.mHomeWorld != null && this.mHomeBgContainer != null) {
                // Added: in the black edition the home picture only darkens what is below it.
                boolean black = DarkPass.black;
                if (black) {
                    GLES20.glEnable(GLES20.GL_BLEND);
                    GLES20.glBlendFunc(GLES20.GL_ZERO, GLES20.GL_ONE_MINUS_SRC_ALPHA);
                }
                this.mHomeBgContainer.setWithBlending(z || black);
                drawShape(this.mHomeBgContainer, this.mHomeWorld, this.homeShapeAlpha);
                if (black) {
                    GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
                    if (!z) GLES20.glDisable(GLES20.GL_BLEND);
                }
            }
            if (z) {
                GLES20.glDisable(3042);
            }
        }
    }

    private void drawShape(WbglObject wbglObject, WbglWorld wbglWorld, float f) {
        if (wbglObject == null || f == 0.0f) {
            return;
        }
        wbglObject.setGlobalAlpha(f);
        wbglObject.drawElements(wbglWorld);
    }

    public void resetProperties() {
        resetRotation();
        setLockShapeFadeInZ(this.mLockShape.getFadeInStartZ());
        setLockOverBrightnessZ(0.0f);
        setLockOverBrightnessAlpha(0.0f);
        this.lockShapeScale = 1.0f;
        this.lockShapeAlpha = 0.0f;
        this.lockRotateY = 0.0f;
        this.lockRotateZ = 0.0f;
        this.homeShapeAlpha = 0.0f;
    }

    public void clear() {
        LineShape[] lineShapeArr = this.mAodShapes;
        if (lineShapeArr != null) {
            for (LineShape lineShape : lineShapeArr) {
                if (lineShape != null) {
                    lineShape.clear();
                }
            }
        }
        FadeoutTextureContainer fadeoutTextureContainer = this.mLockShape;
        if (fadeoutTextureContainer != null) {
            fadeoutTextureContainer.clear();
        }
        WbglTextureContainer wbglTextureContainer = this.mHomeBgContainer;
        if (wbglTextureContainer != null) {
            wbglTextureContainer.clear();
        }
    }

    public float getFadeInStartZ() {
        FadeoutTextureContainer fadeoutTextureContainer = this.mLockShape;
        if (fadeoutTextureContainer != null) {
            return fadeoutTextureContainer.getFadeInStartZ();
        }
        return 0.0f;
    }

    public float getFadeInEndZ() {
        FadeoutTextureContainer fadeoutTextureContainer = this.mLockShape;
        if (fadeoutTextureContainer != null) {
            return fadeoutTextureContainer.getFadeInEndZ();
        }
        return 0.0f;
    }
}
