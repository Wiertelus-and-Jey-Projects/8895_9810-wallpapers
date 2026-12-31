package org.wiertelusjey.wallpapers.n8.background;

import org.wiertelusjey.wallpapers.DarkPass;
import android.content.Context;
import android.opengl.Matrix;
import android.util.Log;
import org.wiertelusjey.wallpapers.n8.anim.GLValueAnimator;
import org.wiertelusjey.wallpapers.n8.GalaxyRenderLifeCycleListener;
import org.wiertelusjey.wallpapers.n8.GalaxyRenderer;
import org.wiertelusjey.wallpapers.n8.common.ColorShaderProgram;
import org.wiertelusjey.wallpapers.n8.common.Constants;
import org.wiertelusjey.wallpapers.n8.common.TextureShaderProgram;
import org.wiertelusjey.wallpapers.n8.tangram.TangramMapJsonModel;
import org.wiertelusjey.wallpapers.n8.tangram.TangramMapModel;
import org.wiertelusjey.wallpapers.sine.SineOut33;

public abstract class BackgroundSystem implements GalaxyRenderLifeCycleListener {
    LockTextureBackground backgroundLock;
    private ColorShaderProgram colorShaderProgram;
    final Context context;
    GradientBackground gradientBackground;
    GLValueAnimator homeAnimator;
    GLValueAnimator lockAnimator;
    GalaxyRenderer renderer;
    private int textureLock;
    private TextureShaderProgram textureProgramLock;
    public float backgroundHomeAlpha = 0.0f;
    public float backgroundLockAlpha = 0.0f;
    public float backgroundLockScale = 1.0f;

    public BackgroundSystem(Context context, GalaxyRenderer galaxyRenderer) {
        this.context = context;
        this.renderer = galaxyRenderer;
    }

    public void draw(float[] fArr, float[] fArr2, float[] fArr3, float f, float f2, float f3) {
        if (DarkPass.black) return; // Added: black edition, only the parts on it
        if (this.backgroundLockAlpha == 0.0f && this.backgroundHomeAlpha == 0.0f) {
            return;
        }
        if (this.backgroundLockAlpha != 0.0f) {
            Matrix.setIdentityM(fArr3, 0);
            Matrix.translateM(fArr3, 0, 0.0f, 0.0f, f3);
            Matrix.scaleM(fArr3, 0, this.backgroundLockScale * f, this.backgroundLockScale * f2, 1.0f);
            Matrix.multiplyMM(fArr, 0, fArr2, 0, fArr3, 0);
            this.textureProgramLock.useProgram();
            // Changed from the original: while both are visible, the lower one stays
            // solid. Two half transparent pictures let the black behind shine through.
            float alpha = this.backgroundHomeAlpha != 0.0f ? 1.0f : this.backgroundLockAlpha;
            this.textureProgramLock.setUniforms(fArr, this.textureLock, alpha);
            this.backgroundLock.bindData(this.textureProgramLock);
            this.backgroundLock.draw();
        }
        if (this.backgroundHomeAlpha != 0.0f) {
            Matrix.setIdentityM(fArr3, 0);
            Matrix.translateM(fArr3, 0, 0.0f, 0.0f, f3);
            Matrix.scaleM(fArr3, 0, f, f2, 1.0f);
            Matrix.multiplyMM(fArr, 0, fArr2, 0, fArr3, 0);
            this.colorShaderProgram.useProgram();
            this.colorShaderProgram.setUniforms(fArr, this.backgroundHomeAlpha);
            this.gradientBackground.bindData(this.colorShaderProgram);
            this.gradientBackground.draw();
        }
    }

    public abstract float[][] getHomeGradientInputColor();

    public abstract float[] getHomeGradientInputPosition();

    public abstract float getHomeGridentHeight();

    public abstract String getLockBgFileName();

    public abstract int getTextureLockId();

    public void hide(int i) {
        if (i == 0) {
            this.backgroundHomeAlpha = 0.0f;
        } else {
            this.backgroundLockAlpha = 0.0f;
        }
    }

    public void hideAll() {
        if (this.lockAnimator != null) {
            this.lockAnimator.end();
        }
        if (this.backgroundLockAlpha != 0.0f) {
            this.backgroundLockAlpha = 0.0f;
        }
        if (this.homeAnimator != null) {
            this.homeAnimator.end();
        }
        if (this.backgroundHomeAlpha != 0.0f) {
            this.backgroundHomeAlpha = 0.0f;
        }
    }

    @Override
    public void onSurfaceChanged(int i, int i2) {
    }

    @Override
    public void onSurfaceCreated() {
        this.gradientBackground = new GradientBackground(getHomeGradientInputPosition(), getHomeGradientInputColor(), getHomeGridentHeight());
        TangramMapJsonModel tangramMapJsonModelLoadData = this.renderer.getMapDataManager().loadData(getTextureLockId());
        TangramMapModel frame = this.renderer.getMapDataManager().getFrame(getLockBgFileName());
        this.backgroundLock = new LockTextureBackground(frame.rotated, frame.frame.w, frame.frame.h, frame.frame.x, frame.frame.y, tangramMapJsonModelLoadData.meta.size.w, tangramMapJsonModelLoadData.meta.size.h);
        this.textureProgramLock = new TextureShaderProgram(this.context);
        this.colorShaderProgram = new ColorShaderProgram(this.context);
        this.textureLock = this.renderer.getResourceManager().loadTexture(getTextureLockId());
    }

    public void show(int i) {
        if (i == 0) {
            this.backgroundHomeAlpha = 1.0f;
        } else {
            this.backgroundLockAlpha = 1.0f;
        }
    }

    public void showHome() {
        if (this.backgroundLockAlpha != 0.0f) {
            if (this.lockAnimator != null) {
                this.lockAnimator.end();
            }
            this.lockAnimator = this.renderer.getAnimatorManager().createValueAnimator(1.0f, 0.0f).addUpdateListener(new GLValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(GLValueAnimator gLValueAnimator) {
                    float currentValue = gLValueAnimator.getCurrentValue();
                    BackgroundSystem.this.backgroundLockAlpha = currentValue;
                    BackgroundSystem.this.backgroundLockScale = 1.0f + currentValue;
                }
            }).setDuration(600L);
            this.lockAnimator.start();
        }
        if (this.backgroundHomeAlpha != 1.0f) {
            if (this.homeAnimator != null) {
                this.homeAnimator.end();
            }
            this.homeAnimator = this.renderer.getAnimatorManager().createValueAnimator(0.0f, 1.0f).addUpdateListener(new GLValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(GLValueAnimator gLValueAnimator) {
                    float currentValue = gLValueAnimator.getCurrentValue();
                    BackgroundSystem.this.backgroundHomeAlpha = currentValue;
                    BackgroundSystem.this.backgroundLockScale = 1.0f + currentValue;
                }
            }).setDuration(600L);
            this.homeAnimator.start();
        }
    }

    public void showLock() {
        this.backgroundLockScale = 1.0f;
        if (this.backgroundHomeAlpha != 0.0f) {
            if (this.homeAnimator != null) {
                this.homeAnimator.end();
            }
            this.homeAnimator = this.renderer.getAnimatorManager().createValueAnimator(this.backgroundHomeAlpha, 0.0f).addUpdateListener(new GLValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(GLValueAnimator gLValueAnimator) {
                    BackgroundSystem.this.backgroundHomeAlpha = gLValueAnimator.getCurrentValue();
                }
            }).setDuration(1333L).setInterpolator(new SineOut33());
            this.homeAnimator.start();
        }
        if (this.backgroundLockAlpha != 1.0f) {
            if (this.lockAnimator != null) {
                this.lockAnimator.end();
            }
            this.lockAnimator = this.renderer.getAnimatorManager().createValueAnimator(this.backgroundLockAlpha, 1.0f).addUpdateListener(new GLValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(GLValueAnimator gLValueAnimator) {
                    BackgroundSystem.this.backgroundLockAlpha = gLValueAnimator.getCurrentValue();
                }
            }).setDuration(1333L).setInterpolator(new SineOut33());
            this.lockAnimator.start();
        }
    }
}
