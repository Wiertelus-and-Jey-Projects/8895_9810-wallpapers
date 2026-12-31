package org.wiertelusjey.wallpapers;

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
        return "thumb/" + name + ".webp";
    }

    private Catalog() {}
}
