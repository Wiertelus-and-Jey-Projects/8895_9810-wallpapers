package org.wiertelusjey.wallpapers.s8.background;

import org.wiertelusjey.wallpapers.DarkPass;
import android.content.Context;
import android.opengl.GLSurfaceView;
import android.util.Log;
import org.wiertelusjey.wallpapers.anim.GLAnimatorManager;
import org.wiertelusjey.wallpapers.anim.GLValueAnimator;
import org.wiertelusjey.wallpapers.s8.common.ColorShaderProgram;
import org.wiertelusjey.wallpapers.s8.common.Constants;
import org.wiertelusjey.wallpapers.s8.common.TextureHelper;
import org.wiertelusjey.wallpapers.s8.common.TextureShaderProgram;

public abstract class BackgroundSystem {
    TextureBackground backgroundLock;
    private ColorShaderProgram colorShaderProgram;
    final Context context;
    GradientBackground gradientBackground;
    GLValueAnimator homeAnimator;
    GLValueAnimator lockAnimator;
    GLSurfaceView mGlSurfaceView;
    private int textureLock;
    private TextureShaderProgram textureProgramLock;
    public float backgroundHomeAlpha = 0.0f;
    public float backgroundLockAlpha = 1.0f;

    public abstract float[][] getHomeGradientInputColor();

    public abstract float[] getHomeGradientInputPosition();

    public abstract float getHomeGridentHeight();

    public abstract int getTextureLockId();

    public BackgroundSystem(Context context) {
        this.context = context;
    }

    public void onSurfaceCreated() {
        this.gradientBackground = new GradientBackground(getHomeGradientInputPosition(), getHomeGradientInputColor(), getHomeGridentHeight());
        this.backgroundLock = new TextureBackground();
        this.textureProgramLock = new TextureShaderProgram(this.context);
        this.colorShaderProgram = new ColorShaderProgram(this.context);
        this.textureLock = TextureHelper.loadTexture(this.context, getTextureLockId());
    }

    public void showLock() {
        if (this.backgroundHomeAlpha != 0.0f) {
            if (this.homeAnimator != null) {
                this.homeAnimator.end();
            }
            this.homeAnimator = GLAnimatorManager.getInstance().createValueAnimator(1.0f, 0.0f).addUpdateListener(new GLValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(GLValueAnimator animation) {
                    float value = animation.getCurrentValue();
                    BackgroundSystem.this.backgroundHomeAlpha = value;
                    BackgroundSystem.this.invalidate();
                }
            }).setDuration(600L);
            this.homeAnimator.start();
        }
        if (this.backgroundLockAlpha != 1.0f) {
            if (this.lockAnimator != null) {
                this.lockAnimator.end();
            }
            this.lockAnimator = GLAnimatorManager.getInstance().createValueAnimator(0.0f, 1.0f).addUpdateListener(new GLValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(GLValueAnimator animation) {
                    float value = animation.getCurrentValue();
                    BackgroundSystem.this.backgroundLockAlpha = value;
                    BackgroundSystem.this.invalidate();
                }
            }).setDuration(600L);
            this.lockAnimator.start();
        }
    }

    public void showHome() {
        if (this.backgroundLockAlpha != 0.0f) {
            if (this.lockAnimator != null) {
                this.lockAnimator.end();
            }
            this.lockAnimator = GLAnimatorManager.getInstance().createValueAnimator(1.0f, 0.0f).addUpdateListener(new GLValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(GLValueAnimator animation) {
                    float value = animation.getCurrentValue();
                    BackgroundSystem.this.backgroundLockAlpha = value;
                    BackgroundSystem.this.invalidate();
                }
            }).setDuration(600L);
            this.lockAnimator.start();
        }
        if (this.backgroundHomeAlpha != 1.0f) {
            if (this.homeAnimator != null) {
                this.homeAnimator.end();
            }
            this.homeAnimator = GLAnimatorManager.getInstance().createValueAnimator(0.0f, 1.0f).addUpdateListener(new GLValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(GLValueAnimator animation) {
                    float value = animation.getCurrentValue();
                    BackgroundSystem.this.backgroundHomeAlpha = value;
                    BackgroundSystem.this.invalidate();
                }
            }).setDuration(600L);
            this.homeAnimator.start();
        }
    }

    public void hideAll() {
        if (this.lockAnimator != null) {
            this.lockAnimator.end();
        }
        if (this.backgroundLockAlpha != 0.0f) {
            this.backgroundLockAlpha = 0.0f;
            invalidate();
        }
        if (this.homeAnimator != null) {
            this.homeAnimator.end();
        }
        if (this.backgroundHomeAlpha != 0.0f) {
            this.backgroundHomeAlpha = 0.0f;
            invalidate();
        }
    }

    public void hide(int flag) {
        if (flag == 0) {
            this.backgroundHomeAlpha = 0.0f;
        } else {
            this.backgroundLockAlpha = 0.0f;
        }
        invalidate();
    }

    public void show(int flag) {
        if (flag == 0) {
            this.backgroundHomeAlpha = 1.0f;
        } else {
            this.backgroundLockAlpha = 1.0f;
        }
        invalidate();
    }

    public void draw(float[] viewProjectionMatrix) {
        if (DarkPass.black) return; // Added: black edition, only the parts on it
        if (this.backgroundLockAlpha == 0.0f && this.backgroundHomeAlpha == 0.0f) {
            return;
        }
        if (this.backgroundLockAlpha != 0.0f) {
            this.textureProgramLock.useProgram();
            // Changed from the original: while both are visible, the lower one stays
            // solid. Two half transparent pictures let the black behind shine through.
            float alpha = this.backgroundHomeAlpha != 0.0f ? 1.0f : this.backgroundLockAlpha;
            this.textureProgramLock.setUniforms(viewProjectionMatrix, this.textureLock, alpha);
            this.backgroundLock.bindData(this.textureProgramLock);
            this.backgroundLock.draw();
        }
        if (this.backgroundHomeAlpha != 0.0f) {
            this.colorShaderProgram.useProgram();
            this.colorShaderProgram.setUniforms(viewProjectionMatrix, this.backgroundHomeAlpha);
            this.gradientBackground.bindData(this.colorShaderProgram);
            this.gradientBackground.draw();
        }
    }

    public void setGlSurfaceView(GLSurfaceView view) {
        this.mGlSurfaceView = view;
    }

    public void invalidate() {
        if (this.mGlSurfaceView != null) {
            this.mGlSurfaceView.requestRender();
        }
    }
}
