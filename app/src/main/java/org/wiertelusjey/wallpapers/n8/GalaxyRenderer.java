package org.wiertelusjey.wallpapers.n8;

import android.content.Context;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import android.util.Log;
import org.wiertelusjey.wallpapers.DarkPass;
import org.wiertelusjey.wallpapers.n8.anim.GLEasingHelper;
import org.wiertelusjey.wallpapers.n8.background.BackgroundSystem;
import org.wiertelusjey.wallpapers.n8.common.Constants;
import org.wiertelusjey.wallpapers.n8.common.MatrixHelper;
import org.wiertelusjey.wallpapers.n8.particle.GalaxyParticleSystem;
import org.wiertelusjey.wallpapers.n8.smoke.SmokeSystem;
import org.wiertelusjey.wallpapers.n8.tangram.TangramSystem;
import org.wiertelusjey.wallpapers.n8.theme.ThemeInterface;
import java.util.ArrayList;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class GalaxyRenderer extends GalaxyGyroRenderer implements GalaxyRendererInterface {
    private final float IMAGE_RATIO;
    private final float Z_STATIC_DISTANCE;
    float backgroundScale;
    private BackgroundSystem backgroundSystem;
    float checkScale;
    ArrayList componentList;
    public float height;
    boolean isPortrait;
    public boolean mAODBgOff;
    public Context mContext;
    private GLEasingHelper mEasingHelper;
    public float mRatio;
    float maxRotateParticleDegree;
    float minRotateParticleDegree;
    float mobileKeyboardScale;
    private GalaxyParticleSystem particleSystem;
    public float particleTranslationX;
    public float particleTranslationY;
    public float particleTranslationZ;
    private final float[] projectionMatrix;
    float scaleTriangle;
    private SmokeSystem smokeSystem;
    private TangramSystem tangramSystem;
    public float trangleScale;
    public float trangleTranslationX;
    public float trangleTranslationY;
    private float aodShiftX;
    private float aodShiftY;
    private final float[] viewMatrix;
    private final float[] viewProjectionMatrix;
    public float width;
    private DarkPass darkPass; // Added: dark edition post-process

    public GalaxyRenderer(Context context, GLSurfaceView gLSurfaceView, ThemeInterface themeInterface) {
        super(context, gLSurfaceView);
        this.checkScale = 1.0f;
        this.scaleTriangle = 1.0f;
        this.backgroundScale = 0.96f;
        this.mobileKeyboardScale = 1.0f;
        this.IMAGE_RATIO = 0.48648f;
        this.Z_STATIC_DISTANCE = -2.3f;
        this.isPortrait = true;
        this.projectionMatrix = new float[16];
        this.viewMatrix = new float[16];
        this.viewProjectionMatrix = new float[16];
        this.maxRotateParticleDegree = 0.4f;
        this.minRotateParticleDegree = 0.3f;
        this.trangleScale = 1.0f;
        this.trangleTranslationX = 0.0f;
        this.trangleTranslationY = 0.0f;
        this.particleTranslationX = -0.33f;
        this.particleTranslationY = -0.09f;
        this.particleTranslationZ = 0.0f;
        this.componentList = new ArrayList();
        this.mAODBgOff = false;
        this.mContext = context;
        this.tangramSystem = themeInterface.getTangramSystem(this);
        this.particleSystem = themeInterface.getParticleSystem(this);
        this.backgroundSystem = themeInterface.getHomeBackgroundSystem(this);
        this.smokeSystem = themeInterface.getSmokeSystem(this);
        this.mEasingHelper = this.particleSystem.getEasingHelper();
        this.componentList.add(this.tangramSystem);
        this.componentList.add(this.particleSystem);
        this.componentList.add(this.backgroundSystem);
        this.componentList.add(this.smokeSystem);
    }

    private void drawBackground() {
        float f = 1.0f * this.checkScale;
        float f2 = 0.48648f * f;
        // At least 1: screens taller than the Note 8 would get black edges.
        float f3 = Math.max(1.0f, (this.mRatio * f) / f2);
        this.backgroundSystem.draw(this.viewProjectionMatrix, this.projectionMatrix, this.viewMatrix, f2 * f3, f * f3, -2.3f);
    }

    private void drawParticles() {
        Matrix.setIdentityM(this.viewMatrix, 0);
        Matrix.translateM(this.viewMatrix, 0, this.aodShiftX, this.aodShiftY, 0.0f);
        this.particleSystem.draw(this.viewProjectionMatrix, this.viewMatrix, this.projectionMatrix);
    }

    private void drawSmoke() {
        float f = this.checkScale * 1.0f;
        float f2 = 0.48648f * f;
        // At least 1: screens taller than the Note 8 would get black edges.
        float f3 = Math.max(1.0f, (this.mRatio * f) / f2);
        Matrix.setIdentityM(this.viewMatrix, 0);
        Matrix.translateM(this.viewMatrix, 0, 0.0f, 0.0f, -2.3f);
        Matrix.scaleM(this.viewMatrix, 0, f2 * f3, f * f3, 1.0f);
        Matrix.multiplyMM(this.viewProjectionMatrix, 0, this.projectionMatrix, 0, this.viewMatrix, 0);
        this.smokeSystem.draw(this.viewProjectionMatrix);
    }

    private void drawTriangle() {
        int x = (int) (this.aodShiftX * 500.0f), y = (int) (this.aodShiftY * 500.0f);
        GLES20.glViewport(x, y, (int) this.width, (int) this.height);
        this.tangramSystem.draw(this.projectionMatrix);
        GLES20.glViewport(0, 0, (int) this.width, (int) this.height);
    }


    @Override
    public void beginSensing() {
        super.beginSensing();
        if (this.mEasingHelper != null) {
            this.mEasingHelper.start();
        }
    }

    @Override
    public void hide(int i) {
        this.backgroundSystem.hide(i);
    }

    @Override
    public void onAODBgOff() {
        this.smokeSystem.hideSmoke();
        this.mAODBgOff = true;
    }

    /** Added: the always-on display moves a little, which protects the screen. */
    public void setAodShift(int step) {
        if (step > 0) this.particleSystem.currentOffRotateValue += 0.005f;
        this.aodShiftX = (float) Math.sin(step * 0.01) * 0.015f;
        this.aodShiftY = (float) Math.sin(step * 0.008) * 0.015f;
    }

    @Override
    public void onAutoReset() {
        this.particleSystem.changeAutoResetRotateValue(this.particleSystem.currentAutoResetRotateValue, this.particleSystem.currentAutoResetRotateValue - 0.6f, 10L);
    }

    @Override
    protected void onChangeGyroData(float[] fArr, float[] fArr2) {
        float f = fArr[1] / 10.0f;
        if (!this.isPortrait) {
            f = fArr[0] / 10.0f;
        }
        float f2 = fArr2[1] / 10.0f;
        if (!this.isPortrait) {
            f2 = fArr2[0] / 10.0f;
        }
        if ((this.currentMode == Mode.LOCK || this.currentMode == Mode.HOME) && this.particleSystem != null) {
            this.particleSystem.setCurrentGyroValue(2.0f * f);
        }
        float f3 = 3.0f * f2;
        if (f3 < -1.0f) {
            f3 = -1.0f;
        }
        if (f3 > 1.0f) {
            f3 = 1.0f;
        }
        if (this.currentMode != Mode.LOCK || this.tangramSystem == null) {
            return;
        }
        this.tangramSystem.setGyroMovement(f3);
    }

    public void onCreate() {
    }

    public void onDestroy() {
        super.onDestory();
    }

    @Override
    public void onDeviceUnlocked() {
        this.tangramSystem.hide(true);
        this.smokeSystem.hideSmoke();
        this.particleSystem.changeDeviceUnlockRotateValue(this.particleSystem.currentDeviceUnlockRotateValue, this.particleSystem.currentDeviceUnlockRotateValue + 0.6f, 2000L);
        this.particleSystem.setStatusBarFadeEnable(true);
        this.particleSystem.changeParticleAlpha(this.particleSystem.currentParticleAlphaValue, 1.0f, 1000L);
        this.particleSystem.changeParticlePlusAlpha(this.particleSystem.currentParticlePlusAlphaValue, 1.0f, 1000L);
        this.particleSystem.setMaxRotateDegreeValue(this.minRotateParticleDegree);
        this.particleSystem.makePaticleSmall();
        this.backgroundSystem.showHome();
    }

    @Override
    public void onDrawFrame(GL10 gl10) {
        super.onDrawFrame(gl10);
        GLES20.glClear(17664);
        GLES20.glBlendFunc(770, 771);
        drawBackground();
        drawSmoke();
        drawTriangle();
        drawParticles();
        if (this.darkPass != null) this.darkPass.apply((int) this.width, (int) this.height); // Added: dark edition
    }

    @Override
    public void onFlick(int i) {
        this.particleSystem.changeFlickValue(this.particleSystem.currentFlickValue, this.particleSystem.currentFlickValue - (1.0f * i), 2000L);
    }

    @Override
    public void onScreenBlack() {
        this.smokeSystem.hideSmoke();
        this.particleSystem.hideParticles();
        this.tangramSystem.hide(false);
        this.backgroundSystem.hideAll();
    }

    @Override
    public void onScreenOff(boolean z) {
        this.tangramSystem.hide(false);
        this.smokeSystem.setIsPlugged(z);
        this.smokeSystem.showSmoke();
        this.particleSystem.changeOffRotateValue(this.particleSystem.currentOffRotateValue, this.particleSystem.currentOffRotateValue + 0.3f, 2000L);
        this.particleSystem.makePaticleBig();
        this.particleSystem.setStatusBarFadeEnable(false);
        this.particleSystem.changeParticleAlpha(0.0f, 1.0f, 1000L);
        this.particleSystem.changeParticlePlusAlpha(this.particleSystem.currentParticlePlusAlphaValue, 0.0f, 1000L);
        this.particleSystem.setMaxRotateDegreeValue(this.maxRotateParticleDegree);
        this.backgroundSystem.hideAll();
        this.mAODBgOff = false;
    }

    @Override
    public void onScreenOn(boolean z) {
        this.tangramSystem.show();
        if (z) {
            this.smokeSystem.hideSmoke();
        }
        this.particleSystem.setStatusBarFadeEnable(true);
        this.particleSystem.setMaxRotateDegreeValue(this.maxRotateParticleDegree);
        this.particleSystem.changeOnRotateValue(this.particleSystem.currentOnRotateValue, this.particleSystem.currentOnRotateValue + 0.6f, 2000L);
        this.particleSystem.changeParticleAlpha(this.particleSystem.currentParticleAlphaValue, 1.0f, 1000L);
        this.particleSystem.changeParticlePlusAlpha(this.particleSystem.currentParticlePlusAlphaValue, 1.0f, 1000L);
        this.backgroundSystem.showLock();
        this.particleSystem.makePaticleSmall();
    }

    @Override
    public void onSurfaceChanged(GL10 gl10, int i, int i2) {
        super.onSurfaceChanged(gl10, i, i2);
        GLES20.glViewport(0, 0, i, i2);
        this.isPortrait = i < i2;
        this.mRatio = (float) i / i2;
        MatrixHelper.perspectiveM(this.projectionMatrix, 45.0f, this.mRatio, 1.0f, 8.0f);
        this.width = i;
        this.height = i2;
        if (this.particleSystem != null) {
            this.particleSystem.setParticleSizeDegree(i);
        }
        this.mobileKeyboardScale = 1.0f;
        for (int i3 = 0; i3 < this.componentList.size(); i3++) {
            ((GalaxyRenderLifeCycleListener) this.componentList.get(i3)).onSurfaceChanged(i, i2);
        }
    }

    @Override
    public void onSurfaceCreated(GL10 gl10, EGLConfig eGLConfig) {
        super.onSurfaceCreated(gl10, eGLConfig);
        GLES20.glClearColor(0.0f, 0.0f, 0.0f, 0.0f);
        GLES20.glEnable(3042);
        for (int i = 0; i < this.componentList.size(); i++) {
            ((GalaxyRenderLifeCycleListener) this.componentList.get(i)).onSurfaceCreated();
        }
        this.darkPass = new DarkPass(); // Added: reset handles on new EGL context
    }

    @Override
    public void pauseSensing() {
        super.pauseSensing();
        if (this.mEasingHelper != null) {
            this.mEasingHelper.setTargetValue(this.particleSystem.currentGyroValue);
            this.mEasingHelper.setCurrentValue(this.particleSystem.currentGyroValue);
            this.mEasingHelper.pause();
        }
    }

    @Override
    public void setHomeParticleAlpha() {
        this.particleSystem.setParticleAlpha(0.5f);
        this.particleSystem.setParticlePlusAlpha(0.0f);
    }

    @Override
    public void setLockParticleAlpha() {
        this.particleSystem.setParticleAlpha(1.0f);
        this.particleSystem.setParticlePlusAlpha(1.0f);
    }

    @Override
    public void show(int i) {
        this.backgroundSystem.show(i);
        if (i == 1) {
            this.tangramSystem.show();
        }
    }
}
