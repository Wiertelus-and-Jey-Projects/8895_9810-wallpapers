package org.wiertelusjey.wallpapers;

import android.content.ComponentName;
import android.content.Context;

import java.util.Locale;

/** All pictures. A name is the file in the packs and in assets/thumb. */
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

    static final class Phone {
        final String id;
        final String title;
        final Section[] sections;

        Phone(String id, String title, Section... sections) {
            this.id = id;
            this.title = title;
            this.sections = sections;
        }
    }

    static final Phone[] PHONES = {
        new Phone("s8", "Galaxy S8",
            new Section("Animated", "s8_live_", "black", "blue", "gold", "orchid", "pink", "silver"),
            new Section("Lock screen", "s8_lock_", "black", "blue", "gold", "orchid", "pink", "silver"),
            new Section("Home screen", "s8_home_", "black", "blue", "gold", "orchid", "pink", "silver"),
            new Section("Dunes", "s8_dune_", "blue", "violet", "grey", "sky", "gold", "red")),
        new Phone("n8", "Galaxy Note 8",
            new Section("Animated", "n8_live_", "black", "blue", "gold", "orchid"),
            new Section("Lock screen", "n8_lock_", "black", "blue", "gold", "orchid"),
            new Section("Home screen", "n8_home_", "black", "blue", "gold", "orchid"),
            new Section("Extra", "n8_extra_", "sunset", "mountains", "clouds", "sea", "dunes")),
        new Phone("s9", "Galaxy S9",
            new Section("Animated", "s9_live_", "violet", "blue", "gold", "grey", "purple"),
            new Section("Lock screen", "s9_lock_", "violet", "blue", "gold", "grey", "purple"),
            new Section("Home screen", "s9_home_", "violet", "blue", "gold", "grey", "purple"),
            new Section("Extra", "s9_extra_", "dandelion", "black", "blue", "lilac", "grey")),
        new Phone("n9", "Galaxy Note 9",
            new Section("Animated", "n9_live_", "black", "blue", "brown", "purple", "silver"),
            new Section("Lock screen", "n9_lock_", "black", "blue", "brown", "purple", "silver"),
            new Section("Home screen", "n9_home_", "black", "blue", "brown", "purple", "silver")),
    };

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
