package org.wiertelusjey.wallpapers;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorManager;

/** Samsung's low power gyroscope, or the normal one slowed down to its pace. */
public final class Gyro {
    private static final int SAMSUNG_INTERRUPT_GYROSCOPE = 65579;
    private static final long STEP_NANOS = 60_000_000;
    private long last;

    public static Sensor find(SensorManager manager) {
        Sensor samsung = manager.getDefaultSensor(SAMSUNG_INTERRUPT_GYROSCOPE);
        return samsung != null ? samsung : manager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
    }

    /** Both wallpapers add up a fixed amount per event, so extra events would move them too far. */
    public boolean due(SensorEvent event) {
        if (event.sensor.getType() == SAMSUNG_INTERRUPT_GYROSCOPE) return true;
        // Some slack, or a sensor with exactly this pace would lose every second event.
        if (event.timestamp - last < STEP_NANOS * 9 / 10) return false;
        last = event.timestamp;
        return true;
    }
}
