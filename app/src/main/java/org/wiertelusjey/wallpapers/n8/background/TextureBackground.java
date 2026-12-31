package org.wiertelusjey.wallpapers.n8.background;

import android.opengl.GLES20;
import org.wiertelusjey.wallpapers.n8.common.TextureShaderProgram;
import org.wiertelusjey.wallpapers.n8.common.VertexArray;

public class TextureBackground {
    private static final int POSITION_COMPONENT_COUNT = 2;
    private static final int STRIDE = 16;
    private static final int TEXTURE_COORDINATES_COMPONENT_COUNT = 2;
    private final VertexArray vertexArray;
    static float imageW = 1080.0f;
    static float imageH = 2220.0f;
    static float x = 1.0f;
    static float y = 1796.0f;
    static float mapW = 3948.0f;
    static float mapH = 4017.0f;
    private static final float[] VERTEX_DATA_P = {0.0f, 0.0f, (x + (imageW / 2.0f)) / mapW, (y + (imageH / 2.0f)) / mapH, -1.0f, -1.0f, x / mapW, (y + imageH) / mapH, 1.0f, -1.0f, (imageW + x) / mapW, (y + imageH) / mapH, 1.0f, 1.0f, (imageW + x) / mapW, y / mapH, -1.0f, 1.0f, x / mapW, y / mapH, -1.0f, -1.0f, x / mapW, (y + imageH) / mapH};
    private static final float[] VERTEX_DATA_L = {0.0f, 0.0f, (x + (imageW / 2.0f)) / mapW, (y + (imageH / 2.0f)) / mapH, -1.0f, -1.0f, x / mapW, y / mapH, 1.0f, -1.0f, x / mapW, (y + imageH) / mapH, 1.0f, 1.0f, (imageW + x) / mapW, (y + imageH) / mapH, -1.0f, 1.0f, (imageW + x) / mapW, y / mapH, -1.0f, -1.0f, x / mapW, y / mapH};

    public TextureBackground(boolean z) {
        if (z) {
            this.vertexArray = new VertexArray(VERTEX_DATA_P);
        } else {
            this.vertexArray = new VertexArray(VERTEX_DATA_L);
        }
    }

    public void bindData(TextureShaderProgram textureShaderProgram) {
        this.vertexArray.setVertexAttribPointer(0, textureShaderProgram.getPositionAttributeLocation(), 2, STRIDE);
        this.vertexArray.setVertexAttribPointer(2, textureShaderProgram.getTextureCoordinatesAttributeLocation(), 2, STRIDE);
    }

    public void draw() {
        GLES20.glDrawArrays(6, 0, 6);
    }
}
