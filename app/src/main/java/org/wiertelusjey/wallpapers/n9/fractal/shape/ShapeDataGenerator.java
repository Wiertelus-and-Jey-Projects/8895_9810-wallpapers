package org.wiertelusjey.wallpapers.n9.fractal.shape;

import android.content.Context;
import android.util.Log;
import org.wiertelusjey.wallpapers.n9.wbgl.WbglConstants;
import org.wiertelusjey.wallpapers.n9.wbgl.object.WbglLight;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;

public class ShapeDataGenerator {
    public static final int BOUNDARY_HEADER_SIZE = 6;
    public static final int BYTES_PER_FLOAT = 4;
    public static final int BYTES_PER_INT = 4;
    public static final int BYTES_PER_SHORT = 2;
    public static final int IDX_BOTTOM = 2;
    public static final int IDX_DIFFUSE_BLUE = 2;
    public static final int IDX_DIFFUSE_GREEN = 1;
    public static final int IDX_DIFFUSE_RED = 0;
    public static final int IDX_FAR = 4;
    public static final int IDX_HAS_COLORS = 4;
    public static final int IDX_HAS_LIGHT = 5;
    public static final int IDX_HAS_NORMALS = 3;
    public static final int IDX_INDEX_SIZE = 0;
    public static final int IDX_LEFT = 0;
    public static final int IDX_NEAR = 5;
    public static final int IDX_RIGHT = 1;
    public static final int IDX_TEXTURE_SIZE = 2;
    public static final int IDX_TOP = 3;
    public static final int IDX_VERTEX_SIZE = 1;
    public static final int LIGHT_HEADER_SIZE = 3;
    public static final int OBJECT_HEADER_SIZE = 6;
    public static final int TYPE_FLOAT = 1;
    public static final int TYPE_INT = 2;
    public static final int TYPE_SHORT = 0;

    public static ArrayList<ShapeData> parseData(Context context, int i) {
        if (context == null || i < 0) {
            return null;
        }
        InputStream inputStreamOpenRawResource = context.getResources().openRawResource(i);
        ArrayList<ShapeData> arrayList = new ArrayList<>();
        while (true) {
            int[] iArr = new int[6];
            loadDataBuffer(inputStreamOpenRawResource, 2, iArr, 24);
            ShapeData shapeData = new ShapeData();
            shapeData.hasNormals = iArr[3] == 1;
            shapeData.hasColors = iArr[4] == 1;
            shapeData.totalVertexCnt = iArr[0] / 2;
            shapeData.indexData = new short[iArr[0] / 2];
            shapeData.vertexData = new float[iArr[1] / 4];
            shapeData.textureCoordData = new float[iArr[2] / 4];
            shapeData.boundaryData = new float[6];
            loadDataBuffer(inputStreamOpenRawResource, 1, shapeData.boundaryData, 24);
            if (iArr[5] == 1) {
                shapeData.light = new WbglLight();
                float[] fArr = new float[3];
                loadDataBuffer(inputStreamOpenRawResource, 1, fArr, 12);
                shapeData.light.setDiffuseColor(fArr[0], fArr[1], fArr[2]);
            }
            loadDataBuffer(inputStreamOpenRawResource, 0, shapeData.indexData, iArr[0]);
            loadDataBuffer(inputStreamOpenRawResource, 1, shapeData.vertexData, iArr[1]);
            loadDataBuffer(inputStreamOpenRawResource, 1, shapeData.textureCoordData, iArr[2]);
            arrayList.add(shapeData);
            try {
                if (inputStreamOpenRawResource.available() == 0) {
                    inputStreamOpenRawResource.close();
                    break;
                }
            } catch (IOException e) {
                throw new IllegalStateException(e); // part of the APK
            }
        }
        return arrayList;
    }

    private static void loadDataBuffer(InputStream inputStream, int i, Object obj, int i2) {
        if (inputStream == null) {
            return;
        }
        byte[] bArr = new byte[i2];
        try {
            inputStream.read(bArr);
        } catch (IOException e) {
            e.printStackTrace();
        }
        ByteBuffer byteBufferWrap = ByteBuffer.wrap(bArr);
        byteBufferWrap.order(ByteOrder.LITTLE_ENDIAN);
        if (i == 0) {
            byteBufferWrap.asShortBuffer().get((short[]) obj);
        } else if (i == 1) {
            byteBufferWrap.asFloatBuffer().get((float[]) obj);
        } else {
            byteBufferWrap.asIntBuffer().get((int[]) obj);
        }
        byteBufferWrap.clear();
    }
}
