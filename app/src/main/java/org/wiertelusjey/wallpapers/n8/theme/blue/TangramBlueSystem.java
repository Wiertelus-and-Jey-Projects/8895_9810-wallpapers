package org.wiertelusjey.wallpapers.n8.theme.blue;

import org.wiertelusjey.wallpapers.Tex;

import org.wiertelusjey.wallpapers.R;

import android.content.Context;
import org.wiertelusjey.wallpapers.n8.GalaxyRenderer;
import org.wiertelusjey.wallpapers.n8.tangram.Tangram;
import org.wiertelusjey.wallpapers.n8.tangram.TangramMapData;
import org.wiertelusjey.wallpapers.n8.tangram.TangramSystem;

public class TangramBlueSystem extends TangramSystem {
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
    private static final String[] mapLayerFileName = {"bl_layer_a.png", "bl_layer_b.png", "bl_layer_c_m.png", "bl_layer_d_m.png", "bl_layer_e.png", "bl_layer_f.png", "bl_layer_g_m.png", "bl_layer_h.png", "bl_layer_i.png"};
    private static final String[] mapMaskFileName = {"bl_layer_a_mask.png", "bl_layer_b_mask.png", "", "", "bl_layer_e_mask.png", "bl_layer_f_mask.png", "", "bl_layer_h_mask.png", "bl_layer_i_mask.png"};
    private static final String[] mapLeftFileName = {"bl_layer_a_color_l.png", "", "", "", "bl_layer_e_color_l.png", "", "", "", ""};
    private static final String[] mapRightFileName = {"bl_layer_a_color_l.png", "", "", "", "bl_layer_e_color_l.png", "", "", "", ""};
    private static final float[][] maskMoveDistance = {new float[]{0.04f, 0.04f}, new float[]{0.04f, 0.04f}, new float[0], new float[0], new float[]{0.04f, 0.04f}, new float[]{0.03f, 0.03f}, new float[0], new float[]{0.03f, 0.03f}, new float[]{0.04f, 0.04f}};
    private static final boolean[] bottomLayerImage = {false, false, false, false, true, false, false, false, false};
    private static final float[] layerFixAlpha = {0.8f, 0.4f, 0.6f, 0.4f, 0.37f, 0.35f, 0.3f, 0.7f, 0.5f};
    private static final float[][] layerSize = {new float[]{1287.0f, 1287.0f}, new float[]{1287.0f, 1287.0f}, new float[]{1582.0f, 1699.0f}, new float[]{1354.0f, 2086.0f}, new float[]{1291.0f, 1291.0f}, new float[]{1168.0f, 1173.0f}, new float[]{2382.0f, 2383.0f}, new float[]{2562.0f, 2562.0f}, new float[]{1428.0f, 1497.0f}};
    private static final float[][] layerPosition = {new float[]{1479.0f, 1390.0f}, new float[]{1479.0f, 1390.0f}, new float[]{2090.0f, 1456.0f}, new float[]{447.0f, 1046.0f}, new float[]{1478.0f, 2072.0f}, new float[]{929.0f, 1826.0f}, new float[]{2176.0f, 1310.0f}, new float[]{754.0f, 2472.0f}, new float[]{1564.0f, 2596.0f}};
    private static final float[][] maskSize = {new float[]{2960.0f, 2960.0f}, new float[]{2960.0f, 2960.0f}, new float[]{2960.0f, 2960.0f}, new float[]{2960.0f, 2960.0f}, new float[]{2960.0f, 2960.0f}, new float[]{2960.0f, 2960.0f}, new float[]{2960.0f, 2960.0f}, new float[]{2960.0f, 2960.0f}, new float[]{2960.0f, 2960.0f}};
    private static final float[][] maskPosition = {new float[]{0.0f, 0.0f}, new float[]{0.0f, 0.0f}, new float[]{0.0f, 0.0f}, new float[]{0.0f, 0.0f}, new float[]{0.0f, 0.0f}, new float[]{0.0f, 0.0f}, new float[]{0.0f, 0.0f}, new float[]{0.0f, 0.0f}, new float[]{0.0f, 0.0f}};
    private static final float[][] initTranslation = {new float[]{220.0f, 220.0f}, new float[]{220.0f, 220.0f}, new float[]{220.0f, 220.0f}, new float[]{220.0f, 220.0f}, new float[]{220.0f, 220.0f}, new float[]{220.0f, 220.0f}, new float[]{220.0f, 220.0f}, new float[]{220.0f, 220.0f}, new float[]{220.0f, 220.0f}};
    private static final float[][] endTranslation = {new float[]{125.0f, 125.0f}, new float[]{125.0f, 125.0f}, new float[]{-125.0f, -125.0f}, new float[]{125.0f, 125.0f}, new float[]{-125.0f, -125.0f}, new float[]{125.0f, 125.0f}, new float[]{-125.0f, -125.0f}, new float[]{125.0f, 125.0f}, new float[]{-125.0f, -125.0f}};

    public TangramBlueSystem(Context context, GalaxyRenderer galaxyRenderer) {
        super(context, galaxyRenderer, Tex.n8_infinity_lockscreen_blue_map, R.raw.n8_infinity_lockscreen_blue_map_data);
        this.showEasing = 0.1f;
        this.tiltEasing = 0.1f;
        this.tiltSubEasing = 0.08f;
        this.tiltTranslation = 0.29f;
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
        tangramMapData.objectType = 2;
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
        this.d.showingProgress = this.showingProgress;
        this.f.showingProgress = this.showingProgress;
        float f = this.d.showingProgress;
        float f2 = f - this.a.showingProgress;
        this.a.showingProgress += this.showEasing * f2;
        if (Math.abs(f2) < 0.001f) {
            this.a.showingProgress = f;
        }
        this.b.showingProgress = this.a.showingProgress;
        this.h.showingProgress = this.a.showingProgress;
        float f3 = this.a.showingProgress;
        float f4 = f3 - this.c.showingProgress;
        if (Math.abs(f4) < 0.001f) {
            this.c.showingProgress = f3;
        }
        this.c.showingProgress += this.showEasing * f4;
        this.e.showingProgress = this.c.showingProgress;
        this.g.showingProgress = this.c.showingProgress;
        this.il.showingProgress = this.c.showingProgress;
    }

    @Override
    protected void tiltProcess(boolean z) {
        float linearTargetPosition = getLinearTargetPosition(this.targetGyroValue, this.d.gyroValue, this.tiltEasing);
        this.d.gyroValue = linearTargetPosition;
        this.f.gyroValue = linearTargetPosition;
        float f = linearTargetPosition - this.a.gyroValue;
        this.a.gyroValue += this.tiltSubEasing * f;
        if (Math.abs(f) < 0.001f) {
            this.a.gyroValue = linearTargetPosition;
        }
        this.b.gyroValue = this.a.gyroValue;
        this.h.gyroValue = this.a.gyroValue;
        float f2 = this.b.gyroValue;
        float f3 = f2 - this.c.gyroValue;
        this.c.gyroValue += this.tiltSubEasing * f3;
        if (Math.abs(f3) < 0.001f) {
            this.c.gyroValue = f2;
        }
        this.e.gyroValue = this.c.gyroValue;
        this.g.gyroValue = this.c.gyroValue;
        this.il.gyroValue = this.c.gyroValue;
        checkFinishTiltEasing(this.d, this.il);
        for (int i = 0; i < this.tangramList.size(); i++) {
            Tangram tangram = (Tangram) this.tangramList.get(i);
            float f4 = tangram.gyroValue * this.tiltTranslation;
            tangram.gyroTx = f4;
            tangram.gyroTy = f4;
        }
        if (this.a.gyroTx < 0.0f) {
            this.a.gyroTx *= 1.3f;
            this.a.gyroTy = this.a.gyroTx;
        } else {
            this.a.gyroTx *= 1.55f;
            this.a.gyroTy = this.a.gyroTx;
        }
        if (this.b.gyroTx < 0.0f) {
            this.b.gyroTx *= 1.3f;
            this.b.gyroTy = this.b.gyroTx;
        } else {
            this.b.gyroTx *= 1.55f;
            this.b.gyroTy = this.b.gyroTx;
        }
        if (this.e.gyroTx < 0.0f) {
            this.e.gyroTx *= 1.3f;
            this.e.gyroTy = this.e.gyroTx;
        } else {
            this.e.gyroTx *= 1.55f;
            this.e.gyroTy = this.e.gyroTx;
        }
        if (this.h.gyroTx < 0.0f) {
            this.h.gyroTx *= 1.5f;
            this.h.gyroTy = this.h.gyroTx;
        }
        this.a.gyroScale = 1.0f - (this.a.gyroValue * 0.15f);
        if (this.a.gyroScale > 1.15f) {
            this.a.gyroScale = 1.15f;
        }
        if (this.a.gyroScale < 0.9f) {
            this.a.gyroScale = 0.9f;
        }
        this.b.gyroScale = this.a.gyroScale;
        this.e.gyroScale = 1.0f - (this.a.gyroValue * 0.15f);
        if (this.e.gyroScale > 1.15f) {
            this.e.gyroScale = 1.15f;
        }
        if (this.e.gyroScale < 0.9d) {
            this.e.gyroScale = 0.9f;
        }
        this.a.rightImageAlpha = this.a.gyroValue * 2.0f;
        this.a.leftImageAlpha = (-this.a.gyroValue) * 2.0f;
        this.e.rightImageAlpha = this.e.gyroValue * 2.0f;
        this.e.leftImageAlpha = (-this.e.gyroValue) * 2.0f;
        if (this.a.rightImageAlpha < 0.0f) {
            this.a.rightImageAlpha = 0.0f;
        }
        if (this.a.rightImageAlpha > 1.0f) {
            this.a.rightImageAlpha = 1.0f;
        }
        if (this.a.leftImageAlpha < 0.0f) {
            this.a.leftImageAlpha = 0.0f;
        }
        if (this.a.leftImageAlpha > 0.85f) {
            this.a.leftImageAlpha = 0.85f;
        }
        if (this.e.rightImageAlpha < 0.0f) {
            this.e.rightImageAlpha = 0.0f;
        }
        if (this.e.rightImageAlpha > 1.0f) {
            this.e.rightImageAlpha = 1.0f;
        }
        if (this.e.leftImageAlpha < 0.0f) {
            this.e.leftImageAlpha = 0.0f;
        }
        if (this.e.leftImageAlpha > 0.8f) {
            this.e.leftImageAlpha = 0.8f;
        }
        this.e.centerImageAlpha = (this.e.gyroValue * 2.0f) + 1.0f;
        if (this.e.centerImageAlpha < 0.0f) {
            this.e.centerImageAlpha = 0.0f;
        }
        if (this.e.centerImageAlpha > 1.0f) {
            this.e.centerImageAlpha = 1.0f;
        }
        this.e.centerImageAlpha = 1.0f;
        this.c.gyroAlpha = 1.0f - (Math.abs(this.a.gyroValue) * 0.35f);
        if (this.c.gyroAlpha < 0.65f) {
            this.c.gyroAlpha = 0.65f;
        }
        if (this.c.gyroAlpha > 1.0f) {
            this.c.gyroAlpha = 1.0f;
        }
        this.h.gyroAlpha = 1.0f - (Math.abs(this.a.gyroValue) * 0.7f);
        if (this.h.gyroAlpha < 0.4f) {
            this.h.gyroAlpha = 0.4f;
        }
        if (this.h.gyroAlpha > 1.0f) {
            this.h.gyroAlpha = 1.0f;
        }
        this.f.gyroAlpha = 1.0f - (Math.abs(this.a.gyroValue) * 0.4f);
        if (this.f.gyroAlpha < 0.68f) {
            this.f.gyroAlpha = 0.68f;
        }
        if (this.f.gyroAlpha > 1.0f) {
            this.f.gyroAlpha = 1.0f;
        }
        this.d.gyroAlpha = this.c.gyroAlpha;
        this.g.gyroAlpha = this.c.gyroAlpha;
        this.il.gyroAlpha = this.c.gyroAlpha;
    }
}
