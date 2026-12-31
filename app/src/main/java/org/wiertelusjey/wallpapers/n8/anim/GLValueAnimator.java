package org.wiertelusjey.wallpapers.n8.anim;

import android.animation.TimeInterpolator;
import android.os.SystemClock;
import java.util.ArrayList;

public class GLValueAnimator implements GLAnimatorFrameListener {
    float currentValue;
    long duration;
    float fromValue;
    TimeInterpolator interpolator;
    long mStartTime;
    long startDelay;
    float toValue;
    ArrayList mListeners = null;
    ArrayList mUpdateListeners = null;
    boolean isStarted = false;
    boolean isFinished = false;
    boolean isCanceled = false;

    public interface AnimatorListener {
        void onAnimationEnd(GLValueAnimator gLValueAnimator);

        void onAnimationStart(GLValueAnimator gLValueAnimator);
    }

    public interface AnimatorUpdateListener {
        void onAnimationUpdate(GLValueAnimator gLValueAnimator);
    }

    private float interpolator(float f, float f2, float f3, float f4) {
        float f5 = f4 / f3;
        if (f3 <= f4) {
            f5 = 1.0f;
        }
        return this.interpolator == null ? ((f2 - f) * f5) + f : ((f2 - f) * this.interpolator.getInterpolation(f5)) + f;
    }

    public static GLValueAnimator ofFloat(float f, float f2) {
        GLValueAnimator gLValueAnimator = new GLValueAnimator();
        gLValueAnimator.fromValue = f;
        gLValueAnimator.toValue = f2;
        return gLValueAnimator;
    }

    public GLValueAnimator addListener(AnimatorListener animatorListener) {
        if (this.mListeners == null) {
            this.mListeners = new ArrayList();
        }
        this.mListeners.add(animatorListener);
        return this;
    }

    public GLValueAnimator addUpdateListener(AnimatorUpdateListener animatorUpdateListener) {
        if (this.mUpdateListeners == null) {
            this.mUpdateListeners = new ArrayList();
        }
        this.mUpdateListeners.add(animatorUpdateListener);
        return this;
    }

    public void doFrame() {
        if (!this.isFinished && this.isStarted) {
            long jUptimeMillis = SystemClock.uptimeMillis() - this.mStartTime;
            if (jUptimeMillis > this.startDelay) {
                this.currentValue = interpolator(this.fromValue, this.toValue, this.duration, jUptimeMillis - this.startDelay);
                boolean z = this.currentValue == this.toValue;
                if (this.mUpdateListeners != null) {
                    int size = this.mUpdateListeners.size();
                    for (int i = 0; i < size; i++) {
                        ((AnimatorUpdateListener) this.mUpdateListeners.get(i)).onAnimationUpdate(this);
                    }
                }
                if (z) {
                    end();
                }
            }
        }
    }

    public void end() {
        this.isFinished = true;
        this.isStarted = false;
        if (this.mListeners != null) {
            for (int i = 0; i < this.mListeners.size(); i++) {
                ((AnimatorListener) this.mListeners.get(i)).onAnimationEnd(this);
            }
        }
    }

    public float getCurrentValue() {
        return this.currentValue;
    }

    public GLValueAnimator setDuration(long j) {
        this.duration = j;
        return this;
    }

    public GLValueAnimator setInterpolator(TimeInterpolator timeInterpolator) {
        this.interpolator = timeInterpolator;
        return this;
    }

    public void start() {
        this.mStartTime = SystemClock.uptimeMillis();
        this.isStarted = true;
        this.isFinished = false;
        this.isCanceled = false;
        if (this.mListeners != null) {
            for (int i = 0; i < this.mListeners.size(); i++) {
                ((AnimatorListener) this.mListeners.get(i)).onAnimationStart(this);
            }
        }
    }
}
