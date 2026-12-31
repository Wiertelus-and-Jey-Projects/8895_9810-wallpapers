package org.wiertelusjey.wallpapers.n8.util;

import android.content.Context;

public class DPUtil {
    public static float absolutToRelativeX(float f, float f2, float f3) {
        return (f - (f3 / 2.0f)) / (f2 / 2.0f);
    }

    public static float absolutToRelativeY(float f, float f2, float f3) {
        return ((f3 / 2.0f) - f) / (f2 / 2.0f);
    }

    public static int dpToPx(Context context, float f) {
        return Math.round((context.getResources().getDisplayMetrics().xdpi / 160.0f) * f);
    }

    public static int pxToDp(Context context, int i) {
        return Math.round(i / (context.getResources().getDisplayMetrics().xdpi / 160.0f));
    }
}
