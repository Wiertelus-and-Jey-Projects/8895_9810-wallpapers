package org.wiertelusjey.wallpapers.s9.fractal.shape;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Rect;
import android.opengl.GLES20;
import org.wiertelusjey.wallpapers.R;
import org.wiertelusjey.wallpapers.s9.wbgl.WbglShader;
import org.wiertelusjey.wallpapers.s9.wbgl.object.WbglShape;

public class RectangleShape extends WbglShape {
    protected short[] INDICES;
    private int mColor;

    public RectangleShape(Context context, Rect rect, int i) {
        super(context, rect);
        this.INDICES = new short[]{0, 1, 3, 0, 3, 2};
        this.mColor = i;
        generateShapeData();
    }

    public void generateShapeData() {
        float[] fArr = new float[28];
        Rect rect = this.mShapeSize;
        int i = rect.left;
        fArr[0] = i;
        int i2 = rect.top;
        fArr[1] = i2;
        int i3 = rect.right;
        fArr[7] = i3;
        fArr[8] = i2;
        fArr[14] = i;
        int i4 = rect.bottom;
        fArr[15] = i4;
        fArr[21] = i3;
        fArr[22] = i4;
        for (int i5 = 0; i5 < 4; i5++) {
            int i6 = i5 * 7;
            fArr[i6 + 2] = 0.0f;
            int i7 = i6 + 3;
            int i8 = i5 * 50;
            fArr[i7] = Color.red(this.mColor) + i8;
            fArr[i7] = fArr[i7] / 255.0f;
            int i9 = i6 + 4;
            fArr[i9] = Color.green(this.mColor) + i8;
            fArr[i9] = fArr[i9] / 255.0f;
            int i10 = i6 + 5;
            fArr[i10] = Color.blue(this.mColor) + i8;
            fArr[i10] = fArr[i10] / 255.0f;
            fArr[i6 + 6] = 1.0f;
        }
        generateIndexBuffer(this.INDICES);
        generateVertexBuffer(fArr);
    }

    @Override
    protected WbglShader generateShader() {
        return new WbglShader(this.mContext, R.raw.rectangle_vert_shader, R.raw.rectangle_frag_shader);
    }

    @Override
    protected void drawElementInner() {
        GLES20.glDrawElements(4, 6, 5123, this.mIndexBuffer);
    }
}
