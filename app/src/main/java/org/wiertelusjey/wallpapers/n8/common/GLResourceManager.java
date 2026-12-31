package org.wiertelusjey.wallpapers.n8.common;

import android.content.Context;
import java.util.HashMap;

public class GLResourceManager {
    static GLResourceManager instance;
    Context context;
    HashMap textureMap = new HashMap();
    HashMap programMap = new HashMap();

    public GLResourceManager(Context context) {
        this.context = context;
    }

    public void initialize(Context context) {
        this.context = context;
    }

    public boolean isInitialized() {
        return this.context != null;
    }

    public int loadProgram(int i, int i2) {
        String str = i + "_" + i2;
        if (this.programMap.containsKey(str)) {
            return ((Integer) this.programMap.get(str)).intValue();
        }
        int iLinkProgram = ShaderHelper.linkProgram(ShaderHelper.compileVertexShader(TextResourceReader.readTextFileFromResource(this.context, i)), ShaderHelper.compileFragmentShader(TextResourceReader.readTextFileFromResource(this.context, i2)));
        this.programMap.put(str, Integer.valueOf(iLinkProgram));
        return iLinkProgram;
    }

    public int loadTexture(int i) {
        if (this.textureMap.containsKey(Integer.valueOf(i))) {
            return ((Integer) this.textureMap.get(Integer.valueOf(i))).intValue();
        }
        int iLoadTexture = TextureHelper.loadTexture(this.context, i);
        this.textureMap.put(Integer.valueOf(i), Integer.valueOf(iLoadTexture));
        return iLoadTexture;
    }

    public void reset() {
        this.textureMap.clear();
        this.programMap.clear();
    }
}
