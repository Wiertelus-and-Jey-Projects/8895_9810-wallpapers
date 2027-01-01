package org.wiertelusjey.wallpapers;

import android.content.Context;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * Whether shaking the phone changes the colours of S20 Reimagined; off keeps them.
 * A tiny file like AodSetting, so the wallpaper processes read the current value.
 */
final class ShakeSetting {
    private static final String FILE = "shake_colours";

    private ShakeSetting() {}

    static boolean isEnabled(Context context) {
        try (FileInputStream in = new FileInputStream(new File(context.getFilesDir(), FILE))) {
            return in.read() != '0';
        } catch (IOException e) {
            return true;
        }
    }

    static void setEnabled(Context context, boolean enabled) {
        File file = new File(context.getFilesDir(), FILE);
        File tmp = new File(context.getFilesDir(), FILE + ".tmp");
        try (FileOutputStream out = new FileOutputStream(tmp)) {
            out.write(enabled ? '1' : '0');
            out.getFD().sync();
        } catch (IOException e) {
            return;
        }
        //noinspection ResultOfMethodCallIgnored
        tmp.renameTo(file);
    }
}
