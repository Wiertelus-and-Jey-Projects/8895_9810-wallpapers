package org.wiertelusjey.wallpapers.s8.tangram;

import android.content.Context;
import android.opengl.GLES30;
import org.wiertelusjey.wallpapers.s8.common.ShaderProgram;
import org.wiertelusjey.wallpapers.R;

public class TangramTextureShaderProgram extends ShaderProgram {
    private final int aMaskTextureCoordinatesLocation;
    private final int aMovePositionLocation;
    private final int aMoveYPositionLocation;
    private final int aPositionLocation;
    private final int uMaskUnitLocation;
    private final int uMatrixLocation;
    private final int uOverallAlphaLocation;

    public TangramTextureShaderProgram(Context context) {
        super(context, R.raw.simple_texture_vertex_shader, R.raw.simple_texture_fragment_shader);
        this.uMatrixLocation = GLES30.glGetUniformLocation(this.program, "u_Matrix");
        this.uMaskUnitLocation = GLES30.glGetUniformLocation(this.program, "u_MaskUnit");
        this.aPositionLocation = GLES30.glGetAttribLocation(this.program, "a_Position");
        this.aMovePositionLocation = GLES30.glGetUniformLocation(this.program, "a_MovePosition");
        this.aMoveYPositionLocation = GLES30.glGetUniformLocation(this.program, "a_MoveYPosition");
        this.uOverallAlphaLocation = GLES30.glGetUniformLocation(this.program, "u_OverallAlpha");
        this.aMaskTextureCoordinatesLocation = GLES30.glGetAttribLocation(this.program, "a_MaskTextureCoordinates");
    }

    public void setUniforms(float[] matrix, int maskId, float moveX, float moveY, float alpha) {
        GLES30.glUniform1f(this.aMovePositionLocation, moveX);
        GLES30.glUniform1f(this.aMoveYPositionLocation, moveY);
        GLES30.glUniform1f(this.uOverallAlphaLocation, alpha);
        GLES30.glUniformMatrix4fv(this.uMatrixLocation, 1, false, matrix, 0);
        GLES30.glActiveTexture(33985);
        GLES30.glBindTexture(3553, maskId);
        GLES30.glUniform1i(this.uMaskUnitLocation, 1);
    }

    public int getPositionAttributeLocation() {
        return this.aPositionLocation;
    }

    public int getaMaskTextureCoordinatesLocation() {
        return this.aMaskTextureCoordinatesLocation;
    }
}
