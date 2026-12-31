package org.wiertelusjey.wallpapers.n8.smoke;

import android.content.Context;
import android.os.Handler;
import android.util.Log;
import org.wiertelusjey.wallpapers.n8.anim.GLValueAnimator;
import org.wiertelusjey.wallpapers.n8.GalaxyRenderLifeCycleListener;
import org.wiertelusjey.wallpapers.n8.GalaxyRenderer;
import org.wiertelusjey.wallpapers.n8.background.GradientBackground;
import org.wiertelusjey.wallpapers.n8.common.ColorShaderProgram;
import org.wiertelusjey.wallpapers.n8.common.Constants;
import org.wiertelusjey.wallpapers.sine.SineOut33;

public abstract class SmokeSystem implements GalaxyRenderLifeCycleListener {
    private ColorShaderProgram colorShaderProgram;
    Context context;
    GalaxyRenderer renderer;
    GLValueAnimator showAnimator;
    int index = 0;
    public float targetSmokeAlpha = 0.0f;
    public GradientBackground[] smokeList = new GradientBackground[3];
    boolean mPlugged = false;
    Handler handler = new Handler();
    Runnable hideRunnable = new Runnable() {
        @Override
        public void run() {
            SmokeSystem.this.hideSmoke();
        }
    };

    public SmokeSystem(Context context, GalaxyRenderer galaxyRenderer) {
        this.context = context;
        this.renderer = galaxyRenderer;
    }

    public void draw(float[] fArr) {
        if (this.targetSmokeAlpha == 0.0f) {
            return;
        }
        this.colorShaderProgram.useProgram();
        for (int i = 0; i < this.smokeList.length; i++) {
            if (i == this.index) {
                this.colorShaderProgram.setUniforms(fArr, this.targetSmokeAlpha);
            } else {
                this.colorShaderProgram.setUniforms(fArr, 0.0f);
            }
            this.smokeList[i].bindData(this.colorShaderProgram);
            this.smokeList[i].draw();
        }
    }

    protected abstract float[][][] getInputColor();

    protected abstract float getInputHeight();

    protected abstract float[][] getInputPosition();

    public void hideSmoke() {
        this.handler.removeCallbacks(this.hideRunnable);
        if (this.targetSmokeAlpha != 0.0f) {
            if (this.showAnimator != null) {
                this.showAnimator.end();
            }
            this.showAnimator = this.renderer.getAnimatorManager().createValueAnimator(1.0f, 0.0f).setDuration(617L).setInterpolator(new SineOut33()).addUpdateListener(new GLValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(GLValueAnimator gLValueAnimator) {
                    SmokeSystem.this.targetSmokeAlpha = gLValueAnimator.getCurrentValue();
                }
            });
            this.showAnimator.start();
        }
    }

    @Override
    public void onSurfaceChanged(int i, int i2) {
    }

    @Override
    public void onSurfaceCreated() {
        float[][] fArr = (float[][]) getInputPosition().clone();
        float[][][] fArr2 = (float[][][]) getInputColor().clone();
        for (int i = 0; i < 3; i++) {
            this.smokeList[i] = new GradientBackground(fArr[i], fArr2[i], getInputHeight());
        }
        this.colorShaderProgram = new ColorShaderProgram(this.context);
    }

    public void setIndex(int i) {
        this.index = i;
    }

    public void setIsPlugged(boolean z) {
        this.mPlugged = z;
    }

    public void showSmoke() {
        if (this.showAnimator != null) {
            this.showAnimator.end();
        }
        this.showAnimator = this.renderer.getAnimatorManager().createValueAnimator(0.0f, 1.0f).setDuration(617L).setInterpolator(new SineOut33()).addUpdateListener(new GLValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(GLValueAnimator gLValueAnimator) {
                SmokeSystem.this.targetSmokeAlpha = gLValueAnimator.getCurrentValue();
            }
        });
        this.showAnimator.start();
        if (this.mPlugged) {
            return;
        }
        this.handler.removeCallbacks(this.hideRunnable);
        this.handler.postDelayed(this.hideRunnable, 60000L);
    }
}
