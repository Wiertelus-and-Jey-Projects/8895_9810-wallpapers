package org.wiertelusjey.wallpapers.s9.fractal;

import android.view.MotionEvent;
import android.view.VelocityTracker;

public class FlickDetector {
    private ElementAnimator mAnimator;
    private long mVelocityTracingStartTime;
    private VelocityTracker mVelocityTracker;

    public FlickDetector(ElementAnimator elementAnimator) {
        this.mAnimator = elementAnimator;
    }

    public void setAnimator(ElementAnimator elementAnimator) {
        this.mAnimator = elementAnimator;
    }

    public void onTouchEvent(MotionEvent motionEvent) {
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 0) {
            this.mVelocityTracingStartTime = System.currentTimeMillis();
            this.mVelocityTracker = VelocityTracker.obtain();
            VelocityTracker velocityTracker = this.mVelocityTracker;
            if (velocityTracker != null) {
                velocityTracker.addMovement(motionEvent);
                return;
            }
            return;
        }
        VelocityTracker velocityTracker2 = this.mVelocityTracker;
        if (velocityTracker2 != null) {
            if (actionMasked == 2) {
                velocityTracker2.addMovement(motionEvent);
                return;
            }
            if (actionMasked == 1) {
                long jCurrentTimeMillis = System.currentTimeMillis();
                this.mVelocityTracker.computeCurrentVelocity(1, 12.0f);
                float xVelocity = this.mVelocityTracker.getXVelocity();
                if (jCurrentTimeMillis - this.mVelocityTracingStartTime > 80 && Math.abs(xVelocity) > 1.4f) {
                    this.mAnimator.onFlick(xVelocity);
                }
                this.mVelocityTracker.recycle();
                this.mVelocityTracker = null;
            }
        }
    }
}
