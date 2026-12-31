package org.wiertelusjey.wallpapers.n8.anim;

import java.util.ArrayList;

public class GLCalculateHelper implements GLAnimatorFrameListener {
    ArrayList listeners;
    ArrayList mListeners = null;
    boolean isPaused = true;

    public interface CalculateListener {
        void onCalculateStart(GLCalculateHelper gLCalculateHelper);
    }

    public GLCalculateHelper addListener(CalculateListener calculateListener) {
        if (this.mListeners == null) {
            this.mListeners = new ArrayList();
        }
        this.mListeners.add(calculateListener);
        return this;
    }

    public GLCalculateHelper addUpdateListener(GLCalculateUpdateListener gLCalculateUpdateListener) {
        if (this.listeners == null) {
            this.listeners = new ArrayList();
        }
        if (!this.listeners.contains(gLCalculateUpdateListener)) {
            this.listeners.add(gLCalculateUpdateListener);
        }
        return this;
    }

    public void doFrame() {
        if (this.listeners != null) {
            for (int i = 0; i < this.listeners.size(); i++) {
                ((GLCalculateUpdateListener) this.listeners.get(i)).onUpdateCurrentValue(0.0f);
            }
        }
    }

    public boolean getIsPaused() {
        return this.isPaused;
    }

    public void pause() {
        this.isPaused = true;
    }

    public void start() {
        if (this.mListeners != null) {
            for (int i = 0; i < this.mListeners.size(); i++) {
                ((CalculateListener) this.mListeners.get(i)).onCalculateStart(this);
            }
        }
        this.isPaused = false;
    }
}
