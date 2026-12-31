package org.wiertelusjey.wallpapers.anim;

import java.util.ArrayList;

public class GLCalculateHelper implements GLAnimatorFrameListener {
    ArrayList<GLCalculateUpdateListener> listeners;
    ArrayList<CalculateListener> mListeners = null;

    public interface CalculateListener {
        void onCalculateEnd(GLCalculateHelper gLCalculateHelper);

        void onCalculateStart(GLCalculateHelper gLCalculateHelper);
    }

    public void doFrame() {
        if (this.listeners != null) {
            for (int i = 0; i < this.listeners.size(); i++) {
                this.listeners.get(i).onUpdateCurrentValue(0.0f);
            }
        }
    }

    public GLCalculateHelper addListener(CalculateListener listener) {
        if (this.mListeners == null) {
            this.mListeners = new ArrayList<>();
        }
        this.mListeners.add(listener);
        return this;
    }

    public GLCalculateHelper addUpdateListener(GLCalculateUpdateListener listener) {
        if (this.listeners == null) {
            this.listeners = new ArrayList<>();
        }
        if (!this.listeners.contains(listener)) {
            this.listeners.add(listener);
        }
        return this;
    }

    public void start() {
        if (this.mListeners != null) {
            for (int i = 0; i < this.mListeners.size(); i++) {
                this.mListeners.get(i).onCalculateStart(this);
            }
        }
    }

    public void stop() {
        if (this.mListeners != null) {
            for (int i = 0; i < this.mListeners.size(); i++) {
                this.mListeners.get(i).onCalculateEnd(this);
            }
        }
    }
}
