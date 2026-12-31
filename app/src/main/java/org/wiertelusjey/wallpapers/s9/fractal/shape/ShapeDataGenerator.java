package org.wiertelusjey.wallpapers.s9.fractal.shape;

import android.content.Context;
import android.util.Log;
import org.wiertelusjey.wallpapers.s9.fractal.Constants;
import org.wiertelusjey.wallpapers.s9.fractal.ElementData;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Random;

public class ShapeDataGenerator {
    public static ShapeData parseData(Context context, int i, int[][] iArr, float f) {
        float f2 = f;
        String str = Constants.TAG;
        InputStream inputStreamOpenRawResource = context.getResources().openRawResource(i);
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStreamOpenRawResource));
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        ArrayList arrayList3 = new ArrayList();
        ArrayList arrayList4 = new ArrayList();
        ArrayList arrayList5 = new ArrayList();
        ArrayList arrayList6 = new ArrayList();
        ArrayList arrayList7 = new ArrayList();
        ShapeData shapeData = new ShapeData();
        int i2 = 0;
        shapeData.totalVertexCnt = 0;
        shapeData.totalFaceIndexCnt = 0;
        while (true) {
            try {
                String line = bufferedReader.readLine();
                if (line == null) {
                    break;
                }
                String[] strArrSplit = line.split(" ");
                if (strArrSplit.length >= 4) {
                    if ("v".equals(strArrSplit[0])) {
                        arrayList.add(Float.valueOf(Float.parseFloat(strArrSplit[1]) * f2));
                        arrayList.add(Float.valueOf(Float.parseFloat(strArrSplit[2]) * f2));
                        arrayList.add(Float.valueOf(Float.parseFloat(strArrSplit[3]) * f2));
                        shapeData.totalVertexCnt++;
                    } else {
                        if ("f".equals(strArrSplit[0])) {
                            for (int i3 = 1; i3 < 4; i3++) {
                                arrayList2.add(Short.valueOf(Short.parseShort(strArrSplit[i3])));
                                shapeData.totalFaceIndexCnt++;
                            }
                        } else if ("c".equals(strArrSplit[0])) {
                            arrayList3.add(Float.valueOf(Float.parseFloat(strArrSplit[1]) / 255.0f));
                            arrayList4.add(Float.valueOf(Float.parseFloat(strArrSplit[2]) / 255.0f));
                            arrayList5.add(Float.valueOf(Float.parseFloat(strArrSplit[3]) / 255.0f));
                            arrayList6.add(Float.valueOf(Float.parseFloat(strArrSplit[4]) / 255.0f));
                        } else {
                            if ("g".equals(strArrSplit[0])) {
                                for (int i4 = 1; i4 < 4; i4++) {
                                    arrayList7.add(Integer.valueOf(Integer.parseInt(strArrSplit[i4])));
                                }
                            }
                            f2 = f;
                            i2 = 0;
                        }
                        f2 = f;
                    }
                }
                i2 = 0;
            } catch (IOException unused) {
                return null;
            }
        }
        int i5 = i2;
        try {
            inputStreamOpenRawResource.close();
        } catch (IOException ignored) {
            // all read
        }
        shapeData.vertexData = new float[shapeData.totalVertexCnt * 10];
        int i6 = shapeData.totalFaceIndexCnt;
        shapeData.faceVertexData = new float[i6 * 10];
        shapeData.faceIndexData = new short[i6];
        Random random = new Random(System.nanoTime());
        int i7 = i5;
        while (i7 < shapeData.totalVertexCnt) {
            int i8 = i7 * 3;
            int i9 = i7 * 10;
            shapeData.vertexData[i9 + 0] = ((Float) arrayList.get(i8)).floatValue();
            String str2 = str;
            shapeData.vertexData[i9 + 1] = ((Float) arrayList.get(i8 + 1)).floatValue();
            shapeData.vertexData[i9 + 2] = ((Float) arrayList.get(i8 + 2)).floatValue();
            int i10 = i9 + 8;
            shapeData.vertexData[i10] = random.nextFloat() * 0.4f;
            float[] fArr = shapeData.vertexData;
            fArr[i9 + 9] = fArr[i10] + 0.6f;
            i7++;
            str = str2;
        }
        String str3 = str;
        if (iArr != null) {
            for (int i11 = i5; i11 < iArr.length; i11++) {
                int[] iArr2 = iArr[i11];
                for (int i12 = i5; i12 < iArr2.length; i12++) {
                    for (int i13 = i5; i13 < 3; i13++) {
                        shapeData.vertexData[(shapeData.faceIndexData[(i12 * 3) + i13] * 10) + 7] = i11;
                    }
                }
            }
        }
        int i14 = i5;
        while (i14 < shapeData.totalFaceIndexCnt) {
            int iShortValue = ((Short) arrayList2.get(i14)).shortValue() - 1;
            int i15 = iShortValue * 3;
            int i16 = iShortValue * 10;
            int i17 = i14 * 10;
            int iIntValue = i14 < arrayList7.size() ? ((Integer) arrayList7.get(i14)).intValue() - 1 : -1;
            shapeData.faceIndexData[i14] = (short) i14;
            shapeData.faceVertexData[i17 + 0] = ((Float) arrayList.get(i15)).floatValue();
            shapeData.faceVertexData[i17 + 1] = ((Float) arrayList.get(i15 + 1)).floatValue();
            shapeData.faceVertexData[i17 + 2] = ((Float) arrayList.get(i15 + 2)).floatValue();
            if (iIntValue >= 0) {
                float fFloatValue = ((Float) arrayList4.get(iIntValue)).floatValue();
                float fFloatValue2 = ((Float) arrayList5.get(iIntValue)).floatValue();
                float fFloatValue3 = ((Float) arrayList6.get(iIntValue)).floatValue();
                float fFloatValue4 = ((Float) arrayList3.get(iIntValue)).floatValue();
                float[] fArr2 = shapeData.vertexData;
                int i18 = i16 + 6;
                if (fArr2[i18] == ElementData.DEFAULT_ROTATION_X) {
                    fArr2[i16 + 3] = fFloatValue;
                    fArr2[i16 + 4] = fFloatValue2;
                    fArr2[i16 + 5] = fFloatValue3;
                    fArr2[i18] = fFloatValue4;
                }
                float[] fArr3 = shapeData.faceVertexData;
                fArr3[i17 + 3] = fFloatValue;
                fArr3[i17 + 4] = fFloatValue2;
                fArr3[i17 + 5] = fFloatValue3;
                fArr3[i17 + 6] = fFloatValue4;
            }
            i14++;
        }
        int i19 = shapeData.totalVertexCnt;
        shapeData.vertexIndexMap = (short[][]) Array.newInstance((Class<?>) short.class, i19, i19);
        int i20 = shapeData.totalFaceIndexCnt / 3;
        for (int i21 = i5; i21 < i20; i21++) {
            int i22 = i21 * 3;
            int iShortValue2 = ((Short) arrayList2.get(i22)).shortValue() - 1;
            int iShortValue3 = ((Short) arrayList2.get(i22 + 1)).shortValue() - 1;
            int iShortValue4 = ((Short) arrayList2.get(i22 + 2)).shortValue() - 1;
            short[][] sArr = shapeData.vertexIndexMap;
            sArr[iShortValue2][iShortValue3] = 1;
            sArr[iShortValue2][iShortValue4] = 1;
            sArr[iShortValue3][iShortValue2] = 1;
            sArr[iShortValue3][iShortValue4] = 1;
            sArr[iShortValue4][iShortValue2] = 1;
            sArr[iShortValue4][iShortValue3] = 1;
        }
        return shapeData;
    }

    public static ShapeData generateVertexData(ShapeData shapeData, int i, float f, float f2, float f3) {
        ShapeData shapeData2 = new ShapeData();
        if (shapeData == null) {
            return shapeData2;
        }
        shapeData2.totalVertexCnt = i;
        shapeData2.totalFaceIndexCnt = i;
        shapeData2.vertexData = new float[shapeData2.totalVertexCnt * 10];
        shapeData2.faceIndexData = new short[shapeData2.totalFaceIndexCnt];
        float f4 = f / 2.0f;
        float f5 = f2 / 2.0f;
        Random random = new Random(System.nanoTime());
        float f6 = f3 / 2.0f;
        float f7 = f3 / 4.0f;
        for (int i2 = 0; i2 < i; i2++) {
            int iNextInt = random.nextInt(shapeData.totalVertexCnt) * 10;
            int i3 = i2 * 10;
            shapeData2.vertexData[i3 + 0] = (random.nextFloat() * f) - f4;
            shapeData2.vertexData[i3 + 1] = (random.nextFloat() * f2) - f5;
            shapeData2.vertexData[i3 + 2] = (random.nextFloat() * f6) + f7;
            float[] fArr = shapeData2.vertexData;
            float[] fArr2 = shapeData.vertexData;
            fArr[i3 + 3] = fArr2[iNextInt + 3];
            fArr[i3 + 4] = fArr2[iNextInt + 4];
            fArr[i3 + 5] = fArr2[iNextInt + 5];
            fArr[i3 + 6] = fArr2[iNextInt + 6];
            fArr[i3 + 7] = random.nextInt(5);
            int i4 = i3 + 8;
            shapeData2.vertexData[i4] = random.nextFloat() * 0.4f;
            float[] fArr3 = shapeData2.vertexData;
            fArr3[i3 + 9] = fArr3[i4] + 0.6f;
            shapeData2.faceIndexData[i2] = (short) i2;
        }
        return shapeData2;
    }
}
