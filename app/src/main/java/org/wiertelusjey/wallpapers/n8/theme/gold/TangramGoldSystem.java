package org.wiertelusjey.wallpapers.n8.theme.gold;

import org.wiertelusjey.wallpapers.Tex;

import org.wiertelusjey.wallpapers.R;

import android.content.Context;
import org.wiertelusjey.wallpapers.n8.GalaxyRenderer;
import org.wiertelusjey.wallpapers.n8.tangram.Tangram;
import org.wiertelusjey.wallpapers.n8.tangram.TangramMapData;
import org.wiertelusjey.wallpapers.n8.tangram.TangramSystem;

public class TangramGoldSystem extends TangramSystem {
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
    protected float showEasing;
    protected float tiltEasing;
    protected float tiltSubEasing;
    protected float tiltTranslation;
    private static final String[] layerName = {"a", "b", "c", "d", "e", "f", "g", "h", "i"};
    private static final String[] mapLayerFileName = {"gd_layer_a.png", "gd_layer_b.png", "gd_layer_c.png", "gd_layer_d.png", "gd_layer_e.png", "gd_layer_f.png", "gd_layer_g.png", "gd_layer_h.png", "gd_layer_i.png"};
    private static final String[] mapMaskFileName = {"gd_layer_a_mask.png", "gd_layer_b_mask.png", "gd_layer_c_mask.png", "gd_layer_d_mask.png", "gd_layer_e_mask.png", "gd_layer_f_mask.png", "gd_layer_g_mask.png", "gd_layer_h_mask.png", "gd_layer_i_mask.png"};
    private static final String[] mapLeftFileName = {"gd_layer_a_color_l.png", "gd_layer_b_color_l.png", "gd_layer_c_color_l.png", "gd_layer_d_color_l.png", "", "", "", "", ""};
    private static final String[] mapRightFileName = {"gd_layer_a_color_r.png", "gd_layer_b_color_r.png", "gd_layer_c_color_r.png", "gd_layer_d_color_r.png", "", "", "", "", ""};
    private static final boolean[] bottomLayerImage = {false, false, false, false, false, false, false, false, false};
    private static final float[] layerFixAlpha = {0.8f, 1.0f, 0.5f, 1.0f, 0.9f, 0.09f, 0.4f, 0.3f, 0.2f};
    private static final float[][] layerSize = {new float[]{936.0f, 936.0f}, new float[]{1064.0f, 1057.0f}, new float[]{1051.0f, 1045.0f}, new float[]{956.0f, 956.0f}, new float[]{1433.0f, 1432.0f}, new float[]{1929.0f, 1930.0f}, new float[]{2173.0f, 2177.0f}, new float[]{1348.0f, 1352.0f}, new float[]{786.0f, 788.0f}};
    private static final float[][] layerPosition = {new float[]{1636.0f, 1710.0f}, new float[]{1479.0f, 2260.0f}, new float[]{1018.5f, 1428.0f}, new float[]{887.0f, 1813.0f}, new float[]{1641.0f, 591.0f}, new float[]{574.5f, 542.0f}, new float[]{1580.5f, 1971.5f}, new float[]{1915.0f, 2899.0f}, new float[]{1064.0f, 2720.0f}};
    private static final float[][] maskMoveDistance = {new float[]{0.04f, 0.04f}, new float[]{0.038f, 0.038f}, new float[]{0.04f, 0.04f}, new float[]{0.04f, 0.04f}, new float[]{0.039f, 0.037f}, new float[]{0.024f, 0.02f}, new float[]{0.04f, 0.04f}, new float[]{0.03f, 0.03f}, new float[]{0.03f, 0.03f}};
    private static final float[][] maskSize = {new float[]{2960.0f, 2960.0f}, new float[]{2960.0f, 2960.0f}, new float[]{2960.0f, 2960.0f}, new float[]{2960.0f, 2960.0f}, new float[]{2960.0f, 2960.0f}, new float[]{2960.0f, 2960.0f}, new float[]{2960.0f, 2960.0f}, new float[]{2960.0f, 2960.0f}, new float[]{2960.0f, 2960.0f}};
    private static final float[][] maskPosition = {new float[]{0.0f, 0.0f}, new float[]{0.0f, 0.0f}, new float[]{0.0f, 0.0f}, new float[]{0.0f, 0.0f}, new float[]{0.0f, 0.0f}, new float[]{0.0f, 0.0f}, new float[]{0.0f, 0.0f}, new float[]{0.0f, 0.0f}, new float[]{0.0f, 0.0f}};
    private static final float[][] initTranslation = {new float[]{-220.0f, 220.0f}, new float[]{-220.0f, 220.0f}, new float[]{-220.0f, 220.0f}, new float[]{-220.0f, 220.0f}, new float[]{-220.0f, 220.0f}, new float[]{-220.0f, 220.0f}, new float[]{-220.0f, 220.0f}, new float[]{-220.0f, 220.0f}, new float[]{-220.0f, 220.0f}};
    private static final float[][] endTranslation = {new float[]{125.0f, 125.0f}, new float[]{125.0f, 125.0f}, new float[]{-125.0f, -125.0f}, new float[]{-125.0f, -125.0f}, new float[]{125.0f, 125.0f}, new float[]{125.0f, 125.0f}, new float[]{125.0f, 125.0f}, new float[]{-125.0f, -125.0f}, new float[]{-125.0f, -125.0f}};

    public TangramGoldSystem(Context context, GalaxyRenderer galaxyRenderer) {
        super(context, galaxyRenderer, Tex.n8_infinity_lockscreen_gold_map, R.raw.n8_infinity_lockscreen_gold_map_data);
        this.showEasing = 0.1f;
        this.tiltEasing = 0.1f;
        this.tiltSubEasing = 0.08f;
        this.tiltTranslation = 0.39f;
        this.a = (Tangram) this.tangramList.get(0);
        this.b = (Tangram) this.tangramList.get(1);
        this.c = (Tangram) this.tangramList.get(2);
        this.d = (Tangram) this.tangramList.get(3);
        this.e = (Tangram) this.tangramList.get(4);
        this.f = (Tangram) this.tangramList.get(5);
        this.g = (Tangram) this.tangramList.get(6);
        this.h = (Tangram) this.tangramList.get(7);
        this.il = (Tangram) this.tangramList.get(8);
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
        tangramMapData.objectType = 1;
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
        this.e.showingProgress = this.showingProgress;
        this.g.showingProgress = this.showingProgress;
        float f = this.e.showingProgress;
        float f2 = f - this.a.showingProgress;
        this.a.showingProgress += this.showEasing * f2;
        if (Math.abs(f2) < 0.001f) {
            this.a.showingProgress = f;
        }
        float f3 = this.a.showingProgress;
        float f4 = f3 - this.b.showingProgress;
        if (Math.abs(f4) < 0.001f) {
            this.b.showingProgress = f3;
        }
        this.b.showingProgress += this.showEasing * f4;
        this.il.showingProgress = this.b.showingProgress;
        float f5 = this.b.showingProgress;
        float f6 = f5 - this.c.showingProgress;
        if (Math.abs(f6) < 0.001f) {
            this.c.showingProgress = f5;
        }
        this.c.showingProgress += this.showEasing * f6;
        this.h.showingProgress = this.c.showingProgress;
        float f7 = this.c.showingProgress;
        float f8 = f7 - this.d.showingProgress;
        if (Math.abs(f8) < 0.001f) {
            this.d.showingProgress = f7;
        }
        this.d.showingProgress += this.showEasing * f8;
        this.f.showingProgress = this.d.showingProgress;
    }

    @Override
    protected void tiltProcess(boolean z) {
        float linearTargetPosition = getLinearTargetPosition(this.targetGyroValue, this.e.gyroValue, this.tiltEasing);
        this.e.gyroValue = linearTargetPosition;
        this.il.gyroValue = linearTargetPosition;
        float f = linearTargetPosition - this.c.gyroValue;
        this.c.gyroValue += this.tiltSubEasing * f;
        if (Math.abs(f) < 0.001f) {
            this.c.gyroValue = linearTargetPosition;
        }
        this.d.gyroValue = this.c.gyroValue;
        this.g.gyroValue = this.c.gyroValue;
        this.h.gyroValue = this.c.gyroValue;
        float f2 = this.c.gyroValue;
        float f3 = f2 - this.a.gyroValue;
        this.a.gyroValue += this.tiltSubEasing * f3;
        if (Math.abs(f3) < 0.001f) {
            this.a.gyroValue = f2;
        }
        this.b.gyroValue = this.a.gyroValue;
        this.f.gyroValue = this.a.gyroValue;
        checkFinishTiltEasing(this.e, this.f);
        for (int i = 0; i < this.tangramList.size(); i++) {
            Tangram tangram = (Tangram) this.tangramList.get(i);
            float f4 = tangram.gyroValue * this.tiltTranslation;
            tangram.gyroTx = f4;
            tangram.gyroTy = -f4;
        }
        if (this.a.gyroTx > 0.0f) {
            this.a.gyroTy = (-this.a.gyroTx) * 1.1f;
        }
        if (this.b.gyroTx > 0.0f) {
            this.b.gyroTy = (-this.b.gyroTx) * 1.1f;
        }
        if (this.g.gyroTx > 0.0f) {
            this.g.gyroTx *= 1.7f;
        }
        this.a.gyroScale = 1.0f - (this.a.gyroValue * 0.1f);
        if (this.a.gyroScale > 1.05f) {
            this.a.gyroScale = 1.05f;
        }
        if (this.a.gyroScale < 0.9f) {
            this.a.gyroScale = 0.9f;
        }
        this.b.gyroScale = this.a.gyroScale;
        this.c.gyroScale = 1.0f - (this.a.gyroValue * 0.1f);
        if (this.c.gyroScale > 1.1f) {
            this.c.gyroScale = 1.1f;
        }
        if (this.c.gyroScale < 0.9d) {
            this.c.gyroScale = 0.9f;
        }
        this.d.gyroScale = this.c.gyroScale;
        this.a.rightImageAlpha = this.a.gyroValue * 2.0f;
        this.a.leftImageAlpha = (-this.a.gyroValue) * 2.0f;
        this.b.rightImageAlpha = this.b.gyroValue * 2.0f;
        this.b.leftImageAlpha = (-this.b.gyroValue) * 2.0f;
        this.c.rightImageAlpha = this.c.gyroValue * 2.0f;
        this.c.leftImageAlpha = (-this.c.gyroValue) * 2.0f;
        this.d.rightImageAlpha = this.d.gyroValue * 2.0f;
        this.d.leftImageAlpha = (-this.d.gyroValue) * 2.0f;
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
        if (this.b.rightImageAlpha < 0.0f) {
            this.b.rightImageAlpha = 0.0f;
        }
        if (this.b.rightImageAlpha > 1.0f) {
            this.b.rightImageAlpha = 1.0f;
        }
        if (this.b.leftImageAlpha < 0.0f) {
            this.b.leftImageAlpha = 0.0f;
        }
        if (this.b.leftImageAlpha > 1.0f) {
            this.b.leftImageAlpha = 1.0f;
        }
        if (this.c.rightImageAlpha < 0.0f) {
            this.c.rightImageAlpha = 0.0f;
        }
        if (this.c.rightImageAlpha > 1.0f) {
            this.c.rightImageAlpha = 1.0f;
        }
        if (this.c.leftImageAlpha < 0.0f) {
            this.c.leftImageAlpha = 0.0f;
        }
        if (this.c.leftImageAlpha > 1.0f) {
            this.c.leftImageAlpha = 1.0f;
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
        this.e.gyroAlpha = 1.0f - (Math.abs(this.a.gyroValue) * 0.5f);
        if (this.e.gyroAlpha < 0.5f) {
            this.e.gyroAlpha = 0.5f;
        }
        if (this.e.gyroAlpha > 1.0f) {
            this.e.gyroAlpha = 1.0f;
        }
        this.f.gyroAlpha = this.e.gyroAlpha;
        this.g.gyroAlpha = this.e.gyroAlpha;
        this.h.gyroAlpha = this.e.gyroAlpha;
        this.il.gyroAlpha = this.e.gyroAlpha;
    }
}
