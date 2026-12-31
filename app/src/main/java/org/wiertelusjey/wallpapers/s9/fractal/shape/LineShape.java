package org.wiertelusjey.wallpapers.s9.fractal.shape;

import android.content.Context;
import android.graphics.Rect;
import android.opengl.GLES20;
import org.wiertelusjey.wallpapers.R;
import org.wiertelusjey.wallpapers.s9.fractal.ElementData;
import org.wiertelusjey.wallpapers.s9.wbgl.WbglShader;
import java.util.ArrayList;
import java.util.Random;

public class LineShape extends Shape {
    public static final int LINE_TYPE_LONG = 1;
    public static final int LINE_TYPE_SHORT = 0;
    private static final float SHORT_LINE_LENGTH = 50.0f;
    private static final float SHORT_LINE_MIN_DISTANCE = 100.0f;
    private float mCurLineLength;
    private short[] mIndexData;
    private float mLineMinDistance;
    private int mTotalIndexCnt;
    private float[] mVertexData;

    public LineShape(Context context, Rect rect, ShapeData shapeData) {
        super(context, rect, shapeData);
        this.mTotalIndexCnt = 0;
        this.mCurLineLength = SHORT_LINE_LENGTH;
        this.mLineMinDistance = SHORT_LINE_MIN_DISTANCE;
    }

    public LineShape(Context context, Rect rect, ShapeData shapeData, int i) {
        super(context, rect, shapeData, i);
        this.mTotalIndexCnt = 0;
        this.mCurLineLength = SHORT_LINE_LENGTH;
        this.mLineMinDistance = SHORT_LINE_MIN_DISTANCE;
    }

    @Override
    protected WbglShader generateShader() {
        return new WbglShader(this.mContext, R.raw.line_vert_shader, R.raw.line_frag_shader);
    }

    @Override
    protected void drawElementInner() {
        super.drawElementInner();
        GLES20.glLineWidth(1.0f);
        GLES20.glDrawElements(1, this.mTotalIndexCnt, 5123, this.mIndexBuffer);
    }

    @Override
    public void setShapeSize(Rect rect) {
        super.setShapeSize(rect);
    }

    private void generateShortLineData() {
        int i;
        int i2;
        int i3;
        float[] fArr;
        int i4;
        int i5;
        char c;
        Random random = new Random(System.nanoTime());
        ArrayList arrayList = new ArrayList();
        int i6 = 0;
        int i7 = 0;
        int i8 = 0;
        while (i7 < this.mShapeData.totalVertexCnt) {
            if (random.nextInt() % 4 != 0) {
                i = i6;
                i2 = i7;
            } else {
                int i9 = i7 * 10;
                int i10 = 3;
                float[] fArr2 = new float[3];
                float[] fArr3 = this.mShapeData.vertexData;
                fArr2[i6] = fArr3[i9 + 0];
                char c2 = 1;
                fArr2[1] = fArr3[i9 + 1];
                fArr2[2] = fArr3[i9 + 2];
                int i11 = i8;
                int i12 = i6;
                while (true) {
                    ShapeData shapeData = this.mShapeData;
                    if (i12 >= shapeData.totalVertexCnt) {
                        break;
                    }
                    if (shapeData.vertexIndexMap[i7][i12] != 0 && random.nextInt() % 4 == 0) {
                        int i13 = i12 * 10;
                        float[] fArr4 = new float[i10];
                        float[] fArr5 = this.mShapeData.vertexData;
                        fArr4[i6] = fArr5[i13 + 0];
                        fArr4[c2] = fArr5[i13 + 1];
                        fArr4[2] = fArr5[i13 + 2];
                        float[] fArr6 = new float[i10];
                        fArr6[i6] = fArr4[i6] - fArr2[i6];
                        fArr6[c2] = fArr4[c2] - fArr2[c2];
                        fArr6[2] = fArr4[2] - fArr2[2];
                        i3 = i7;
                        fArr = fArr2;
                        float fSqrt = (float) Math.sqrt(Math.pow(fArr6[i6], 2.0d) + Math.pow(fArr6[c2], 2.0d) + Math.pow(fArr6[2], 2.0d));
                        if (fSqrt >= this.mLineMinDistance) {
                            float f = this.mCurLineLength / fSqrt;
                            i4 = 3;
                            float[] fArr7 = {fArr[0] + (fArr6[0] * f), fArr[1] + (fArr6[1] * f), fArr[2] + (fArr6[2] * f)};
                            for (int i14 = 0; i14 < 10; i14++) {
                                arrayList.add(Float.valueOf(this.mShapeData.vertexData[i9 + i14]));
                            }
                            i5 = 0;
                            arrayList.add(Float.valueOf(fArr7[0]));
                            c = 1;
                            arrayList.add(Float.valueOf(fArr7[1]));
                            arrayList.add(Float.valueOf(fArr7[2]));
                            arrayList.add(Float.valueOf(this.mShapeData.vertexData[i13 + 3]));
                            arrayList.add(Float.valueOf(this.mShapeData.vertexData[i13 + 4]));
                            arrayList.add(Float.valueOf(this.mShapeData.vertexData[i13 + 5]));
                            arrayList.add(Float.valueOf(ElementData.DEFAULT_ROTATION_X));
                            arrayList.add(Float.valueOf(this.mShapeData.vertexData[i13 + 7]));
                            arrayList.add(Float.valueOf(this.mShapeData.vertexData[i13 + 8]));
                            arrayList.add(Float.valueOf(this.mShapeData.vertexData[i13 + 9]));
                            i11 += 2;
                        }
                    } else {
                        i3 = i7;
                        fArr = fArr2;
                    }
                    i4 = 3;
                    c = 1;
                    i5 = 0;
                    i12++;
                    i10 = i4;
                    c2 = c;
                    i6 = i5;
                    i7 = i3;
                    fArr2 = fArr;
                }
                i = i6;
                i2 = i7;
                i8 = i11;
            }
            i7 = i2 + 1;
            i6 = i;
        }
        int i15 = i6;
        this.mVertexData = new float[arrayList.size()];
        int i16 = i15;
        while (true) {
            float[] fArr8 = this.mVertexData;
            if (i16 >= fArr8.length) {
                break;
            }
            fArr8[i16] = ((Float) arrayList.get(i16)).floatValue();
            i16++;
        }
        this.mIndexData = new short[i8];
        while (i15 < i8) {
            this.mIndexData[i15] = (short) i15;
            i15++;
        }
    }

    private void generateLongLineData() {
        ShapeData shapeData = this.mShapeData;
        this.mVertexData = shapeData.faceVertexData;
        int i = shapeData.totalFaceIndexCnt;
        this.mIndexData = new short[i * 2];
        int i2 = i / 3;
        for (int i3 = 0; i3 < i2; i3++) {
            int i4 = i3 * 3;
            int i5 = i3 * 6;
            short[] sArr = this.mIndexData;
            short[] sArr2 = this.mShapeData.faceIndexData;
            sArr[i5] = sArr2[i4];
            int i6 = i4 + 1;
            sArr[i5 + 1] = sArr2[i6];
            sArr[i5 + 2] = sArr2[i6];
            int i7 = i4 + 2;
            sArr[i5 + 3] = sArr2[i7];
            sArr[i5 + 4] = sArr2[i7];
            sArr[i5 + 5] = sArr2[i4];
        }
    }

    @Override
    public void updateShapeData(ShapeData shapeData) {
        this.mShapeData = shapeData;
        float fWidth = this.mShapeSize.width() / 1080.0f;
        this.mCurLineLength = SHORT_LINE_LENGTH * fWidth;
        this.mLineMinDistance = fWidth * SHORT_LINE_MIN_DISTANCE;
        if (this.mType == 1) {
            generateLongLineData();
        } else {
            generateShortLineData();
        }
        this.mTotalIndexCnt = 0;
        generateIndexBuffer(this.mIndexData);
        short[] sArr = this.mIndexData;
        if (sArr != null) {
            this.mTotalIndexCnt = sArr.length;
        } else {
            this.mTotalIndexCnt = 0;
        }
        generateVertexBuffer(this.mVertexData);
    }
}
