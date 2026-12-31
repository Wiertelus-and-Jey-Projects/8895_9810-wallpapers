package org.wiertelusjey.wallpapers.s8.particle;

import android.content.Context;
import android.graphics.Color;
import android.opengl.GLES30;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import org.wiertelusjey.wallpapers.anim.GLAnimatorManager;
import org.wiertelusjey.wallpapers.anim.GLEasingHelper;
import org.wiertelusjey.wallpapers.anim.GLEasingUpdateListener;
import org.wiertelusjey.wallpapers.anim.GLValueAnimator;
import org.wiertelusjey.wallpapers.s8.common.VertexArray;
import org.wiertelusjey.wallpapers.sine.SineInOut90;
import java.util.ArrayList;

public class GalaxyParticleSystem {
    private static final int COLOR_COMPONENT_COUNT = 4;
    private static final int HIDE_HOME_COMPONENT_COUNT = 1;
    private static final int POSITION_COMPONENT_COUNT = 3;
    private static final int SIZE_COMPONENT_COUNT = 1;
    private static final int STRIDE = 36;
    private static final int TOTAL_COMPONENT_COUNT = 9;
    GLValueAnimator autoResetAnimator;
    Context context;
    GLValueAnimator deviceUnlockAnimator;
    GLEasingHelper easingHelper;
    GLValueAnimator flickRotationAnimator;
    private GLSurfaceView mGlSurfaceView;
    GLValueAnimator offRotationAnimator;
    GLValueAnimator onRotationAnimator;
    GLValueAnimator particleAlphaAnimator;
    GLValueAnimator particlePlusAlphaAnimator;
    private GalaxyParticleShaderProgram particleProgram;
    private float DEFAULT_WIDTH = 1440.0f;
    public float currentGyroValue = 0.0f;
    public float currentPlusValue = 0.0f;
    public float currentFlickValue = 0.0f;
    public float currentOnRotateValue = 0.0f;
    public float currentOffRotateValue = 0.0f;
    public float currentAutoResetRotateValue = 0.0f;
    public float currentDeviceUnlockRotateValue = 0.0f;
    public float currentParticleAlphaValue = 1.0f;
    public float currentParticlePlusAlphaValue = 1.0f;
    public float maxParticleDistance = 0.5f;
    public float minParticleDistance = 0.5f;
    public float particleSizeDegree = 1.0f;
    public float currentParticleMaxDistance = this.minParticleDistance;
    ArrayList<Integer> colorList = new ArrayList<>();
    public boolean isRight = true;
    public int count0 = 4000;
    public int count1 = 4000;
    public int count2 = 3000;
    public int count3 = 3000;
    public int count4 = 0;
    public int color0 = -1;
    public int color1 = -1;
    public int color2 = -1;
    public int color3 = -1;
    public int color4 = -1;
    public float radius0 = 1.3f;
    public float radius1 = 1.3f;
    public float radius2 = 1.2f;
    public float radius3 = 1.4f;
    public float radius4 = 0.8f;
    public float particleRadius0 = 0.9f;
    public float particleRadius1 = 0.6f;
    public float particleRadius2 = 0.5f;
    public float particleRadius3 = 0.6f;
    public float particleRadius4 = 0.6f;
    public float maxDegree0 = 7.0f;
    public float maxDegree1 = 7.0f;
    public float maxDegree2 = 7.0f;
    public float maxDegree3 = 7.0f;
    public float maxDegree4 = 7.0f;
    public float randValue0 = 0.2f;
    public float randValue1 = 0.4f;
    public float randValue2 = 0.4f;
    public float randValue3 = 0.6f;
    public float randValue4 = 3.0f;
    public float rotateDegreeHome = 6.0f;
    public float rotateDegreeLock = 20.0f;
    public float rotateDegreeAod = 9.0f;
    float maxRotateDegree = this.rotateDegreeHome;
    ArrayList<Geometry.Point> dataArray = new ArrayList<>();
    private final int maxParticleCount = (((this.count0 + this.count1) + this.count2) + this.count3) + this.count4;
    private final float[] particles = new float[this.maxParticleCount * 9];
    private final VertexArray vertexArray = new VertexArray(this.particles);

    public void setParticleSizeDegree(int width) {
        this.particleSizeDegree = width / this.DEFAULT_WIDTH;
    }

    public GalaxyParticleSystem(Context context) {
        int i = 0;
        this.context = context;
        makeParticleWithDegree4(this.dataArray, this.count0, this.radius0, this.particleRadius0, this.maxDegree0, this.randValue0, this.color0);
        makeParticleWithDegree4(this.dataArray, this.count1, this.radius1, this.particleRadius1, this.maxDegree1, this.randValue1, this.color1);
        makeParticleWithDegree4(this.dataArray, this.count2, this.radius2, this.particleRadius2, this.maxDegree2, this.randValue2, this.color2);
        makeParticleWithDegree4(this.dataArray, this.count3, this.radius3, this.particleRadius3, this.maxDegree3, this.randValue3, this.color3);
        makeParticleWithDegree5(this.dataArray, this.count4, this.radius4, this.particleRadius4, this.maxDegree4, this.randValue4, this.color4);
        while (true) {
            int i2 = i;
            if (i2 < this.dataArray.size()) {
                addParticle(i2, this.dataArray.get(i2), this.colorList.get(i2).intValue());
                i = i2 + 1;
            } else {
                this.easingHelper = GLAnimatorManager.getInstance().createEasingHelper();
                this.easingHelper.setEasing(0.02f);
                this.easingHelper.setMinDiffer(0.001f);
                this.easingHelper.addUpdateListener(new GLEasingUpdateListener() {
                    @Override
                    public void onUpdateCurrentValue(float value) {
                        GalaxyParticleSystem.this.currentGyroValue = value;
                        GalaxyParticleSystem.this.invalidate();
                    }

                    public void onFinishUpdateValue(float value) {
                    }
                });
                this.easingHelper.start();
                return;
            }
        }
    }

    public void onSurfaceCreated() {
        this.particleProgram = new GalaxyParticleShaderProgram(this.context);
    }

    public void addParticle(int index, Geometry.Point position, int color) {
        int particleOffset = index * 9;
        int currentOffset = particleOffset + 1;
        this.particles[particleOffset] = position.x;
        int currentOffset2 = currentOffset + 1;
        this.particles[currentOffset] = position.y;
        int currentOffset3 = currentOffset2 + 1;
        this.particles[currentOffset2] = position.z;
        int currentOffset4 = currentOffset3 + 1;
        this.particles[currentOffset3] = Color.red(color) / 255.0f;
        int currentOffset5 = currentOffset4 + 1;
        this.particles[currentOffset4] = Color.green(color) / 255.0f;
        int currentOffset6 = currentOffset5 + 1;
        this.particles[currentOffset5] = Color.blue(color) / 255.0f;
        int currentOffset7 = currentOffset6 + 1;
        this.particles[currentOffset6] = position.alpha;
        int currentOffset8 = currentOffset7 + 1;
        this.particles[currentOffset7] = position.radius;
        int i = currentOffset8 + 1;
        this.particles[currentOffset8] = position.hideOnHome;
        this.vertexArray.updateBuffer(this.particles, particleOffset, 9);
    }

    public void makeParticleWithDegree4(ArrayList<Geometry.Point> tempData, int count, float radius, float particleRadius, float maxDegree, float randValue, int color) {
        for (int i = 0; i < count; i++) {
            float progress = (float) i / count;
            float degree = progress * maxDegree;
            float py = getRandValue(randValue);
            float px = ((float) (((double) radius) * Math.cos(degree))) + getRandValue(randValue);
            float pz = ((float) (((double) radius) * Math.sin(degree))) + getRandValue(randValue);
            Geometry.Point aModel = new Geometry.Point(px, py, pz);
            aModel.plusAlpha = 0.0f;
            if (i % 10 == 0 || i % 10 == 3 || i % 10 == 6) {
                aModel.hideOnHome = 1.0f;
            } else {
                aModel.hideOnHome = 3.0f;
            }
            aModel.alpha = (float) ((Math.random() * 0.800000011920929d) + 0.009999999776482582d);
            aModel.radius = particleRadius;
            this.colorList.add(Integer.valueOf(color));
            tempData.add(aModel);
        }
    }

    public void makeParticleWithDegree5(ArrayList<Geometry.Point> tempData, int count, float radius, float particleRadius, float maxDegree, float randValue, int color) {
        for (int i = 0; i < count; i++) {
            float progress = (float) i / count;
            float degree = progress * maxDegree;
            float py = getRandValue(randValue * 2.0f);
            float px = ((float) (((double) radius) * Math.cos(degree))) + getRandValue(2.0f * randValue);
            float pz = ((float) (((double) radius) * Math.sin(degree))) + (getRandValue(randValue) * 0.6f);
            Geometry.Point aModel = new Geometry.Point(px, py, pz);
            aModel.plusAlpha = 0.0f;
            if (i % 3 == 0) {
                aModel.hideOnHome = 1.0f;
            } else {
                aModel.hideOnHome = 3.0f;
            }
            aModel.alpha = (float) ((Math.random() * 0.800000011920929d) + 0.009999999776482582d);
            aModel.radius = particleRadius;
            this.colorList.add(Integer.valueOf(color));
            tempData.add(aModel);
        }
    }

    public float getRandValue(float randValue) {
        return (float) ((Math.random() * ((double) randValue)) - ((double) (randValue / 2.0f)));
    }

    public void changeFlickValue(float from, float target, long duration) {
        if (this.flickRotationAnimator != null) {
            this.flickRotationAnimator.end();
        }
        this.flickRotationAnimator = GLAnimatorManager.getInstance().createValueAnimator(from, target).setDuration(duration).addUpdateListener(new GLValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(GLValueAnimator animation) {
                GalaxyParticleSystem.this.currentFlickValue = animation.getCurrentValue();
                GalaxyParticleSystem.this.invalidate();
            }
        }).setInterpolator(new SineInOut90());
        this.flickRotationAnimator.start();
    }

    public void makePaticleSmall() {
        GLAnimatorManager.getInstance().createValueAnimator(this.currentParticleMaxDistance * 10.0f, this.minParticleDistance * 10.0f).addUpdateListener(new GLValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(GLValueAnimator animation) {
                GalaxyParticleSystem.this.currentParticleMaxDistance = animation.getCurrentValue() / 10.0f;
                GalaxyParticleSystem.this.invalidate();
            }
        }).setDuration(1000L).start();
    }

    public void makePaticleBig() {
        GLAnimatorManager.getInstance().createValueAnimator(this.currentParticleMaxDistance * 10.0f, this.maxParticleDistance * 10.0f).addUpdateListener(new GLValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(GLValueAnimator animation) {
                GalaxyParticleSystem.this.currentParticleMaxDistance = animation.getCurrentValue() / 10.0f;
                GalaxyParticleSystem.this.invalidate();
            }
        }).setDuration(1000L).start();
    }

    public void setMaxpaticleDistance(float value) {
        this.currentParticleMaxDistance = value;
    }

    public void changeOnRotateValue(float from, float target, long duration) {
        if (this.onRotationAnimator != null) {
            this.onRotationAnimator.end();
        }
        this.onRotationAnimator = GLAnimatorManager.getInstance().createValueAnimator(from, target).setDuration(duration).addUpdateListener(new GLValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(GLValueAnimator animation) {
                GalaxyParticleSystem.this.currentOnRotateValue = animation.getCurrentValue();
                GalaxyParticleSystem.this.invalidate();
            }
        }).setInterpolator(new SineInOut90());
        this.onRotationAnimator.start();
    }

    public void changeAutoResetRotateValue(float from, float target, long duration) {
        if (this.autoResetAnimator != null) {
            this.autoResetAnimator.end();
        }
        this.autoResetAnimator = GLAnimatorManager.getInstance().createValueAnimator(from, target).setDuration(duration).addUpdateListener(new GLValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(GLValueAnimator animation) {
                GalaxyParticleSystem.this.currentAutoResetRotateValue = animation.getCurrentValue();
                GalaxyParticleSystem.this.invalidate();
            }
        }).setInterpolator(new SineInOut90());
        this.autoResetAnimator.start();
    }

    public void changeDeviceUnlockRotateValue(float from, float target, long duration) {
        if (this.deviceUnlockAnimator != null) {
            this.deviceUnlockAnimator.end();
        }
        this.deviceUnlockAnimator = GLAnimatorManager.getInstance().createValueAnimator(from, target).setDuration(duration).addUpdateListener(new GLValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(GLValueAnimator animation) {
                GalaxyParticleSystem.this.currentDeviceUnlockRotateValue = animation.getCurrentValue();
                GalaxyParticleSystem.this.invalidate();
            }
        }).setInterpolator(new SineInOut90());
        this.deviceUnlockAnimator.start();
    }

    public void changeOffRotateValue(float from, float target, long duration) {
        if (this.offRotationAnimator != null) {
            this.offRotationAnimator.end();
        }
        this.offRotationAnimator = GLAnimatorManager.getInstance().createValueAnimator(from, target).setDuration(duration).addUpdateListener(new GLValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(GLValueAnimator animation) {
                GalaxyParticleSystem.this.currentOffRotateValue = animation.getCurrentValue();
                GalaxyParticleSystem.this.invalidate();
            }
        }).setInterpolator(new SineInOut90());
        this.offRotationAnimator.start();
    }

    public void changeParticleAlpha(float from, float target, long duration) {
        if (this.particleAlphaAnimator != null) {
            this.particleAlphaAnimator.end();
        }
        this.particleAlphaAnimator = GLAnimatorManager.getInstance().createValueAnimator(from, target).setDuration(duration).addUpdateListener(new GLValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(GLValueAnimator animation) {
                GalaxyParticleSystem.this.currentParticleAlphaValue = animation.getCurrentValue();
                GalaxyParticleSystem.this.invalidate();
            }
        }).setInterpolator(new SineInOut90());
        this.particleAlphaAnimator.start();
    }

    public void changeParticlePlusAlpha(float from, float target, long duration) {
        if (this.particlePlusAlphaAnimator != null) {
            this.particlePlusAlphaAnimator.end();
        }
        this.particlePlusAlphaAnimator = GLAnimatorManager.getInstance().createValueAnimator(from, target).setDuration(duration).addUpdateListener(new GLValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(GLValueAnimator animation) {
                GalaxyParticleSystem.this.currentParticlePlusAlphaValue = animation.getCurrentValue();
                GalaxyParticleSystem.this.invalidate();
            }
        }).setInterpolator(new SineInOut90());
        this.particlePlusAlphaAnimator.start();
    }

    public void bindData(GalaxyParticleShaderProgram particleProgram) {
        this.vertexArray.setVertexAttribPointer(0, particleProgram.getPositionAttributeLocation(), 3, 36);
        int dataOffset = 0 + 3;
        this.vertexArray.setVertexAttribPointer(dataOffset, particleProgram.getColorAttributeLocation(), 4, 36);
        int dataOffset2 = dataOffset + 4;
        this.vertexArray.setVertexAttribPointer(dataOffset2, particleProgram.getSizeAttributeLocation(), 1, 36);
        this.vertexArray.setVertexAttribPointer(dataOffset2 + 1, particleProgram.getaHideOnHomeLocation(), 1, 36);
    }

    public void setMaxRotateDegreeValue(float value) {
        this.maxRotateDegree = value;
    }

    public void setCurrentGyroValue(float value) {
        float target = this.maxRotateDegree * value;
        this.easingHelper.setTargetValue(target, true);
    }

    public void draw(float[] viewProjectionMatrix, float[] viewMatrix, float[] projectionMatrix) {
        Matrix.rotateM(viewMatrix, 0, 36.0f, 1.0f, 0.0f, 0.0f);
        Matrix.rotateM(viewMatrix, 0, 4.0f, 0.0f, 0.0f, 1.0f);
        Matrix.rotateM(viewMatrix, 0, this.currentGyroValue - (((((this.currentPlusValue + this.currentFlickValue) + this.currentOffRotateValue) + this.currentOnRotateValue) + this.currentAutoResetRotateValue) + this.currentDeviceUnlockRotateValue), 0.0f, 1.0f, 0.0f);
        Matrix.multiplyMM(viewProjectionMatrix, 0, projectionMatrix, 0, viewMatrix, 0);
        this.particleProgram.useProgram();
        this.particleProgram.setUniforms(viewProjectionMatrix, this.currentParticleAlphaValue, this.currentParticlePlusAlphaValue, this.currentParticleMaxDistance * this.particleSizeDegree);
        bindData(this.particleProgram);
        GLES30.glDrawArrays(0, 0, this.maxParticleCount);
    }

    public void hideParticles() {
        if (this.particlePlusAlphaAnimator != null) {
            this.particlePlusAlphaAnimator.end();
        }
        if (this.particleAlphaAnimator != null) {
            this.particleAlphaAnimator.end();
        }
        this.currentParticleAlphaValue = 0.0f;
        this.currentParticlePlusAlphaValue = 0.0f;
        invalidate();
    }

    public void setParticleAlpha(float alpha) {
        this.currentParticleAlphaValue = alpha;
    }

    public void setParticlePlusAlpha(float alpha) {
        this.currentParticlePlusAlphaValue = alpha;
    }

    public void setGlSurfaceView(GLSurfaceView view) {
        this.mGlSurfaceView = view;
    }

    public GLEasingHelper getEasingHelper() {
        return this.easingHelper;
    }

    public void invalidate() {
        if (this.mGlSurfaceView != null) {
            this.mGlSurfaceView.requestRender();
        }
    }
}
