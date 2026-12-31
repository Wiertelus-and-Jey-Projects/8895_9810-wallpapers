package org.wiertelusjey.wallpapers.n9.wbgl.object;

import android.graphics.Bitmap;
import android.opengl.GLES20;
import org.wiertelusjey.wallpapers.n9.wbgl.WbglShader;
import org.wiertelusjey.wallpapers.n9.wbgl.WbglUtils;
import java.nio.FloatBuffer;

public class WbglTexture {
    private static final float[] DEFAULT_COORD = {0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f};
    public static final String HANDLE_TEXTURE_ALPHA_PREFIX = "uTextureAlpha";
    public static final String HANDLE_TEXTURE_COORD_PREFIX = "aTextureCoord";
    public static final String HANDLE_TEXTURE_PREFIX = "uTexture";
    public float alpha;
    public int alphaHandle;
    public FloatBuffer coordBuffer;
    public int coordHandle;
    public int glId;
    public int glIndex;
    public int handle;
    protected String mAlphaHandleName;
    protected String mCoordHandleName;
    protected float[] mCoordinates;
    protected String mName;
    protected boolean mNeedToClearTexture;
    protected String mTextureHandleName;
    public int textureHandle;

    public void sendParameters() {
    }

    public WbglTexture(String str, int i, float[] fArr) {
        this(str, i, fArr, false);
    }

    public WbglTexture(String str, int i, float[] fArr, boolean z) {
        this.mCoordinates = null;
        this.coordBuffer = null;
        this.mName = "";
        this.mTextureHandleName = "";
        this.mCoordHandleName = "";
        this.mAlphaHandleName = "";
        this.glId = 0;
        this.glIndex = 0;
        this.alpha = 1.0f;
        this.handle = i;
        init(str, fArr, z);
    }

    public WbglTexture(String str, Bitmap bitmap, float[] fArr) {
        this(str, bitmap, fArr, true);
    }

    public WbglTexture(String str, Bitmap bitmap, float[] fArr, boolean z) {
        this.mCoordinates = null;
        this.coordBuffer = null;
        this.mName = "";
        this.mTextureHandleName = "";
        this.mCoordHandleName = "";
        this.mAlphaHandleName = "";
        this.glId = 0;
        this.glIndex = 0;
        this.alpha = 1.0f;
        this.handle = WbglUtils.createTexture(bitmap);
        init(str, fArr, z);
    }

    protected void init(String str, float[] fArr, boolean z) {
        this.mCoordinates = fArr;
        if (this.mCoordinates == null) {
            this.mCoordinates = DEFAULT_COORD;
        }
        this.coordBuffer = WbglUtils.createFloatBuffer(this.mCoordinates);
        this.mNeedToClearTexture = z;
        setName(str);
    }

    protected void setName(String str) {
        this.mName = str;
        this.mTextureHandleName = HANDLE_TEXTURE_PREFIX + str;
        this.mCoordHandleName = HANDLE_TEXTURE_COORD_PREFIX + str;
        this.mAlphaHandleName = HANDLE_TEXTURE_ALPHA_PREFIX + str;
    }

    public String getName() {
        return this.mName;
    }

    public void loadHandles(WbglShader wbglShader) {
        if (wbglShader == null) {
            return;
        }
        this.textureHandle = wbglShader.loadHandle(this.mTextureHandleName);
        this.coordHandle = wbglShader.loadHandle(this.mCoordHandleName);
        this.alphaHandle = wbglShader.loadHandle(this.mAlphaHandleName);
    }

    public void clear() {
        this.coordBuffer.clear();
        if (this.mNeedToClearTexture) {
            GLES20.glDeleteTextures(1, new int[]{this.handle}, 0);
        }
    }
}
