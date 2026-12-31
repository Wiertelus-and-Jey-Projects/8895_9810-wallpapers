package org.wiertelusjey.wallpapers.n8.common;

import org.wiertelusjey.wallpapers.R;

import android.content.Context;
import android.opengl.GLES20;

public class ColorShaderProgram extends ShaderProgram {
    private final int aColorLocation;
    private final int aPositionLocation;
    private final int mOpacityUniformHandle;
    private final int uMatrixLocation;

    public ColorShaderProgram(Context context) {
        super(context, R.raw.n8_color_vertex_shader, R.raw.n8_color_fragment_shader);
        this.uMatrixLocation = GLES20.glGetUniformLocation(this.program, "u_Matrix");
        this.mOpacityUniformHandle = GLES20.glGetUniformLocation(this.program, "u_Opacity");
        this.aPositionLocation = GLES20.glGetAttribLocation(this.program, "a_Position");
        this.aColorLocation = GLES20.glGetAttribLocation(this.program, "a_Color");
    }

    public int getColorAttributeLocation() {
        return this.aColorLocation;
    }

    public int getPositionAttributeLocation() {
        return this.aPositionLocation;
    }

    public void setUniforms(float[] fArr, float f) {
        GLES20.glUniformMatrix4fv(this.uMatrixLocation, 1, false, fArr, 0);
        GLES20.glUniform1f(this.mOpacityUniformHandle, f);
    }
}
