package org.wiertelusjey.wallpapers.n8.theme;

import android.content.Context;
import org.wiertelusjey.wallpapers.n8.theme.black.ThemeBlack;
import org.wiertelusjey.wallpapers.n8.theme.blue.ThemeBlue;
import org.wiertelusjey.wallpapers.n8.theme.gold.ThemeGold;
import org.wiertelusjey.wallpapers.n8.theme.orchid.ThemeOrchid;

public class ThemeFactory {
    public static ThemeInterface getTheme(Context context, int i) {
        if (i == 0) {
            return new ThemeBlack(context);
        }
        if (i == 2) {
            return new ThemeBlue(context);
        }
        if (i == 1) {
            return new ThemeGold(context);
        }
        if (i == 3) {
            return new ThemeOrchid(context);
        }
        return null;
    }
}
