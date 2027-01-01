package org.wiertelusjey.wallpapers.s8;

import android.content.Context;
import android.content.res.Configuration;
import android.opengl.GLES30;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import android.util.Log;
import org.wiertelusjey.wallpapers.DarkPass;
import org.wiertelusjey.wallpapers.anim.GLAnimatorManager;
import org.wiertelusjey.wallpapers.anim.GLEasingHelper;
import org.wiertelusjey.wallpapers.s8.background.BackgroundSystem;
import org.wiertelusjey.wallpapers.s8.common.Constants;
import org.wiertelusjey.wallpapers.s8.common.MatrixHelper;
import org.wiertelusjey.wallpapers.s8.particle.GalaxyParticleSystem;
import org.wiertelusjey.wallpapers.s8.smoke.SmokeSystem;
import org.wiertelusjey.wallpapers.s8.tangram.TangramSystem;
import org.wiertelusjey.wallpapers.s8.theme.ThemeInterface;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class GalaxyRenderer extends GalaxyGyroRenderer implements GalaxyRendererInterface {
    private final float IMAGE_RATIO;
    private final float Z_STATIC_DISTANCE;
    float backgroundScale;
    private BackgroundSystem backgroundSystem;
    float checkScale;
    public float height;
    boolean isPortrait;
    public boolean mAODBgOff;
    public Context mContext;
    private GLEasingHelper mEasingHelper;
    public float mRatio;
    float mobileKeyboardScale;
    private GalaxyParticleSystem particleSystem;
    public float particleTranslationX;
    public float particleTranslationY;
    public float particleTranslationZ;
    private final float[] projectionMatrix;
    float scaleTriangle;
    private SmokeSystem smokeSystem;
    private TangramSystem tangramSystem;
    private ThemeInterface theme;
    public float trangleScale;
    public float trangleTranslationX;
    public float trangleTranslationY;
    private float aodShiftX;
    private float aodShiftY;
    private final float[] viewMatrix;
    private final float[] viewProjectionMatrix;
    public float width;
    private DarkPass darkPass; // Added: dark edition post-process

    @Override
    protected void onChangeGyroData(float[] data) {
        float value = data[1];
        if (!this.isPortrait) {
            value = data[0];
        }
        if (value < -1.0f) {
            value = -1.0f;
        }
        if (value > 1.0f) {
            value = 1.0f;
        }
        if (this.tangramSystem != null) {
            this.tangramSystem.setGyroMovement(value);
        }
        if (this.particleSystem != null) {
            this.particleSystem.setCurrentGyroValue(2.0f * value);
        }
    }

    public void onCreate() {
    }

    public GalaxyRenderer(Context context, ThemeInterface theme) {
        super(context);
        this.checkScale = 1.0f;
        this.scaleTriangle = 2.8f;
        this.backgroundScale = 0.96f;
        this.mobileKeyboardScale = 1.0f;
        this.IMAGE_RATIO = 0.48648f;
        this.Z_STATIC_DISTANCE = -2.3f;
        this.isPortrait = true;
        this.projectionMatrix = new float[16];
        this.viewMatrix = new float[16];
        this.viewProjectionMatrix = new float[16];
        this.trangleScale = 0.87f;
        this.trangleTranslationX = 0.03f;
        this.trangleTranslationY = 0.0f;
        this.particleTranslationX = -0.33f;
        this.particleTranslationY = -0.14f;
        this.particleTranslationZ = 0.0f;
        this.mAODBgOff = false;
        this.theme = theme;
        this.mContext = context;
        this.tangramSystem = theme.getTangramSystem();
        this.particleSystem = theme.getParticleSystem();
        this.backgroundSystem = theme.getHomeBackgroundSystem();
        this.smokeSystem = theme.getSmokeSystem();
        this.mEasingHelper = this.particleSystem.getEasingHelper();
    }

    @Override
    public void onSurfaceCreated(GL10 gl10, EGLConfig eglConfig) {
        super.onSurfaceCreated(gl10, eglConfig);
        GLES30.glClearColor(0.0f, 0.0f, 0.0f, 0.0f);
        GLES30.glEnable(3042);
        this.tangramSystem.onSurfaceCreated();
        this.particleSystem.onSurfaceCreated();
        this.smokeSystem.onSurfaceCreated();
        this.backgroundSystem.onSurfaceCreated();
        this.darkPass = new DarkPass(); // Added: reset handles on new EGL context
    }

    @Override
    public void onSurfaceChanged(GL10 gl10, int width, int height) {
        super.onSurfaceChanged(gl10, width, height);
        GLES30.glViewport(0, 0, width, height);
        this.isPortrait = width < height;
        this.mRatio = (float) width / height;
        MatrixHelper.perspectiveM(this.projectionMatrix, 45.0f, this.mRatio, 1.0f, 10.0f);
        this.width = width;
        this.height = height;
        if (this.particleSystem != null) {
            this.particleSystem.setParticleSizeDegree(width);
        }
        this.mobileKeyboardScale = 1.0f;
    }


    @Override
    public void onDrawFrame(GL10 gl10) {
        super.onDrawFrame(gl10);
        GLES30.glClear(16384);
        GLES30.glBlendFunc(770, 771);
        drawBackground();
        drawSmoke();
        GLES30.glBlendFunc(1, 771);
        drawTriangle();
        GLES30.glBlendFunc(770, 771);
        drawParticles();
        if (this.darkPass != null) this.darkPass.apply((int) this.width, (int) this.height); // Added: dark edition
    }

    public void onDestroy() {
    }

    private void drawSmoke() {
        float totalBackgroundScale = this.backgroundScale * this.checkScale;
        float sw = this.mRatio * totalBackgroundScale;
        float iw = 0.48648f * totalBackgroundScale;
        // At least 1: screens taller than the S8 would get black edges.
        float multiple = Math.max(1.0f, sw / iw);
        Matrix.setIdentityM(this.viewMatrix, 0);
        Matrix.translateM(this.viewMatrix, 0, 0.0f, 0.0f, -2.3f);
        Matrix.scaleM(this.viewMatrix, 0, iw * multiple, totalBackgroundScale * multiple, 1.0f);
        Matrix.multiplyMM(this.viewProjectionMatrix, 0, this.projectionMatrix, 0, this.viewMatrix, 0);
        this.smokeSystem.draw(this.viewProjectionMatrix);
    }

    private void drawParticles() {
        Matrix.setIdentityM(this.viewMatrix, 0);
        float landScale = 1.0f + (0.6f * ((this.mRatio / 0.48648f) - 1.0f));
        float leftRight = this.particleTranslationX + 1.2f;
        if (!this.particleSystem.isRight) {
            leftRight = -(1.2f + this.particleTranslationX);
        }
        Matrix.translateM(this.viewMatrix, 0, this.checkScale * leftRight * landScale + this.aodShiftX, (0.5f + this.particleTranslationY) * this.checkScale + this.aodShiftY, (-5.0f) + this.particleTranslationZ);
        Matrix.scaleM(this.viewMatrix, 0, this.checkScale * landScale, this.checkScale * landScale, 2.0f * this.checkScale);
        this.particleSystem.draw(this.viewProjectionMatrix, this.viewMatrix, this.projectionMatrix);
    }

    private void drawBackground() {
        float totalBackgroundScale = this.backgroundScale * this.checkScale;
        float sw = this.mRatio * totalBackgroundScale;
        float iw = 0.48648f * totalBackgroundScale;
        // At least 1: screens taller than the S8 would get black edges.
        float multiple = Math.max(1.0f, sw / iw);
        Matrix.setIdentityM(this.viewMatrix, 0);
        Matrix.translateM(this.viewMatrix, 0, 0.0f, 0.0f, -2.3f);
        Matrix.scaleM(this.viewMatrix, 0, iw * multiple, totalBackgroundScale * multiple, 1.0f);
        Matrix.multiplyMM(this.viewProjectionMatrix, 0, this.projectionMatrix, 0, this.viewMatrix, 0);
        this.backgroundSystem.draw(this.viewProjectionMatrix);
    }

    private void drawTriangle() {
        // Added: on wide screens the stripes grow like the particles, or they would end in the middle.
        float landScale = Math.max(1.0f, 1.0f + (0.6f * ((this.mRatio / 0.48648f) - 1.0f)));
        float scale = this.scaleTriangle * this.checkScale * this.trangleScale * this.mobileKeyboardScale * landScale;
        this.tangramSystem.wide = Math.max(0.0f, Math.min(1.0f, (this.mRatio / 0.48648f - 1.0f) / 0.8f));
        this.tangramSystem.draw(this.viewProjectionMatrix, this.viewMatrix, this.projectionMatrix, scale, this.trangleTranslationX + this.aodShiftX, this.trangleTranslationY + this.aodShiftY);
    }

    @Override
    public void onScreenOn(boolean withSmoke) {
        GLAnimatorManager.getInstance().startAnim();
        this.tangramSystem.show(true);
        if (withSmoke) {
            this.smokeSystem.hideSmoke(true);
        }
        this.particleSystem.setMaxRotateDegreeValue(this.particleSystem.rotateDegreeLock);
        if (this.particleSystem.isRight) {
            this.particleSystem.changeOnRotateValue(this.particleSystem.currentOnRotateValue, this.particleSystem.currentOnRotateValue + 10.0f, 2000L);
        } else {
            this.particleSystem.changeOnRotateValue(this.particleSystem.currentOnRotateValue, this.particleSystem.currentOnRotateValue - 10.0f, 2000L);
        }
        this.particleSystem.changeParticleAlpha(this.particleSystem.currentParticleAlphaValue, 0.8f, 1000L);
        this.particleSystem.changeParticlePlusAlpha(this.particleSystem.currentParticlePlusAlphaValue, 1.0f, 1000L);
        this.backgroundSystem.showLock();
        this.particleSystem.makePaticleSmall();
    }

    @Override
    public void onScreenOff(boolean withSmoke) {
        GLAnimatorManager.getInstance().pauseAnim();
        this.tangramSystem.hide(false);
        if (withSmoke) {
            this.smokeSystem.showSmoke();
        }
        if (this.particleSystem.isRight) {
            this.particleSystem.changeOffRotateValue(this.particleSystem.currentOffRotateValue, this.particleSystem.currentOffRotateValue + 10.0f, 2000L);
        } else {
            this.particleSystem.changeOffRotateValue(this.particleSystem.currentOffRotateValue, this.particleSystem.currentOffRotateValue - 10.0f, 2000L);
        }
        this.particleSystem.makePaticleBig();
        this.particleSystem.changeParticleAlpha(this.particleSystem.currentParticleAlphaValue, 0.8f, 1000L);
        this.particleSystem.changeParticlePlusAlpha(this.particleSystem.currentParticlePlusAlphaValue, 1.0f, 1000L);
        this.particleSystem.setMaxRotateDegreeValue(this.particleSystem.rotateDegreeAod);
        this.backgroundSystem.hideAll();
        this.mAODBgOff = false;
    }

    @Override
    public void onScreenBlack() {
        GLAnimatorManager.getInstance().pauseAnim();
        this.smokeSystem.hideSmoke(false);
        this.particleSystem.hideParticles();
        this.tangramSystem.hide(false);
        this.backgroundSystem.hideAll();
    }

    @Override
    public void onDeviceUnlocked() {
        this.tangramSystem.hide(true);
        this.smokeSystem.hideSmoke(true);
        if (this.particleSystem.isRight) {
            this.particleSystem.changeDeviceUnlockRotateValue(this.particleSystem.currentDeviceUnlockRotateValue, this.particleSystem.currentDeviceUnlockRotateValue + 10.0f, 2000L);
        } else {
            this.particleSystem.changeDeviceUnlockRotateValue(this.particleSystem.currentDeviceUnlockRotateValue, this.particleSystem.currentDeviceUnlockRotateValue - 10.0f, 2000L);
        }
        this.particleSystem.changeParticleAlpha(this.particleSystem.currentParticleAlphaValue, 0.5f, 1000L);
        this.particleSystem.changeParticlePlusAlpha(this.particleSystem.currentParticlePlusAlphaValue, 0.0f, 1000L);
        this.particleSystem.setMaxRotateDegreeValue(this.particleSystem.rotateDegreeHome);
        this.particleSystem.makePaticleSmall();
        this.backgroundSystem.showHome();
    }

    @Override
    public void onFlick(int direction) {
        this.particleSystem.changeFlickValue(this.particleSystem.currentFlickValue, this.particleSystem.currentFlickValue + (10 * direction), 2000L);
    }

    @Override
    public void onAutoReset() {
        if (this.particleSystem.isRight) {
            this.particleSystem.changeAutoResetRotateValue(this.particleSystem.currentAutoResetRotateValue, this.particleSystem.currentAutoResetRotateValue + (10 * Math.abs(10)), 10L);
        } else {
            this.particleSystem.changeAutoResetRotateValue(this.particleSystem.currentAutoResetRotateValue, this.particleSystem.currentAutoResetRotateValue - (10 * Math.abs(10)), 10L);
        }
        if (!this.mAODBgOff) {
            this.smokeSystem.setIndex((int) (Math.random() * 3.0d));
            this.smokeSystem.showSmoke();
        }
    }

    @Override
    public void onAODBgOff() {
        this.smokeSystem.hideSmoke(true);
        this.mAODBgOff = true;
    }

    @Override
    public void setGlSurfaceView(GLSurfaceView view) {
        this.particleSystem.setGlSurfaceView(view);
        this.smokeSystem.setGlSurfaceView(view);
        this.backgroundSystem.setGlSurfaceView(view);
        this.tangramSystem.setGlSurfaceView(view);
    }

    @Override
    public void hide(int flag) {
        this.backgroundSystem.hide(flag);
    }

    @Override
    public void show(int flag) {
        this.backgroundSystem.show(flag);
        if (flag == 1) {
            this.tangramSystem.show(false);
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
    public void beginSensing() {
        super.beginSensing();
        if (this.mEasingHelper != null) {
            this.mEasingHelper.start();
        }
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

    /** Added: the always-on display moves a little, which protects the screen. */
    public void setAodShift(int step) {
        if (step > 0) this.particleSystem.currentOffRotateValue += 0.08f;
        this.aodShiftX = (float) Math.sin(step * 0.01) * 0.015f;
        this.aodShiftY = (float) Math.sin(step * 0.008) * 0.015f;
    }

    public void requestDrawFrame() {
        if (GLAnimatorManager.getInstance() == null) {
            return;
        }
        GLAnimatorManager.getInstance().doFrame();
    }
}
