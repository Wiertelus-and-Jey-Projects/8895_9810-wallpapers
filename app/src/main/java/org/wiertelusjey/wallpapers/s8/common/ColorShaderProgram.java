package org.wiertelusjey.wallpapers.s8.common;

import android.content.Context;
import android.opengl.GLES30;
import org.wiertelusjey.wallpapers.R;

public class ColorShaderProgram extends ShaderProgram {
    private final int aColorLocation;
    private final int aPositionLocation;
    private final int mOpacityUniformHandle;
    private final int uMatrixLocation;

    public ColorShaderProgram(Context context) {
        super(context, R.raw.color_vertex_shader, R.raw.color_fragment_shader);
        this.uMatrixLocation = GLES30.glGetUniformLocation(this.program, "u_Matrix");
        this.mOpacityUniformHandle = GLES30.glGetUniformLocation(this.program, "u_Opacity");
        this.aPositionLocation = GLES30.glGetAttribLocation(this.program, "a_Position");
        this.aColorLocation = GLES30.glGetAttribLocation(this.program, "a_Color");
    }

    public void setUniforms(float[] matrix, float alpha) {
        GLES30.glUniformMatrix4fv(this.uMatrixLocation, 1, false, matrix, 0);
        GLES30.glUniform1f(this.mOpacityUniformHandle, alpha);
    }

    public int getPositionAttributeLocation() {
        return this.aPositionLocation;
    }

    public int getColorAttributeLocation() {
        return this.aColorLocation;
    }
}
