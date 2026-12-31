package org.wiertelusjey.wallpapers.s8.theme;

import android.content.Context;
import org.wiertelusjey.wallpapers.s8.theme.black.ThemeBlack;
import org.wiertelusjey.wallpapers.s8.theme.blue.ThemeBlue;
import org.wiertelusjey.wallpapers.s8.theme.gold.ThemeGold;
import org.wiertelusjey.wallpapers.s8.theme.orchid.ThemeOrchid;
import org.wiertelusjey.wallpapers.s8.theme.pink.ThemePink;
import org.wiertelusjey.wallpapers.s8.theme.silver.ThemeSilver;

public class ThemeFactory {
    public static ThemeInterface getTheme(Context context, int type) {
        if (type == 0) {
            return new ThemeBlack(context);
        }
        if (type == 2) {
            return new ThemeBlue(context);
        }
        if (type == 1) {
            return new ThemeGold(context);
        }
        if (type == 3) {
            return new ThemeOrchid(context);
        }
        if (type == 4) {
            return new ThemePink(context);
        }
        if (type == 5) {
            return new ThemeSilver(context);
        }
        return null;
    }
}
