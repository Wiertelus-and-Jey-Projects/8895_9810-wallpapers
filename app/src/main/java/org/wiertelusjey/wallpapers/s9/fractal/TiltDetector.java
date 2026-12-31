package org.wiertelusjey.wallpapers.s9.fractal;

import android.content.Context;
import org.wiertelusjey.wallpapers.Gyro;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.util.Log;

public class TiltDetector {
    private static final int SENSOR_TYPE_INTERRUPT_GYROSCOPE = 65579;
    private ElementAnimator mAnimator;
    private Context mContext;
    private SensorEventListener mSensorListener;
    private SensorManager mSensorManager = null;
    private final Gyro gyro = new Gyro();
    private Sensor mGyroSensor = null;
    private boolean mResumed = false;

    public TiltDetector(Context context, ElementAnimator elementAnimator) {
        this.mContext = context;
        this.mAnimator = elementAnimator;
        initSensor();
    }

    private void initSensor() {
        this.mSensorManager = (SensorManager) this.mContext.getSystemService("sensor");
        this.mGyroSensor = Gyro.find(this.mSensorManager);
        this.mSensorListener = new SensorListener();
    }

    public void resume() {
        if (this.mResumed) {
            return;
        }
        Log.e(Constants.TAG, "Sensor resumed.");
        this.mResumed = true;
        this.mSensorManager.registerListener(this.mSensorListener, this.mGyroSensor, 2);
    }

    public void pause() {
        if (this.mResumed) {
            Log.e(Constants.TAG, "Sensor paused.");
            this.mResumed = false;
            this.mSensorManager.unregisterListener(this.mSensorListener);
        }
    }

    public void setAnimator(ElementAnimator elementAnimator) {
        this.mAnimator = elementAnimator;
    }

    private class SensorListener implements SensorEventListener {
        @Override
        public void onAccuracyChanged(Sensor sensor, int i) {
        }

        private SensorListener() {
        }

        @Override
        public void onSensorChanged(SensorEvent sensorEvent) {
            if (!gyro.due(sensorEvent)) {
                return;
            }
            float f = sensorEvent.values[1];
            if (TiltDetector.this.mAnimator != null && Math.abs(f) >= ElementData.DEFAULT_ROTATION_X && Math.abs(f) <= 100.0f) {
                TiltDetector.this.mAnimator.onGyroDataChanged(f);
                return;
            }
            Log.e(Constants.TAG, "error deltaY :" + f);
        }
    }
}
