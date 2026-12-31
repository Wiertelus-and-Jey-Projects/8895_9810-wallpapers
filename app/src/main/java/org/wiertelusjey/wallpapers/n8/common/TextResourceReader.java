package org.wiertelusjey.wallpapers.n8.common;

import android.content.Context;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.stream.Collectors;

public class TextResourceReader {
    public static String readTextFileFromResource(Context context, int resourceId) {
        try (BufferedReader in = new BufferedReader(
                new InputStreamReader(context.getResources().openRawResource(resourceId)))) {
            return in.lines().collect(Collectors.joining("\n"));
        } catch (IOException e) {
            throw new IllegalStateException(e); // part of the APK
        }
    }
}
