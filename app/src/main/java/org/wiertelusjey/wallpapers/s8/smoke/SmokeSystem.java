package org.wiertelusjey.wallpapers.s8.smoke;

import android.content.Context;
import android.opengl.GLSurfaceView;
import android.os.Handler;
import org.wiertelusjey.wallpapers.anim.GLAnimatorManager;
import org.wiertelusjey.wallpapers.anim.GLValueAnimator;
import org.wiertelusjey.wallpapers.s8.background.GradientBackground;
import org.wiertelusjey.wallpapers.s8.common.ColorShaderProgram;
import org.wiertelusjey.wallpapers.sine.SineOut33;

public abstract class SmokeSystem {
    private ColorShaderProgram colorShaderProgram;
    Context context;
    private GLSurfaceView mGlSurfaceView;
    GLValueAnimator showAnimator;
    int index = 0;
    public float targetSmokeAlpha = 0.0f;
    public GradientBackground[] smokeList = new GradientBackground[3];
    Handler handler = new Handler();
    Runnable hideRunnable = new Runnable() {
        @Override
        public void run() {
            SmokeSystem.this.hideSmoke(true);
        }
    };

    protected abstract float[][][] getInputColor();

    protected abstract float getInputHeight();

    protected abstract float[][] getInputPosition();

    public SmokeSystem(Context context) {
        this.context = context;
    }

    public void onSurfaceCreated() {
        float[][] inputPosition = (float[][]) getInputPosition().clone();
        float[][][] inputColor = (float[][][]) getInputColor().clone();
        for (int i = 0; i < 3; i++) {
            this.smokeList[i] = new GradientBackground(inputPosition[i], inputColor[i], getInputHeight());
        }
        this.colorShaderProgram = new ColorShaderProgram(this.context);
    }

    public void setIndex(int value) {
        this.index = value;
    }

    public void showSmoke() {
        if (this.showAnimator != null) {
            this.showAnimator.end();
        }
        this.showAnimator = GLAnimatorManager.getInstance().createValueAnimator(0.0f, 1.0f).setDuration(617L).setInterpolator(new SineOut33()).addUpdateListener(new GLValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(GLValueAnimator animation) {
                float value = animation.getCurrentValue();
                SmokeSystem.this.targetSmokeAlpha = value;
                SmokeSystem.this.invalidate();
            }
        });
        this.showAnimator.start();
        this.handler.removeCallbacks(this.hideRunnable);
        this.handler.postDelayed(this.hideRunnable, 60000L);
    }

    public void hideSmoke(boolean withAnimation) {
        this.handler.removeCallbacks(this.hideRunnable);
        if (this.targetSmokeAlpha != 0.0f) {
            if (this.showAnimator != null) {
                this.showAnimator.end();
            }
            if (withAnimation) {
                this.showAnimator = GLAnimatorManager.getInstance().createValueAnimator(1.0f, 0.0f).setDuration(617L).setInterpolator(new SineOut33()).addUpdateListener(new GLValueAnimator.AnimatorUpdateListener() {
                    @Override
                    public void onAnimationUpdate(GLValueAnimator animation) {
                        float value = animation.getCurrentValue();
                        SmokeSystem.this.targetSmokeAlpha = value;
                        SmokeSystem.this.invalidate();
                    }
                });
                this.showAnimator.start();
            } else {
                this.targetSmokeAlpha = 0.0f;
                invalidate();
            }
        }
    }

    public void draw(float[] viewProjectionMatrix) {
        if (this.targetSmokeAlpha == 0.0f) {
            return;
        }
        this.colorShaderProgram.useProgram();
        for (int i = 0; i < this.smokeList.length; i++) {
            if (i == this.index) {
                this.colorShaderProgram.setUniforms(viewProjectionMatrix, this.targetSmokeAlpha);
            } else {
                this.colorShaderProgram.setUniforms(viewProjectionMatrix, 0.0f);
            }
            this.smokeList[i].bindData(this.colorShaderProgram);
            this.smokeList[i].draw();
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
