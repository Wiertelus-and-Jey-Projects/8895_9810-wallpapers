package org.wiertelusjey.wallpapers.n8.util;

import android.content.Context;

public class WindowSizeUtil {
    public static int getWindowHeight(Context context) {
        return context.getResources().getDisplayMetrics().heightPixels;
    }

    public static int getWindowWidth(Context context) {
        return context.getResources().getDisplayMetrics().widthPixels;
    }
}
