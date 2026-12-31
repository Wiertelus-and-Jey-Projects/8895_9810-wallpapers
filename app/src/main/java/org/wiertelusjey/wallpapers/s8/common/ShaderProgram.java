package org.wiertelusjey.wallpapers.s8.common;

import android.content.Context;
import android.opengl.GLES30;

public class ShaderProgram {
    protected static final String A_COLOR = "a_Color";
    protected static final String A_DIRECTION_VECTOR = "a_DirectionVector";
    protected static final String A_HIDE_ON_HOME = "a_HideOnHome";
    protected static final String A_MASK_TEXTURE_COORDINATES = "a_MaskTextureCoordinates";
    protected static final String A_MOVE_POSITION = "a_MovePosition";
    protected static final String A_MOVE_Y_POSITION = "a_MoveYPosition";
    protected static final String A_PARTICLE_START_TIME = "a_ParticleStartTime";
    protected static final String A_POSITION = "a_Position";
    protected static final String A_POSITION_INDEX = "a_PositionIndex";
    protected static final String A_SIZE = "a_Size";
    protected static final String A_TEXTURE_COORDINATES = "a_TextureCoordinates";
    protected static final String U_COLOR = "u_Color";
    protected static final String U_LUMA_UNIT = "u_LumaUnit";
    protected static final String U_MASK_UNIT = "u_MaskUnit";
    protected static final String U_MATRIX = "u_Matrix";
    protected static final String U_OPACITY = "u_Opacity";
    protected static final String U_OVERALL_ALPHA = "u_OverallAlpha";
    protected static final String U_PARTICLE_ALPHA = "u_ParticleAlpha";
    protected static final String U_PARTICLE_DISTANCE = "u_ParticleDistance";
    protected static final String U_PLUS_ALPHA = "u_PlusAlpha";
    protected static final String U_TEXTURE_UNIT = "u_TextureUnit";
    protected static final String U_TIME = "u_Time";
    protected final int program;

    protected ShaderProgram(Context context, int vertexShaderResourceId, int fragmentShaderResourceId) {
        this.program = ShaderHelper.buildProgram(TextResourceReader.readTextFileFromResource(context, vertexShaderResourceId), TextResourceReader.readTextFileFromResource(context, fragmentShaderResourceId));
    }

    public void useProgram() {
        GLES30.glUseProgram(this.program);
    }
}
