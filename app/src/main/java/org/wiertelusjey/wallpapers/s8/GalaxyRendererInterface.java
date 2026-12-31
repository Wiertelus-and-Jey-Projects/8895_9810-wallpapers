package org.wiertelusjey.wallpapers.s8;

import android.opengl.GLSurfaceView;

public interface GalaxyRendererInterface {
    void hide(int i);

    void onAODBgOff();

    void onAutoReset();

    void onDeviceUnlocked();

    void onFlick(int i);

    void onScreenBlack();

    void onScreenOff(boolean z);

    void onScreenOn(boolean z);

    void setGlSurfaceView(GLSurfaceView gLSurfaceView);

    void setHomeParticleAlpha();

    void setLockParticleAlpha();

    void show(int i);
}
