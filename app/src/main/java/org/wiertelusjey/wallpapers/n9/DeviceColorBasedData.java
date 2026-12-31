package org.wiertelusjey.wallpapers.n9;

public class DeviceColorBasedData {
    public int aodShapeResId;
    public int homeBgResId;
    public int lockBgResId;
    public float lockRotationStartZ;
    public int lockShapeResId;

    public DeviceColorBasedData() {
        this.aodShapeResId = -1;
        this.lockShapeResId = -1;
        this.lockBgResId = -1;
        this.homeBgResId = -1;
        this.lockRotationStartZ = 0.0f;
    }

    public DeviceColorBasedData(int i, int i2, int i3, int i4, float f) {
        this.aodShapeResId = -1;
        this.lockShapeResId = -1;
        this.lockBgResId = -1;
        this.homeBgResId = -1;
        this.lockRotationStartZ = 0.0f;
        this.aodShapeResId = i;
        this.lockShapeResId = i2;
        this.lockBgResId = i3;
        this.homeBgResId = i4;
        this.lockRotationStartZ = f;
    }
}
