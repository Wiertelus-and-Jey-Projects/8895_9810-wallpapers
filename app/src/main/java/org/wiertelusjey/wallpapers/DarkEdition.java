package org.wiertelusjey.wallpapers;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Shared dark edition setting and colour curve. Stored in a tiny file so
 * services in their own processes always read the current value.
 */
final class DarkEdition {
    static final int AUTO = 0;
    static final int ALWAYS = 1;
    static final int OFF = 2;
    /** Black background for the S8 to Note 9 animations, the rest is always dark. */
    static final int BLACK = 3;

    private static final String FILE = "dark_mode";

    // gain = WHITE * lum + LIFT * exp(-FALL * lum). White ends at 0.35, and what is
    // brighter stays brighter, so clouds and bubbles keep their shape.
    private static final float WHITE = 0.34f;
    private static final float LIFT = 0.95f;
    private static final float FALL = 4.5f;
    private static final float SAT = 1.3f;
    private static final float TINT_R = 0.95f;
    private static final float TINT_G = 0.97f;
    private static final float TINT_B = 1.06f;

    /** GLSL helper shared by DarkPass and S10Live. */
    static final String GLSL_FUNC =
            "vec3 applyDark(vec3 c, float amount, vec2 frag) {\n"
            + "    if (amount <= 0.0) return c;\n"
            + "    float lum = dot(c, vec3(0.299, 0.587, 0.114));\n"
            + "    float gain = " + WHITE + " * lum + " + LIFT + " * exp(-" + FALL + " * lum);\n"
            + "    vec3 d = c * gain;\n"
            + "    float l2 = dot(d, vec3(0.299, 0.587, 0.114));\n"
            + "    d = mix(vec3(l2), d, " + SAT + ");\n"
            + "    d *= vec3(" + TINT_R + ", " + TINT_G + ", " + TINT_B + ");\n"
            + "    float n = fract(sin(dot(frag, vec2(12.9898, 78.233))) * 43758.5453) - 0.5;\n"
            + "    d += n / 255.0;\n"
            + "    return clamp(mix(c, d, amount), 0.0, 1.0);\n"
            + "}\n";

    private DarkEdition() {}

    static int mode(Context context) {
        File file = new File(context.getFilesDir(), FILE);
        try (FileInputStream in = new FileInputStream(file)) {
            int b = in.read();
            if (b == '1') return ALWAYS;
            if (b == '2') return OFF;
            if (b == '3') return BLACK;
            return AUTO;
        } catch (IOException e) {
            return AUTO;
        }
    }

    static void setMode(Context context, int mode) {
        File file = new File(context.getFilesDir(), FILE);
        File tmp = new File(context.getFilesDir(), FILE + ".tmp");
        try (FileOutputStream out = new FileOutputStream(tmp)) {
            out.write('0' + mode);
            out.getFD().sync();
        } catch (IOException e) {
            return;
        }
        //noinspection ResultOfMethodCallIgnored
        tmp.renameTo(file);
    }

    static boolean isDark(Context context) {
        return isDark(context, context.getResources().getConfiguration());
    }

    static boolean isDark(Context context, Configuration config) {
        int m = mode(context);
        if (m == ALWAYS || m == BLACK) return true;
        if (m == OFF) return false;
        return (config.uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    /** How much of the dark edition a picture needs: 1 for a bright one, less for one that is dark already. */
    static float strength(Context context, String name) {
        if (name.startsWith("n9_re_") || name.startsWith("n10_re_") || name.startsWith("s20_re_")) return 0f;
        try (InputStream in = context.getAssets().open(Catalog.thumb(name))) {
            BitmapFactory.Options small = new BitmapFactory.Options();
            small.inSampleSize = 16;
            Bitmap bitmap = BitmapFactory.decodeStream(in, null, small);
            float sum = 0;
            for (int y = 0; y < bitmap.getHeight(); y++) {
                for (int x = 0; x < bitmap.getWidth(); x++) sum += Color.luminance(bitmap.getPixel(x, y));
            }
            float mean = sum / (bitmap.getWidth() * bitmap.getHeight());
            return Math.min(1, 0.45f + 1.6f * mean);
        } catch (IOException e) {
            return 1;
        }
    }

    /** Returns a darkened copy of the bitmap. */
    static Bitmap apply(Bitmap src, float amount) {
        int w = src.getWidth(), h = src.getHeight();
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        int[] row = new int[w];
        for (int y = 0; y < h; y++) {
            src.getPixels(row, 0, w, 0, y, w, 1);
            darkenRow(row, y, amount);
            out.setPixels(row, 0, w, 0, y, w, 1);
        }
        return out;
    }

    /** Darkens one ARGB row in place using the same curve as GLSL_FUNC. */
    static void darkenRow(int[] row, int y, float amount) {
        float inv = 1f / 255f;
        for (int x = 0; x < row.length; x++) {
            int p = row[x];
            float r = ((p >> 16) & 0xff) * inv;
            float g = ((p >> 8) & 0xff) * inv;
            float b = (p & 0xff) * inv;
            float lum = r * 0.299f + g * 0.587f + b * 0.114f;
            float gain = WHITE * lum + LIFT * (float) Math.exp(-FALL * lum);
            float dr = r * gain;
            float dg = g * gain;
            float db = b * gain;
            float l2 = dr * 0.299f + dg * 0.587f + db * 0.114f;
            dr = (l2 + (dr - l2) * SAT) * TINT_R;
            dg = (l2 + (dg - l2) * SAT) * TINT_G;
            db = (l2 + (db - l2) * SAT) * TINT_B;
            float dither = hash(x, y) - 0.5f;
            int rr = clamp255(dr * 255f + dither);
            int gg = clamp255(dg * 255f + dither);
            int bb = clamp255(db * 255f + dither);
            row[x] = (p & 0xff000000) | (mix((p >> 16) & 0xff, rr, amount) << 16)
                    | (mix((p >> 8) & 0xff, gg, amount) << 8) | mix(p & 0xff, bb, amount);
        }
    }

    private static float hash(int x, int y) {
        int n = x * 374761393 + y * 668265263;
        n = (n ^ (n >> 13)) * 1274126177;
        n = n ^ (n >> 16);
        return (n & 0x7fffffff) * (1f / 2147483647f);
    }

    private static int mix(int light, int dark, float amount) {
        return Math.round(light + (dark - light) * amount);
    }

    private static int clamp255(float v) {
        int i = Math.round(v);
        return i < 0 ? 0 : Math.min(i, 255);
    }
}
