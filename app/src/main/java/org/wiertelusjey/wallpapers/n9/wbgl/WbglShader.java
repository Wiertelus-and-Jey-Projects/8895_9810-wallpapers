package org.wiertelusjey.wallpapers.n9.wbgl;

import android.content.Context;
import android.content.res.Resources;
import android.opengl.GLES20;
import android.util.Log;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;

public class WbglShader {
    public static final String HANDLE_DIFFUSE_COLOR = "uDiffuseColor";
    public static final String HANDLE_LIGHT_POS = "uLightPos";
    public static final String HANDLE_MODEL_MATRIX = "uModelMatrix";
    public static final String HANDLE_WORLD_MATRIX = "uWorldMatrix";
    private static final String TAG = "WbglShader";
    public int diffuseColorHandle;
    public int lightPosHandle;
    private Resources mResources;
    public int modelMatrixHandle;
    public int worldMatrixHandle;
    private int mProgramId = 0;
    private int mVertexShaderId = 0;
    private int mFragmentShaderId = 0;
    private HashMap<String, Integer> mHandleMap = new HashMap<>();

    public boolean isValidHandle(int i) {
        return i >= 0;
    }

    public WbglShader(Context context, int i, int i2) {
        this.mResources = null;
        if (context == null) {
            return;
        }
        this.mResources = context.getResources();
        setShader(i, i2);
        this.worldMatrixHandle = loadHandle(HANDLE_WORLD_MATRIX);
        this.modelMatrixHandle = loadHandle(HANDLE_MODEL_MATRIX);
        this.lightPosHandle = loadHandle(HANDLE_LIGHT_POS);
        this.diffuseColorHandle = loadHandle(HANDLE_DIFFUSE_COLOR);
    }

    public int setShader(int i, int i2) {
        this.mProgramId = createProgram(i, i2);
        return this.mProgramId;
    }

    public int getHandle(String str) {
        Integer numValueOf = this.mHandleMap.get(str);
        if (numValueOf == null || numValueOf.intValue() < 0) {
            numValueOf = Integer.valueOf(loadHandle(str));
        }
        if (numValueOf == null) {
            return -1;
        }
        return numValueOf.intValue();
    }

    public int getUniformHandle(String str) {
        Integer numValueOf = this.mHandleMap.get(str);
        if (numValueOf == null || numValueOf.intValue() < 0) {
            numValueOf = Integer.valueOf(loadUniformHandle(str));
        }
        if (numValueOf == null) {
            return -1;
        }
        return numValueOf.intValue();
    }

    public int getAttributeHandle(String str) {
        Integer numValueOf = this.mHandleMap.get(str);
        if (numValueOf == null || numValueOf.intValue() < 0) {
            numValueOf = Integer.valueOf(loadAttributeHandle(str));
        }
        if (numValueOf == null) {
            return -1;
        }
        return numValueOf.intValue();
    }

    public int loadHandle(String str) {
        if (str.charAt(0) == 'u') {
            return loadUniformHandle(str);
        }
        if (str.charAt(0) == 'a') {
            return loadAttributeHandle(str);
        }
        return -1;
    }

    public int loadUniformHandle(String str) {
        int iGlGetUniformLocation = GLES20.glGetUniformLocation(this.mProgramId, str);
        this.mHandleMap.put(str, Integer.valueOf(iGlGetUniformLocation));
        return iGlGetUniformLocation;
    }

    public int loadAttributeHandle(String str) {
        int iGlGetAttribLocation = GLES20.glGetAttribLocation(this.mProgramId, str);
        this.mHandleMap.put(str, Integer.valueOf(iGlGetAttribLocation));
        return iGlGetAttribLocation;
    }

    public int getShaderProgram() {
        return this.mProgramId;
    }

    public void releaseShader() {
        GLES20.glLinkProgram(0);
        GLES20.glUseProgram(0);
        GLES20.glDeleteProgram(this.mProgramId);
        GLES20.glDeleteShader(this.mVertexShaderId);
        GLES20.glDeleteShader(this.mFragmentShaderId);
    }

    protected int createProgram(int i, int i2) {
        this.mVertexShaderId = loadShader(35633, loadProgramFromRawResource(this.mResources, i));
        this.mFragmentShaderId = loadShader(35632, loadProgramFromRawResource(this.mResources, i2));
        this.mProgramId = GLES20.glCreateProgram();
        int i3 = this.mProgramId;
        if (i3 != 0) {
            GLES20.glAttachShader(i3, this.mVertexShaderId);
            GLES20.glAttachShader(this.mProgramId, this.mFragmentShaderId);
            GLES20.glLinkProgram(this.mProgramId);
            int[] iArr = new int[1];
            GLES20.glGetProgramiv(this.mProgramId, 35714, iArr, 0);
            if (iArr[0] != 1) {
                Log.e(TAG, "Could not link program: ");
                Log.e(TAG, GLES20.glGetProgramInfoLog(this.mProgramId));
                GLES20.glDeleteProgram(this.mProgramId);
                this.mProgramId = 0;
            }
        }
        return this.mProgramId;
    }

    protected static int loadShader(int i, String str) {
        int iGlCreateShader = GLES20.glCreateShader(i);
        if (iGlCreateShader == 0) {
            return iGlCreateShader;
        }
        GLES20.glShaderSource(iGlCreateShader, str);
        GLES20.glCompileShader(iGlCreateShader);
        int[] iArr = new int[1];
        GLES20.glGetShaderiv(iGlCreateShader, 35713, iArr, 0);
        if (iArr[0] != 0) {
            return iGlCreateShader;
        }
        Log.e(TAG, "Could not compile shader " + i + ":");
        Log.e(TAG, GLES20.glGetShaderInfoLog(iGlCreateShader));
        GLES20.glDeleteShader(iGlCreateShader);
        return 0;
    }

    protected static String loadProgramFromRawResource(Resources resources, int i) {
        InputStream inputStreamOpenRawResource = resources.openRawResource(i);
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        try {
            byte[] bArr = new byte[inputStreamOpenRawResource.available()];
            inputStreamOpenRawResource.read(bArr);
            byteArrayOutputStream.write(bArr);
            byteArrayOutputStream.close();
            inputStreamOpenRawResource.close();
            return byteArrayOutputStream.toString();
        } catch (IOException e) {
            try {
                inputStreamOpenRawResource.close();
                byteArrayOutputStream.close();
            } catch (IOException e2) {
                e2.printStackTrace();
            }
            e.printStackTrace();
            return null;
        }
    }

    public void useProgram() {
        GLES20.glUseProgram(this.mProgramId);
    }
}
