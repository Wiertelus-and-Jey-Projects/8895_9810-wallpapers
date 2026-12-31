package org.wiertelusjey.wallpapers.anim;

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
    ArrayList<AnimatorListener> mListeners = null;
    ArrayList<AnimatorUpdateListener> mUpdateListeners = null;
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

    public static GLValueAnimator ofFloat(float fromValue, float toValue) {
        GLValueAnimator anim = new GLValueAnimator();
        anim.fromValue = fromValue;
        anim.toValue = toValue;
        return anim;
    }

    public GLValueAnimator addListener(AnimatorListener listener) {
        if (this.mListeners == null) {
            this.mListeners = new ArrayList<>();
        }
        this.mListeners.add(listener);
        return this;
    }

    public GLValueAnimator addUpdateListener(AnimatorUpdateListener listener) {
        if (this.mUpdateListeners == null) {
            this.mUpdateListeners = new ArrayList<>();
        }
        this.mUpdateListeners.add(listener);
        return this;
    }

    public void start() {
        this.mStartTime = SystemClock.uptimeMillis();
        this.isStarted = true;
        this.isFinished = false;
        this.isCanceled = false;
        if (this.mListeners != null) {
            for (int i = 0; i < this.mListeners.size(); i++) {
                this.mListeners.get(i).onAnimationStart(this);
            }
        }
    }

    public void end() {
        this.isFinished = true;
        this.isStarted = false;
        if (this.mListeners != null) {
            for (int i = 0; i < this.mListeners.size(); i++) {
                this.mListeners.get(i).onAnimationEnd(this);
            }
        }
    }

    public GLValueAnimator setInterpolator(TimeInterpolator interpolator) {
        this.interpolator = interpolator;
        return this;
    }

    private float interpolator(float startPos, float endPos, float totalTime, float currTime) {
        float currentPercent = currTime / totalTime;
        if (totalTime <= currTime) {
            currentPercent = 1.0f;
        }
        if (this.interpolator == null) {
            float result = ((endPos - startPos) * currentPercent) + startPos;
            return result;
        }
        float result2 = endPos - startPos;
        return (result2 * this.interpolator.getInterpolation(currentPercent)) + startPos;
    }

    public void doFrame() {
        if (this.isFinished || !this.isStarted) {
            return;
        }
        long mTime = SystemClock.uptimeMillis() - this.mStartTime;
        if (mTime > this.startDelay) {
            boolean isWillFinish = false;
            this.currentValue = interpolator(this.fromValue, this.toValue, this.duration, mTime - this.startDelay);
            if (this.currentValue == this.toValue) {
                isWillFinish = true;
            }
            if (this.mUpdateListeners != null) {
                int numListeners = this.mUpdateListeners.size();
                for (int i = 0; i < numListeners; i++) {
                    this.mUpdateListeners.get(i).onAnimationUpdate(this);
                }
            }
            if (isWillFinish) {
                end();
            }
        }
    }

    public float getCurrentValue() {
        return this.currentValue;
    }

    public GLValueAnimator setDuration(long duration) {
        this.duration = duration;
        return this;
    }
}
