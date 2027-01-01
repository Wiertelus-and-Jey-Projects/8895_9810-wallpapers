package org.wiertelusjey.wallpapers.s9.fractal;

import org.wiertelusjey.wallpapers.DarkPass;
import android.content.Context;
import android.graphics.Rect;

import android.util.Log;
import org.wiertelusjey.wallpapers.R;
import org.wiertelusjey.wallpapers.s9.fractal.shape.DotShape;
import org.wiertelusjey.wallpapers.s9.fractal.shape.LineShape;
import org.wiertelusjey.wallpapers.s9.fractal.shape.Shape;
import org.wiertelusjey.wallpapers.s9.fractal.shape.ShapeData;
import org.wiertelusjey.wallpapers.s9.fractal.shape.ShapeDataGenerator;
import org.wiertelusjey.wallpapers.s9.fractal.shape.TriangleShape;
import org.wiertelusjey.wallpapers.s9.wbgl.WbglUtils;
import org.wiertelusjey.wallpapers.s9.wbgl.WbglWorld;
import org.wiertelusjey.wallpapers.s9.wbgl.WbglWorldPerspective;
import org.wiertelusjey.wallpapers.s9.wbgl.object.WbglTexture;
import org.wiertelusjey.wallpapers.s9.wbgl.object.WbglTextureContainer;
import java.util.Random;

public class ElementData {
    public static final float DEFAULT_ROTATION_Y = 35.0f;
    private static final float GROUP_ALPHA_CYCLE = 15.707964f;
    private static final float GROUP_ALPHA_SIN_SHIFT = 1.5707964f;
    public static final float MAX_RANDOM_ROTATION = 5.0f;
    public float alphaAodBgObjects;
    public float alphaAodFgObjects;
    public float alphaGroup1;
    public float alphaGroup2;
    public float alphaGroup3;
    public float alphaGroup4;
    public float alphaGroup5;
    public float alphaHomeBg;
    public float alphaHomeDot;
    public float alphaHomeLine;
    public float alphaLockBg;
    public float alphaLockDot;
    public float alphaLockFaces;
    public float alphaLockLine;
    public float animateStep;
    private DotShape mAodBackgroundDot;
    private ShapeData mAodBgParticleShapeData;
    private DotShape mAodForegroundDot;
    private LineShape mAodLine;
    private Context mContext;
    private Object mDrawLock;
    private int[][] mGroupData;
    private int mHeight;
    private WbglTexture mHomeBg;
    private WbglTextureContainer mHomeBgContainer;
    private int mHomeBgResId;
    private DotShape mHomeDot;
    private LineShape mHomeLine;
    private boolean mIsLoadingData;
    private WbglTexture mLockBg;
    private WbglTextureContainer mLockBgContainer;
    private int mLockBgResId;
    private DotShape mLockDot;
    private TriangleShape mLockFaces;
    private LineShape mLockLine;
    private ShapeData mShapeData;
    private int mShapeDataResId;
    private int mWidth;
    private WbglWorld mWorld;
    public float overBrightnessDot;
    public float overBrightnessLine;
    public float rotateX;
    public volatile int aodStep; // Added: seconds on the always-on display
    public float rotateY;
    public float scale;
    public static final float[] SCALE = {0.7f, 1.0f, 1.1f, 1.5f};
    public static final float[] OVER_BRIGHTNESS_DOT = {0.4f, 0.2f, 0.2f, 0.2f};
    public static final float DEFAULT_ROTATION_X = 0.0f;
    public static final float[] OVER_BRIGHTNESS_LINE = {DEFAULT_ROTATION_X, 0.2f, 0.2f, DEFAULT_ROTATION_X};

    public void resetGroup() {
    }

    public void setScale(float f) {
        this.scale = f;
    }

    public void setRotateX(float f) {
        this.rotateX = f;
    }

    public void setRotateY(float f) {
        this.rotateY = f;
    }

    public void setAnimateStep(float f) {
        this.animateStep = f;
    }

    public void setOverBrightnessDot(float f) {
        this.overBrightnessDot = f;
    }

    public void setOverBrightnessLine(float f) {
        this.overBrightnessLine = f;
    }

    public void setAlphaAodFgObjects(float f) {
        this.alphaAodFgObjects = f;
    }

    public void setAlphaAodBgObjects(float f) {
        this.alphaAodBgObjects = f;
    }

    public void setAlphaLockBg(float f) {
        this.alphaLockBg = f;
    }

    public void setAlphaLockFaces(float f) {
        this.alphaLockFaces = f;
    }

    public void setAlphaLockDot(float f) {
        this.alphaLockDot = f;
    }

    public void setAlphaLockLine(float f) {
        this.alphaLockLine = f;
    }

    public void setAlphaHomeBg(float f) {
        this.alphaHomeBg = f;
    }

    public void setAlphaHomeDot(float f) {
        this.alphaHomeDot = f;
    }

    public void setAlphaHomeLine(float f) {
        this.alphaHomeLine = f;
    }

    public void setAlphaGroup1(float f) {
        float[] fArr = this.mAodBgParticleShapeData.groupAlpha;
        this.mShapeData.groupAlpha[0] = f;
        fArr[0] = f;
        this.alphaGroup1 = f;
    }

    public void setAlphaGroup2(float f) {
        float[] fArr = this.mAodBgParticleShapeData.groupAlpha;
        this.mShapeData.groupAlpha[1] = f;
        fArr[1] = f;
        this.alphaGroup2 = f;
    }

    public void setAlphaGroup3(float f) {
        float[] fArr = this.mAodBgParticleShapeData.groupAlpha;
        this.mShapeData.groupAlpha[2] = f;
        fArr[2] = f;
        this.alphaGroup3 = f;
    }

    public void setAlphaGroup4(float f) {
        float[] fArr = this.mAodBgParticleShapeData.groupAlpha;
        this.mShapeData.groupAlpha[3] = f;
        fArr[3] = f;
        this.alphaGroup4 = f;
    }

    public void setAlphaGroup5(float f) {
        float[] fArr = this.mAodBgParticleShapeData.groupAlpha;
        this.mShapeData.groupAlpha[4] = f;
        fArr[4] = f;
        this.alphaGroup5 = f;
    }

    public ElementData(Context context, int i, int i2, int i3, int[][] iArr) {
        this(context, i, i2, i3, iArr, -1, -1);
    }

    public ElementData(Context context, int i, int i2, int i3, int[][] iArr, int i4, int i5) {
        this.mDrawLock = new Object();
        this.mIsLoadingData = false;
        this.mLockBgResId = -1;
        this.mHomeBgResId = -1;
        this.mWorld = null;
        this.scale = 1.0f;
        this.rotateX = DEFAULT_ROTATION_X;
        this.rotateY = 35.0f;
        this.animateStep = DEFAULT_ROTATION_X;
        this.overBrightnessDot = DEFAULT_ROTATION_X;
        this.overBrightnessLine = DEFAULT_ROTATION_X;
        this.alphaAodFgObjects = DEFAULT_ROTATION_X;
        this.alphaAodBgObjects = DEFAULT_ROTATION_X;
        this.alphaLockBg = DEFAULT_ROTATION_X;
        this.alphaLockFaces = DEFAULT_ROTATION_X;
        this.alphaLockDot = DEFAULT_ROTATION_X;
        this.alphaLockLine = DEFAULT_ROTATION_X;
        this.alphaHomeBg = DEFAULT_ROTATION_X;
        this.alphaHomeDot = DEFAULT_ROTATION_X;
        this.alphaHomeLine = DEFAULT_ROTATION_X;
        this.alphaGroup1 = DEFAULT_ROTATION_X;
        this.alphaGroup2 = DEFAULT_ROTATION_X;
        this.alphaGroup3 = DEFAULT_ROTATION_X;
        this.alphaGroup4 = DEFAULT_ROTATION_X;
        this.alphaGroup5 = DEFAULT_ROTATION_X;
        this.mContext = context;
        this.mWidth = i;
        this.mHeight = i2;
        this.mShapeDataResId = i3;
        this.mGroupData = iArr;
        this.mLockBgResId = i4;
        this.mHomeBgResId = i5;
        int i6 = this.mWidth;
        int i7 = this.mHeight;
        this.mWorld = new WbglWorldPerspective(i6, i7);
        createShapeData();
        initElements(i6 * 0.5f, i7 * 0.5f);
        resetGroup();
        resetProperties();
    }

    private void initElements(float f, float f2) {
        Rect rect = new Rect((int) (-f), (int) f2, (int) f, (int) (-f2));
        Rect rect2 = new Rect(0, 0, this.mWidth, this.mHeight);
        float f3 = this.mWorld.getCoordinates()[4];
        this.mAodLine = new LineShape(this.mContext, rect, this.mShapeData);
        this.mAodForegroundDot = new DotShape(this.mContext, rect, f3, this.mShapeData, getDotRatio());
        this.mAodBackgroundDot = new DotShape(this.mContext, rect, f3, this.mAodBgParticleShapeData, getDotRatio());
        this.mLockFaces = new TriangleShape(this.mContext, rect, this.mShapeData);
        this.mLockDot = new DotShape(this.mContext, rect, f3, this.mShapeData, getDotRatio());
        this.mLockLine = new LineShape(this.mContext, rect, this.mShapeData, 1);
        int i = this.mLockBgResId;
        if (i >= 0) {
            this.mLockBg = new WbglTexture(rect2, rect2, "Orig", WbglUtils.loadBitmap(this.mContext, i));
            this.mLockBgContainer = new WbglTextureContainer(this.mContext, rect, R.raw.single_texture_vert_shader, R.raw.single_texture_frag_shader);
            this.mLockBgContainer.addTexture(this.mLockBg);
        }
        this.mHomeDot = new DotShape(this.mContext, rect, f3, this.mShapeData, getDotRatio());
        this.mHomeLine = new LineShape(this.mContext, rect, this.mShapeData, 1);
        int i2 = this.mHomeBgResId;
        if (i2 >= 0) {
            this.mHomeBg = new WbglTexture(rect2, rect2, "Orig", WbglUtils.loadBitmap(this.mContext, i2));
            this.mHomeBgContainer = new WbglTextureContainer(this.mContext, rect, R.raw.single_texture_vert_shader, R.raw.single_texture_frag_shader);
            this.mHomeBgContainer.addTexture(this.mHomeBg);
        }
    }

    public void createShapeData() {
        this.mShapeData = ShapeDataGenerator.parseData(this.mContext, this.mShapeDataResId, this.mGroupData, getShapeSizeRatio());
        this.mAodBgParticleShapeData = ShapeDataGenerator.generateVertexData(this.mShapeData, 100, this.mWidth, this.mHeight, Math.abs(this.mWorld.getCoordinates()[4]));
    }

    public void resetShapeData() {
        synchronized (this.mDrawLock) {
            this.mIsLoadingData = true;
            createShapeData();
            this.mAodLine.updateShapeData(this.mShapeData);
            this.mAodForegroundDot.updateShapeData(this.mShapeData);
            this.mAodBackgroundDot.updateShapeData(this.mAodBgParticleShapeData);
            this.mLockFaces.updateShapeData(this.mShapeData);
            this.mLockDot.updateShapeData(this.mShapeData);
            this.mLockLine.updateShapeData(this.mShapeData);
            this.mHomeDot.updateShapeData(this.mShapeData);
            this.mHomeLine.updateShapeData(this.mShapeData);
            this.mAodLine.updateShapeData(this.mShapeData);
            resetGroup();
            this.mIsLoadingData = false;
        }
    }

    public void wakeAod() {
        resetRotation();
    }

    public void resetRotation() {
        Random random = new Random(System.nanoTime());
        float fNextFloat = random.nextFloat() * 5.0f;
        if (random.nextBoolean()) {
            fNextFloat *= -1.0f;
        }
        this.rotateX = fNextFloat + DEFAULT_ROTATION_X;
        float fNextFloat2 = random.nextFloat() * 5.0f;
        if (random.nextBoolean()) {
            fNextFloat2 *= -1.0f;
        }
        this.rotateY = fNextFloat2 + 35.0f;
    }

    public float getDotRatio() {
        return getShapeSizeRatio() * 3.0f;
    }

    private float getShapeSizeRatio() {
        float f = 0.64f / (1080.0f / this.mWidth);
        if (f > DEFAULT_ROTATION_X) {
            return f;
        }
        return 0.64f;
    }

    public void updateScreenSize(int i, int i2) {
        this.mWidth = i;
        this.mHeight = i2;
        float f = i * 0.5f;
        float f2 = i2 * 0.5f;
        this.mWorld = new WbglWorldPerspective(i, i2);
        resetShapeData();
        Rect rect = new Rect((int) (-f), (int) f2, (int) f, (int) (-f2));
        Rect rect2 = new Rect(0, 0, i, i2);
        float f3 = this.mWorld.getCoordinates()[4];
        float dotRatio = getDotRatio();
        this.mAodLine.setShapeSize(rect);
        this.mAodForegroundDot.setShapeSize(rect);
        this.mAodForegroundDot.setNear(f3);
        this.mAodForegroundDot.setDotSizeRatio(dotRatio);
        this.mAodBackgroundDot.setShapeSize(rect);
        this.mAodBackgroundDot.setNear(f3);
        this.mAodBackgroundDot.setDotSizeRatio(dotRatio);
        this.mLockFaces.setShapeSize(rect);
        this.mLockLine.setShapeSize(rect);
        this.mLockDot.setShapeSize(rect);
        this.mLockDot.setNear(f3);
        this.mLockDot.setDotSizeRatio(dotRatio);
        WbglTextureContainer wbglTextureContainer = this.mLockBgContainer;
        if (wbglTextureContainer != null) {
            wbglTextureContainer.updateBoundary(rect);
        }
        WbglTexture wbglTexture = this.mLockBg;
        if (wbglTexture != null) {
            wbglTexture.updateBoundary(rect2, rect2);
        }
        this.mHomeLine.setShapeSize(rect);
        this.mHomeDot.setShapeSize(rect);
        this.mHomeDot.setNear(f3);
        this.mHomeDot.setDotSizeRatio(dotRatio);
        WbglTextureContainer wbglTextureContainer2 = this.mHomeBgContainer;
        if (wbglTextureContainer2 != null) {
            wbglTextureContainer2.updateBoundary(rect);
        }
        WbglTexture wbglTexture2 = this.mHomeBg;
        if (wbglTexture2 != null) {
            wbglTexture2.updateBoundary(rect2, rect2);
        }
    }

    public void drawElements() {
        this.mWorld.setIdentity();
        if (!DarkPass.black) { // Added: black edition, only the parts on it
            drawBackgroundObject(this.mLockBgContainer, this.alphaLockBg);
            drawBackgroundObject(this.mHomeBgContainer, this.alphaHomeBg);
        }
        if (this.mIsLoadingData) {
        }
        synchronized (this.mDrawLock) {
            this.mWorld.setIdentity();
            float step = this.aodStep;
            this.mWorld.translate((float) Math.sin(step * 0.01) * 8.0f, (float) Math.sin(step * 0.008) * 8.0f, 0.0f);
            this.mWorld.scale(this.scale, this.scale, this.scale);
            this.mWorld.rotate(this.rotateX + (float) Math.sin(step * 0.015) * 4.0f, 1.0f, DEFAULT_ROTATION_X, DEFAULT_ROTATION_X);
            this.mWorld.rotate(this.rotateY + (float) Math.sin(step * 0.01) * 5.0f, DEFAULT_ROTATION_X, 1.0f, DEFAULT_ROTATION_X);
            drawShape(this.mAodBackgroundDot, this.alphaAodFgObjects, this.overBrightnessDot);
            drawShape(this.mAodForegroundDot, this.alphaAodFgObjects, this.overBrightnessDot);
            drawShape(this.mAodLine, this.alphaAodBgObjects, this.overBrightnessLine);
            drawShape(this.mLockFaces, this.alphaLockFaces);
            drawShape(this.mLockDot, this.alphaLockDot, this.overBrightnessDot);
            drawShape(this.mLockLine, this.alphaLockLine, this.overBrightnessLine);
            drawShape(this.mHomeDot, this.alphaHomeDot, this.overBrightnessDot);
            drawShape(this.mHomeLine, this.alphaHomeLine, this.overBrightnessLine);
        }
    }

    private void drawBackgroundObject(WbglTextureContainer wbglTextureContainer, float f) {
        if (wbglTextureContainer == null || f == DEFAULT_ROTATION_X) {
            return;
        }
        wbglTextureContainer.setGlobalAlpha(f);
        wbglTextureContainer.drawElements(this.mWorld);
    }

    private void drawShape(Shape shape, float f) {
        drawShape(shape, f, DEFAULT_ROTATION_X);
    }

    private void drawShape(Shape shape, float f, float f2) {
        if (shape == null || f == DEFAULT_ROTATION_X) {
            return;
        }
        shape.setGlobalAlpha(f);
        shape.setOverBrightness(f2);
        shape.drawElements(this.mWorld);
    }

    public void resetProperties() {
        this.scale = SCALE[0];
        resetRotation();
        this.animateStep = DEFAULT_ROTATION_X;
        this.overBrightnessDot = OVER_BRIGHTNESS_DOT[0];
        this.overBrightnessLine = OVER_BRIGHTNESS_LINE[0];
        this.alphaAodFgObjects = 1.0f;
        this.alphaAodBgObjects = DEFAULT_ROTATION_X;
        this.alphaLockBg = DEFAULT_ROTATION_X;
        this.alphaLockFaces = DEFAULT_ROTATION_X;
        this.alphaLockDot = DEFAULT_ROTATION_X;
        this.alphaLockLine = DEFAULT_ROTATION_X;
        this.alphaHomeBg = DEFAULT_ROTATION_X;
        this.alphaHomeDot = DEFAULT_ROTATION_X;
        this.alphaHomeLine = DEFAULT_ROTATION_X;
        setGroupAlpha(DEFAULT_ROTATION_X);
    }

    public void setGroupAlpha(float f) {
        this.alphaGroup1 = f;
        this.alphaGroup2 = f;
        this.alphaGroup3 = f;
        this.alphaGroup4 = f;
        this.alphaGroup5 = f;
        this.mShapeData.setGroupAlpha(f);
    }

    public void clear() {
        this.mAodLine.clear();
        this.mAodForegroundDot.clear();
        WbglTextureContainer wbglTextureContainer = this.mLockBgContainer;
        if (wbglTextureContainer != null) {
            wbglTextureContainer.clear();
        }
        this.mLockFaces.clear();
        this.mLockDot.clear();
        this.mLockLine.clear();
        WbglTextureContainer wbglTextureContainer2 = this.mHomeBgContainer;
        if (wbglTextureContainer2 != null) {
            wbglTextureContainer2.clear();
        }
        this.mHomeDot.clear();
        this.mHomeLine.clear();
    }
}
