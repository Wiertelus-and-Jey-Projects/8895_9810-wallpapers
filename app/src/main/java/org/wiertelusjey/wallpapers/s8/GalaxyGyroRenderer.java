package org.wiertelusjey.wallpapers.s8;

import android.animation.Animator;
import android.animation.ValueAnimator;
import android.content.Context;
import org.wiertelusjey.wallpapers.Gyro;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.opengl.GLSurfaceView;
import android.os.Handler;
import android.util.Log;
import org.wiertelusjey.wallpapers.anim.GLAnimatorManager;
import org.wiertelusjey.wallpapers.s8.common.Constants;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public abstract class GalaxyGyroRenderer implements SensorEventListener, GLSurfaceView.Renderer {
    ValueAnimator combackAnim;
    Context context;
    private final Gyro gyro = new Gyro();
    private Sensor mSensor;
    private SensorManager mSensorManager;
    private Mode currentMode = Mode.NONE;
    float[] gyroData = new float[3];
    boolean isAnimating = false;
    public boolean mSensorListening = false;
    boolean isFirst = true;
    boolean isPendingAnimation = false;
    Runnable combackRunnable = new Runnable() {
        @Override
        public void run() {
            if (GalaxyGyroRenderer.this.combackAnim != null) {
                GalaxyGyroRenderer.this.combackAnim.pause();
                GalaxyGyroRenderer.this.combackAnim.removeAllUpdateListeners();
                GalaxyGyroRenderer.this.combackAnim.removeAllListeners();
            }
            GalaxyGyroRenderer.this.combackAnim = ValueAnimator.ofFloat(GalaxyGyroRenderer.this.gyroData[1], 0.0f);
            GalaxyGyroRenderer.this.combackAnim.setDuration(1000L);
            GalaxyGyroRenderer.this.combackAnim.addListener(new Animator.AnimatorListener() {
                @Override
                public void onAnimationStart(Animator animator) {
                    GalaxyGyroRenderer.this.isAnimating = true;
                }

                @Override
                public void onAnimationEnd(Animator animator) {
                    GalaxyGyroRenderer.this.isAnimating = false;
                    GalaxyGyroRenderer.this.isPendingAnimation = false;
                }

                @Override
                public void onAnimationCancel(Animator animator) {
                    GalaxyGyroRenderer.this.isAnimating = false;
                    GalaxyGyroRenderer.this.isPendingAnimation = false;
                }

                @Override
                public void onAnimationRepeat(Animator animator) {
                }
            });
            GalaxyGyroRenderer.this.combackAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    GalaxyGyroRenderer.this.gyroData[1] = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                    GalaxyGyroRenderer.this.onChangeGyroData(GalaxyGyroRenderer.this.gyroData);
                }
            });
            GalaxyGyroRenderer.this.combackAnim.start();
        }
    };
    Handler handler = new Handler();

    protected abstract void onChangeGyroData(float[] fArr);

    public GalaxyGyroRenderer(Context context) {
        this.context = context;
    }

    @Override
    public void onSurfaceCreated(GL10 gl10, EGLConfig eglConfig) {
        this.mSensorManager = (SensorManager) this.context.getSystemService("sensor");
        this.mSensor = Gyro.find(this.mSensorManager);
        beginSensing();
    }

    @Override
    public void onSurfaceChanged(GL10 gl10, int i, int i1) {
    }

    @Override
    public void onDrawFrame(GL10 gl10) {
    }

    public void beginSensing() {
        this.isFirst = true;
        if (this.mSensorManager != null && !this.mSensorListening) {
            if (this.currentMode == Mode.LOCK) {
                this.mSensorListening = this.mSensorManager.registerListener(this, this.mSensor, 2);
                this.mSensorListening = true;
            } else if (this.currentMode == Mode.HOME) {
                this.mSensorListening = this.mSensorManager.registerListener(this, this.mSensor, 3);
                this.mSensorListening = true;
            }
        }
    }

    public void pauseSensing() {
        if (this.mSensorManager != null && this.mSensorListening) {
            this.mSensorManager.unregisterListener(this);
            this.mSensorListening = false;
        }
    }

    public void setMode(Mode mode) {
        this.currentMode = mode;
        pauseSensing();
        if (mode == Mode.LOCK || mode == Mode.HOME) {
            beginSensing();
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (this.gyro.due(event)) {
            if (this.isFirst) {
                this.isFirst = false;
                this.gyroData[0] = 0.0f;
                this.gyroData[1] = 0.0f;
                this.gyroData[2] = 0.0f;
            } else if (this.currentMode == Mode.LOCK) {
                if (this.isAnimating) {
                    return;
                }
                float[] fArr = this.gyroData;
                fArr[0] = fArr[0] + (event.values[0] / 10.0f);
                float[] fArr2 = this.gyroData;
                fArr2[1] = fArr2[1] + (event.values[1] / 10.0f);
                float[] fArr3 = this.gyroData;
                fArr3[2] = fArr3[2] + (event.values[2] / 10.0f);
                if (Math.abs(event.values[1]) < 0.1f && !this.isPendingAnimation && Math.abs(this.gyroData[1]) > 0.1f) {
                    this.isPendingAnimation = true;
                    this.handler.postDelayed(this.combackRunnable, 5000L);
                } else if (this.isPendingAnimation && Math.abs(event.values[1]) >= 0.1f) {
                    this.isPendingAnimation = false;
                    this.handler.removeCallbacks(this.combackRunnable);
                }
            } else {
                float[] fArr4 = this.gyroData;
                fArr4[0] = fArr4[0] + (event.values[0] / 10.0f);
                float[] fArr5 = this.gyroData;
                fArr5[1] = fArr5[1] + (event.values[1] / 10.0f);
                float[] fArr6 = this.gyroData;
                fArr6[2] = fArr6[2] + (event.values[2] / 10.0f);
            }
            if (Math.abs(event.values[1]) > 0.5f || Math.abs(event.values[0]) > 0.5f) {
                GLAnimatorManager.getInstance().startAnim();
            }
            onChangeGyroData(this.gyroData);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int i) {
    }
}
