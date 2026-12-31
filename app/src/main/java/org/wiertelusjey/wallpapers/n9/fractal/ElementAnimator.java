package org.wiertelusjey.wallpapers.n9.fractal;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.PowerManager;
import android.util.Log;
import android.view.animation.Interpolator;
import org.wiertelusjey.wallpapers.sine.SineInOut33;
import org.wiertelusjey.wallpapers.sine.SineInOut90;
import org.wiertelusjey.wallpapers.sine.SineOut90;

public class ElementAnimator {
    public static final int ANIM_TYPE_FLICK = 2;
    public static final int ANIM_TYPE_GYRO = 3;
    public static final int ANIM_TYPE_NONE = 0;
    public static final int ANIM_TYPE_TRANSITION = 1;
    private static final int MSG_CANCEL_TRANSITION = 2;
    private static final int MSG_CHANGE_MODE = 4;
    private static final int MSG_END_TRANSITION = 3;
    private static final int MSG_REQUEST_RENDER_FORCED = 5;
    private static final int MSG_START_TRANSITION = 1;
    private ElementData mElementData;
    private Animator mOverBrightnessAlpha;
    private Renderable mRenderable;
    private AnimatorSet mTransitionAnimatorSet;
    private PowerManager.WakeLock mWakeLock;
    private final float ROTATE_SPEED_MAX_VALUE = 100.0f;
    private final float ROTATE_STOP_AMOUNT = 0.001f;
    private final int ROTATE_FRAME_INTERVAL = 10;
    private final int ROTATE_FRAME_DECREASE_INTERVAL = 10;
    private final float ROTATE_SPEED_DECREASE_AMOUNT = 30.0f;
    private final int ROTATE_MAX_DEGREE_HOME = 15;
    private int mOldMode = 0;
    private int mCurMode = 0;
    private ObjectAnimator mFlickAnimation = null;
    private int mCurAnimType = 0;
    private long mAnimSequence = 0;
    private boolean mHomeSensorEnabled = false;
    private float mRotationSpeed = 0.0f;
    private float mBaseDegree = 0.0f;
    private boolean mIsRotating = false;
    private Handler mHandler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(Message message) {
            int i = message.what;
            if (i == 1) {
                ElementAnimator.this.startTransition();
                return;
            }
            if (i == 2) {
                ElementAnimator.this.cancelAllAnimationsInner();
                return;
            }
            if (i == 3) {
                ElementAnimator.this.endAllAnimationsInner();
            } else if (i == 4) {
                ElementAnimator.this.changeModeInner(message.arg1, message.arg2 == 1);
            } else if (i == 5) {
                ElementAnimator.this.mRenderable.requestRenderForced();
            }
        }
    };
    private Handler mRotationStartHandler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(Message message) {
            float fAbs = Math.abs(ElementAnimator.this.mRotationSpeed);
            if (fAbs <= 0.001f || fAbs > 100.0f) {
                ElementAnimator.this.mIsRotating = false;
                ElementAnimator.this.mRotationSpeed = 0.0f;
                ElementAnimator.this.mRotationStartHandler.removeMessages(0);
                ElementAnimator.this.mRotationStopHandler.removeMessages(0);
                ElementAnimator.this.hideOverBrightness();
                return;
            }
            float currentMaxDegree = ElementAnimator.this.getCurrentMaxDegree();
            if (ElementAnimator.this.mBaseDegree == 0.0f) {
                ElementAnimator elementAnimator = ElementAnimator.this;
                elementAnimator.mBaseDegree = elementAnimator.mElementData.lockRotateY;
            }
            float fAbs2 = ElementAnimator.this.mElementData.lockRotateY + (ElementAnimator.this.mRotationSpeed * (((((-100.0f) / currentMaxDegree) * Math.abs(ElementAnimator.this.mBaseDegree - ElementAnimator.this.mElementData.lockRotateY)) + 100.0f) / 50.0f));
            float f = Constants.TILT_ANGLE;
            if (fAbs2 < (-f)) {
                fAbs2 = -f;
            } else if (fAbs2 > f) {
                fAbs2 = f;
            }
            ElementAnimator.this.mElementData.setLockRotateY(fAbs2);
            ElementAnimator.this.mRenderable.requestRender();
            ElementAnimator.this.mRotationStartHandler.sendEmptyMessageDelayed(0, 10L);
        }
    };
    private Handler mRotationStopHandler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(Message message) {
            float fAbs = Math.abs(ElementAnimator.this.mRotationSpeed) / 30.0f;
            if (ElementAnimator.this.mRotationSpeed > 0.0f) {
                ElementAnimator.access$824(ElementAnimator.this, fAbs);
            } else if (ElementAnimator.this.mRotationSpeed < 0.0f) {
                ElementAnimator.access$816(ElementAnimator.this, fAbs);
            }
            ElementAnimator.this.mRotationStopHandler.sendEmptyMessageDelayed(0, 10L);
        }
    };

    public void onDrawElementFinished() {
    }

    public void setAodBgOff() {
    }

    static /* synthetic */ float access$816(ElementAnimator elementAnimator, float f) {
        float f2 = elementAnimator.mRotationSpeed + f;
        elementAnimator.mRotationSpeed = f2;
        return f2;
    }

    static /* synthetic */ float access$824(ElementAnimator elementAnimator, float f) {
        float f2 = elementAnimator.mRotationSpeed - f;
        elementAnimator.mRotationSpeed = f2;
        return f2;
    }

    public ElementAnimator(Context context, Renderable renderable, ElementData elementData) {
        this.mRenderable = renderable;
        this.mWakeLock = ((PowerManager) context.getSystemService("power")).newWakeLock(128, Constants.TAG);
        this.mElementData = elementData;
    }

    private void wakeLock(long j) {
        if (j == 0) {
            return;
        }
        this.mWakeLock.acquire(j);
    }

    public void changeMode(int i, boolean z) {
        if (this.mHandler.hasMessages(4)) {
            this.mHandler.removeMessages(4);
        }
        if (isMainThread()) {
            changeModeInner(i, z);
        } else {
            Handler handler = this.mHandler;
            handler.sendMessage(handler.obtainMessage(4, i, z ? 1 : 0));
        }
    }

    public void changeModeInner(int i, boolean z) {
        if (this.mCurMode == i) {
            return;
        }
        this.mAnimSequence++;
        if (z) {
            this.mCurAnimType = 1;
        } else {
            this.mCurAnimType = 0;
        }
        this.mOldMode = this.mCurMode;
        this.mCurMode = i;
        if (z) {
            startTransition();
        } else {
            doneTransition();
        }
    }

    public int getCurrentAnimationType() {
        return this.mCurAnimType;
    }

    public void clear() {
        cancelAllAnimations();
    }

    public void cancelAllAnimations() {
        if (isMainThread()) {
            if (this.mHandler.hasMessages(2)) {
                this.mHandler.removeMessages(2);
            }
            cancelAllAnimationsInner();
            return;
        }
        this.mHandler.sendEmptyMessage(2);
    }
    public void cancelAllAnimationsInner() {
        ObjectAnimator objectAnimator = this.mFlickAnimation;
        if (objectAnimator != null) {
            objectAnimator.pause();
            this.mFlickAnimation.cancel();
            this.mFlickAnimation = null;
        }
        this.mRotationStopHandler.removeMessages(0);
        this.mRotationSpeed = 0.0f;
        this.mIsRotating = false;
        AnimatorSet animatorSet = this.mTransitionAnimatorSet;
        if (animatorSet != null) {
            for (Animator animator : animatorSet.getChildAnimations()) {
                animator.pause();
                animator.cancel();
            }
            this.mTransitionAnimatorSet.pause();
            this.mTransitionAnimatorSet.cancel();
            this.mTransitionAnimatorSet = null;
        }
        Animator animator2 = this.mOverBrightnessAlpha;
        if (animator2 != null) {
            animator2.pause();
            this.mOverBrightnessAlpha.cancel();
            this.mOverBrightnessAlpha = null;
        }
    }

    public void endAllAnimations() {
        if (isMainThread()) {
            if (this.mHandler.hasMessages(3)) {
                this.mHandler.removeMessages(3);
            }
            endAllAnimationsInner();
            return;
        }
        this.mHandler.sendEmptyMessage(3);
    }
    public void endAllAnimationsInner() {
        ObjectAnimator objectAnimator = this.mFlickAnimation;
        if (objectAnimator != null) {
            objectAnimator.end();
            this.mFlickAnimation = null;
        }
        this.mRotationStopHandler.removeMessages(0);
        this.mRotationSpeed = 0.0f;
        this.mIsRotating = false;
        AnimatorSet animatorSet = this.mTransitionAnimatorSet;
        if (animatorSet != null) {
            for (Animator animator : animatorSet.getChildAnimations()) {
                if (animator instanceof ObjectAnimator) {
                }
                if (animator.isRunning()) {
                    animator.end();
                }
            }
            this.mTransitionAnimatorSet.end();
            this.mTransitionAnimatorSet = null;
        }
    }

    private boolean isMainThread() {
        return Looper.myLooper() == Looper.getMainLooper();
    }

    class SequenceAnimatorListener implements Animator.AnimatorListener {
        long mSequence;

        @Override
        public void onAnimationRepeat(Animator animator) {
        }

        @Override
        public void onAnimationStart(Animator animator) {
        }

        public SequenceAnimatorListener(long j) {
            this.mSequence = j;
        }

        @Override
        public void onAnimationEnd(Animator animator) {
            if (this.mSequence == ElementAnimator.this.mAnimSequence) {
                ElementAnimator.this.mCurAnimType = 0;
            }
            ElementAnimator elementAnimator = ElementAnimator.this;
            elementAnimator.mBaseDegree = elementAnimator.mElementData.lockRotateY;
        }

        @Override
        public void onAnimationCancel(Animator animator) {
            if (this.mSequence == ElementAnimator.this.mAnimSequence) {
                ElementAnimator.this.mCurAnimType = 0;
            }
        }
    }

    private ObjectAnimator createAnimation(String str, float f, float f2, int i, int i2) {
        return createAnimation(str, f, f2, i, i2, new SineInOut33(), false);
    }

    private ObjectAnimator createAnimation(String str, float f, float f2, int i, int i2, Interpolator interpolator) {
        return createAnimation(str, f, f2, i, i2, interpolator, false);
    }

    private ObjectAnimator createAnimation(String str, float f, float f2, int i, int i2, Interpolator interpolator, boolean z) {
        ObjectAnimator duration = ObjectAnimator.ofFloat(this.mElementData, str, f, f2).setDuration(i2);
        duration.setStartDelay(i);
        if (interpolator != null) {
            duration.setInterpolator(interpolator);
        }
        if (z) {
            duration.addUpdateListener(animation -> this.mRenderable.requestRender());
            duration.addListener(new SequenceAnimatorListener(this.mAnimSequence));
        }
        return duration;
    }

    public void startTransition() {
        cancelAllAnimationsInner();
        AnimatorSet animatorSet = new AnimatorSet();
        int i = this.mCurMode;
        if (i == 0) {
            this.mElementData.resetProperties();
            this.mRenderable.requestRender();
        } else if (i != 1) {
            if (i == 2) {
                ElementData elementData = this.mElementData;
                elementData.setLockShapeFadeInZ(elementData.getFadeInStartZ());
                ElementData elementData2 = this.mElementData;
                elementData2.homeShapeAlpha = 0.0f;
                elementData2.lockShapeAlpha = 0.0f;
                elementData2.lockShapeScale = Constants.FADE_IN_OUT_SCALE;
                elementData2.lockRotateZ = Constants.LOCK_ROTATE_START_Z;
                elementData2.setLockShapeFadeInZ(elementData2.getFadeInEndZ());
                animatorSet.play(createAnimation("lockShapeAlpha", this.mElementData.lockShapeAlpha, 1.0f, Constants.FADE_IN_START_DELAY, Constants.FADE_IN_DURATION, new SineInOut90(), true));
            } else if (i == 3) {
                ElementData elementData3 = this.mElementData;
                elementData3.setLockOverBrightnessZ(elementData3.getFadeInStartZ());
                this.mElementData.setLockOverBrightnessAlpha(1.0f);
                animatorSet.play(createAnimation("lockOverBrightnessZ", this.mElementData.getFadeInStartZ(), this.mElementData.getFadeInEndZ(), 0, Constants.FADE_OUT_LIGHT_DURATION, new SineOut90()));
                animatorSet.play(createAnimation("lockShapeAlpha", this.mElementData.lockShapeAlpha, 0.0f, 0, Constants.FADE_OUT_DURATION, new SineInOut90()));
                animatorSet.play(createAnimation("homeShapeAlpha", this.mElementData.homeShapeAlpha, 1.0f, 0, Constants.FADE_OUT_DURATION, new SineInOut90(), true));
            }
        }
        this.mTransitionAnimatorSet = animatorSet;
        animatorSet.start();
    }

    private void doneTransition() {
        cancelAllAnimations();
        this.mElementData.setLockOverBrightnessZ(0.0f);
        this.mElementData.setLockOverBrightnessAlpha(0.0f);
        ElementData elementData = this.mElementData;
        elementData.lockRotateY = 0.0f;
        elementData.lockRotateZ = 0.0f;
        elementData.lockShapeScale = 1.0f;
        elementData.lockShapeFadeInZ = elementData.getFadeInStartZ();
        int i = this.mCurMode;
        if (i == 0) {
            this.mElementData.resetProperties();
        } else if (i == 1) {
            ElementData elementData2 = this.mElementData;
            elementData2.lockShapeAlpha = 0.0f;
            elementData2.homeShapeAlpha = 0.0f;
        } else if (i == 2) {
            ElementData elementData3 = this.mElementData;
            elementData3.setLockShapeFadeInZ(elementData3.getFadeInEndZ());
            ElementData elementData4 = this.mElementData;
            elementData4.lockShapeAlpha = 1.0f;
            elementData4.homeShapeAlpha = 0.0f;
        } else if (i == 3) {
            ElementData elementData5 = this.mElementData;
            elementData5.lockShapeAlpha = 0.0f;
            elementData5.homeShapeAlpha = 1.0f;
        }
        if (isMainThread()) {
            this.mRenderable.requestRenderForced();
        } else {
            this.mHandler.sendEmptyMessage(5);
        }
    }

    public void onFlick(float f) {
        if (this.mCurAnimType == 1) {
            return;
        }
        this.mCurAnimType = 2;
        this.mAnimSequence++;
        cancelAllAnimationsInner();
        float f2 = f < 0.0f ? -20.0f : 20.0f;
        float f3 = this.mElementData.lockRotateY;
        this.mFlickAnimation = createAnimation("rotateY", f3, f3 + f2, 0, 1000, new SineInOut90(), true);
        this.mFlickAnimation.start();
    }

    private void showOverBrightness() {
        Animator animator = this.mOverBrightnessAlpha;
        if (animator != null) {
            animator.pause();
            this.mOverBrightnessAlpha.cancel();
            this.mOverBrightnessAlpha = null;
        }
        this.mOverBrightnessAlpha = createAnimation("lockOverBrightnessAlpha", this.mElementData.lockOverBrightnessAlpha, 1.0f, 0, 600, new SineInOut90(), true);
        this.mOverBrightnessAlpha.start();
    }
    public void hideOverBrightness() {
        Animator animator = this.mOverBrightnessAlpha;
        if (animator != null) {
            animator.pause();
            this.mOverBrightnessAlpha.cancel();
            this.mOverBrightnessAlpha = null;
        }
        this.mOverBrightnessAlpha = createAnimation("lockOverBrightnessAlpha", this.mElementData.lockOverBrightnessAlpha, 0.0f, 0, 600, new SineInOut90(), true);
        this.mOverBrightnessAlpha.start();
    }

    public void onGyroDataChanged(float f) {
        if (this.mCurAnimType != 0) {
            return;
        }
        this.mRotationSpeed += f / Constants.TILT_SPEED;
        if (this.mIsRotating) {
            return;
        }
        this.mIsRotating = true;
        this.mRotationStartHandler.sendEmptyMessage(0);
        this.mRotationStopHandler.sendEmptyMessage(0);
        showOverBrightness();
    }
    public float getCurrentMaxDegree() {
        if (this.mCurMode == 2) {
            return Constants.TILT_ANGLE;
        }
        return 15.0f;
    }

    public void setHomeSensorEnabled(boolean z, boolean z2) {
        this.mHomeSensorEnabled = z;
        if (z2) {
            return;
        }
        doneTransition();
    }
}
