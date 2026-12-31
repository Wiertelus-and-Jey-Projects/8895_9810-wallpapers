package org.wiertelusjey.wallpapers.anim;

import android.os.SystemClock;
import java.util.ArrayList;

public class GLEasingHelper implements GLAnimatorFrameListener {
    long beforeTime;
    ArrayList<GLEasingUpdateListener> listeners;
    long now;
    float easing = 0.1f;
    float friction = 0.95f;
    float spring = 0.1f;
    float minDiffer = 1.0f;
    boolean isStarted = false;
    boolean isPaused = false;
    ArrayList<EasingListener> mListeners = null;
    float frameRate = 20.0f;
    float targetValue = 0.0f;
    float currentValue = 0.0f;

    public interface EasingListener {
        void onEasingEnd(GLEasingHelper gLEasingHelper);

        void onEasingStart(GLEasingHelper gLEasingHelper);
    }

    public GLEasingHelper addListener(EasingListener listener) {
        if (this.mListeners == null) {
            this.mListeners = new ArrayList<>();
        }
        this.mListeners.add(listener);
        return this;
    }

    public GLEasingHelper addUpdateListener(GLEasingUpdateListener listener) {
        if (this.listeners == null) {
            this.listeners = new ArrayList<>();
        }
        if (!this.listeners.contains(listener)) {
            this.listeners.add(listener);
        }
        return this;
    }

    public GLEasingHelper setEasing(float value) {
        this.easing = value;
        return this;
    }

    public GLEasingHelper setMinDiffer(float value) {
        this.minDiffer = value;
        return this;
    }

    public GLEasingHelper setCurrentValue(float value) {
        this.currentValue = value;
        return this;
    }

    public GLEasingHelper setTargetValue(float value) {
        this.targetValue = value;
        return this;
    }

    public GLEasingHelper setTargetValue(float value, boolean forceStart) {
        this.targetValue = value;
        if (forceStart && this.isPaused) {
            start();
        }
        return this;
    }

    public void start() {
        this.isStarted = true;
        this.isPaused = false;
        if (this.mListeners == null || !this.isPaused) {
            return;
        }
        for (int i = 0; i < this.mListeners.size(); i++) {
            this.mListeners.get(i).onEasingStart(this);
        }
    }

    public void pause() {
        this.isPaused = true;
    }

    public void doFrame() {
        this.now = SystemClock.uptimeMillis();
        invalidateData();
        this.beforeTime = this.now;
    }

    private void invalidateData() {
        if (this.beforeTime == 0 || this.isPaused) {
            return;
        }
        float term = (this.now - this.beforeTime) / this.frameRate;
        if (term > 1.0f) {
            term = 1.0f;
        }
        float d = (this.targetValue - this.currentValue) * term;
        if (d == 0.0f) {
            return;
        }
        if (Math.abs(d) < this.minDiffer) {
            this.currentValue = this.targetValue;
        } else {
            this.currentValue += this.easing * d;
        }
        int i = 0;
        if (this.listeners != null) {
            for (int i2 = 0; i2 < this.listeners.size(); i2++) {
                this.listeners.get(i2).onUpdateCurrentValue(this.currentValue);
            }
        }
        if (this.currentValue == this.targetValue) {
            pause();
        } else {
            this.isPaused = false;
        }
        if (this.mListeners == null || !this.isPaused) {
            return;
        }
        while (true) {
            int i3 = i;
            if (i3 < this.mListeners.size()) {
                this.mListeners.get(i3).onEasingEnd(this);
                i = i3 + 1;
            } else {
                return;
            }
        }
    }
}
