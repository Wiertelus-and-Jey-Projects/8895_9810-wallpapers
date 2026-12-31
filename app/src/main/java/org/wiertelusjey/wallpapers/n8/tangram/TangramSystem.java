package org.wiertelusjey.wallpapers.n8.tangram;

import android.content.Context;
import android.view.animation.PathInterpolator;
import android.text.TextUtils;
import android.util.Log;
import org.wiertelusjey.wallpapers.n8.anim.GLCalculateHelper;
import org.wiertelusjey.wallpapers.n8.anim.GLCalculateUpdateListener;
import org.wiertelusjey.wallpapers.n8.anim.GLValueAnimator;
import org.wiertelusjey.wallpapers.n8.GalaxyRenderLifeCycleListener;
import org.wiertelusjey.wallpapers.n8.GalaxyRenderer;
import org.wiertelusjey.wallpapers.n8.common.Constants;
import org.wiertelusjey.wallpapers.n8.util.DPUtil;
import org.wiertelusjey.wallpapers.sine.SineOut90;
import java.util.ArrayList;

public abstract class TangramSystem implements GalaxyRenderLifeCycleListener {
    public static boolean ONE_DIRECTION_TILT = false;
    GLCalculateHelper calculateHelper;
    Context context;
    protected GLValueAnimator hideAnimator;
    GalaxyRenderer renderer;
    float screenHeight;
    float screenWidth;
    protected GLValueAnimator showAnimator;
    protected float overallAlpha = 1.0f;
    protected float overallScale = 1.0f;
    protected float showingProgress = 0.0f;
    protected float hideingProgress = 0.0f;
    protected boolean isLeft = false;
    protected float targetGyroValue = 0.0f;
    protected ArrayList tangramList = new ArrayList();
    ArrayList objectList = new ArrayList();
    boolean ignoreGyro = false;
    protected TangramMapData tangramMapData = getTextureMapData();
    protected float[][] vertexData = this.tangramMapData.VERTEX_DATA;

    public TangramSystem(Context context, GalaxyRenderer galaxyRenderer, int i, int i2) {
        int i3;
        char c;
        TangramMapJsonModel tangramMapJsonModel;
        TangramObjectInterface tangramSingleDrawLayer;
        TangramMapJsonModel tangramMapJsonModel2;
        TangramObjectMergedLayer tangramObjectMergedLayer;
        TangramMapJsonModel tangramMapJsonModel3;
        TangramObjectMergedLayer tangramObjectMergedLayer2;
        TangramMapJsonModel tangramMapJsonModel4;
        TangramObjectMergedLayer tangramObjectMergedLayer3;
        Context context2 = context;
        char c2 = 0;
        this.context = context2;
        GalaxyRenderer galaxyRenderer2 = galaxyRenderer;
        this.renderer = galaxyRenderer2;
        this.calculateHelper = galaxyRenderer.getAnimatorManager().createCalculateHelper();
        this.calculateHelper.addUpdateListener(new GLCalculateUpdateListener() {
            public void onFinishUpdateValue(float f) {
            }

            @Override
            public void onUpdateCurrentValue(float f) {
                TangramSystem.this.doFrame();
            }
        });
        this.screenWidth = 1440.0f;
        this.screenHeight = 2960.0f;
        TangramMapJsonModel tangramMapJsonModelLoadData = galaxyRenderer.getMapDataManager().loadData(i2);
        int i4 = 0;
        while (true) {
            int i5 = i4;
            if (i5 >= this.tangramMapData.layerName.length) {
                return;
            }
            if (TextUtils.isEmpty(this.tangramMapData.mapMaskFileName[i5])) {
                i3 = i5;
                TangramMapJsonModel tangramMapJsonModel5 = tangramMapJsonModelLoadData;
                c = c2;
                TangramMapModel frame = galaxyRenderer.getMapDataManager().getFrame(this.tangramMapData.mapLayerFileName[i3]);
                tangramMapJsonModel = tangramMapJsonModel5;
                TangramObjectMergedLayer tangramObjectMergedLayer4 = new TangramObjectMergedLayer(context, galaxyRenderer, i, this.tangramMapData.layerSize[i3][c], this.tangramMapData.layerSize[i3][1], 1440.0f, 1440.0f, frame.rotated, frame.frame.w, frame.frame.h, frame.frame.x, frame.frame.y, tangramMapJsonModel5.meta.size.w, tangramMapJsonModel5.meta.size.h);
                this.objectList.add(tangramObjectMergedLayer4);
                tangramSingleDrawLayer = tangramObjectMergedLayer4;
            } else {
                TangramMapModel frame2 = galaxyRenderer.getMapDataManager().getFrame(this.tangramMapData.mapLayerFileName[i5]);
                TangramMapModel frame3 = galaxyRenderer.getMapDataManager().getFrame(this.tangramMapData.mapMaskFileName[i5]);
                i3 = i5;
                c = 0;
                tangramSingleDrawLayer = new TangramSingleDrawLayer(context2, galaxyRenderer2, i, this.tangramMapData.layerSize[i5][c2], this.tangramMapData.layerSize[i5][1], 1440.0f, 1440.0f, frame2.rotated, frame2.frame.w, frame2.frame.h, frame2.frame.x, frame2.frame.y, this.tangramMapData.maskSize[i5][c2], this.tangramMapData.maskSize[i5][1], 1440.0f, 1440.0f, frame3.rotated, frame3.frame.w, frame3.frame.h, frame3.frame.x, frame3.frame.y, tangramMapJsonModelLoadData.meta.size.w, tangramMapJsonModelLoadData.meta.size.h, this.tangramMapData.maskMoveDistance[i5][0], this.tangramMapData.maskMoveDistance[i5][1]);
                this.objectList.add(tangramSingleDrawLayer);
                tangramMapJsonModel = tangramMapJsonModelLoadData;
            }
            if (this.tangramMapData.bottomLayerImage[i3]) {
                TangramMapModel frame4 = galaxyRenderer.getMapDataManager().getFrame(this.tangramMapData.mapLayerFileName[i3]);
                TangramMapJsonModel tangramMapJsonModel6 = tangramMapJsonModel;
                tangramMapJsonModel2 = tangramMapJsonModel6;
                TangramObjectMergedLayer tangramObjectMergedLayer5 = new TangramObjectMergedLayer(context, galaxyRenderer, i, this.tangramMapData.layerSize[i3][c], this.tangramMapData.layerSize[i3][1], 1440.0f, 1440.0f, frame4.rotated, frame4.frame.w, frame4.frame.h, frame4.frame.x, frame4.frame.y, tangramMapJsonModel6.meta.size.w, tangramMapJsonModel6.meta.size.h);
                this.objectList.add(tangramObjectMergedLayer5);
                tangramObjectMergedLayer = tangramObjectMergedLayer5;
            } else {
                tangramMapJsonModel2 = tangramMapJsonModel;
                tangramObjectMergedLayer = null;
            }
            if (TextUtils.isEmpty(this.tangramMapData.mapLeftFileName[i3])) {
                tangramMapJsonModel3 = tangramMapJsonModel2;
                tangramObjectMergedLayer2 = null;
            } else {
                TangramMapModel frame5 = galaxyRenderer.getMapDataManager().getFrame(this.tangramMapData.mapLeftFileName[i3]);
                TangramMapJsonModel tangramMapJsonModel7 = tangramMapJsonModel2;
                tangramMapJsonModel3 = tangramMapJsonModel7;
                TangramObjectMergedLayer tangramObjectMergedLayer6 = new TangramObjectMergedLayer(context, galaxyRenderer, i, this.tangramMapData.layerSize[i3][c], this.tangramMapData.layerSize[i3][1], 1440.0f, 1440.0f, frame5.rotated, frame5.frame.w, frame5.frame.h, frame5.frame.x, frame5.frame.y, tangramMapJsonModel7.meta.size.w, tangramMapJsonModel7.meta.size.h);
                this.objectList.add(tangramObjectMergedLayer6);
                tangramObjectMergedLayer2 = tangramObjectMergedLayer6;
            }
            if (TextUtils.isEmpty(this.tangramMapData.mapRightFileName[i3])) {
                tangramMapJsonModel4 = tangramMapJsonModel3;
                tangramObjectMergedLayer3 = null;
            } else {
                TangramMapModel frame6 = galaxyRenderer.getMapDataManager().getFrame(this.tangramMapData.mapRightFileName[i3]);
                TangramMapJsonModel tangramMapJsonModel8 = tangramMapJsonModel3;
                tangramMapJsonModel4 = tangramMapJsonModel8;
                tangramObjectMergedLayer3 = new TangramObjectMergedLayer(context, galaxyRenderer, i, this.tangramMapData.layerSize[i3][c], this.tangramMapData.layerSize[i3][1], 1440.0f, 1440.0f, frame6.rotated, frame6.frame.w, frame6.frame.h, frame6.frame.x, frame6.frame.y, tangramMapJsonModel8.meta.size.w, tangramMapJsonModel8.meta.size.h);
                this.objectList.add(tangramObjectMergedLayer3);
            }
            this.tangramList.add(new Tangram(this.tangramMapData.layerName[i3], this.tangramMapData.bottomLayerImage[i3], this.tangramMapData.layerFixAlpha[i3], DPUtil.absolutToRelativeX(this.tangramMapData.layerPosition[i3][c], 1440.0f, 2960.0f), -DPUtil.absolutToRelativeY(this.tangramMapData.layerPosition[i3][1], 1440.0f, 2960.0f), DPUtil.dpToPx(context, this.tangramMapData.initTranslation[i3][c]) / 1440.0f, DPUtil.dpToPx(context, this.tangramMapData.initTranslation[i3][1]) / 1440.0f, DPUtil.dpToPx(context, this.tangramMapData.endTranslation[i3][1]) / 1440.0f, DPUtil.dpToPx(context, this.tangramMapData.endTranslation[i3][1]) / 1440.0f, tangramSingleDrawLayer, null, tangramObjectMergedLayer, tangramObjectMergedLayer2, tangramObjectMergedLayer3));
            i4 = i3 + 1;
            galaxyRenderer2 = galaxyRenderer;
            context2 = context;
            c2 = c;
            tangramMapJsonModelLoadData = tangramMapJsonModel4;
        }
    }

    private void resetHiding() {
        setHidingProgress(0.0f);
    }

    private void resetShowing() {
        for (int i = 0; i < this.tangramList.size(); i++) {
            ((Tangram) this.tangramList.get(i)).showingProgress = 0.0f;
        }
    }
    public void setHidingProgress(float f) {
        for (int i = 0; i < this.tangramList.size(); i++) {
            ((Tangram) this.tangramList.get(i)).hideingProgress = f;
        }
    }

    public void checkFinishTiltEasing(Tangram tangram, Tangram tangram2) {
        if (Math.abs(tangram.gyroValue - tangram2.gyroValue) < 0.001f) {
            this.calculateHelper.pause();
            this.renderer.getAnimatorManager().stopIfNoNeedUpdate();
        }
    }

    protected boolean checkIsDoneShowing() {
        for (int i = 0; i < this.tangramList.size(); i++) {
            if (((Tangram) this.tangramList.get(i)).showingProgress != 1.0f) {
                return false;
            }
        }
        return true;
    }

    public void createProgram() {
        this.renderer.getResourceManager().reset();
        for (int i = 0; i < this.objectList.size(); i++) {
            ((TangramObjectInterface) this.objectList.get(i)).createProgram();
        }
    }

    protected void doFrame() {
        if (checkIsDoneShowing()) {
            tiltProcess(this.isLeft);
        } else {
            showingProcess();
        }
    }

    public void draw(float[] fArr) {
        if (this.showingProgress == 0.0f || this.hideingProgress == 1.0f) {
            return;
        }
        for (int size = this.tangramList.size() - 1; size >= 0; size--) {
            ((Tangram) this.tangramList.get(size)).draw(fArr, 1.0f);
        }
    }

    protected Tangram findLayerByName(String str) {
        for (int i = 0; i < this.tangramList.size(); i++) {
            Tangram tangram = (Tangram) this.tangramList.get(i);
            if (str.equals(tangram.name)) {
                return tangram;
            }
        }
        return null;
    }

    public float getLinearTargetPosition(float f, float f2, float f3) {
        return f2 + ((f - f2) * f3);
    }

    protected abstract TangramMapData getTextureMapData();

    public void hide(boolean z) {
        if (this.showAnimator != null) {
            this.showAnimator.end();
        }
        if (this.hideAnimator != null) {
            this.hideAnimator.end();
        }
        this.ignoreGyro = true;
        this.calculateHelper.pause();
        if (z) {
            this.hideAnimator = this.renderer.getAnimatorManager().createValueAnimator(this.hideingProgress, 1.0f).setDuration(750L).setInterpolator(new PathInterpolator(0.2f, 0.0f, 0.5f, 1.0f)).addUpdateListener(new GLValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(GLValueAnimator gLValueAnimator) {
                    float currentValue = gLValueAnimator.getCurrentValue();
                    TangramSystem.this.hideingProgress = currentValue;
                    TangramSystem.this.overallAlpha = 1.0f - (1.2f * currentValue);
                    if (TangramSystem.this.overallAlpha < 0.0f) {
                        TangramSystem.this.overallAlpha = 0.0f;
                    }
                    TangramSystem.this.overallScale = 2.0f - (1.0f - currentValue);
                    TangramSystem.this.setHidingProgress(TangramSystem.this.hideingProgress);
                }
            });
            this.hideAnimator.start();
        } else {
            this.overallAlpha = 0.0f;
            this.overallScale = 1.0f;
            setHidingProgress(1.0f);
        }
    }

    @Override
    public void onSurfaceChanged(int i, int i2) {
        this.screenWidth = i;
        this.screenHeight = i2;
        for (int size = this.tangramList.size() - 1; size >= 0; size--) {
            ((Tangram) this.tangramList.get(size)).changeViewPort(this.screenWidth, this.screenHeight);
        }
    }

    @Override
    public void onSurfaceCreated() {
        createProgram();
    }

    public void setGyroMovement(float f) {
        if (this.tangramList == null || this.tangramList.size() <= 0 || !checkIsDoneShowing() || this.ignoreGyro) {
            return;
        }
        this.targetGyroValue = f;
        this.isLeft = f < 0.0f;
        this.calculateHelper.start();
    }

    public void show() {
        this.hideingProgress = 0.0f;
        this.showingProgress = 0.0f;
        this.overallScale = 1.0f;
        this.overallAlpha = 1.0f;
        this.targetGyroValue = 0.0f;
        if (this.showAnimator != null) {
            this.showAnimator.end();
        }
        if (this.hideAnimator != null) {
            this.hideAnimator.end();
        }
        resetHiding();
        resetShowing();
        this.showAnimator = this.renderer.getAnimatorManager().createValueAnimator(this.showingProgress, 1.0f).setDuration(1033L).setInterpolator(new SineOut90()).addUpdateListener(new GLValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(GLValueAnimator gLValueAnimator) {
                float currentValue = gLValueAnimator.getCurrentValue();
                TangramSystem.this.hideingProgress = 0.0f;
                TangramSystem.this.showingProgress = currentValue;
            }
        });
        this.ignoreGyro = false;
        this.calculateHelper.start();
        this.showAnimator.start();
    }

    protected abstract void showingProcess();

    protected abstract void tiltProcess(boolean z);
}
