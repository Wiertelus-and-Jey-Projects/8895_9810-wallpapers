package org.wiertelusjey.wallpapers.n9.fractal.shape;

import android.content.Context;
import android.opengl.GLES20;
import org.wiertelusjey.wallpapers.R;
import org.wiertelusjey.wallpapers.n9.wbgl.WbglShader;
import org.wiertelusjey.wallpapers.n9.wbgl.object.WbglLight;
import org.wiertelusjey.wallpapers.n9.wbgl.object.WbglObject;

public class LineShape extends WbglObject {
    private WbglLight mLight;

    public LineShape(Context context, ShapeData shapeData) {
        this(context, shapeData, null);
    }

    public LineShape(Context context, ShapeData shapeData, WbglShader wbglShader) {
        super(context, wbglShader);
        generateVertexBuffer(shapeData.vertexData);
        generateIndexBuffer(shapeData.indexData);
        this.mLight = shapeData.light;
    }

    @Override
    protected WbglShader generateShader() {
        return generateCommonShader(this.mContext);
    }

    @Override
    protected void drawElementInner() {
        WbglLight wbglLight = this.mLight;
        if (wbglLight != null) {
            wbglLight.sendParameters(this.mShader);
        }
        GLES20.glDrawElements(4, this.mIndexCnt, 5123, this.mIndexBuffer);
    }

    public static WbglShader generateCommonShader(Context context) {
        return new WbglShader(context, R.raw.n9_line_vert_shader, R.raw.n9_line_frag_shader);
    }
}
