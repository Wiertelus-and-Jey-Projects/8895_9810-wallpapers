package org.wiertelusjey.wallpapers.n8.particle;

import org.wiertelusjey.wallpapers.R;

import android.content.Context;
import android.opengl.GLES20;
import android.opengl.Matrix;
import org.wiertelusjey.wallpapers.n8.anim.GLEasingHelper;
import org.wiertelusjey.wallpapers.n8.anim.GLEasingUpdateListener;
import org.wiertelusjey.wallpapers.n8.anim.GLValueAnimator;
import org.wiertelusjey.wallpapers.n8.GalaxyRenderLifeCycleListener;
import org.wiertelusjey.wallpapers.n8.GalaxyRenderer;
import org.wiertelusjey.wallpapers.n8.common.ShaderHelper;
import org.wiertelusjey.wallpapers.n8.common.TextResourceReader;
import org.wiertelusjey.wallpapers.n8.common.VertexArray;
import org.wiertelusjey.wallpapers.sine.SineInOut90;
import java.util.ArrayList;
import java.util.Random;

public class GalaxyParticleSystem implements GalaxyRenderLifeCycleListener {
    private static final int ALPHA_COMPONENT_COUNT = 1;
    protected static final String A_LAYER_INDEX = "a_LayerIndex";
    protected static final String A_PLUS_ALPHA = "a_PlusAlpha";
    protected static final String A_POINT_ALPHA = "a_PointAlpha";
    protected static final String A_POINT_SIZE = "a_PointSize";
    protected static final String A_POSITION = "a_Position";
    private static final int LAYER_INDEX_COMPONENT_COUNT = 1;
    private static final int PLUS_ALPHA_COMPONENT_COUNT = 1;
    private static final int POSITION_COMPONENT_COUNT = 3;
    private static final int SIZE_COMPONENT_COUNT = 1;
    private static final int STRIDE = 28;
    private static final int TOTAL_COMPONENT_COUNT = 7;
    protected static final String U_ALPHA = "u_Alpha";
    protected static final String U_GRADIENT_PROPERTY = "u_GradientProperty";
    protected static final String U_MATRIX = "u_Matrix";
    protected static final String U_MAX = "u_Max";
    protected static final String U_MOVE = "u_Move";
    protected static final String U_PLUS_ALPHA = "u_PlusAlpha";
    protected static final String U_STATUS_BAR_ALPHA = "u_StatusBarAlpha";
    private int aLayerIndexLocation;
    private int aPlusAlphaLocation;
    private int aPointAlphaLocation;
    private int aPointSizeLocation;
    private int aPositionLocation;
    float animXValue;
    float animZValue;
    GLValueAnimator autoResetAnimator;
    Context context;
    GLValueAnimator deviceUnlockAnimator;
    GLEasingHelper easingHelper;
    GLValueAnimator flickRotationAnimator;
    int height;
    GLValueAnimator offRotationAnimator;
    GLValueAnimator onRotationAnimator;
    GLValueAnimator particleAlphaAnimator;
    GLValueAnimator particlePlusAlphaAnimator;
    private int program;
    GalaxyRenderer renderer;
    GLValueAnimator statusBarAlphaAnimator;
    private int uAlphaLocation;
    private int uGradientPropertyLocation;
    private int uMatrixLocation;
    private int uMaxLocation;
    private int uMoveLocation;
    private int uPlusAlphaLocation;
    private int uStatusBarAlphaLocation;
    private final VertexArray vertexArray;
    int width;
    private float DEFAULT_WIDTH = 1440.0f;
    public boolean isRight = true;
    public float currentGyroValue = 0.0f;
    public float currentPlusValue = 0.0f;
    public float currentFlickValue = 0.0f;
    public float currentOnRotateValue = 0.0f;
    public float currentOffRotateValue = 0.0f;
    public float currentAutoResetRotateValue = 0.0f;
    public float currentDeviceUnlockRotateValue = 0.0f;
    public float currentParticleAlphaValue = 0.0f;
    public float currentParticlePlusAlphaValue = 0.0f;
    public float particleSizeDegree = 1.0f;
    float isNeedFadeStatus = 1.0f;
    float maxRotateDegree = 1.0f;
    public float mScale = 1.0f;
    float statusBarHeight = 40.0f;
    float statusBarAlpha = 1.0f;
    float originAlphaHeight = 400.0f;
    float fadeInDistance = 200.0f;
    float moveY = 1.5f;
    float rotateX = 18.0f;
    float maxX = 2.4f;
    float maxY = 1.28f;
    float maxZ = 6.0f;
    Random random = new Random();
    int TOTAL_PARTICLE_COUNT = 3000;
    float particleRadius = 5.0f;
    int maxParticleCount = this.TOTAL_PARTICLE_COUNT;
    ArrayList particleList = new ArrayList();

    public GalaxyParticleSystem(Context context, GalaxyRenderer galaxyRenderer) {
        this.context = context;
        this.renderer = galaxyRenderer;
        makeParticlePosition();
        float[] fArr = new float[this.particleList.size() * TOTAL_COMPONENT_COUNT];
        for (int i = 0; i < this.particleList.size(); i++) {
            int i2 = i * TOTAL_COMPONENT_COUNT;
            ParticleData particleData = (ParticleData) this.particleList.get(i);
            fArr[i2] = particleData.x;
            fArr[i2 + 1] = particleData.y;
            fArr[i2 + 2] = particleData.z;
            fArr[i2 + 3] = particleData.radius;
            fArr[i2 + 4] = particleData.alpha;
            fArr[i2 + 5] = particleData.plusAlpha;
            fArr[i2 + 6] = particleData.layer;
        }
        this.vertexArray = new VertexArray(fArr);
        this.easingHelper = galaxyRenderer.getAnimatorManager().createEasingHelper();
        this.easingHelper.setEasing(0.02f);
        this.easingHelper.setMinDiffer(8.0E-4f);
        this.easingHelper.addUpdateListener(new GLEasingUpdateListener() {
            public void onFinishUpdateValue(float f) {
            }

            @Override
            public void onUpdateCurrentValue(float f) {
                GalaxyParticleSystem.this.currentGyroValue = f;
                GalaxyParticleSystem.this.calculatePosition();
            }
        });
        this.easingHelper.start();
    }

    private void makeParticlePosition() {
        for (int i = 0; i < this.TOTAL_PARTICLE_COUNT; i++) {
            ParticleData particleData = new ParticleData();
            particleData.x = (this.random.nextFloat() * this.maxX) + 1000.0f;
            if (i > this.TOTAL_PARTICLE_COUNT * 0.7f) {
                particleData.y = (this.random.nextFloat() * this.maxY * 0.2f) + (this.maxY * 0.8f);
            } else if (i > this.TOTAL_PARTICLE_COUNT * 0.5f) {
                particleData.y = (this.random.nextFloat() * this.maxY * 0.5f) + (this.maxY * 0.5f);
            } else if (i > this.TOTAL_PARTICLE_COUNT * 0.3f) {
                particleData.y = (this.random.nextFloat() * this.maxY * 0.7f) + (this.maxY * 0.3f);
            } else {
                particleData.y = this.random.nextFloat() * this.maxY;
            }
            particleData.z = (this.random.nextFloat() * this.maxZ) + 1000.0f;
            if (i > 1000) {
                particleData.radius = (this.random.nextFloat() + 0.1f) * this.particleRadius * 0.6f;
            } else if (i % 200 == 0) {
                particleData.radius = this.particleRadius * 1.4f;
            } else {
                particleData.radius = (this.random.nextFloat() + 0.1f) * this.particleRadius;
            }
            float f = 1.0f;
            particleData.layer = 1.0f;
            particleData.alpha = (this.random.nextFloat() * 0.2f) + 0.8f;
            if (i % 2 != 0) {
                f = 0.0f;
            }
            particleData.plusAlpha = f;
            this.particleList.add(particleData);
        }
    }

    public void calculatePosition() {
        this.animXValue = this.currentGyroValue + this.currentPlusValue + (this.currentFlickValue * 0.5f) + (this.currentOnRotateValue * 0.8f) + (this.currentOffRotateValue * 0.8f) + (this.currentAutoResetRotateValue * 0.8f) + (this.currentDeviceUnlockRotateValue * 0.8f);
        this.animZValue = this.animXValue * (-0.8f);
    }

    public void changeAutoResetRotateValue(float f, float f2, long j) {
        if (this.autoResetAnimator != null) {
            this.autoResetAnimator.end();
        }
        this.autoResetAnimator = this.renderer.getAnimatorManager().createValueAnimator(f, f2).setDuration(j).addUpdateListener(new GLValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(GLValueAnimator gLValueAnimator) {
                GalaxyParticleSystem.this.currentAutoResetRotateValue = gLValueAnimator.getCurrentValue();
                GalaxyParticleSystem.this.calculatePosition();
            }
        }).setInterpolator(new SineInOut90());
        this.autoResetAnimator.start();
    }

    public void changeDeviceUnlockRotateValue(float f, float f2, long j) {
        if (this.deviceUnlockAnimator != null) {
            this.deviceUnlockAnimator.end();
        }
        this.deviceUnlockAnimator = this.renderer.getAnimatorManager().createValueAnimator(f, f2).setDuration(j).addUpdateListener(new GLValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(GLValueAnimator gLValueAnimator) {
                GalaxyParticleSystem.this.currentDeviceUnlockRotateValue = gLValueAnimator.getCurrentValue();
                GalaxyParticleSystem.this.calculatePosition();
            }
        }).setInterpolator(new SineInOut90());
        this.deviceUnlockAnimator.start();
    }

    public void changeFlickValue(float f, float f2, long j) {
        if (this.flickRotationAnimator != null) {
            this.flickRotationAnimator.end();
        }
        this.flickRotationAnimator = this.renderer.getAnimatorManager().createValueAnimator(f, f2).setDuration(j).addUpdateListener(new GLValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(GLValueAnimator gLValueAnimator) {
                GalaxyParticleSystem.this.currentFlickValue = gLValueAnimator.getCurrentValue();
                GalaxyParticleSystem.this.calculatePosition();
            }
        }).setInterpolator(new SineInOut90());
        this.flickRotationAnimator.start();
    }

    public void changeOffRotateValue(float f, float f2, long j) {
        if (this.offRotationAnimator != null) {
            this.offRotationAnimator.end();
        }
        this.offRotationAnimator = this.renderer.getAnimatorManager().createValueAnimator(f, f2).setDuration(j).addUpdateListener(new GLValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(GLValueAnimator gLValueAnimator) {
                GalaxyParticleSystem.this.currentOffRotateValue = gLValueAnimator.getCurrentValue();
                GalaxyParticleSystem.this.calculatePosition();
            }
        }).setInterpolator(new SineInOut90());
        this.offRotationAnimator.start();
    }

    public void changeOnRotateValue(float f, float f2, long j) {
        if (this.onRotationAnimator != null) {
            this.onRotationAnimator.end();
        }
        this.onRotationAnimator = this.renderer.getAnimatorManager().createValueAnimator(f, f2).setDuration(j).addUpdateListener(new GLValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(GLValueAnimator gLValueAnimator) {
                GalaxyParticleSystem.this.currentOnRotateValue = gLValueAnimator.getCurrentValue();
                GalaxyParticleSystem.this.calculatePosition();
            }
        }).setInterpolator(new SineInOut90());
        this.onRotationAnimator.start();
    }

    public void changeParticleAlpha(float f, float f2, long j) {
        if (this.particleAlphaAnimator != null) {
            this.particleAlphaAnimator.end();
        }
        this.particleAlphaAnimator = this.renderer.getAnimatorManager().createValueAnimator(f, f2).setDuration(j).addUpdateListener(new GLValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(GLValueAnimator gLValueAnimator) {
                GalaxyParticleSystem.this.currentParticleAlphaValue = gLValueAnimator.getCurrentValue();
                GalaxyParticleSystem.this.calculatePosition();
            }
        }).setInterpolator(new SineInOut90());
        this.particleAlphaAnimator.start();
    }

    public void changeParticlePlusAlpha(float f, float f2, long j) {
        if (this.particlePlusAlphaAnimator != null) {
            this.particlePlusAlphaAnimator.end();
        }
        this.particlePlusAlphaAnimator = this.renderer.getAnimatorManager().createValueAnimator(f, f2).setDuration(j).addUpdateListener(new GLValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(GLValueAnimator gLValueAnimator) {
                GalaxyParticleSystem.this.currentParticlePlusAlphaValue = gLValueAnimator.getCurrentValue();
                GalaxyParticleSystem.this.calculatePosition();
            }
        }).setInterpolator(new SineInOut90());
        this.particlePlusAlphaAnimator.start();
    }

    public void draw(float[] fArr, float[] fArr2, float[] fArr3) {
        GLES20.glUseProgram(this.program);
        GLES20.glEnable(3042);
        GLES20.glBlendFunc(770, 771);
        this.vertexArray.setVertexAttribPointer(0, this.aPositionLocation, 3, STRIDE);
        this.vertexArray.setVertexAttribPointer(3, this.aPointSizeLocation, 1, STRIDE);
        this.vertexArray.setVertexAttribPointer(4, this.aPointAlphaLocation, 1, STRIDE);
        this.vertexArray.setVertexAttribPointer(5, this.aPlusAlphaLocation, 1, STRIDE);
        this.vertexArray.setVertexAttribPointer(6, this.aLayerIndexLocation, 1, STRIDE);
        GLES20.glUniform1f(this.uStatusBarAlphaLocation, this.statusBarAlpha);
        GLES20.glUniform4f(this.uGradientPropertyLocation, this.height, this.statusBarHeight, this.originAlphaHeight, this.fadeInDistance);
        GLES20.glUniform1f(this.uAlphaLocation, this.currentParticleAlphaValue);
        GLES20.glUniform1f(this.uPlusAlphaLocation, this.currentParticlePlusAlphaValue);
        GLES20.glUniform3f(this.uMoveLocation, this.animXValue, 0.0f, this.animZValue);
        GLES20.glUniform4f(this.uMaxLocation, this.maxX, this.maxY, this.maxZ, this.isNeedFadeStatus);
        Matrix.translateM(fArr2, 0, (-this.maxX) / 2.0f, this.moveY, (-this.maxZ) - 3.0f);
        Matrix.scaleM(fArr2, 0, this.mScale, this.mScale, this.mScale + 0.5f);
        Matrix.rotateM(fArr2, 0, this.rotateX, 1.0f, 0.0f, 0.0f);
        Matrix.multiplyMM(fArr, 0, fArr3, 0, fArr2, 0);
        GLES20.glUniformMatrix4fv(this.uMatrixLocation, 1, false, fArr, 0);
        GLES20.glDrawArrays(0, 0, this.TOTAL_PARTICLE_COUNT);
    }

    public GLEasingHelper getEasingHelper() {
        return this.easingHelper;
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
    }

    public void makePaticleBig() {
    }

    public void makePaticleSmall() {
    }

    @Override
    public void onSurfaceChanged(int i, int i2) {
        this.width = i;
        this.height = i2;
        this.originAlphaHeight = i2 * 0.36f;
        this.fadeInDistance = i2 * 0.04f;
    }

    @Override
    public void onSurfaceCreated() {
        this.program = ShaderHelper.linkProgram(ShaderHelper.compileVertexShader(TextResourceReader.readTextFileFromResource(this.context, R.raw.n8_particle_move_vertex_shader)), ShaderHelper.compileFragmentShader(TextResourceReader.readTextFileFromResource(this.context, R.raw.n8_particle_fragment_shader)));
        GLES20.glUseProgram(this.program);
        this.aPositionLocation = GLES20.glGetAttribLocation(this.program, A_POSITION);
        this.aPointSizeLocation = GLES20.glGetAttribLocation(this.program, A_POINT_SIZE);
        this.aPointAlphaLocation = GLES20.glGetAttribLocation(this.program, A_POINT_ALPHA);
        this.aPlusAlphaLocation = GLES20.glGetAttribLocation(this.program, A_PLUS_ALPHA);
        this.aLayerIndexLocation = GLES20.glGetAttribLocation(this.program, A_LAYER_INDEX);
        this.uMatrixLocation = GLES20.glGetUniformLocation(this.program, U_MATRIX);
        this.uAlphaLocation = GLES20.glGetUniformLocation(this.program, U_ALPHA);
        this.uPlusAlphaLocation = GLES20.glGetUniformLocation(this.program, U_PLUS_ALPHA);
        this.uMoveLocation = GLES20.glGetUniformLocation(this.program, U_MOVE);
        this.uMaxLocation = GLES20.glGetUniformLocation(this.program, U_MAX);
        this.uGradientPropertyLocation = GLES20.glGetUniformLocation(this.program, U_GRADIENT_PROPERTY);
        this.uStatusBarAlphaLocation = GLES20.glGetUniformLocation(this.program, U_STATUS_BAR_ALPHA);
        calculatePosition();
    }

    public void setCurrentGyroValue(float f) {
        this.easingHelper.setTargetValue(this.maxRotateDegree * f, true);
    }

    public void setMaxRotateDegreeValue(float f) {
        this.maxRotateDegree = f;
    }

    public void setParticleAlpha(float f) {
        this.currentParticleAlphaValue = f;
    }

    public void setParticlePlusAlpha(float f) {
        this.currentParticlePlusAlphaValue = f;
    }

    public void setParticleSizeDegree(int i) {
        this.particleSizeDegree = i / this.DEFAULT_WIDTH;
    }

    public void setStatusBarFadeEnable(boolean z) {
        float f = this.statusBarAlpha;
        float f2 = z ? 1.0f : 0.0f;
        if (this.statusBarAlphaAnimator != null) {
            this.statusBarAlphaAnimator.end();
        }
        this.statusBarAlphaAnimator = this.renderer.getAnimatorManager().createValueAnimator(f, f2).setDuration(1000L).addUpdateListener(new GLValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(GLValueAnimator gLValueAnimator) {
                GalaxyParticleSystem.this.statusBarAlpha = gLValueAnimator.getCurrentValue();
            }
        }).setInterpolator(new SineInOut90());
        this.statusBarAlphaAnimator.start();
    }
}
