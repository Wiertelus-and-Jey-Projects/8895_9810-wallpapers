package org.wiertelusjey.wallpapers.n8.common;

import android.opengl.GLES20;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

public class VertexArray {
    private final FloatBuffer floatBuffer;

    public VertexArray(float[] fArr) {
        this.floatBuffer = ByteBuffer.allocateDirect(fArr.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer().put(fArr);
    }

    public float getData(int i) {
        return this.floatBuffer.get(i);
    }

    public void setData(int i, float f) {
        this.floatBuffer.put(i, f);
    }

    public void setVertexAttribPointer(int i, int i2, int i3, int i4) {
        this.floatBuffer.position(i);
        GLES20.glVertexAttribPointer(i2, i3, 5126, false, i4, (Buffer) this.floatBuffer);
        GLES20.glEnableVertexAttribArray(i2);
        this.floatBuffer.position(0);
    }

    public void updateBuffer(float[] fArr, int i, int i2) {
        this.floatBuffer.position(i);
        this.floatBuffer.put(fArr, i, i2);
        this.floatBuffer.position(0);
    }
}
