package org.wiertelusjey.wallpapers.n8.common;

import org.wiertelusjey.wallpapers.Packs;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.GLES20;
import android.opengl.GLUtils;

public class TextureHelper {
    private static final String TAG = "TextureHelper";

    public static int loadTexture(Context context, int i) {
        int[] iArr = new int[1];
        GLES20.glGenTextures(1, iArr, 0);
        if (iArr[0] == 0) {
            return 0;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inScaled = false;
        // The colours in the files are multiplied with alpha already.
        options.inPremultiplied = false;
        Bitmap bitmapDecodeResource = BitmapFactory.decodeStream(Packs.texture(context, i), null, options);
        if (bitmapDecodeResource == null) {
            GLES20.glDeleteTextures(1, iArr, 0);
            return 0;
        }
        GLES20.glBindTexture(3553, iArr[0]);
        GLES20.glTexParameteri(3553, 10241, 9729);
        GLES20.glTexParameteri(3553, 10240, 9729);
        // Needed for sizes that are no power of two; Samsung's chips do without.
        GLES20.glTexParameteri(3553, 10242, 33071);
        GLES20.glTexParameteri(3553, 10243, 33071);
        GLUtils.texImage2D(3553, 0, bitmapDecodeResource, 0);
        bitmapDecodeResource.recycle();
        GLES20.glBindTexture(3553, 0);
        return iArr[0];
    }
}
