package org.wiertelusjey.wallpapers.s8.common;

import org.wiertelusjey.wallpapers.Packs;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.GLES30;
import android.opengl.GLUtils;
import android.util.Log;

public class TextureHelper {
    private static final String TAG = "TextureHelper";

    public static int loadTexture(Context context, int resourceId) {
        int[] textureObjectIds = new int[1];
        GLES30.glGenTextures(1, textureObjectIds, 0);
        if (textureObjectIds[0] == 0) {
            Log.w(TAG, "Could not generate a new OpenGL texture object.");
            return 0;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inScaled = false;
        // The colours in the files are multiplied with alpha already.
        options.inPremultiplied = false;
        Bitmap bitmap = BitmapFactory.decodeStream(Packs.texture(context, resourceId), null, options);
        if (bitmap == null) {
            Log.w(TAG, "Resource ID " + resourceId + " could not be decoded.");
            GLES30.glDeleteTextures(1, textureObjectIds, 0);
            return 0;
        }
        GLES30.glBindTexture(3553, textureObjectIds[0]);
        GLES30.glTexParameteri(3553, 10241, 9729);
        GLES30.glTexParameteri(3553, 10240, 9729);
        // Needed for sizes that are no power of two; Samsung's chips do without.
        GLES30.glTexParameteri(3553, 10242, 33071);
        GLES30.glTexParameteri(3553, 10243, 33071);
        GLUtils.texImage2D(3553, 0, bitmap, 0);
        bitmap.recycle();
        GLES30.glBindTexture(3553, 0);
        return textureObjectIds[0];
    }
}
