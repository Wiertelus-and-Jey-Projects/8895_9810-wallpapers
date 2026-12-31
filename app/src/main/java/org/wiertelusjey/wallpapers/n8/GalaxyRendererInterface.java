package org.wiertelusjey.wallpapers.n8;

public interface GalaxyRendererInterface {
    void hide(int i);

    void onAODBgOff();

    void onAutoReset();

    void onDeviceUnlocked();

    void onFlick(int i);

    void onScreenBlack();

    void onScreenOff(boolean z);

    void onScreenOn(boolean z);

    void setHomeParticleAlpha();

    void setLockParticleAlpha();

    void show(int i);
}
