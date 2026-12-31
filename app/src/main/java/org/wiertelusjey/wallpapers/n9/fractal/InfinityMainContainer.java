package org.wiertelusjey.wallpapers.n9.fractal;

import android.app.KeyguardManager;
import android.content.ContentResolver;
import android.content.Context;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Handler;
import android.os.PowerManager;
import android.provider.Settings;
import android.util.Log;
import android.view.MotionEvent;
import org.wiertelusjey.wallpapers.n9.DeviceColorBasedData;
import org.wiertelusjey.wallpapers.n9.wbgl.IWbglContainer;
import javax.microedition.khronos.opengles.GL10;

public class InfinityMainContainer implements IWbglContainer {
    public static final String SETTINGS_INFINITY_MOTION_EFFECT = "infinity_motion_effect";
    ContentResolver mContentResolver;
    private Context mContext;
    private DeviceColorBasedData mDeviceData;
    private ElementAnimator mElementAnimator;
    private ElementData mElementData;
    private FlickDetector mFlickDetector;
    private boolean mForceDraw;
    private int mHeight;
    private boolean mHomeSensorEnabled;
    private boolean mInitialized;
    private boolean mIsPreview;
    private boolean mAod;
    private boolean mIsVisible;
    private KeyguardManager mKeyguardManager;
    private int mMode;
    private boolean mPendingModeChange;
    private PowerManager mPowerManager;
    private Renderable mRenderable;
    ContentObserver mSettingsObserver;
    private TiltDetector mTiltDetector;
    private int mWidth;

    public InfinityMainContainer(Context context, DeviceColorBasedData deviceColorBasedData) {
        this(context, deviceColorBasedData, false);
    }

    public InfinityMainContainer(Context context, DeviceColorBasedData deviceColorBasedData, boolean z) {
        this.mIsVisible = true;
        this.mIsPreview = false;
        this.mMode = 0;
        this.mPendingModeChange = false;
        this.mForceDraw = false;
        this.mInitialized = false;
        this.mWidth = 0;
        this.mHeight = 0;
        this.mHomeSensorEnabled = false;
        this.mContext = context;
        this.mPowerManager = (PowerManager) this.mContext.getSystemService("power");
        this.mKeyguardManager = (KeyguardManager) this.mContext.getSystemService("keyguard");
        this.mIsPreview = z;
        this.mDeviceData = deviceColorBasedData;
        if (deviceColorBasedData != null) {
            Constants.LOCK_ROTATE_START_Z = deviceColorBasedData.lockRotationStartZ;
        }
        this.mContentResolver = context.getContentResolver();
        loadHomeSensorSettingsValue();
    }

    @Override
    public void setRenderable(Renderable renderable) {
        this.mRenderable = renderable;
    }

    @Override
    public boolean onTouchEvent(MotionEvent motionEvent) {
        FlickDetector flickDetector;
        if (!isSensorEnabled() || (flickDetector = this.mFlickDetector) == null) {
            return false;
        }
        flickDetector.onTouchEvent(motionEvent);
        return false;
    }

    @Override
    public void onSurfaceChanged(GL10 gl10, int i, int i2) {
        updateSize(i, i2);
        updateSensors();
    }

    @Override
    public void onVisibilityChanged(int i) {
        if (i == 0) {
            onVisibilityChanged(true);
        } else {
            onVisibilityChanged(false);
        }
    }

    public void onVisibilityChanged(boolean z) {
        ElementAnimator elementAnimator;
        this.mIsVisible = z;
        updateSensors();
        if (!z && (elementAnimator = this.mElementAnimator) != null) {
            elementAnimator.endAllAnimations();
        }
        this.mRenderable.requestRender();
    }

    public void updateSize(int i, int i2) {
        if (this.mInitialized && this.mWidth == i && this.mHeight == i2) {
            return;
        }
        this.mWidth = i;
        this.mHeight = i2;
        this.mForceDraw = true;
        initObjects(i, i2);
        if (this.mIsPreview) {
            return;
        }
        initMode();
    }

    public void initObjects(int i, int i2) {
        ElementData elementData = this.mElementData;
        if (elementData == null) {
            this.mElementData = new ElementData(this.mContext, i, i2, this.mDeviceData);
        } else {
            elementData.updateScreenSize(i, i2);
        }
        if (this.mElementAnimator == null) {
            this.mElementAnimator = new ElementAnimator(this.mContext, this.mRenderable, this.mElementData);
        }
        this.mElementAnimator.setHomeSensorEnabled(this.mHomeSensorEnabled, this.mIsPreview);
        FlickDetector flickDetector = this.mFlickDetector;
        if (flickDetector == null) {
            this.mFlickDetector = new FlickDetector(this.mElementAnimator);
        } else {
            flickDetector.setAnimator(this.mElementAnimator);
        }
        TiltDetector tiltDetector = this.mTiltDetector;
        if (tiltDetector == null) {
            this.mTiltDetector = new TiltDetector(this.mContext, this.mElementAnimator);
        } else {
            tiltDetector.pause();
            this.mTiltDetector.setAnimator(this.mElementAnimator);
        }
        if (this.mIsPreview && this.mPendingModeChange) {
            this.mPendingModeChange = false;
            this.mElementAnimator.changeMode(this.mMode, true);
        }
        this.mInitialized = true;
    }

    @Override
    public void onDrawFrame(GL10 gl10) {
        if (this.mMode == 0 || this.mForceDraw || this.mIsVisible) {
            this.mForceDraw = false;
            ElementData elementData = this.mElementData;
            if (elementData != null) {
                elementData.drawElements();
            }
            ElementAnimator elementAnimator = this.mElementAnimator;
            if (elementAnimator != null) {
                elementAnimator.onDrawElementFinished();
            }
        }
    }

    private void initMode() {
        if (this.mKeyguardManager != null) {
            if (isDeviceProvisionedInSettingsDb()) {
                if (this.mPowerManager.isInteractive()) {
                    if (this.mKeyguardManager.isKeyguardLocked()) {
                        changeMode(2, false);
                        return;
                    } else {
                        changeMode(3, false);
                        return;
                    }
                }
                changeMode(0, false);
                return;
            }
            changeMode(3, false);
            return;
        }
        changeMode(3, false);
    }

    public void refreshMode() {
        initMode();
    }

    public int getMode() {
        return this.mMode;
    }

    private void changeMode() {
        int i = this.mMode;
        if (i == 0) {
            changeMode(1, true);
            return;
        }
        if (i == 1) {
            changeMode(2, true);
        } else if (i == 2) {
            changeMode(3, true);
        } else {
            changeMode(0, true);
        }
    }

    public void changeMode(int i) {
        changeMode(i, true);
    }

    public void changeMode(int i, boolean z) {
        this.mMode = i;
        ElementData elementData = this.mElementData;
        if (elementData != null) {
            elementData.changeMode(this.mMode);
        }
        if (this.mElementAnimator != null) {
            if (this.mMode != 1) {
                if (!this.mIsVisible) {
                    z = false;
                }
                this.mElementAnimator.changeMode(this.mMode, z);
            }
            this.mPendingModeChange = false;
        } else {
            this.mPendingModeChange = true;
        }
        updateSensors();
        this.mRenderable.requestRender();
    }

    public void setAodBgOff() {
        ElementAnimator elementAnimator = this.mElementAnimator;
        if (elementAnimator != null) {
            elementAnimator.setAodBgOff();
        }
    }

    /** Added: no sensors on the always-on display. */
    public void setAod(boolean active) {
        this.mAod = active;
        setAodStep(0);
        updateSensors();
    }

    /** Added: a little movement once per second. */
    public void setAodStep(int step) {
        // The display may be too sleepy to finish the start animation.
        if (step == 6 && this.mElementAnimator != null) this.mElementAnimator.endAllAnimations();
        if (this.mElementData != null) this.mElementData.aodStep = step;
        this.mRenderable.requestRender();
    }

    public void wakeAod() {
        if (this.mElementData == null || this.mElementAnimator.getCurrentAnimationType() != 0) {
            return;
        }
        this.mElementData.wakeAod();
        this.mRenderable.requestRender();
    }

    public void resetShapeData() {
        ElementData elementData = this.mElementData;
        if (elementData != null) {
            elementData.initElements();
        }
    }

    public boolean isDeviceProvisionedInSettingsDb() {
        return Settings.Global.getInt(this.mContext.getContentResolver(), "device_provisioned", 0) != 0;
    }

    public void clear() {
        ElementData elementData = this.mElementData;
        if (elementData != null) {
            elementData.clear();
        }
        ElementAnimator elementAnimator = this.mElementAnimator;
        if (elementAnimator != null) {
            elementAnimator.clear();
        }
        ContentObserver contentObserver = this.mSettingsObserver;
        if (contentObserver != null) {
            this.mContentResolver.unregisterContentObserver(contentObserver);
            this.mSettingsObserver = null;
        }
    }

    public void updateSensors() {
        if (this.mTiltDetector == null) {
            return;
        }
        if (isSensorEnabled()) {
            this.mTiltDetector.resume();
        } else {
            this.mTiltDetector.pause();
        }
    }
    public void loadHomeSensorSettingsValue() {
        this.mHomeSensorEnabled = true; // a system setting on the Note 9
    }

    public void setHomeSensorEnabled() {
        setHomeSensorEnabled(this.mHomeSensorEnabled);
    }

    public boolean isSensorEnabled() {
        if (!this.mIsVisible || this.mAod) {
            return false;
        }
        int i = this.mMode;
        if (i == 2) {
            return true;
        }
        return i == 3 && this.mHomeSensorEnabled;
    }

    public void setHomeSensorEnabled(boolean z) {
        this.mHomeSensorEnabled = z;
        ElementAnimator elementAnimator = this.mElementAnimator;
        if (elementAnimator != null) {
            elementAnimator.setHomeSensorEnabled(z, this.mIsPreview);
        }
        updateSensors();
    }
}
