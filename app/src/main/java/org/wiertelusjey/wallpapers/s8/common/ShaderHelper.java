package org.wiertelusjey.wallpapers.s8.common;

import android.opengl.GLES30;
import android.util.Log;

public class ShaderHelper {
    private static final String TAG = "log";

    public static int compileVertexShader(String shaderCode) {
        return compileShader(35633, shaderCode);
    }

    public static int compileFragmentShader(String shaderCode) {
        return compileShader(35632, shaderCode);
    }

    private static int compileShader(int type, String shaderCode) {
        int shaderObjectId = GLES30.glCreateShader(type);
        if (shaderObjectId == 0) {
            Log.w(TAG, "Could not create new shader.");
            return 0;
        }
        GLES30.glShaderSource(shaderObjectId, shaderCode);
        GLES30.glCompileShader(shaderObjectId);
        int[] compileStatus = new int[1];
        GLES30.glGetShaderiv(shaderObjectId, 35713, compileStatus, 0);
        if (compileStatus[0] == 0) {
            Log.w(TAG, "Compilation of shader failed.");
            return 0;
        }
        return shaderObjectId;
    }

    public static int linkProgram(int vertexShaderId, int fragmentShaderId) {
        int programObjectId = GLES30.glCreateProgram();
        if (programObjectId == 0) {
            Log.w(TAG, "Could not create new program");
            return 0;
        }
        GLES30.glAttachShader(programObjectId, vertexShaderId);
        GLES30.glAttachShader(programObjectId, fragmentShaderId);
        GLES30.glLinkProgram(programObjectId);
        int[] linkStatus = new int[1];
        GLES30.glGetProgramiv(programObjectId, 35714, linkStatus, 0);
        if (linkStatus[0] == 0) {
            Log.w(TAG, "Linking of program failed");
            return 0;
        }
        return programObjectId;
    }

    public static boolean validateProgram(int programObjectId) {
        GLES30.glValidateProgram(programObjectId);
        int[] validateStatus = new int[1];
        GLES30.glGetProgramiv(programObjectId, 35715, validateStatus, 0);
        if (validateStatus[0] != 0) {
            return true;
        }
        return false;
    }

    public static int buildProgram(String vertexShaderSource, String fragmentShaderSource) {
        int vertexShader = compileVertexShader(vertexShaderSource);
        int fragmentShader = compileFragmentShader(fragmentShaderSource);
        int program = linkProgram(vertexShader, fragmentShader);
        validateProgram(program);
        return program;
    }
}
