package org.wiertelusjey.wallpapers.n8.anim;

import android.animation.Animator;
import android.animation.ValueAnimator;
import android.opengl.GLSurfaceView;
import java.util.ArrayList;

public class GLAnimatorManager implements GLAnimatorFrameListener, GLCalculateHelper.CalculateListener, GLEasingHelper.EasingListener, GLValueAnimator.AnimatorListener {
    static GLAnimatorManager instance;
    ValueAnimator anim;
    GLSurfaceView surfaceView;
    boolean visible = true;
    boolean mIsSleepMode = false;
    boolean isPendingStopEasing = true;
    ArrayList valueAnimatorList = new ArrayList();
    ArrayList easingAnimatorList = new ArrayList();
    ArrayList calculateAnimatorList = new ArrayList();

    public GLAnimatorManager(GLSurfaceView gLSurfaceView) {
        this.surfaceView = gLSurfaceView;
    }

    public void addCalculateFrameListener(GLCalculateHelper gLCalculateHelper) {
        if (this.calculateAnimatorList != null) {
            this.calculateAnimatorList.add(gLCalculateHelper);
        }
    }

    public void addEasingFrameListener(GLEasingHelper gLEasingHelper) {
        if (this.easingAnimatorList != null) {
            this.easingAnimatorList.add(gLEasingHelper);
        }
    }

    public void addValueAnimFrameListener(GLValueAnimator gLValueAnimator) {
        if (this.valueAnimatorList != null) {
            this.valueAnimatorList.add(gLValueAnimator);
        }
    }

    public GLCalculateHelper createCalculateHelper() {
        if (this.calculateAnimatorList != null) {
            this.calculateAnimatorList.clear();
        }
        GLCalculateHelper gLCalculateHelper = new GLCalculateHelper();
        addCalculateFrameListener(gLCalculateHelper);
        gLCalculateHelper.addListener(this);
        return gLCalculateHelper;
    }

    public GLEasingHelper createEasingHelper() {
        if (this.easingAnimatorList != null) {
            this.easingAnimatorList.clear();
        }
        GLEasingHelper gLEasingHelper = new GLEasingHelper();
        addEasingFrameListener(gLEasingHelper);
        gLEasingHelper.addListener(this);
        return gLEasingHelper;
    }

    public GLValueAnimator createValueAnimator(float f, float f2) {
        GLValueAnimator gLValueAnimatorOfFloat = GLValueAnimator.ofFloat(f, f2);
        addValueAnimFrameListener(gLValueAnimatorOfFloat);
        gLValueAnimatorOfFloat.addListener(this);
        return gLValueAnimatorOfFloat;
    }

    public void doFrame() {
        for (int i = 0; i < this.valueAnimatorList.size(); i++) {
            ((GLValueAnimator) this.valueAnimatorList.get(i)).doFrame();
        }
        for (int i2 = 0; i2 < this.easingAnimatorList.size(); i2++) {
            ((GLEasingHelper) this.easingAnimatorList.get(i2)).doFrame();
        }
        for (int i3 = 0; i3 < this.calculateAnimatorList.size(); i3++) {
            ((GLCalculateHelper) this.calculateAnimatorList.get(i3)).doFrame();
        }
        if (this.surfaceView != null) {
            this.surfaceView.requestRender();
        }
    }

    @Override
    public void onAnimationEnd(GLValueAnimator gLValueAnimator) {
        removeValueAnimFrameListener(gLValueAnimator);
        stopIfNoNeedUpdate();
    }

    @Override
    public void onAnimationStart(GLValueAnimator gLValueAnimator) {
        startAnim();
    }

    @Override
    public void onCalculateStart(GLCalculateHelper gLCalculateHelper) {
    }

    @Override
    public void onEasingEnd(GLEasingHelper gLEasingHelper) {
        if (this.isPendingStopEasing) {
            stopIfNoNeedUpdate();
        }
    }

    @Override
    public void onEasingStart(GLEasingHelper gLEasingHelper) {
    }

    public void removeValueAnimFrameListener(GLValueAnimator gLValueAnimator) {
        if (this.valueAnimatorList != null) {
            this.valueAnimatorList.remove(gLValueAnimator);
        }
    }

    public void resetAll() {
        if (this.anim != null) {
            this.anim.pause();
            this.anim = null;
        }
        if (this.valueAnimatorList != null) {
            this.valueAnimatorList.clear();
        }
        if (this.easingAnimatorList != null) {
            this.easingAnimatorList.clear();
        }
        if (this.calculateAnimatorList != null) {
            this.calculateAnimatorList.clear();
        }
        instance = null;
    }

    public void setIsSleepMode(boolean z) {
        this.mIsSleepMode = z;
    }

    public void setVisible(boolean z) {
        this.visible = z;
        if (z) {
            if (this.anim == null || !this.anim.isPaused()) {
                return;
            }
            this.anim.resume();
            return;
        }
        if (this.anim == null || !this.anim.isRunning()) {
            return;
        }
        this.anim.pause();
    }

    public void startAnim() {
        if (this.anim == null) {
            this.anim = ValueAnimator.ofFloat(0.0f, 1.0f);
            this.anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    if (GLAnimatorManager.this.visible || GLAnimatorManager.this.mIsSleepMode) {
                        GLAnimatorManager.this.doFrame();
                    }
                }
            });
            this.anim.addListener(new Animator.AnimatorListener() {
                @Override
                public void onAnimationCancel(Animator animator) {
                }

                @Override
                public void onAnimationEnd(Animator animator) {
                }

                @Override
                public void onAnimationRepeat(Animator animator) {
                }

                @Override
                public void onAnimationStart(Animator animator) {
                }
            });
            this.anim.setDuration(1000L);
            this.anim.setRepeatMode(2);
            this.anim.setRepeatCount(-1);
        }
        if (this.anim.isPaused()) {
            this.anim.resume();
        } else {
            this.anim.start();
        }
    }

    public void stopIfNoNeedUpdate() {
        if (this.anim == null || this.valueAnimatorList.size() > 0) {
            return;
        }
        boolean z = true;
        for (int i = 0; i < this.easingAnimatorList.size(); i++) {
            if (!((GLEasingHelper) this.easingAnimatorList.get(i)).isPaused) {
                z = false;
                break;
            }
        }
        for (int i2 = 0; i2 < this.calculateAnimatorList.size(); i2++) {
            if (!((GLCalculateHelper) this.calculateAnimatorList.get(i2)).getIsPaused()) {
                z = false;
            }
        }
        if (z) {
            this.anim.pause();
        }
    }
}
