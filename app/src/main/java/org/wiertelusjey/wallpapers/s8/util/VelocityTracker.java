package org.wiertelusjey.wallpapers.s8.util;

import android.util.Log;
import java.util.Date;

public class VelocityTracker {
    static VelocityTracker instance;
    int trackCount = 20;
    float[] beforeXArray = new float[this.trackCount];
    float[] beforeYArray = new float[this.trackCount];
    long[] timeArray = new long[this.trackCount];
    public int totalMoveDistance = 0;
    public int totalMoveDistanceX = 0;
    public int totalMoveDistanceY = 0;
    public int checkCount = 0;

    public static VelocityTracker getInstance() {
        if (instance == null) {
            instance = new VelocityTracker();
        }
        return instance;
    }

    public void resetValue(float x, float y) {
        long now = new Date().getTime();
        for (int i = 0; i < this.trackCount; i++) {
            this.beforeXArray[i] = x;
            this.beforeYArray[i] = y;
            this.timeArray[i] = now;
        }
        this.checkCount = 0;
        this.totalMoveDistance = 0;
        this.totalMoveDistanceX = 0;
        this.totalMoveDistanceY = 0;
    }

    public int getCheckCount() {
        return this.checkCount;
    }

    public int getTrackCount() {
        return this.trackCount;
    }

    public void addHistory(float x, float y) {
        this.checkCount++;
        long now = new Date().getTime();
        for (int i = this.trackCount - 1; i > 0; i--) {
            this.timeArray[i] = this.timeArray[i - 1];
            this.beforeXArray[i] = this.beforeXArray[i - 1];
            this.beforeYArray[i] = this.beforeYArray[i - 1];
        }
        this.timeArray[0] = now;
        this.beforeXArray[0] = x;
        this.beforeYArray[0] = y;
        this.totalMoveDistance = (int) (((double) this.totalMoveDistance) + Math.sqrt(Math.pow(this.beforeXArray[0] - this.beforeXArray[1], 2.0d) + Math.pow(this.beforeYArray[0] - this.beforeYArray[1], 2.0d)));
        this.totalMoveDistanceX = (int) (this.totalMoveDistanceX + Math.abs(this.beforeXArray[0] - this.beforeXArray[1]));
        this.totalMoveDistanceY = (int) (this.totalMoveDistanceY + Math.abs(this.beforeYArray[0] - this.beforeYArray[1]));
    }

    public float getLastVelocityY(int count) {
        long now = new Date().getTime();
        float totalDx = 0.0f;
        long from = this.timeArray[count - 1];
        for (int i = 1; i < count; i++) {
            totalDx += this.beforeYArray[i - 1] - this.beforeYArray[i];
        }
        return totalDx / (now - from);
    }

    public float getLastVelocityX(int count) {
        long now = new Date().getTime();
        float totalDx = 0.0f;
        long from = this.timeArray[count - 1];
        for (int i = 1; i < count; i++) {
            totalDx += this.beforeXArray[i - 1] - this.beforeXArray[i];
        }
        return totalDx / (now - from);
    }

    public float getAverageVelocityX() {
        float totalDx = 0.0f;
        for (int i = 1; i < this.trackCount; i++) {
            totalDx += Math.abs(this.beforeXArray[i - 1] - this.beforeXArray[i]);
        }
        int i2 = this.trackCount;
        return totalDx / i2;
    }

    public float getAverageX() {
        float totalDx = 0.0f;
        for (int i = 1; i < this.trackCount; i++) {
            totalDx += this.beforeXArray[i];
        }
        int i2 = this.trackCount;
        return totalDx / i2;
    }

    private void printValue() {
        String valueString = this.beforeXArray[0] + "";
        String valueString2 = valueString;
        for (int i = 1; i < this.trackCount; i++) {
            valueString2 = valueString2 + "," + this.beforeXArray[i];
        }
        String valueString3 = this.beforeYArray[0] + "";
        for (int i2 = 1; i2 < this.trackCount; i2++) {
            valueString3 = valueString3 + "," + this.beforeYArray[i2];
        }
    }

    public float getAverageVelocityY(int count) {
        int targetCount = count;
        if (targetCount > this.trackCount) {
            targetCount = this.trackCount;
        }
        float totalDy = 0.0f;
        for (int i = 1; i < targetCount; i++) {
            totalDy += Math.abs(this.beforeYArray[i - 1] - this.beforeYArray[i]);
        }
        return totalDy / targetCount;
    }

    public float getAverageVelocityX(int count) {
        int targetCount = count;
        if (targetCount > this.trackCount) {
            targetCount = this.trackCount;
        }
        float totalDx = 0.0f;
        for (int i = 1; i < targetCount; i++) {
            totalDx += this.beforeXArray[i - 1] - this.beforeXArray[i];
        }
        return totalDx / targetCount;
    }

    public float getVerticalDragPercent(int count) {
        float okCount = 0.0f;
        int targetCount = count;
        if (this.checkCount < targetCount) {
            targetCount = this.checkCount;
        }
        for (int i = 0; i < targetCount - 1; i++) {
            float dx = this.beforeXArray[i] - this.beforeXArray[i + 1];
            float dy = this.beforeYArray[i] - this.beforeYArray[i + 1];
            if (Math.abs(dy) > Math.abs(dx)) {
                okCount += 1.0f;
            }
        }
        int i2 = count - 1;
        return okCount / i2;
    }

    public float getHorizontalDragPercent(int count) {
        float okCount = 0.0f;
        int targetCount = count;
        if (this.checkCount < targetCount) {
            targetCount = this.checkCount;
        }
        for (int i = 0; i < targetCount - 1; i++) {
            float dx = this.beforeXArray[i] - this.beforeXArray[i + 1];
            float dy = this.beforeYArray[i] - this.beforeYArray[i + 1];
            if (Math.abs(dy) < Math.abs(dx)) {
                okCount += 1.0f;
            }
        }
        int i2 = count - 1;
        return okCount / i2;
    }

    public int getTouchMode(int count) {
        float verticalPercent = getVerticalDragPercent(count);
        float horiznoalPercent = getHorizontalDragPercent(count);
        if (horiznoalPercent > 0.8f) {
            if (getAverageVelocityX(count) > 0.0f) {
                return 1;
            }
            return 2;
        }
        if (verticalPercent <= 0.8f) {
            return 5;
        }
        if (getAverageVelocityY(count) > 0.0f) {
            return 3;
        }
        return 4;
    }

    public boolean isSlow() {
        if (getAverageVelocityY(20) < 15.0f) {
            return true;
        }
        return false;
    }
}
