package org.wiertelusjey.wallpapers.s8.tangram;

import android.content.Context;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import android.os.SystemClock;
import org.wiertelusjey.wallpapers.anim.GLAnimatorManager;
import org.wiertelusjey.wallpapers.anim.GLCalculateHelper;
import org.wiertelusjey.wallpapers.anim.GLCalculateUpdateListener;
import org.wiertelusjey.wallpapers.anim.GLValueAnimator;
import org.wiertelusjey.wallpapers.s8.common.TextureHelper;
import org.wiertelusjey.wallpapers.sine.SineOut33;
import java.util.ArrayList;

public abstract class TangramSystem {
    public static boolean ONE_DIRECTION_TILT = false;
    protected long beforeTime;
    Context context;
    protected GLValueAnimator hideAnimator;
    private GLSurfaceView mGlSurfaceView;
    protected long now;
    protected GLValueAnimator showAnimator;
    protected int textureMap;
    protected TangramTextureShaderProgram textureProgram;
    protected float rotateMaxTop = 80.0f;
    protected float rotateMaxBottom = 80.0f;
    public float term = 0.0f;
    protected float maxMoveDistance = 0.1f;
    protected float maxMoveSpeed = 0.0044f;
    protected float showEasing = 0.2f;
    protected float tiltEasing = 0.09f;
    protected float gyroMultiple = 1.3f;
    protected float speedAcc = 10.0f;
    protected float overallAlpha = 0.0f;
    /**
     * Added: 0 on a phone, 1 on a wide tablet. The parts leave a narrow screen at
     * once when unlocking, but would fly all the way across a wide one. There they
     * mostly fade.
     */
    public float wide = 0.0f;
    protected float overallScale = 1.0f;
    protected float showingProgress = 0.0f;
    protected float hideingProgress = 0.0f;
    protected boolean isLeft = false;
    protected float targetGyroValue = 0.0f;
    protected float plusXDirectionForInitAnimation = 1.0f;
    protected float plusXDistanceForInitAnimation = 0.3f;
    protected float plusTangramAlpha = 0.0f;
    protected ArrayList<Tangram> tagrams = new ArrayList<>();
    protected ArrayList<TangramData> datas = new ArrayList<>();
    protected TangramMapData tangramMapData = getTextureMapData();
    protected float[][] vertexData = this.tangramMapData.VERTEX_DATA;
    GLCalculateHelper calculateHelper = GLAnimatorManager.getInstance().createCalculateHelper();

    protected abstract void calculateFrame();

    protected abstract TangramMapData getTextureMapData();

    public TangramSystem(Context context) {
        this.context = context;
        this.calculateHelper.addUpdateListener(new GLCalculateUpdateListener() {
            @Override
            public void onUpdateCurrentValue(float value) {
                TangramSystem.this.now = SystemClock.uptimeMillis();
                if (TangramSystem.this.beforeTime == 0) {
                    TangramSystem.this.beforeTime = TangramSystem.this.now;
                    return;
                }
                TangramSystem.this.term = TangramSystem.this.now - TangramSystem.this.beforeTime;
                if (TangramSystem.this.term == 0.0f) {
                    return;
                }
                TangramSystem.this.calculateFrame();
                TangramSystem.this.beforeTime = TangramSystem.this.now;
            }

            public void onFinishUpdateValue(float value) {
            }
        });
    }

    public void setTiltOption(float maxMoveDistance, float maxMoveSpeed, float showEasing, float tiltEasing, float gyroMultiple) {
        this.maxMoveDistance = maxMoveDistance;
        this.maxMoveSpeed = maxMoveSpeed;
        this.showEasing = showEasing;
        this.tiltEasing = tiltEasing;
        this.gyroMultiple = gyroMultiple;
    }

    public void onSurfaceCreated() {
        // After a lost GL context this runs again.
        this.datas.clear();
        this.tagrams.clear();
        makeTangramData();
        this.textureProgram = new TangramTextureShaderProgram(this.context);
        for (int i = 0; i < this.tangramMapData.VERTEX_DATA.length; i++) {
            Tangram triangle = new Tangram(this.tangramMapData.VERTEX_DATA[i]);
            this.tagrams.add(triangle);
        }
        this.textureMap = TextureHelper.loadTexture(this.context, this.tangramMapData.mapId);
    }

    protected void makeTangramData() {
        int rectCount = this.vertexData.length;
        for (int i = 0; i < rectCount; i++) {
            float[] result = this.vertexData[i];
            TangramData aData = new TangramData(i);
            aData.minX = result[4];
            aData.maxX = result[8];
            if (aData.maxX < aData.minX) {
                float temp = aData.maxX;
                aData.maxX = aData.minX;
                aData.minX = temp;
            }
            float temp2 = aData.maxX;
            aData.pivotX = ((temp2 - aData.minX) / 2.0f) + aData.minX;
            if (this.tangramMapData.objectType == 0) {
                this.rotateMaxTop = 40.0f;
                this.rotateMaxBottom = 60.0f;
                aData.rotateY = this.rotateMaxTop;
            } else if (this.tangramMapData.objectType == 1) {
                this.rotateMaxTop = 40.0f;
                this.rotateMaxBottom = 60.0f;
                if (i < rectCount / 2) {
                    aData.rotateY = this.rotateMaxTop;
                } else {
                    aData.rotateY = this.rotateMaxBottom;
                }
            } else if (this.tangramMapData.objectType != 3 && this.tangramMapData.objectType != 2) {
                if (this.tangramMapData.objectType == 4) {
                    aData.rotateY = 60.0f;
                } else if (this.tangramMapData.objectType == 5) {
                    aData.rotateY = 60.0f;
                }
            } else {
                aData.rotateY = 0.0f;
            }
            this.datas.add(aData);
        }
    }

    protected boolean checkIsDoneShowing() {
        for (int i = 0; i < this.datas.size(); i++) {
            if (this.datas.get(i).showingProgress != 1.0f) {
                return false;
            }
        }
        return true;
    }

    public void setGyroMovement(float value) {
        if (this.datas != null && this.datas.size() > 0 && checkIsDoneShowing()) {
            this.targetGyroValue = this.gyroMultiple * value;
            this.isLeft = value < 0.0f;
        }
    }

    public float getLinearTargetPosition(float targetPosition, float currentPosition) {
        float dx = (targetPosition - currentPosition) * 0.005f;
        if (Math.abs(dx) > this.maxMoveSpeed) {
            dx = this.maxMoveSpeed * (dx / Math.abs(dx));
        }
        float result = currentPosition + dx;
        if (result < (-this.maxMoveDistance)) {
            result = -this.maxMoveDistance;
        }
        if (result > this.maxMoveDistance) {
            return this.maxMoveDistance;
        }
        return result;
    }

    public void show(boolean withAnimation) {
        this.calculateHelper.start();
        this.hideingProgress = 0.0f;
        for (int i = 0; i < this.datas.size(); i++) {
            this.datas.get(i).plusMoveX = 0.0f;
            this.datas.get(i).currentAlpha = 0.0f;
            this.datas.get(i).showingProgress = 0.0f;
            this.datas.get(i).currentPosition = 0.0f;
        }
        this.showingProgress = 0.0f;
        this.overallScale = 1.0f;
        this.overallAlpha = 1.0f;
        this.targetGyroValue = 0.0f;
        if (this.showAnimator != null) {
            this.showAnimator.end();
        }
        if (this.hideAnimator != null) {
            this.hideAnimator.end();
        }
        if (withAnimation) {
            this.showAnimator = GLAnimatorManager.getInstance().createValueAnimator(this.showingProgress, 1.0f).setDuration(650L).setInterpolator(new SineOut33()).addUpdateListener(new GLValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(GLValueAnimator animation) {
                    float value = animation.getCurrentValue();
                    TangramSystem.this.showingProgress = value;
                    TangramSystem.this.invalidate();
                }
            });
            this.showAnimator.start();
        } else {
            this.showingProgress = 1.0f;
            invalidate();
        }
    }

    public void setTangramEasing(float value) {
        for (int i = 0; i < this.datas.size(); i++) {
            this.datas.get(i).easing = value;
        }
    }

    public void hide(boolean withAnimation) {
        this.calculateHelper.stop();
        if (this.showAnimator != null) {
            this.showAnimator.end();
        }
        if (this.hideAnimator != null) {
            this.hideAnimator.end();
        }
        if (withAnimation) {
            this.hideAnimator = GLAnimatorManager.getInstance().createValueAnimator(this.hideingProgress, 1.0f).setDuration(750L).setInterpolator(new SineOut33()).addUpdateListener(new GLValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(GLValueAnimator animation) {
                    float value = animation.getCurrentValue();
                    TangramSystem.this.hideingProgress = value;
                    TangramSystem.this.overallAlpha = 1.0f - value;
                    TangramSystem.this.overallScale = 2.0f - (1.0f - value);
                    TangramSystem.this.invalidate();
                }
            });
            this.hideAnimator.start();
        } else {
            this.hideingProgress = 1.0f;
            this.overallAlpha = 0.0f;
            this.overallScale = 1.0f;
            invalidate();
        }
    }

    protected void moveProgress() {
        int i = 0;
        if (this.tangramMapData.objectType == 0 || this.tangramMapData.objectType == 1) {
            while (true) {
                int i2 = i;
                if (i2 >= this.datas.size() / 2) {
                    break;
                }
                if (i2 == 0) {
                    this.datas.get(i2).showingProgress = this.showingProgress;
                } else {
                    float targetProgress = this.datas.get(i2 - 1).showingProgress;
                    float dProgress = targetProgress - this.datas.get(i2).showingProgress;
                    this.datas.get(i2).showingProgress += this.datas.get(i2).easing * dProgress;
                    if (Math.abs(targetProgress - this.datas.get(i2).showingProgress) < 0.001f) {
                        this.datas.get(i2).showingProgress = targetProgress;
                    }
                }
                i = i2 + 1;
            }
            for (int i3 = this.datas.size() - 1; i3 >= this.datas.size() / 2; i3--) {
                if (i3 == this.datas.size() - 1) {
                    this.datas.get(i3).showingProgress = this.showingProgress;
                } else {
                    float targetProgress2 = this.datas.get(i3 + 1).showingProgress;
                    float dProgress2 = targetProgress2 - this.datas.get(i3).showingProgress;
                    this.datas.get(i3).showingProgress += this.datas.get(i3).easing * dProgress2;
                    if (Math.abs(targetProgress2 - this.datas.get(i3).showingProgress) < 0.001f) {
                        this.datas.get(i3).showingProgress = targetProgress2;
                    }
                }
            }
            return;
        }
        if (this.tangramMapData.objectType != 2 && this.tangramMapData.objectType != 4 && this.tangramMapData.objectType != 5) {
            if (this.tangramMapData.objectType == 3) {
                for (int i4 = this.datas.size() - 1; i4 >= 0; i4--) {
                    if (i4 == this.datas.size() - 1) {
                        this.datas.get(i4).showingProgress = this.showingProgress;
                    } else {
                        float targetProgress3 = this.datas.get(i4 + 1).showingProgress;
                        float dProgress3 = targetProgress3 - this.datas.get(i4).showingProgress;
                        this.datas.get(i4).showingProgress += this.datas.get(i4).easing * dProgress3;
                        if (Math.abs(targetProgress3 - this.datas.get(i4).showingProgress) < 0.001f) {
                            this.datas.get(i4).showingProgress = targetProgress3;
                        }
                    }
                }
                return;
            }
            return;
        }
        while (true) {
            int i5 = i;
            if (i5 < this.datas.size()) {
                if (i5 == 0) {
                    this.datas.get(i5).showingProgress = this.showingProgress;
                } else {
                    float targetProgress4 = this.datas.get(i5 - 1).showingProgress;
                    float dProgress4 = targetProgress4 - this.datas.get(i5).showingProgress;
                    this.datas.get(i5).showingProgress += this.datas.get(i5).easing * dProgress4;
                    if (Math.abs(targetProgress4 - this.datas.get(i5).showingProgress) < 0.001f) {
                        this.datas.get(i5).showingProgress = targetProgress4;
                    }
                }
                i = i5 + 1;
            } else {
                return;
            }
        }
    }

    protected void moveLeft() {
        int i = 0;
        if (this.tangramMapData.objectType == 0 || this.tangramMapData.objectType == 1) {
            while (true) {
                int i2 = i;
                if (i2 >= this.datas.size() / 2) {
                    break;
                }
                if (i2 == 0) {
                    this.datas.get(i2).currentPosition = getLinearTargetPosition(this.targetGyroValue, this.datas.get(i2).currentPosition);
                } else {
                    float targetPosition = this.datas.get(i2 - 1).currentPosition;
                    float dx = targetPosition - this.datas.get(i2).currentPosition;
                    this.datas.get(i2).currentPosition += this.datas.get(i2).easing * dx;
                }
                i = i2 + 1;
            }
            for (int i3 = this.datas.size() - 1; i3 >= this.datas.size() / 2; i3--) {
                if (i3 == this.datas.size() - 1) {
                    this.datas.get(i3).currentPosition = getLinearTargetPosition(this.targetGyroValue, this.datas.get(i3).currentPosition);
                } else {
                    float targetPosition2 = this.datas.get(i3 + 1).currentPosition;
                    float dx2 = targetPosition2 - this.datas.get(i3).currentPosition;
                    this.datas.get(i3).currentPosition += this.datas.get(i3).easing * dx2;
                }
            }
            return;
        }
        if (this.tangramMapData.objectType != 3 && this.tangramMapData.objectType != 2 && this.tangramMapData.objectType != 4) {
            if (this.tangramMapData.objectType == 5) {
                for (int i4 = this.datas.size() - 1; i4 >= 0; i4--) {
                    if (i4 == this.datas.size() - 1) {
                        this.datas.get(i4).currentPosition = getLinearTargetPosition(this.targetGyroValue, this.datas.get(i4).currentPosition);
                    } else {
                        float targetPosition3 = this.datas.get(i4 + 1).currentPosition;
                        float dx3 = targetPosition3 - this.datas.get(i4).currentPosition;
                        this.datas.get(i4).currentPosition += this.datas.get(i4).easing * dx3;
                    }
                }
                return;
            }
            return;
        }
        while (true) {
            int i5 = i;
            if (i5 < this.datas.size()) {
                if (i5 == 0) {
                    this.datas.get(i5).currentPosition = getLinearTargetPosition(this.targetGyroValue, this.datas.get(i5).currentPosition);
                } else {
                    float targetPosition4 = this.datas.get(i5 - 1).currentPosition;
                    float dx4 = targetPosition4 - this.datas.get(i5).currentPosition;
                    this.datas.get(i5).currentPosition += this.datas.get(i5).easing * dx4;
                }
                i = i5 + 1;
            } else {
                return;
            }
        }
    }

    protected void moveRight() {
        if (this.tangramMapData.objectType == 0 || this.tangramMapData.objectType == 1) {
            for (int i = (this.datas.size() / 2) - 1; i >= 0; i--) {
                if (i == (this.datas.size() / 2) - 1) {
                    this.datas.get(i).currentPosition = getLinearTargetPosition(this.targetGyroValue, this.datas.get(i).currentPosition);
                } else {
                    float targetPosition = this.datas.get(i + 1).currentPosition;
                    float dx = targetPosition - this.datas.get(i).currentPosition;
                    this.datas.get(i).currentPosition += this.datas.get(i).easing * dx;
                }
            }
            for (int i2 = this.datas.size() / 2; i2 < this.datas.size(); i2++) {
                if (i2 == this.datas.size() / 2) {
                    this.datas.get(i2).currentPosition = getLinearTargetPosition(this.targetGyroValue, this.datas.get(i2).currentPosition);
                } else {
                    float targetPosition2 = this.datas.get(i2 - 1).currentPosition;
                    float dx2 = targetPosition2 - this.datas.get(i2).currentPosition;
                    this.datas.get(i2).currentPosition += this.datas.get(i2).easing * dx2;
                }
            }
            return;
        }
        if (this.tangramMapData.objectType == 3 || this.tangramMapData.objectType == 2 || this.tangramMapData.objectType == 4) {
            for (int i3 = this.datas.size() - 1; i3 >= 0; i3--) {
                if (i3 == this.datas.size() - 1) {
                    this.datas.get(i3).currentPosition = getLinearTargetPosition(this.targetGyroValue, this.datas.get(i3).currentPosition);
                } else {
                    float targetPosition3 = this.datas.get(i3 + 1).currentPosition;
                    float dx3 = targetPosition3 - this.datas.get(i3).currentPosition;
                    this.datas.get(i3).currentPosition += this.datas.get(i3).easing * dx3;
                }
            }
            return;
        }
        if (this.tangramMapData.objectType == 5) {
            for (int i4 = 0; i4 < this.datas.size(); i4++) {
                if (i4 == 0) {
                    this.datas.get(i4).currentPosition = getLinearTargetPosition(this.targetGyroValue, this.datas.get(i4).currentPosition);
                } else {
                    float targetPosition4 = this.datas.get(i4 - 1).currentPosition;
                    float dx4 = targetPosition4 - this.datas.get(i4).currentPosition;
                    this.datas.get(i4).currentPosition += this.datas.get(i4).easing * dx4;
                }
            }
        }
    }

    public void draw(float[] modelViewProjectionMatrix, float[] viewMatrix, float[] projectionMatrix, float scale, float translationX, float translationY) {
        int i = 0;
        while (true) {
            int i2 = i;
            if (i2 < this.tagrams.size()) {
                Tangram triangle = this.tagrams.get(i2);
                TangramData data = this.datas.get(i2);
                float pivotPoint = data.pivotX;
                float targetDegree = (1.0f - data.showingProgress) * data.rotateY;
                this.datas.get(i2).plusMoveX = this.plusXDirectionForInitAnimation * this.plusXDistanceForInitAnimation * (1.0f - data.showingProgress);
                float hideMove = this.hideingProgress * (1.0f - 0.85f * this.wide);
                float movementX = data.currentPosition + data.plusMoveX + (data.plusHideMoveX * hideMove);
                float movementY = data.plusHideMoveY * hideMove;
                float hideScale = 1.0f + (this.overallScale - 1.0f) * (1.0f - 0.65f * this.wide);
                float alpha = data.showingProgress * this.overallAlpha;
                Matrix.setIdentityM(viewMatrix, 0);
                Matrix.translateM(viewMatrix, 0, 0.0f, 0.0f, -6.0f);
                Matrix.scaleM(viewMatrix, 0, scale, scale, 1.0f);
                Matrix.translateM(viewMatrix, 0, pivotPoint, 0.0f, 0.0f);
                Matrix.rotateM(viewMatrix, 0, targetDegree, 0.0f, 1.0f, 0.0f);
                Matrix.translateM(viewMatrix, 0, -pivotPoint, 0.0f, 0.0f);
                Matrix.multiplyMM(modelViewProjectionMatrix, 0, projectionMatrix, 0, viewMatrix, 0);
                Matrix.scaleM(modelViewProjectionMatrix, 0, hideScale, hideScale, 1.0f);
                Matrix.translateM(modelViewProjectionMatrix, 0, translationX, translationY, 0.0f);
                this.textureProgram.useProgram();
                this.textureProgram.setUniforms(modelViewProjectionMatrix, this.textureMap, movementX, movementY, alpha);
                triangle.bindData(this.textureProgram);
                triangle.drawRect();
                i = i2 + 1;
            } else {
                return;
            }
        }
    }

    public void setGlSurfaceView(GLSurfaceView view) {
        this.mGlSurfaceView = view;
    }

    public void invalidate() {
        if (this.mGlSurfaceView != null) {
            this.mGlSurfaceView.requestRender();
        }
    }
}
