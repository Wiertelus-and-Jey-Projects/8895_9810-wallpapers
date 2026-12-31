package org.wiertelusjey.wallpapers.n8;

import android.animation.Animator;
import android.animation.ValueAnimator;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import org.wiertelusjey.wallpapers.Gyro;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.opengl.GLSurfaceView;
import android.os.Handler;
import android.util.Log;
import org.wiertelusjey.wallpapers.n8.anim.GLAnimatorManager;
import org.wiertelusjey.wallpapers.n8.common.Constants;
import org.wiertelusjey.wallpapers.n8.common.GLResourceManager;
import org.wiertelusjey.wallpapers.n8.tangram.TangramMapDataManager;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public abstract class GalaxyGyroRenderer implements SensorEventListener, GLSurfaceView.Renderer {
    GLAnimatorManager animatorManager;
    ValueAnimator combackAnim;
    Context context;
    float initParticleValue;
    private final Gyro gyro = new Gyro();
    private Sensor mSensor;
    private SensorManager mSensorManager;
    TangramMapDataManager mapDataManager;
    float moveGyroDistance;
    GLResourceManager resourceManager;
    GLSurfaceView surfaceView;
    protected Mode currentMode = Mode.NONE;
    float[] gyroParticleData = new float[3];
    float[] gyroTangramData = new float[3];
    boolean isAnimating = false;
    public boolean mSensorListening = false;
    boolean isFirst = true;
    boolean isPendingAnimation = false;
    protected boolean mVisible = true;
    private boolean mIsScreenTurnedOff = false;
    Runnable combackRunnable = new Runnable() {
        @Override
        public void run() {
            GalaxyGyroRenderer.this.cancelComebackAnimator();
            GalaxyGyroRenderer.this.moveGyroDistance = GalaxyGyroRenderer.this.gyroTangramData[1];
            GalaxyGyroRenderer.this.initParticleValue = GalaxyGyroRenderer.this.gyroParticleData[1];
            GalaxyGyroRenderer.this.combackAnim = ValueAnimator.ofFloat(1.0f, 0.0f);
            GalaxyGyroRenderer.this.combackAnim.setDuration(1000L);
            GalaxyGyroRenderer.this.combackAnim.addListener(GalaxyGyroRenderer.this.comebackLisener);
            GalaxyGyroRenderer.this.combackAnim.addUpdateListener(GalaxyGyroRenderer.this.comebackUpdateLisener);
            GalaxyGyroRenderer.this.combackAnim.start();
        }
    };
    private BroadcastReceiver mProximitySensorReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if ("android.intent.action.ACTION_SCREEN_OFF_BY_PROXIMITY".equals(action)) {
                GalaxyGyroRenderer.this.mIsScreenTurnedOff = true;
                GalaxyGyroRenderer.this.pauseSensing();
            } else if ("android.intent.action.ACTION_SCREEN_ON_BY_PROXIMITY".equals(action)) {
                GalaxyGyroRenderer.this.mIsScreenTurnedOff = false;
                GalaxyGyroRenderer.this.beginSensing();
            }
        }
    };
    Animator.AnimatorListener comebackLisener = new Animator.AnimatorListener() {
        @Override
        public void onAnimationCancel(Animator animator) {
            GalaxyGyroRenderer.this.isAnimating = false;
            GalaxyGyroRenderer.this.isPendingAnimation = false;
        }

        @Override
        public void onAnimationEnd(Animator animator) {
            GalaxyGyroRenderer.this.isAnimating = false;
            GalaxyGyroRenderer.this.isPendingAnimation = false;
        }

        @Override
        public void onAnimationRepeat(Animator animator) {
        }

        @Override
        public void onAnimationStart(Animator animator) {
            GalaxyGyroRenderer.this.isAnimating = true;
        }
    };
    ValueAnimator.AnimatorUpdateListener comebackUpdateLisener = new ValueAnimator.AnimatorUpdateListener() {
        @Override
        public void onAnimationUpdate(ValueAnimator valueAnimator) {
            GalaxyGyroRenderer.this.gyroTangramData[1] = GalaxyGyroRenderer.this.moveGyroDistance * ((Float) valueAnimator.getAnimatedValue()).floatValue();
            GalaxyGyroRenderer.this.gyroParticleData[1] = GalaxyGyroRenderer.this.initParticleValue - (GalaxyGyroRenderer.this.moveGyroDistance * (1.0f - ((Float) valueAnimator.getAnimatedValue()).floatValue()));
            GalaxyGyroRenderer.this.onChangeGyroData(GalaxyGyroRenderer.this.gyroParticleData, GalaxyGyroRenderer.this.gyroTangramData);
            GalaxyGyroRenderer.this.animatorManager.startAnim();
        }
    };
    Handler handler = new Handler();

    public GalaxyGyroRenderer(Context context, GLSurfaceView gLSurfaceView) {
        this.context = context;
        this.surfaceView = gLSurfaceView;
        this.animatorManager = new GLAnimatorManager(gLSurfaceView);
        this.resourceManager = new GLResourceManager(context);
        this.mapDataManager = new TangramMapDataManager(context);
        this.resourceManager.initialize(context);
        this.mSensorManager = (SensorManager) context.getSystemService("sensor");
        this.mSensor = Gyro.find(this.mSensorManager);
        pauseSensing();
        beginSensing();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.intent.action.ACTION_SCREEN_ON_BY_PROXIMITY");
        intentFilter.addAction("android.intent.action.ACTION_SCREEN_OFF_BY_PROXIMITY");
    }
    public void cancelComebackAnimator() {
        if (this.combackAnim != null) {
            this.combackAnim.pause();
            this.combackAnim.removeAllUpdateListeners();
            this.combackAnim.removeAllListeners();
        }
    }

    public void beginSensing() {
        this.isFirst = true;
        if (this.mSensorManager == null || this.mSensorListening || this.mIsScreenTurnedOff) {
            return;
        }
        this.mSensorListening = this.mSensorManager.registerListener(this, this.mSensor, 2);
        this.mSensorListening = true;
    }

    public GLAnimatorManager getAnimatorManager() {
        return this.animatorManager;
    }

    public Mode getCurrentMode() {
        return this.currentMode;
    }

    public TangramMapDataManager getMapDataManager() {
        return this.mapDataManager;
    }

    public GLResourceManager getResourceManager() {
        return this.resourceManager;
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int i) {
    }

    protected abstract void onChangeGyroData(float[] fArr, float[] fArr2);

    public void onDestory() {
        pauseSensing();
        this.animatorManager.resetAll();
        this.resourceManager.reset();
    }

    @Override
    public void onDrawFrame(GL10 gl10) {
    }

    @Override
    public void onSensorChanged(SensorEvent sensorEvent) {
        if (this.gyro.due(sensorEvent)) {
            this.handler.removeCallbacks(this.combackRunnable);
            if (this.isFirst && this.currentMode == Mode.LOCK) {
                this.isFirst = false;
                this.gyroTangramData[0] = 0.0f;
                this.gyroTangramData[1] = 0.0f;
                this.gyroTangramData[2] = 0.0f;
            } else {
                if (this.currentMode != Mode.LOCK) {
                    this.handler.removeCallbacks(this.combackRunnable);
                    this.isAnimating = false;
                } else {
                    if (this.isAnimating) {
                        return;
                    }
                    this.handler.removeCallbacks(this.combackRunnable);
                    this.handler.postDelayed(this.combackRunnable, 3000L);
                }
                float[] fArr = this.gyroTangramData;
                fArr[0] = fArr[0] + (sensorEvent.values[0] / 10.0f);
                float[] fArr2 = this.gyroTangramData;
                fArr2[1] = fArr2[1] + (sensorEvent.values[1] / 10.0f);
                float[] fArr3 = this.gyroTangramData;
                fArr3[2] = fArr3[2] + (sensorEvent.values[2] / 10.0f);
            }
            float[] fArr4 = this.gyroParticleData;
            fArr4[0] = fArr4[0] + (sensorEvent.values[0] / 10.0f);
            float[] fArr5 = this.gyroParticleData;
            fArr5[1] = fArr5[1] + (sensorEvent.values[1] / 10.0f);
            float[] fArr6 = this.gyroParticleData;
            fArr6[2] = fArr6[2] + (sensorEvent.values[2] / 10.0f);
            onChangeGyroData(this.gyroParticleData, this.gyroTangramData);
            this.animatorManager.startAnim();
        }
    }

    @Override
    public void onSurfaceChanged(GL10 gl10, int i, int i2) {
    }

    @Override
    public void onSurfaceCreated(GL10 gl10, EGLConfig eGLConfig) {
    }

    public void onVisibilityChanged(boolean z) {
        this.mVisible = z;
    }

    public void pauseSensing() {
        if (this.mSensorManager == null || !this.mSensorListening) {
            return;
        }
        this.mSensorManager.unregisterListener(this);
        this.mSensorListening = false;
    }

    public void setMode(Mode mode) {
        this.currentMode = mode;
        this.animatorManager.setIsSleepMode(mode == Mode.BLACK);
        this.handler.removeCallbacks(this.combackRunnable);
        cancelComebackAnimator();
        this.isAnimating = false;
        pauseSensing();
        if (this.mVisible) {
            if (mode == Mode.LOCK || mode == Mode.HOME) {
                beginSensing();
            }
        }
    }
}
