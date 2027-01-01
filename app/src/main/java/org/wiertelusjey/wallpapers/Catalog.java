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
            new Section("Note 9 Reimagined", "n9_re_live_", "black", "blue", "brown", "purple", "silver"),
            new Section("Lock screen", "n9_lock_", "black", "blue", "brown", "purple", "silver"),
            new Section("Home screen", "n9_home_", "black", "blue", "brown", "purple", "silver")),
        new Phone("s10", "Galaxy S10+",
            new Section("Animated", "s10_live_", "coral", "purple", "green", "blue", "orange", "yellow", "mix"),
            new Section("Lock and home screen", "s10_lock_", "coral", "purple", "green", "blue", "orange", "yellow"),
            new Section("More colours", "s10_more_", "white", "black", "green", "blue", "pink", "yellow"),
            new Section("Extra", "s10_extra_", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10")),
        new Phone("n10", "Galaxy Note 10+",
            new Section("Note 10 Reimagined", "n10_re_live_", "silver", "black"),
            new Section("Lock screen", "n10_lock_", "aqua", "sunset", "silver", "blue", "pink", "black"),
            new Section("Home screen", "n10_home_", "aqua", "sunset", "silver", "blue", "pink", "black")),
        new Phone("s20", "Galaxy S20",
            new Section("S20 Reimagined", "s20_re_live_", "white", "black", "bubbles", "ice",
                    "prism", "neon", "amber", "deepsea", "bubbles_2", "ice_2", "prism_2", "neon_2", "amber_2", "deepsea_2"),
            new Section("Wallpapers", "s20_home_", "bubbles", "lilac", "lilac_light", "blue", "blue_light",
                    "pink", "pink_light", "bubbles_2", "bubbles_3"),
            new Section("DeX", "s20_dex_", "lilac", "blue", "pink", "bubbles")),
        new Phone("s21u", "Galaxy S21 Ultra",
            new Section("Lock screen", "s21u_lock_", "black", "silver", "pink", "violet", "white", "gray"),
            new Section("Home screen", "s21u_home_", "black", "silver", "pink", "violet", "white", "gray"),
            new Section("DeX", "s21u_dex_", "black", "blue", "pink", "silver")),
    };

    static String thumb(String name) {
        if ("s10_live_mix".equals(name)) return "thumb/s10_extra_1.webp";
        return "thumb/" + (name.startsWith("n10_") || name.startsWith("s20_re_") ? name : name.replace("_live_", "_lock_")) + ".webp";
    }

    /** The service of an animated one, or null: s8_live_blue is S8Live$Blue. */
    static ComponentName live(Context context, String name) {
        int at = name.indexOf("_live_");
        if (at < 0) return null;
        String prefix = name.substring(0, at);
        // n9_re_live_blue is N9ReLive$Blue
        String cls = prefix.endsWith("_re")
                ? prefix.substring(0, prefix.length() - 3).toUpperCase(Locale.ROOT) + "Re"
                : prefix.toUpperCase(Locale.ROOT);
        String color = name.substring(at + 6);
        return new ComponentName(context, "org.wiertelusjey.wallpapers."
                + cls + "Live$"
                + color.substring(0, 1).toUpperCase(Locale.ROOT) + color.substring(1));
    }

    private Catalog() {}
}
