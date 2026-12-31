package org.wiertelusjey.wallpapers.n9.wbgl;

import org.wiertelusjey.wallpapers.Packs;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.GLES20;
import android.opengl.GLUtils;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;

public class WbglUtils {
    public static int getGlTextureId(int i) {
        int i2 = i + 33984;
        if (i2 > 34015) {
            return 34015;
        }
        return i2;
    }

    public static ShortBuffer createShortBuffer(short[] sArr) {
        ByteBuffer byteBufferAllocateDirect = ByteBuffer.allocateDirect(sArr.length << 1);
        byteBufferAllocateDirect.order(ByteOrder.nativeOrder());
        ShortBuffer shortBufferAsShortBuffer = byteBufferAllocateDirect.asShortBuffer();
        shortBufferAsShortBuffer.put(sArr);
        shortBufferAsShortBuffer.position(0);
        return shortBufferAsShortBuffer;
    }

    public static FloatBuffer createFloatBuffer(float[] fArr) {
        ByteBuffer byteBufferAllocateDirect = ByteBuffer.allocateDirect(fArr.length << 2);
        byteBufferAllocateDirect.order(ByteOrder.nativeOrder());
        FloatBuffer floatBufferAsFloatBuffer = byteBufferAllocateDirect.asFloatBuffer();
        floatBufferAsFloatBuffer.put(fArr);
        floatBufferAsFloatBuffer.position(0);
        return floatBufferAsFloatBuffer;
    }

    public static Bitmap loadBitmap(Context context, int i) {
        if (context == null || i < 0) {
            return null;
        }
        InputStream inputStreamOpenRawResource = Packs.texture(context, i);
        try {
            return BitmapFactory.decodeStream(inputStreamOpenRawResource);
        } finally {
            try {
                inputStreamOpenRawResource.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static int createTexture(Context context, int i) {
        int[] iArr = new int[1];
        GLES20.glGenTextures(1, iArr, 0);
        loadTexture(context, i, iArr[0]);
        return iArr[0];
    }

    public static int createTexture(Bitmap bitmap) {
        int[] iArr = new int[1];
        GLES20.glGenTextures(1, iArr, 0);
        loadTexture(bitmap, iArr[0]);
        return iArr[0];
    }

    public static void loadTexture(Context context, int i, int i2) {
        if (context == null || i < 0 || i2 < 0) {
            return;
        }
        loadTexture(loadBitmap(context, i), i2);
    }

    public static void loadTexture(Bitmap bitmap, int i) {
        if (i < 0) {
            return;
        }
        GLES20.glBindTexture(3553, i);
        GLES20.glTexParameterf(3553, 10241, 9729.0f);
        GLES20.glTexParameterf(3553, 10240, 9729.0f);
        // Needed for sizes that are no power of two; Samsung's chips do without.
        GLES20.glTexParameteri(3553, 10242, 33071);
        GLES20.glTexParameteri(3553, 10243, 33071);
        if (bitmap != null && !bitmap.isRecycled()) {
            GLUtils.texImage2D(3553, 0, bitmap, 0);
            bitmap.recycle();
        }
        GLES20.glBindTexture(3553, 0);
    }

    public static void updateTexture(int i, Bitmap bitmap, boolean z) {
        if (bitmap == null || bitmap.isRecycled() || i < 0) {
            return;
        }
        GLES20.glBindTexture(3553, i);
        GLUtils.texImage2D(3553, 0, bitmap, 0);
        GLES20.glBindTexture(3553, 0);
        if (z) {
            bitmap.recycle();
        }
    }
}
