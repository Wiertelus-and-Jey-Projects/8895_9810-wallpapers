package org.wiertelusjey.wallpapers.anim;

import android.animation.Animator;
import android.animation.ValueAnimator;
import android.opengl.GLSurfaceView;
import android.util.Log;
import java.util.ArrayList;

public class GLAnimatorManager implements GLAnimatorFrameListener, GLCalculateHelper.CalculateListener, GLEasingHelper.EasingListener, GLValueAnimator.AnimatorListener {
    static GLAnimatorManager instance;
    ValueAnimator anim;
    ArrayList<GLCalculateHelper> calculateAnimatorList;
    ArrayList<GLEasingHelper> easingAnimatorList;
    GLSurfaceView surfaceView;
    ArrayList<GLValueAnimator> valueAnimatorList;
    String TAG = getClass().getSimpleName();
    boolean visible = false;
    boolean isPendingStopEasing = true;
    boolean needKeepUpdate = false;

    public void setVisible(boolean visible) {
        this.visible = visible;
        if (visible) {
            if (this.anim != null && this.anim.isPaused()) {
                this.anim.resume();
                return;
            }
            return;
        }
        if (this.anim != null && this.anim.isRunning()) {
            this.anim.pause();
        }
    }

    public static GLAnimatorManager getInstance() {
        if (instance == null) {
            instance = new GLAnimatorManager();
            instance.valueAnimatorList = new ArrayList<>();
            instance.easingAnimatorList = new ArrayList<>();
            instance.calculateAnimatorList = new ArrayList<>();
        }
        return instance;
    }

    public void addValueAnimFrameListener(GLValueAnimator listener) {
        if (this.valueAnimatorList != null) {
            this.valueAnimatorList.add(listener);
        }
    }

    public void removeValueAnimFrameListener(GLValueAnimator listener) {
        if (this.valueAnimatorList != null) {
            this.valueAnimatorList.remove(listener);
        }
    }

    public GLValueAnimator createValueAnimator(float from, float to) {
        GLValueAnimator animator = GLValueAnimator.ofFloat(from, to);
        addValueAnimFrameListener(animator);
        animator.addListener(this);
        return animator;
    }

    public void addCalculateFrameListener(GLCalculateHelper listener) {
        if (this.calculateAnimatorList != null) {
            this.calculateAnimatorList.add(listener);
        }
    }

    public void addEasingFrameListener(GLEasingHelper listener) {
        if (this.easingAnimatorList != null) {
            this.easingAnimatorList.add(listener);
        }
    }

    public GLEasingHelper createEasingHelper() {
        if (this.easingAnimatorList != null) {
            this.easingAnimatorList.clear();
        }
        GLEasingHelper helper = new GLEasingHelper();
        addEasingFrameListener(helper);
        helper.addListener(this);
        return helper;
    }

    public GLCalculateHelper createCalculateHelper() {
        if (this.calculateAnimatorList != null) {
            this.calculateAnimatorList.clear();
        }
        GLCalculateHelper helper = new GLCalculateHelper();
        addCalculateFrameListener(helper);
        helper.addListener(this);
        return helper;
    }

    public void startAnim() {
        if (this.anim == null) {
            this.anim = ValueAnimator.ofFloat(0.0f, 1.0f);
            this.anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    GLAnimatorManager.this.doFrame();
                }
            });
            this.anim.addListener(new Animator.AnimatorListener() {
                @Override // android.animation.Animator.AnimatorListener
                public void onAnimationStart(Animator animator) {
                }

                @Override // android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                }

                @Override // android.animation.Animator.AnimatorListener
                public void onAnimationCancel(Animator animator) {
                }

                @Override // android.animation.Animator.AnimatorListener
                public void onAnimationRepeat(Animator animator) {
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

    public void pauseAnim() {
        if (this.anim != null) {
            this.anim.pause();
        }
    }

    public void doFrame() {
        for (int i = 0; i < this.valueAnimatorList.size(); i++) {
            this.valueAnimatorList.get(i).doFrame();
        }
        for (int i2 = 0; i2 < this.easingAnimatorList.size(); i2++) {
            this.easingAnimatorList.get(i2).doFrame();
        }
        for (int i3 = 0; i3 < this.calculateAnimatorList.size(); i3++) {
            this.calculateAnimatorList.get(i3).doFrame();
        }
        if (this.surfaceView != null) {
            this.surfaceView.requestRender();
        }
    }

    @Override // org.wiertelusjey.wallpapers.anim.GLValueAnimator.AnimatorListener
    public void onAnimationStart(GLValueAnimator animation) {
        startAnim();
    }

    @Override // org.wiertelusjey.wallpapers.anim.GLValueAnimator.AnimatorListener
    public void onAnimationEnd(GLValueAnimator animation) {
        removeValueAnimFrameListener(animation);
        stopIfNoNeedUpdate();
    }

    @Override // org.wiertelusjey.wallpapers.anim.GLEasingHelper.EasingListener
    public void onEasingStart(GLEasingHelper animation) {
    }

    @Override // org.wiertelusjey.wallpapers.anim.GLEasingHelper.EasingListener
    public void onEasingEnd(GLEasingHelper animation) {
        if (this.isPendingStopEasing) {
            stopIfNoNeedUpdate();
        }
    }

    public void stopIfNoNeedUpdate() {
        if (this.anim != null) {
            if (this.needKeepUpdate || this.valueAnimatorList.size() > 0) {
                return;
            }
            boolean needStop = true;
            for (int i = 0; i < this.easingAnimatorList.size(); i++) {
                if (!this.easingAnimatorList.get(i).isPaused) {
                    needStop = false;
                    break;
                }
            }
            if (needStop) {
                this.anim.pause();
            }
        }
    }

    @Override // org.wiertelusjey.wallpapers.anim.GLCalculateHelper.CalculateListener
    public void onCalculateStart(GLCalculateHelper animation) {
        this.needKeepUpdate = true;
    }

    @Override // org.wiertelusjey.wallpapers.anim.GLCalculateHelper.CalculateListener
    public void onCalculateEnd(GLCalculateHelper animation) {
        this.needKeepUpdate = false;
        stopIfNoNeedUpdate();
    }
}
