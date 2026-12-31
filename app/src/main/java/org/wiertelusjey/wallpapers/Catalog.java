package org.wiertelusjey.wallpapers;

import android.content.ComponentName;
import android.content.Context;

import java.util.Locale;

/** All pictures. A name is the file in assets/full and assets/thumb. */
final class Catalog {
    static final class Section {
        final String title;
        final String[] names;

        Section(String title, String prefix, String... names) {
            this.title = title;
            this.names = new String[names.length];
            for (int i = 0; i < names.length; i++) this.names[i] = prefix + names[i];
        }
    }

    static final Section[] SECTIONS = {
        new Section("S8 · Animated", "s8_live_", "black", "blue", "gold", "orchid", "pink", "silver"),
        new Section("S9 · Animated", "s9_live_", "violet", "blue", "gold", "grey", "purple"),
        new Section("S8 · Lock screen", "s8_lock_", "black", "blue", "gold", "orchid", "pink", "silver"),
        new Section("S8 · Home screen", "s8_home_", "black", "blue", "gold", "orchid", "pink", "silver"),
        new Section("S8 · Dunes", "s8_dune_", "blue", "violet", "grey", "sky", "gold", "red"),
        new Section("S8 · DeX", "s8_dex_", "1", "2", "3", "4"),
        new Section("S9 · Lock screen", "s9_lock_", "violet", "blue", "gold", "grey", "purple"),
        new Section("S9 · Home screen", "s9_home_", "violet", "blue", "gold", "grey", "purple"),
        new Section("S9 · Extra", "s9_extra_", "dandelion", "black", "blue", "lilac", "grey"),
        new Section("S9 · DeX", "s9_dex_", "1", "2", "3", "4"),
    };

    static String full(String name) {
        return "full/" + name + ".webp";
    }

    static String thumb(String name) {
        return "thumb/" + name.replace("_live_", "_lock_") + ".webp";
    }

    /** The service of an animated one, or null: s8_live_blue is S8Live$Blue. */
    static ComponentName live(Context context, String name) {
        int at = name.indexOf("_live_");
        if (at < 0) return null;
        String color = name.substring(at + 6);
        return new ComponentName(context, "org.wiertelusjey.wallpapers."
                + name.substring(0, at).toUpperCase(Locale.ROOT) + "Live$"
                + color.substring(0, 1).toUpperCase(Locale.ROOT) + color.substring(1));
    }

    private Catalog() {}
}
