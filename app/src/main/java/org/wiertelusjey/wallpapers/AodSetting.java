package org.wiertelusjey.wallpapers;

import android.content.Context;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * Shared always-on display setting. Stored in a tiny file so wallpaper
 * services in their own processes always read the current value.
 */
final class AodSetting {
    private static final String FILE = "aod_mode";

    private AodSetting() {}

    static boolean isEnabled(Context context) {
        File file = new File(context.getFilesDir(), FILE);
        try (FileInputStream in = new FileInputStream(file)) {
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
