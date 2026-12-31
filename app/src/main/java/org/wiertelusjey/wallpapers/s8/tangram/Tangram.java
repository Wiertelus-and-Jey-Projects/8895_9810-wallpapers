package org.wiertelusjey.wallpapers.s8.tangram;

import android.opengl.GLES30;
import org.wiertelusjey.wallpapers.s8.common.VertexArray;

public class Tangram {
    private static final int POSITION_COMPONENT_COUNT = 2;
    public static final int STRIDE = 16;
    public static final int STRIDER = 4;
    private static final int TEXTURE_COORDINATES_COMPONENT_COUNT = 2;
    private final VertexArray vertexArray;

    public Tangram(float[] VERTEX_DATA) {
        this.vertexArray = new VertexArray(VERTEX_DATA);
    }

    public void bindData(TangramTextureShaderProgram textureProgram) {
        this.vertexArray.setVertexAttribPointer(0, textureProgram.getPositionAttributeLocation(), 2, 16);
        this.vertexArray.setVertexAttribPointer(2, textureProgram.getaMaskTextureCoordinatesLocation(), 2, 16);
    }

    public void drawTriangle() {
        GLES30.glDrawArrays(4, 0, 3);
    }

    public void drawRect() {
        GLES30.glDrawArrays(6, 0, 6);
    }

    public void drawDot() {
        GLES30.glDrawArrays(0, 0, 6);
    }
}
