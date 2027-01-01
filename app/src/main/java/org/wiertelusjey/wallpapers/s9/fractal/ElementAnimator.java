package org.wiertelusjey.wallpapers.s9.fractal;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.opengl.GLSurfaceView;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.PowerManager;
import android.util.Log;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;
import org.wiertelusjey.wallpapers.sine.SineInOut33;
import org.wiertelusjey.wallpapers.sine.SineInOut60;
import org.wiertelusjey.wallpapers.sine.SineInOut70;
import org.wiertelusjey.wallpapers.sine.SineInOut90;
import org.wiertelusjey.wallpapers.sine.SineOut33;
import java.util.Iterator;

public class ElementAnimator {
    public static final int ANIM_TYPE_FLICK = 2;
    public static final int ANIM_TYPE_GYRO = 3;
    public static final int ANIM_TYPE_NONE = 0;
    public static final int ANIM_TYPE_TRANSITION = 1;
    private static final int MSG_CANCEL_TRANSITION = 2;
    private static final int MSG_CHANGE_MODE = 4;
    private static final int MSG_END_TRANSITION = 3;
    private static final int MSG_START_TRANSITION = 1;
    private ElementData mElementData;
    private GLSurfaceView mSurfaceView;
    private AnimatorSet mTransitionAnimatorSet;
    private PowerManager.WakeLock mWakeLock;
    private final float ROTATE_SPEED_BALANCE_AMOUNT = 100.0f;
    private final float ROTATE_SPEED_MAX_VALUE = 100.0f;
    private final float ROTATE_STOP_AMOUNT = 0.001f;
    private final int ROTATE_FRAME_INTERVAL = 10;
    private final int ROTATE_FRAME_DECREASE_INTERVAL = 10;
    private final float ROTATE_SPEED_DECREASE_AMOUNT = 30.0f;
    private final int ROTATE_MAX_DEGREE_HOME = 15;
    private final int ROTATE_MAX_DEGREE_LOCK = 30;
    private int mOldMode = 0;
    private int mCurMode = 0;
    private ObjectAnimator mFlickAnimation = null;
    private int mCurAnimType = 0;
    private long mAnimSequence = 0;
    private boolean mHomeSensorEnabled = false;
    private float mRotationSpeed = ElementData.DEFAULT_ROTATION_X;
    private float mBaseDegree = ElementData.DEFAULT_ROTATION_X;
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
            } else if (i == 3) {
                ElementAnimator.this.endAllAnimationsInner();
            } else if (i == 4) {
                ElementAnimator.this.changeModeInner(message.arg1, message.arg2 == 1);
            }
        }
    };
    private Handler mRotationStartHandler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(Message message) {
            float fAbs = Math.abs(ElementAnimator.this.mRotationSpeed);
            if (fAbs <= 0.001f || fAbs > 100.0f) {
                ElementAnimator.this.mIsRotating = false;
                ElementAnimator.this.mRotationSpeed = ElementData.DEFAULT_ROTATION_X;
                ElementAnimator.this.mRotationStartHandler.removeMessages(0);
                ElementAnimator.this.mRotationStopHandler.removeMessages(0);
                return;
            }
            float currentMaxDegree = ElementAnimator.this.getCurrentMaxDegree();
            if (ElementAnimator.this.mBaseDegree == ElementData.DEFAULT_ROTATION_X) {
                ElementAnimator elementAnimator = ElementAnimator.this;
                elementAnimator.mBaseDegree = elementAnimator.mElementData.rotateY;
            }
            ElementAnimator.this.mElementData.rotateY -= ElementAnimator.this.mRotationSpeed * (((((-100.0f) / currentMaxDegree) * Math.abs(ElementAnimator.this.mBaseDegree - ElementAnimator.this.mElementData.rotateY)) + 100.0f) / 50.0f);
            ElementAnimator.this.mSurfaceView.requestRender();
            ElementAnimator.this.mRotationStartHandler.sendEmptyMessageDelayed(0, 10L);
        }
    };
    private Handler mRotationStopHandler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(Message message) {
            float fAbs = Math.abs(ElementAnimator.this.mRotationSpeed) / 30.0f;
            if (ElementAnimator.this.mRotationSpeed > ElementData.DEFAULT_ROTATION_X) {
                ElementAnimator.access$724(ElementAnimator.this, fAbs);
            } else if (ElementAnimator.this.mRotationSpeed < ElementData.DEFAULT_ROTATION_X) {
                ElementAnimator.access$716(ElementAnimator.this, fAbs);
            }
            ElementAnimator.this.mRotationStopHandler.sendEmptyMessageDelayed(0, 10L);
        }
    };

    public void setAodBgOff() {
    }

    static /* synthetic */ float access$716(ElementAnimator elementAnimator, float f) {
        float f2 = elementAnimator.mRotationSpeed + f;
        elementAnimator.mRotationSpeed = f2;
        return f2;
    }

    static /* synthetic */ float access$724(ElementAnimator elementAnimator, float f) {
        float f2 = elementAnimator.mRotationSpeed - f;
        elementAnimator.mRotationSpeed = f2;
        return f2;
    }

    public ElementAnimator(GLSurfaceView gLSurfaceView, ElementData elementData) {
        this.mWakeLock = null;
        this.mSurfaceView = gLSurfaceView;
        this.mWakeLock = ((PowerManager) gLSurfaceView.getContext().getSystemService("power")).newWakeLock(128, Constants.TAG);
        this.mElementData = elementData;
    }

    public void onDrawElementFinished() {
        if (this.mCurAnimType == 1) {
            if (this.mCurMode == 1) {
                this.mElementData.animateStep += 1.0f;
            } else {
                this.mElementData.animateStep -= 0.4f;
            }
        }
    }

    private void wakeLock(long j) {
        // Changed: needs a permission, and the always-on display works without it.
    }

    public void changeMode(int i, boolean z) {
        if (this.mHandler.hasMessages(4)) {
            this.mHandler.removeMessages(4);
        }
        Handler handler = this.mHandler;
        handler.sendMessage(handler.obtainMessage(4, i, z ? 1 : 0));
    }

    public void changeModeInner(int i, boolean z) {
        if (this.mCurMode == i) {
            return;
        }
        if (i == 0) {
            endAllAnimationsInner();
        } else {
            this.mAnimSequence++;
            if (z) {
                this.mCurAnimType = 1;
            } else {
                this.mCurAnimType = 0;
            }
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
        this.mRotationSpeed = ElementData.DEFAULT_ROTATION_X;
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
    }

    public void endAllAnimations() {
        this.mHandler.sendEmptyMessage(3);
    }

    public void endAllAnimationsInner() {
        ObjectAnimator objectAnimator = this.mFlickAnimation;
        if (objectAnimator != null) {
            objectAnimator.end();
            this.mFlickAnimation = null;
        }
        this.mRotationStopHandler.removeMessages(0);
        this.mRotationSpeed = ElementData.DEFAULT_ROTATION_X;
        this.mIsRotating = false;
        AnimatorSet animatorSet = this.mTransitionAnimatorSet;
        if (animatorSet != null) {
            Iterator<Animator> it = animatorSet.getChildAnimations().iterator();
            while (it.hasNext()) {
                it.next().end();
            }
            this.mTransitionAnimatorSet.end();
            this.mTransitionAnimatorSet = null;
        }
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
            elementAnimator.mBaseDegree = elementAnimator.mElementData.rotateY;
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
            duration.addUpdateListener(animation -> this.mSurfaceView.requestRender());
            duration.addListener(new SequenceAnimatorListener(this.mAnimSequence));
        }
        return duration;
    }

    public void startTransition() {
        int i;
        cancelAllAnimationsInner();
        AnimatorSet animatorSet = new AnimatorSet();
        int i2 = this.mCurMode;
        int i3 = 0;
        if (i2 != 0) {
            if (i2 != 1) {
                if (i2 == 2) {
                    ElementData elementData = this.mElementData;
                    float f = elementData.scale;
                    float[] fArr = ElementData.SCALE;
                    if (f == fArr[0]) {
                        elementData.scale = fArr[1];
                    }
                    ElementData elementData2 = this.mElementData;
                    float f2 = elementData2.overBrightnessDot;
                    float[] fArr2 = ElementData.OVER_BRIGHTNESS_DOT;
                    if (f2 == fArr2[0]) {
                        elementData2.overBrightnessDot = fArr2[1];
                    }
                    ElementData elementData3 = this.mElementData;
                    float f3 = elementData3.overBrightnessLine;
                    float[] fArr3 = ElementData.OVER_BRIGHTNESS_LINE;
                    if (f3 == fArr3[0]) {
                        elementData3.overBrightnessLine = fArr3[1];
                    }
                    this.mElementData.setGroupAlpha(1.0f);
                    animatorSet.play(createAnimation("empty_for_draw", ElementData.DEFAULT_ROTATION_X, 1.0f, 0, 2100, null, true));
                    animatorSet.play(createAnimation("scale", this.mElementData.scale, ElementData.SCALE[2], 100, 2000, new SineInOut70()));
                    animatorSet.play(createAnimation("overBrightnessDot", this.mElementData.overBrightnessDot, ElementData.OVER_BRIGHTNESS_DOT[2], 750, 700, new PathInterpolator(0.17f, ElementData.DEFAULT_ROTATION_X, 0.83f, 1.0f)));
                    animatorSet.play(createAnimation("overBrightnessLine", this.mElementData.overBrightnessLine, ElementData.OVER_BRIGHTNESS_LINE[2], 750, 700, new PathInterpolator(0.17f, ElementData.DEFAULT_ROTATION_X, 0.83f, 1.0f)));
                    animatorSet.play(createAnimation("rotateX", this.mElementData.rotateX, ElementData.DEFAULT_ROTATION_X, 0, 2100, new SineInOut70()));
                    animatorSet.play(createAnimation("rotateY", this.mElementData.rotateY, ElementData.DEFAULT_ROTATION_X, 0, 2100, new SineInOut70()));
                    animatorSet.play(createAnimation("alphaAodFgObjects", this.mElementData.alphaAodFgObjects, ElementData.DEFAULT_ROTATION_X, 750, 700, new PathInterpolator(0.17f, ElementData.DEFAULT_ROTATION_X, 0.83f, 1.0f)));
                    animatorSet.play(createAnimation("alphaAodBgObjects", this.mElementData.alphaAodBgObjects, ElementData.DEFAULT_ROTATION_X, 750, 700, new PathInterpolator(0.17f, ElementData.DEFAULT_ROTATION_X, 0.83f, 1.0f)));
                    animatorSet.play(createAnimation("alphaLockDot", ElementData.DEFAULT_ROTATION_X, 1.0f, 0, 750, new SineOut33()));
                    animatorSet.play(createAnimation("alphaLockDot", 1.0f, ElementData.DEFAULT_ROTATION_X, 750, 700, new PathInterpolator(0.17f, ElementData.DEFAULT_ROTATION_X, 0.83f, 1.0f)));
                    animatorSet.play(createAnimation("alphaLockLine", ElementData.DEFAULT_ROTATION_X, 0.8f, 0, 750, new SineOut33()));
                    animatorSet.play(createAnimation("alphaLockLine", 0.8f, ElementData.DEFAULT_ROTATION_X, 750, 700, new PathInterpolator(0.17f, ElementData.DEFAULT_ROTATION_X, 0.83f, 1.0f)));
                    animatorSet.play(createAnimation("alphaLockFaces", ElementData.DEFAULT_ROTATION_X, 0.5f, 400, 1600, new SineOut33()));
                    animatorSet.play(createAnimation("alphaLockBg", ElementData.DEFAULT_ROTATION_X, 1.0f, 0, 1000, new SineOut33()));
                } else if (i2 == 3) {
                    ElementData elementData4 = this.mElementData;
                    float f4 = elementData4.scale;
                    float[] fArr4 = ElementData.SCALE;
                    if (f4 == fArr4[0]) {
                        elementData4.scale = fArr4[2];
                    }
                    ElementData elementData5 = this.mElementData;
                    float f5 = elementData5.overBrightnessDot;
                    float[] fArr5 = ElementData.OVER_BRIGHTNESS_DOT;
                    if (f5 == fArr5[0]) {
                        elementData5.overBrightnessDot = fArr5[2];
                    }
                    ElementData elementData6 = this.mElementData;
                    float f6 = elementData6.overBrightnessLine;
                    float[] fArr6 = ElementData.OVER_BRIGHTNESS_LINE;
                    if (f6 == fArr6[0]) {
                        elementData6.overBrightnessLine = fArr6[2];
                    }
                    this.mElementData.setGroupAlpha(1.0f);
                    animatorSet.play(createAnimation("empty_for_draw", ElementData.DEFAULT_ROTATION_X, 1.0f, 0, 1667, null, true));
                    animatorSet.play(createAnimation("scale", this.mElementData.scale, ElementData.SCALE[3], 0, 1400, new SineInOut90()));
                    animatorSet.play(createAnimation("overBrightnessDot", this.mElementData.overBrightnessDot, ElementData.OVER_BRIGHTNESS_DOT[3], 0, 767));
                    animatorSet.play(createAnimation("overBrightnessLine", this.mElementData.overBrightnessLine, ElementData.OVER_BRIGHTNESS_LINE[3], 0, 767));
                    float f7 = this.mElementData.rotateX;
                    if (f7 != ElementData.DEFAULT_ROTATION_X) {
                        animatorSet.play(createAnimation("rotateX", f7, f7, 0, 1667, new SineInOut90()));
                    }
                    float f8 = this.mElementData.rotateY;
                    animatorSet.play(createAnimation("rotateY", f8, f8 - 20.0f, 0, 1667, new SineInOut90()));
                    animatorSet.play(createAnimation("alphaHomeDot", ElementData.DEFAULT_ROTATION_X, 1.0f, 0, 667, new PathInterpolator(0.17f, ElementData.DEFAULT_ROTATION_X, 0.83f, 1.0f)));
                    if (!this.mHomeSensorEnabled) {
                        animatorSet.play(createAnimation("alphaHomeDot", 1.0f, ElementData.DEFAULT_ROTATION_X, 867, 800, new PathInterpolator(0.17f, ElementData.DEFAULT_ROTATION_X, 0.83f, 1.0f)));
                    }
                    animatorSet.play(createAnimation("alphaHomeLine", ElementData.DEFAULT_ROTATION_X, 0.5f, 0, 367, new PathInterpolator(0.33f, ElementData.DEFAULT_ROTATION_X, 0.67f, 1.0f)));
                    animatorSet.play(createAnimation("alphaHomeLine", 0.5f, ElementData.DEFAULT_ROTATION_X, 367, 900, new SineOut33()));
                    animatorSet.play(createAnimation("alphaHomeBg", ElementData.DEFAULT_ROTATION_X, 1.0f, 133, 900, new SineInOut33()));
                    animatorSet.play(createAnimation("alphaLockFaces", this.mElementData.alphaLockFaces, ElementData.DEFAULT_ROTATION_X, 0, 1200, new PathInterpolator(0.33f, ElementData.DEFAULT_ROTATION_X, ElementData.DEFAULT_ROTATION_X, 1.0f)));
                    float f9 = this.mElementData.alphaLockDot;
                    if (f9 != ElementData.DEFAULT_ROTATION_X) {
                        animatorSet.play(createAnimation("alphaLockDot", f9, ElementData.DEFAULT_ROTATION_X, 0, 1200, new PathInterpolator(0.33f, ElementData.DEFAULT_ROTATION_X, ElementData.DEFAULT_ROTATION_X, 1.0f)));
                    }
                    float f10 = this.mElementData.alphaLockLine;
                    if (f10 != ElementData.DEFAULT_ROTATION_X) {
                        animatorSet.play(createAnimation("alphaLockLine", f10, ElementData.DEFAULT_ROTATION_X, 0, 1200, new PathInterpolator(0.33f, ElementData.DEFAULT_ROTATION_X, ElementData.DEFAULT_ROTATION_X, 1.0f)));
                    }
                    float f11 = this.mElementData.alphaAodFgObjects;
                    if (f11 != ElementData.DEFAULT_ROTATION_X) {
                        animatorSet.play(createAnimation("alphaAodFgObjects", f11, ElementData.DEFAULT_ROTATION_X, 750, 700, new PathInterpolator(0.17f, ElementData.DEFAULT_ROTATION_X, 0.83f, 1.0f)));
                    }
                    float f12 = this.mElementData.alphaAodBgObjects;
                    if (f12 != ElementData.DEFAULT_ROTATION_X) {
                        animatorSet.play(createAnimation("alphaAodBgObjects", f12, ElementData.DEFAULT_ROTATION_X, 750, 700, new PathInterpolator(0.17f, ElementData.DEFAULT_ROTATION_X, 0.83f, 1.0f)));
                    }
                    animatorSet.play(createAnimation("alphaLockBg", this.mElementData.alphaLockBg, ElementData.DEFAULT_ROTATION_X, 0, 1200, new PathInterpolator(0.33f, ElementData.DEFAULT_ROTATION_X, ElementData.DEFAULT_ROTATION_X, 1.0f)));
                }
                i = 0;
            } else {
                i3 = 4000;
                this.mElementData.alphaAodFgObjects = 1.0f;
                animatorSet.play(createAnimation("empty_for_draw", ElementData.DEFAULT_ROTATION_X, 1.0f, 0, 4000, null, true));
                float[] fArr7 = ElementData.SCALE;
                animatorSet.play(createAnimation("scale", fArr7[0], fArr7[1], 0, 3500, new SineInOut60()));
                animatorSet.play(createAnimation("overBrightnessDot", this.mElementData.overBrightnessDot, ElementData.OVER_BRIGHTNESS_DOT[1], 3400, 600));
                animatorSet.play(createAnimation("overBrightnessLine", this.mElementData.overBrightnessLine, ElementData.OVER_BRIGHTNESS_LINE[1], 1000, 2300));
                animatorSet.play(createAnimation("alphaGroup1", ElementData.DEFAULT_ROTATION_X, 1.0f, 500, 2300));
                animatorSet.play(createAnimation("alphaGroup2", ElementData.DEFAULT_ROTATION_X, 1.0f, 600, 2500));
                animatorSet.play(createAnimation("alphaGroup3", ElementData.DEFAULT_ROTATION_X, 1.0f, 800, 2500));
                animatorSet.play(createAnimation("alphaGroup4", ElementData.DEFAULT_ROTATION_X, 1.0f, 900, 2300));
                animatorSet.play(createAnimation("alphaGroup5", ElementData.DEFAULT_ROTATION_X, 1.0f, 1100, 2300));
                animatorSet.play(createAnimation("alphaAodBgObjects", ElementData.DEFAULT_ROTATION_X, 0.8f, 1000, 2300));
            }
            i = i3;
        } else {
            i = 0;
            this.mElementData.resetProperties();
            this.mSurfaceView.requestRender();
        }
        wakeLock(i);
        this.mTransitionAnimatorSet = animatorSet;
        animatorSet.start();
    }

    private void doneTransition() {
        int i = this.mCurMode;
        if (i == 0) {
            this.mElementData.resetProperties();
        } else if (i == 1) {
            ElementData elementData = this.mElementData;
            elementData.alphaAodFgObjects = ElementData.SCALE[1];
            elementData.alphaAodBgObjects = 0.8f;
            elementData.scale = 1.0f;
            elementData.overBrightnessDot = ElementData.OVER_BRIGHTNESS_DOT[1];
            elementData.overBrightnessLine = ElementData.OVER_BRIGHTNESS_LINE[1];
            // Changed: the fields alone do not reach the shapes
            elementData.setAlphaGroup1(1.0f);
            elementData.setAlphaGroup2(1.0f);
            elementData.setAlphaGroup3(1.0f);
            elementData.setAlphaGroup4(1.0f);
            elementData.setAlphaGroup5(1.0f);
        } else if (i == 2) {
            ElementData elementData2 = this.mElementData;
            elementData2.scale = ElementData.SCALE[2];
            elementData2.overBrightnessDot = ElementData.OVER_BRIGHTNESS_DOT[2];
            elementData2.overBrightnessLine = ElementData.OVER_BRIGHTNESS_LINE[2];
            elementData2.rotateX = ElementData.DEFAULT_ROTATION_X;
            elementData2.rotateY = ElementData.DEFAULT_ROTATION_X;
            elementData2.alphaAodFgObjects = ElementData.DEFAULT_ROTATION_X;
            elementData2.alphaAodBgObjects = ElementData.DEFAULT_ROTATION_X;
            elementData2.alphaLockFaces = 0.6f;
            elementData2.alphaLockDot = ElementData.DEFAULT_ROTATION_X;
            elementData2.alphaLockLine = ElementData.DEFAULT_ROTATION_X;
            elementData2.alphaLockBg = 1.0f;
        } else if (i == 3) {
            ElementData elementData3 = this.mElementData;
            elementData3.alphaAodFgObjects = ElementData.DEFAULT_ROTATION_X;
            elementData3.setGroupAlpha(1.0f);
            ElementData elementData4 = this.mElementData;
            elementData4.scale = ElementData.SCALE[3];
            elementData4.overBrightnessDot = ElementData.OVER_BRIGHTNESS_DOT[3];
            elementData4.overBrightnessLine = ElementData.OVER_BRIGHTNESS_LINE[3];
            elementData4.alphaLockFaces = ElementData.DEFAULT_ROTATION_X;
            if (this.mHomeSensorEnabled) {
                elementData4.alphaLockDot = 1.0f;
            } else {
                elementData4.alphaLockDot = ElementData.DEFAULT_ROTATION_X;
            }
            ElementData elementData5 = this.mElementData;
            elementData5.alphaLockLine = ElementData.DEFAULT_ROTATION_X;
            elementData5.alphaHomeDot = ElementData.DEFAULT_ROTATION_X;
            elementData5.alphaHomeLine = ElementData.DEFAULT_ROTATION_X;
            elementData5.alphaLockBg = ElementData.DEFAULT_ROTATION_X;
            elementData5.alphaHomeBg = 1.0f;
        }
        this.mSurfaceView.requestRender();
    }

    public void onFlick(float f) {
        if (this.mCurAnimType == 1) {
            return;
        }
        this.mCurAnimType = 2;
        this.mAnimSequence++;
        cancelAllAnimationsInner();
        float f2 = f < ElementData.DEFAULT_ROTATION_X ? -20.0f : 20.0f;
        float f3 = this.mElementData.rotateY;
        this.mFlickAnimation = createAnimation("rotateY", f3, f3 + f2, 0, 1000, new SineInOut90(), true);
        this.mFlickAnimation.start();
    }

    public void onGyroDataChanged(float f) {
        if (this.mCurAnimType != 0) {
            return;
        }
        this.mRotationSpeed += f / 100.0f;
        if (this.mIsRotating) {
            return;
        }
        this.mIsRotating = true;
        this.mRotationStartHandler.sendEmptyMessage(0);
        this.mRotationStopHandler.sendEmptyMessage(0);
    }

    public float getCurrentMaxDegree() {
        return this.mCurMode == 2 ? 30.0f : 15.0f;
    }

    public void setHomeSensorEnabled(boolean z, boolean z2) {
        this.mHomeSensorEnabled = z;
        if (z2) {
            return;
        }
        doneTransition();
    }
}
