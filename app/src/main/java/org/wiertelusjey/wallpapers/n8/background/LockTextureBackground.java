package org.wiertelusjey.wallpapers.n8.background;

import android.opengl.GLES20;
import org.wiertelusjey.wallpapers.n8.common.TextureShaderProgram;
import org.wiertelusjey.wallpapers.n8.common.VertexArray;

public class LockTextureBackground {
    private static final int POSITION_COMPONENT_COUNT = 2;
    private static final int STRIDE = 16;
    private static final int TEXTURE_COORDINATES_COMPONENT_COUNT = 2;
    private final VertexArray vertexArray;

    public LockTextureBackground(boolean z, float f, float f2, float f3, float f4, float f5, float f6) {
        if (z) {
            this.vertexArray = new VertexArray(new float[]{0.0f, 0.0f, (f3 + (f2 / 2.0f)) / f5, (f4 + (f / 2.0f)) / f6, -1.0f, -1.0f, f3 / f5, f4 / f6, 1.0f, -1.0f, f3 / f5, (f4 + f) / f6, 1.0f, 1.0f, (f2 + f3) / f5, (f4 + f) / f6, -1.0f, 1.0f, (f2 + f3) / f5, f4 / f6, -1.0f, -1.0f, f3 / f5, f4 / f6});
        } else {
            this.vertexArray = new VertexArray(new float[]{0.0f, 0.0f, (f3 + (f / 2.0f)) / f5, (f4 + (f2 / 2.0f)) / f6, -1.0f, -1.0f, f3 / f5, (f4 + f2) / f6, 1.0f, -1.0f, (f + f3) / f5, (f4 + f2) / f6, 1.0f, 1.0f, (f + f3) / f5, f4 / f6, -1.0f, 1.0f, f3 / f5, f4 / f6, -1.0f, -1.0f, f3 / f5, (f4 + f2) / f6});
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
