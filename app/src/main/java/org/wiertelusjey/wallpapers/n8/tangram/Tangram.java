package org.wiertelusjey.wallpapers.n8.tangram;

import android.opengl.GLES20;

public class Tangram {
    public TangramObjectInterface doubleLayer;
    public float endTx;
    public float endTy;
    float fixAlpha;
    public float fixX;
    public float fixY;
    public float initTx;
    public float initTy;
    public TangramObjectInterface layer;
    public TangramObjectInterface leftImage;
    public TangramObjectInterface mergedLayer;
    public String name;
    boolean needDoubleBottomDraw;
    public TangramObjectInterface rightImage;
    float screenH;
    float screenW;
    public float tx;
    public float ty;
    public float tz;
    public float showingProgress = 0.0f;
    public float hideingProgress = 0.0f;
    public float gyroValue = 0.0f;
    public float alpha = 1.0f;
    public float sx = 1.0f;
    public float sy = 1.0f;
    public float sz = 1.0f;
    public float leftImageAlpha = 0.0f;
    public float rightImageAlpha = 0.0f;
    public float centerImageAlpha = 0.0f;
    public float gyroTx = 0.0f;
    public float gyroTy = 0.0f;
    public float gyroScale = 1.0f;
    public float gyroAlpha = 1.0f;
    float zValue = -4.95f;

    public Tangram(String str, boolean z, float f, float f2, float f3, float f4, float f5, float f6, float f7, TangramObjectInterface tangramObjectInterface, TangramObjectInterface tangramObjectInterface2, TangramObjectInterface tangramObjectInterface3, TangramObjectInterface tangramObjectInterface4, TangramObjectInterface tangramObjectInterface5) {
        this.name = str;
        this.layer = tangramObjectInterface;
        this.mergedLayer = tangramObjectInterface2;
        this.fixAlpha = f;
        this.needDoubleBottomDraw = z;
        this.doubleLayer = tangramObjectInterface3;
        this.leftImage = tangramObjectInterface4;
        this.rightImage = tangramObjectInterface5;
        this.fixX = f2;
        this.fixY = f3;
        this.initTx = f4;
        this.initTy = f5;
        this.endTx = f6;
        this.endTy = f7;
    }

    public void changeViewPort(float f, float f2) {
        this.screenW = f;
        this.screenH = f2;
    }

    public void draw(float[] fArr, float f) {
        GLES20.glBlendFunc(1, 771);
        this.layer.setAlpha(getAlpha());
        this.layer.setScale(getScale() * f, getScale() * f);
        this.layer.setTranslation(getTx(), getTy(), this.zValue);
        this.layer.draw(fArr);
        if (this.doubleLayer != null) {
            this.doubleLayer.setAlpha(getCenterImageAlpha());
            this.doubleLayer.setScale(getScale() * f, getScale() * f);
            this.doubleLayer.setTranslation(getTx(), getTy(), this.zValue);
            this.doubleLayer.draw(fArr);
        }
        if (this.leftImage != null) {
            this.leftImage.setAlpha(getLeftImageAlpha());
            this.leftImage.setScale(getScale() * f, getScale() * f);
            this.leftImage.setTranslation(getTx(), getTy(), this.zValue);
            this.leftImage.draw(fArr);
        }
        if (this.rightImage != null) {
            this.rightImage.setAlpha(getRightImageAlpha());
            this.rightImage.setScale(getScale() * f, getScale() * f);
            this.rightImage.setTranslation(getTx(), getTy(), this.zValue);
            this.rightImage.draw(fArr);
        }
    }

    public float getAlpha() {
        return this.showingProgress * (1.0f - (this.hideingProgress * 2.0f)) * this.fixAlpha * this.gyroAlpha;
    }

    public float getCenterImageAlpha() {
        return this.centerImageAlpha * this.showingProgress * (1.0f - (this.hideingProgress * 2.0f)) * this.fixAlpha;
    }

    public float getLayerImageAlpha() {
        return this.gyroAlpha * this.showingProgress * (1.0f - (this.hideingProgress * 2.0f));
    }

    public float getLeftImageAlpha() {
        return this.leftImageAlpha * this.showingProgress * (1.0f - (this.hideingProgress * 2.0f));
    }

    public float getRightImageAlpha() {
        return this.rightImageAlpha * this.showingProgress * (1.0f - (this.hideingProgress * 2.0f));
    }

    public float getScale() {
        return this.gyroScale * this.sx * (1.0f + this.hideingProgress);
    }

    public float getTx() {
        return this.fixX + (this.initTx * (1.0f - this.showingProgress)) + this.tx + this.gyroTx + (this.endTx * this.hideingProgress);
    }

    public float getTy() {
        return this.fixY + (this.initTy * (1.0f - this.showingProgress)) + this.ty + this.gyroTy + (this.endTy * this.hideingProgress);
    }
}
