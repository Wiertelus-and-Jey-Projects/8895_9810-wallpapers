package org.wiertelusjey.wallpapers.n9.fractal.shape;

import org.wiertelusjey.wallpapers.n9.wbgl.object.WbglLight;

public class ShapeData {
    public static final int IDX_NORMAL_X = 3;
    public static final int IDX_NORMAL_Y = 4;
    public static final int IDX_NORMAL_Z = 5;
    public static final int IDX_U = 0;
    public static final int IDX_V = 1;
    public static final int IDX_X = 0;
    public static final int IDX_Y = 1;
    public static final int IDX_Z = 2;
    public static final int TEXTURE_ELEMENT_CNT = 2;
    public static final int VERTEX_ELEMENT_CNT = 6;
    public float[] boundaryData;
    public boolean hasColors;
    public boolean hasNormals;
    public short[] indexData;
    public WbglLight light;
    public float[] textureCoordData;
    public int totalVertexCnt;
    public float[] vertexData;

    public ShapeData() {
        this.totalVertexCnt = 0;
    }

    public ShapeData(ShapeData shapeData) {
        copyFrom(shapeData);
    }

    public void copyFrom(ShapeData shapeData) {
        if (shapeData == null) {
            return;
        }
        this.totalVertexCnt = shapeData.totalVertexCnt;
        this.hasNormals = shapeData.hasNormals;
        this.hasColors = shapeData.hasColors;
        this.boundaryData = (float[]) shapeData.boundaryData.clone();
        this.vertexData = (float[]) shapeData.vertexData.clone();
        this.indexData = (short[]) shapeData.indexData.clone();
        this.textureCoordData = (float[]) shapeData.textureCoordData.clone();
        this.light = shapeData.light.m97clone();
    }
}
