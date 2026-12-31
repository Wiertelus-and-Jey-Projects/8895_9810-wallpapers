package org.wiertelusjey.wallpapers.n8.theme.orchid;

import org.wiertelusjey.wallpapers.Tex;

import org.wiertelusjey.wallpapers.R;

import android.content.Context;
import org.wiertelusjey.wallpapers.n8.GalaxyRenderer;
import org.wiertelusjey.wallpapers.n8.tangram.Tangram;
import org.wiertelusjey.wallpapers.n8.tangram.TangramMapData;
import org.wiertelusjey.wallpapers.n8.tangram.TangramSystem;

public class TangramOrchidSystem extends TangramSystem {
    public static final float previewHeight = 2960.0f;
    public static final float previewWidth = 2960.0f;
    Tangram a;
    Tangram b;
    Tangram c;
    Tangram d;
    Tangram e;
    protected float showEasing;
    protected float tiltEasing;
    protected float tiltSubEasing;
    protected float tiltTranslation;
    private static final String[] layerName = {"a", "b", "c", "d", "e"};
    private static final String[] mapLayerFileName = {"oc_layer_a.png", "oc_layer_b.png", "oc_layer_c.png", "oc_layer_d.png", "oc_layer_e.png"};
    private static final String[] mapMaskFileName = {"oc_layer_a_mask.png", "oc_layer_b_mask.png", "oc_layer_c_mask.png", "oc_layer_d_mask.png", "oc_layer_e_mask.png"};
    private static final String[] mapLeftFileName = {"oc_layer_a_color_l.png", "", "", "oc_layer_d_color_l.png", ""};
    private static final String[] mapRightFileName = {"oc_layer_a_color_r.png", "", "", "oc_layer_d_color_r.png", ""};
    private static final float[][] maskMoveDistance = {new float[]{0.086f, 0.088f}, new float[]{0.02f, 0.02f}, new float[]{0.01f, 0.01f}, new float[]{0.02f, 0.02f}, new float[]{0.016f, 0.016f}};
    private static final boolean[] bottomLayerImage = {false, false, false, false, false};
    private static final float[] layerFixAlpha = {1.0f, 1.0f, 1.0f, 0.9f, 0.6f};
    private static final float[][] layerSize = {new float[]{1550.0f, 1550.0f}, new float[]{2175.0f, 2241.0f}, new float[]{2038.0f, 2031.0f}, new float[]{1300.0f, 1300.0f}, new float[]{1617.0f, 1274.0f}};
    private static final float[][] layerPosition = {new float[]{1602.0f, 1475.0f}, new float[]{2080.5f, 815.5f}, new float[]{583.0f, 1663.5f}, new float[]{1665.0f, 432.0f}, new float[]{1679.0f, 2611.0f}};
    private static final float[][] maskSize = {new float[]{2960.0f, 2960.0f}, new float[]{2960.0f, 2960.0f}, new float[]{2960.0f, 2960.0f}, new float[]{2960.0f, 2960.0f}, new float[]{2960.0f, 2960.0f}};
    private static final float[][] maskPosition = {new float[]{0.0f, 0.0f}, new float[]{0.0f, 0.0f}, new float[]{0.0f, 0.0f}, new float[]{0.0f, 0.0f}, new float[]{0.0f, 0.0f}};
    private static final float[][] initTranslation = {new float[]{-220.0f, 220.0f}, new float[]{-220.0f, 220.0f}, new float[]{-220.0f, 220.0f}, new float[]{-220.0f, 220.0f}, new float[]{-220.0f, 220.0f}};
    private static final float[][] endTranslation = {new float[]{125.0f, -125.0f}, new float[]{-125.0f, 125.0f}, new float[]{125.0f, -125.0f}, new float[]{-125.0f, 125.0f}, new float[]{125.0f, -125.0f}};

    public TangramOrchidSystem(Context context, GalaxyRenderer galaxyRenderer) {
        super(context, galaxyRenderer, Tex.n8_infinity_lockscreen_orchid_map, R.raw.n8_infinity_lockscreen_orchid_map_data);
        this.showEasing = 0.1f;
        this.tiltEasing = 0.1f;
        this.tiltSubEasing = 0.08f;
        this.tiltTranslation = 0.35f;
        this.a = (Tangram) this.tangramList.get(0);
        this.b = (Tangram) this.tangramList.get(1);
        this.c = (Tangram) this.tangramList.get(2);
        this.d = (Tangram) this.tangramList.get(3);
        this.e = (Tangram) this.tangramList.get(4);
    }

    @Override
    protected TangramMapData getTextureMapData() {
        TangramMapData tangramMapData = new TangramMapData();
        tangramMapData.previewHeight = 2960.0f;
        tangramMapData.previewWidth = 2960.0f;
        tangramMapData.maskMoveDistance = maskMoveDistance;
        tangramMapData.layerSize = layerSize;
        tangramMapData.layerPosition = layerPosition;
        tangramMapData.maskSize = maskSize;
        tangramMapData.maskPosition = maskPosition;
        tangramMapData.layerName = layerName;
        tangramMapData.initTranslation = initTranslation;
        tangramMapData.endTranslation = endTranslation;
        tangramMapData.bottomLayerImage = bottomLayerImage;
        tangramMapData.layerFixAlpha = layerFixAlpha;
        tangramMapData.mapLayerFileName = mapLayerFileName;
        tangramMapData.mapMaskFileName = mapMaskFileName;
        tangramMapData.mapLeftFileName = mapLeftFileName;
        tangramMapData.mapRightFileName = mapRightFileName;
        tangramMapData.objectType = 3;
        return tangramMapData;
    }

    @Override
    protected void showingProcess() {
        for (int i = 0; i < this.tangramList.size(); i++) {
            ((Tangram) this.tangramList.get(i)).gyroTx = 0.0f;
            ((Tangram) this.tangramList.get(i)).gyroTy = 0.0f;
            ((Tangram) this.tangramList.get(i)).gyroValue = 0.0f;
            ((Tangram) this.tangramList.get(i)).gyroAlpha = 1.0f;
            ((Tangram) this.tangramList.get(i)).leftImageAlpha = 0.0f;
            ((Tangram) this.tangramList.get(i)).rightImageAlpha = 0.0f;
            ((Tangram) this.tangramList.get(i)).centerImageAlpha = 1.0f;
            ((Tangram) this.tangramList.get(i)).gyroScale = 1.0f;
        }
        this.a.showingProgress = this.showingProgress;
        this.c.showingProgress = this.showingProgress;
        this.d.showingProgress = this.showingProgress;
        float f = this.a.showingProgress;
        float f2 = f - this.b.showingProgress;
        this.b.showingProgress += this.showEasing * f2;
        if (Math.abs(f2) < 0.001f) {
            this.b.showingProgress = f;
        }
        this.e.showingProgress = this.b.showingProgress;
    }

    @Override
    protected void tiltProcess(boolean z) {
        float linearTargetPosition = getLinearTargetPosition(this.targetGyroValue, this.e.gyroValue, this.tiltEasing);
        this.e.gyroValue = linearTargetPosition;
        float f = linearTargetPosition - this.a.gyroValue;
        this.a.gyroValue += this.tiltSubEasing * f;
        if (Math.abs(f) < 0.001f) {
            this.a.gyroValue = linearTargetPosition;
        }
        this.b.gyroValue = this.a.gyroValue;
        float f2 = this.b.gyroValue;
        float f3 = f2 - this.c.gyroValue;
        this.c.gyroValue += this.tiltSubEasing * f3;
        if (Math.abs(f3) < 0.001f) {
            this.c.gyroValue = f2;
        }
        this.d.gyroValue = this.c.gyroValue;
        checkFinishTiltEasing(this.e, this.d);
        for (int i = 0; i < this.tangramList.size(); i++) {
            Tangram tangram = (Tangram) this.tangramList.get(i);
            float f4 = tangram.gyroValue * this.tiltTranslation;
            tangram.gyroTx = f4;
            tangram.gyroTy = -f4;
        }
        if (this.a.gyroTx < 0.0f) {
            this.a.gyroTy = (-this.a.gyroTx) * 1.3f;
        } else {
            this.a.gyroTy = (-this.a.gyroTx) * 1.3f;
        }
        if (this.d.gyroTx < 0.0f) {
            this.d.gyroTy = (-this.d.gyroTx) * 1.3f;
        } else {
            this.d.gyroTy = (-this.d.gyroTx) * 1.3f;
        }
        this.a.gyroScale = 1.0f - (this.a.gyroValue * 0.15f);
        if (this.a.gyroScale > 1.05f) {
            this.a.gyroScale = 1.05f;
        }
        if (this.a.gyroScale < 0.95f) {
            this.a.gyroScale = 0.95f;
        }
        this.a.gyroScale = 1.0f;
        this.d.gyroScale = 1.0f - (this.a.gyroValue * 0.15f);
        if (this.d.gyroScale > 1.15f) {
            this.d.gyroScale = 1.15f;
        }
        if (this.d.gyroScale < 0.85d) {
            this.d.gyroScale = 0.85f;
        }
        this.d.gyroScale = 1.0f;
        this.a.gyroAlpha = 1.0f - (Math.abs(this.a.gyroValue) * 0.5f);
        if (this.a.gyroAlpha < 0.7f) {
            this.a.gyroAlpha = 0.7f;
        }
        if (this.a.gyroAlpha > 1.0f) {
            this.a.gyroAlpha = 1.0f;
        }
        this.d.gyroAlpha = 1.0f - Math.abs(this.a.gyroValue);
        if (this.d.gyroAlpha < 0.15f) {
            this.d.gyroAlpha = 0.15f;
        }
        if (this.a.gyroAlpha > 1.0f) {
            this.a.gyroAlpha = 1.0f;
        }
        this.a.rightImageAlpha = this.a.gyroValue * 2.0f;
        this.a.leftImageAlpha = (-this.a.gyroValue) * 2.0f;
        this.d.rightImageAlpha = this.e.gyroValue * 2.0f;
        this.d.leftImageAlpha = (-this.e.gyroValue) * 2.0f;
        if (this.a.rightImageAlpha < 0.0f) {
            this.a.rightImageAlpha = 0.0f;
        }
        if (this.a.rightImageAlpha > 1.0f) {
            this.a.rightImageAlpha = 1.0f;
        }
        if (this.a.leftImageAlpha < 0.0f) {
            this.a.leftImageAlpha = 0.0f;
        }
        if (this.a.leftImageAlpha > 1.0f) {
            this.a.leftImageAlpha = 1.0f;
        }
        if (this.d.rightImageAlpha < 0.0f) {
            this.d.rightImageAlpha = 0.0f;
        }
        if (this.d.rightImageAlpha > 1.0f) {
            this.d.rightImageAlpha = 1.0f;
        }
        if (this.d.leftImageAlpha < 0.0f) {
            this.d.leftImageAlpha = 0.0f;
        }
        if (this.d.leftImageAlpha > 1.0f) {
            this.d.leftImageAlpha = 1.0f;
        }
    }
}
