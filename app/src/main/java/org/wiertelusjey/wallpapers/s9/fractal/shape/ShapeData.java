package org.wiertelusjey.wallpapers.s9.fractal.shape;

import org.wiertelusjey.wallpapers.s9.fractal.ElementData;

public class ShapeData {
    public static final int GROUP_TOTAL_CNT = 5;
    public static final int IDX_A = 6;
    public static final int IDX_B = 5;
    public static final int IDX_END_TIME = 9;
    public static final int IDX_G = 4;
    public static final int IDX_GROUP = 7;
    public static final int IDX_R = 3;
    public static final int IDX_START_TIME = 8;
    public static final int IDX_X = 0;
    public static final int IDX_Y = 1;
    public static final int IDX_Z = 2;
    public static final int TOTAL_ELEMENT_SIZE = 10;
    public short[] faceIndexData;
    public float[] faceVertexData;
    public float[] groupAlpha;
    public int totalFaceIndexCnt;
    public int totalVertexCnt;
    public float[] vertexData;
    public short[][] vertexIndexMap;

    public ShapeData() {
        this.totalVertexCnt = 200;
        this.totalFaceIndexCnt = 200;
        this.groupAlpha = new float[5];
        setGroupAlpha(ElementData.DEFAULT_ROTATION_X);
    }

    public ShapeData(ShapeData shapeData) {
        this.totalVertexCnt = 200;
        this.totalFaceIndexCnt = 200;
        copyFrom(shapeData);
    }

    public void copyFrom(ShapeData shapeData) {
        if (shapeData == null) {
            return;
        }
        this.totalVertexCnt = shapeData.totalVertexCnt;
        this.totalFaceIndexCnt = shapeData.totalFaceIndexCnt;
        this.vertexData = (float[]) shapeData.vertexData.clone();
        this.faceVertexData = (float[]) shapeData.faceVertexData.clone();
        this.faceIndexData = (short[]) shapeData.faceIndexData.clone();
        this.groupAlpha = (float[]) shapeData.groupAlpha.clone();
        this.vertexIndexMap = (short[][]) shapeData.vertexIndexMap.clone();
    }

    public void setGroupAlpha(float f) {
        for (int i = 0; i < 5; i++) {
            this.groupAlpha[i] = f;
        }
    }
}
