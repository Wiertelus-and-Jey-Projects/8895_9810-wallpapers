package org.wiertelusjey.wallpapers.s8.background;

import android.opengl.GLES30;
import org.wiertelusjey.wallpapers.s8.common.TextureShaderProgram;
import org.wiertelusjey.wallpapers.s8.common.VertexArray;

public class TextureBackground {
    private static final int POSITION_COMPONENT_COUNT = 2;
    private static final int STRIDE = 16;
    private static final int TEXTURE_COORDINATES_COMPONENT_COUNT = 2;
    private static final float[] VERTEX_DATA = {0.0f, 0.0f, 0.5f, 0.5f, -1.0f, -1.0f, 0.0f, 1.0f, 1.0f, -1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 0.0f, -1.0f, 1.0f, 0.0f, 0.0f, -1.0f, -1.0f, 0.0f, 1.0f};
    private final VertexArray vertexArray = new VertexArray(VERTEX_DATA);

    public void bindData(TextureShaderProgram textureProgram) {
        this.vertexArray.setVertexAttribPointer(0, textureProgram.getPositionAttributeLocation(), 2, 16);
        this.vertexArray.setVertexAttribPointer(2, textureProgram.getTextureCoordinatesAttributeLocation(), 2, 16);
    }

    public void draw() {
        GLES30.glDrawArrays(6, 0, 6);
    }
}
