package org.wiertelusjey.wallpapers.n8.theme.black;

import org.wiertelusjey.wallpapers.Tex;

import org.wiertelusjey.wallpapers.R;

import android.content.Context;
import org.wiertelusjey.wallpapers.n8.GalaxyRenderer;
import org.wiertelusjey.wallpapers.n8.tangram.Tangram;
import org.wiertelusjey.wallpapers.n8.tangram.TangramMapData;
import org.wiertelusjey.wallpapers.n8.tangram.TangramSystem;

public class TangramBlackSystem extends TangramSystem {
    public static final float previewHeight = 2960.0f;
    public static final float previewWidth = 2960.0f;
    Tangram a;
    Tangram b;
    Tangram c;
    Tangram d;
    Tangram e;
    Tangram f;
    Tangram g;
    Tangram h;
    Tangram il;
    Tangram j;
    Tangram k;
    protected float showEasing;
    protected float tiltEasing;
    protected float tiltSubEasing;
    protected float tiltTranslation;
    private static final String[] layerName = {"a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k"};
    private static final String[] mapLayerFileName = {"bk_layer_a.png", "bk_layer_b.png", "bk_layer_c.png", "bk_layer_d.png", "bk_layer_e.png", "bk_layer_f.png", "bk_layer_g.png", "bk_layer_h.png", "bk_layer_i.png", "bk_layer_j.png", "bk_layer_k.png"};
    private static final String[] mapMaskFileName = {"bk_layer_a_mask.png", "bk_layer_b_mask.png", "bk_layer_c_mask.png", "bk_layer_d_mask.png", "bk_layer_e_mask.png", "bk_layer_f_mask.png", "bk_layer_g_mask.png", "bk_layer_h_mask.png", "bk_layer_i_mask.png", "bk_layer_j_mask.png", "bk_layer_k_mask.png"};
    private static final String[] mapLeftFileName = {"bk_layer_a_color_l.png", "", "", "", "", "", "", "bk_layer_h_color_l.png", "", "bk_layer_a_color_r.png", ""};
    private static final String[] mapRightFileName = {"bk_layer_a_color_r.png", "", "", "", "", "", "", "bk_layer_h_color_r.png", "", "bk_layer_j_color_r.png", ""};
    private static final boolean[] bottomLayerImage = {false, false, false, false, false, false, false, false, false, false, false};
    private static final float[] layerFixAlpha = {1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 0.8f, 1.0f, 0.34f, 1.0f};
    private static final float[][] layerSize = {new float[]{1255.0f, 1255.0f}, new float[]{1281.0f, 1568.0f}, new float[]{1135.0f, 1136.0f}, new float[]{1776.0f, 1553.0f}, new float[]{1799.0f, 2090.0f}, new float[]{1509.0f, 1509.0f}, new float[]{1793.0f, 2204.0f}, new float[]{1401.0f, 1401.0f}, new float[]{2056.0f, 2538.0f}, new float[]{1502.0f, 1502.0f}, new float[]{2054.0f, 2579.0f}};
    private static final float[][] layerPosition = {new float[]{1497.5f, 1176.0f}, new float[]{1120.0f, 784.0f}, new float[]{1480.5f, 2201.0f}, new float[]{1073.0f, 1999.5f}, new float[]{2210.5f, 2653.0f}, new float[]{452.5f, 2706.5f}, new float[]{2376.5f, 1819.0f}, new float[]{1480.0f, 2192.0f}, new float[]{2358.0f, 1487.0f}, new float[]{1904.0f, 515.5f}, new float[]{380.0f, 866.5f}};
    private static final float[][] maskMoveDistance = {new float[]{0.02f, 0.02f}, new float[]{0.0f, 0.0f}, new float[]{0.04f, 0.04f}, new float[]{0.04f, 0.04f}, new float[]{0.0f, 0.0f}, new float[]{0.01f, 0.012f}, new float[]{0.01f, 0.012f}, new float[]{0.0449f, 0.0449f}, new float[]{0.0f, 0.0f}, new float[]{0.01f, 0.011f}, new float[]{0.0f, 0.0f}};
    private static final float[][] maskSize = {new float[]{2960.0f, 2960.0f}, new float[]{2960.0f, 2960.0f}, new float[]{2960.0f, 2960.0f}, new float[]{2960.0f, 2960.0f}, new float[]{2960.0f, 2960.0f}, new float[]{2960.0f, 2960.0f}, new float[]{2960.0f, 2960.0f}, new float[]{2960.0f, 2960.0f}, new float[]{2960.0f, 2960.0f}, new float[]{2960.0f, 2960.0f}, new float[]{2960.0f, 2960.0f}};
    private static final float[][] maskPosition = {new float[]{0.0f, 0.0f}, new float[]{0.0f, 0.0f}, new float[]{0.0f, 0.0f}, new float[]{0.0f, 0.0f}, new float[]{0.0f, 0.0f}, new float[]{0.0f, 0.0f}, new float[]{0.0f, 0.0f}, new float[]{0.0f, 0.0f}, new float[]{0.0f, 0.0f}, new float[]{0.0f, 0.0f}, new float[]{0.0f, 0.0f}};
    private static final float[][] initTranslation = {new float[]{220.0f, 220.0f}, new float[]{220.0f, 220.0f}, new float[]{220.0f, 220.0f}, new float[]{220.0f, 220.0f}, new float[]{220.0f, 220.0f}, new float[]{220.0f, 220.0f}, new float[]{220.0f, 220.0f}, new float[]{220.0f, 220.0f}, new float[]{220.0f, 220.0f}, new float[]{220.0f, 220.0f}, new float[]{220.0f, 220.0f}};
    private static final float[][] endTranslation = {new float[]{125.0f, 125.0f}, new float[]{125.0f, 125.0f}, new float[]{125.0f, 125.0f}, new float[]{125.0f, 125.0f}, new float[]{-125.0f, -125.0f}, new float[]{125.0f, 125.0f}, new float[]{-125.0f, -125.0f}, new float[]{-125.0f, -125.0f}, new float[]{-125.0f, -125.0f}, new float[]{125.0f, 125.0f}, new float[]{125.0f, 125.0f}};

    public TangramBlackSystem(Context context, GalaxyRenderer galaxyRenderer) {
        super(context, galaxyRenderer, Tex.n8_infinity_lockscreen_black_map, R.raw.n8_infinity_lockscreen_black_map_data);
        this.showEasing = 0.1f;
        this.tiltEasing = 0.1f;
        this.tiltSubEasing = 0.08f;
        this.tiltTranslation = 0.3f;
        this.a = (Tangram) this.tangramList.get(0);
        this.b = (Tangram) this.tangramList.get(1);
        this.c = (Tangram) this.tangramList.get(2);
        this.d = (Tangram) this.tangramList.get(3);
        this.e = (Tangram) this.tangramList.get(4);
        this.f = (Tangram) this.tangramList.get(5);
        this.g = (Tangram) this.tangramList.get(6);
        this.h = (Tangram) this.tangramList.get(7);
        this.il = (Tangram) this.tangramList.get(8);
        this.j = (Tangram) this.tangramList.get(9);
        this.k = (Tangram) this.tangramList.get(10);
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
        tangramMapData.objectType = 0;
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
        this.b.showingProgress = this.showingProgress;
        this.j.showingProgress = this.showingProgress;
        this.k.showingProgress = this.showingProgress;
        float f = this.b.showingProgress;
        float f2 = f - this.a.showingProgress;
        this.a.showingProgress += this.showEasing * f2;
        if (Math.abs(f2) < 0.001f) {
            this.a.showingProgress = f;
        }
        this.c.showingProgress = this.a.showingProgress;
        this.d.showingProgress = this.a.showingProgress;
        this.f.showingProgress = this.a.showingProgress;
        float f3 = this.a.showingProgress;
        float f4 = f3 - this.e.showingProgress;
        if (Math.abs(f4) < 0.001f) {
            this.e.showingProgress = f3;
        }
        this.e.showingProgress += this.showEasing * f4;
        this.g.showingProgress = this.e.showingProgress;
        this.h.showingProgress = this.e.showingProgress;
        this.il.showingProgress = this.e.showingProgress;
    }

    @Override
    protected void tiltProcess(boolean z) {
        float linearTargetPosition = getLinearTargetPosition(this.targetGyroValue, this.b.gyroValue, this.tiltEasing);
        this.b.gyroValue = linearTargetPosition;
        this.j.gyroValue = linearTargetPosition;
        this.k.gyroValue = linearTargetPosition;
        float f = linearTargetPosition - this.a.gyroValue;
        this.a.gyroValue += this.tiltSubEasing * f;
        if (Math.abs(f) < 0.001f) {
            this.a.gyroValue = linearTargetPosition;
        }
        this.c.gyroValue = this.a.gyroValue;
        this.d.gyroValue = this.a.gyroValue;
        this.f.gyroValue = this.a.gyroValue;
        float f2 = this.a.gyroValue;
        float f3 = f2 - this.e.gyroValue;
        this.e.gyroValue += this.tiltSubEasing * f3;
        if (Math.abs(f3) < 0.001f) {
            this.e.gyroValue = f2;
        }
        this.g.gyroValue = this.e.gyroValue;
        this.h.gyroValue = this.e.gyroValue;
        this.il.gyroValue = this.e.gyroValue;
        checkFinishTiltEasing(this.b, this.il);
        for (int i = 0; i < this.tangramList.size(); i++) {
            Tangram tangram = (Tangram) this.tangramList.get(i);
            float f4 = tangram.gyroValue * this.tiltTranslation;
            tangram.gyroTx = f4;
            tangram.gyroTy = f4;
        }
        if (this.a.gyroTx < 0.0f) {
            this.a.gyroTy = this.a.gyroTx * 1.34f;
        } else {
            this.a.gyroTy = this.a.gyroTx * 1.27f;
        }
        if (this.j.gyroTx < 0.0f) {
            this.j.gyroTy = this.j.gyroTx * 1.4f;
        } else {
            this.j.gyroTy = this.j.gyroTx * 1.5f;
        }
        if (this.h.gyroTx < 0.0f) {
            this.h.gyroTy = this.h.gyroTx * 0.7f;
        } else {
            this.h.gyroTy = this.h.gyroTx * 0.9f;
        }
        this.a.gyroScale = 1.0f - (this.a.gyroValue * 0.2f);
        if (this.a.gyroScale > 1.1f) {
            this.a.gyroScale = 1.1f;
        }
        if (this.a.gyroScale < 0.9f) {
            this.a.gyroScale = 0.9f;
        }
        this.j.gyroScale = 1.0f - (this.a.gyroValue * 0.2f);
        if (this.j.gyroScale > 1.1f) {
            this.j.gyroScale = 1.1f;
        }
        if (this.j.gyroScale < 0.89f) {
            this.j.gyroScale = 0.89f;
        }
        this.h.gyroScale = 1.0f - (this.a.gyroValue * 0.2f);
        if (this.h.gyroScale > 1.1f) {
            this.h.gyroScale = 1.1f;
        }
        if (this.h.gyroScale < 0.95f) {
            this.h.gyroScale = 0.95f;
        }
        this.h.gyroScale = 1.0f;
        this.h.gyroAlpha = 1.0f - Math.abs(this.a.gyroValue);
        if (this.h.gyroAlpha < 0.05f) {
            this.h.gyroAlpha = 0.05f;
        }
        if (this.h.gyroAlpha > 1.0f) {
            this.h.gyroAlpha = 1.0f;
        }
        this.c.gyroAlpha = this.h.gyroAlpha;
        this.a.gyroAlpha = 1.0f - Math.abs(this.a.gyroValue);
        if (this.a.gyroAlpha < 0.5f) {
            this.a.gyroAlpha = 0.5f;
        }
        if (this.a.gyroAlpha > 1.0f) {
            this.a.gyroAlpha = 1.0f;
        }
        this.j.gyroAlpha = 1.0f - Math.abs(this.j.gyroValue);
        if (this.j.gyroAlpha < 0.3f) {
            this.j.gyroAlpha = 0.3f;
        }
        if (this.j.gyroAlpha > 1.0f) {
            this.j.gyroAlpha = 1.0f;
        }
        this.h.rightImageAlpha = this.a.gyroValue * 0.6f;
        this.h.leftImageAlpha = (-this.a.gyroValue) * 2.0f;
        this.a.rightImageAlpha = this.a.gyroValue * 1.4f;
        this.a.leftImageAlpha = (-this.a.gyroValue) * 2.0f;
        this.j.rightImageAlpha = this.a.gyroValue * 2.0f;
        this.j.leftImageAlpha = (-this.a.gyroValue) * 2.0f;
        if (this.h.rightImageAlpha < 0.0f) {
            this.h.rightImageAlpha = 0.0f;
        }
        if (this.h.rightImageAlpha > 1.0f) {
            this.h.rightImageAlpha = 1.0f;
        }
        if (this.h.leftImageAlpha < 0.0f) {
            this.h.leftImageAlpha = 0.0f;
        }
        if (this.h.leftImageAlpha > 1.0f) {
            this.h.leftImageAlpha = 1.0f;
        }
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
        if (this.j.rightImageAlpha < 0.0f) {
            this.j.rightImageAlpha = 0.0f;
        }
        if (this.j.rightImageAlpha > 1.0f) {
            this.j.rightImageAlpha = 1.0f;
        }
        if (this.j.leftImageAlpha < 0.0f) {
            this.j.leftImageAlpha = 0.0f;
        }
        if (this.j.leftImageAlpha > 1.0f) {
            this.j.leftImageAlpha = 1.0f;
        }
    }
}
