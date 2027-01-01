package org.wiertelusjey.wallpapers;

import android.app.DownloadManager;
import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.content.SharedPreferences;
import android.content.res.AssetManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * The large pictures, one pack per phone. They are inside the full APK
 * (assets/bundled), or a zip that the small one downloads.
 */
public final class Packs {
    static final class Pack {
        final String id;
        final long size;
        final String sha256;

        Pack(JSONObject json) throws JSONException {
            id = json.getString("id");
            size = json.getLong("size");
            sha256 = json.getString("sha256");
        }
    }

    private static final String[] ENDINGS = {".jpg", ".webp"};
    private static List<Pack> all;

    private Packs() {}

    /** From assets/packs.json, written by tools/packs.py. The hashes come with the app, not from the server. */
    static synchronized List<Pack> all(Context context) {
        if (all != null) return all;
        try (InputStream in = context.getAssets().open("packs.json")) {
            ByteArrayOutputStream text = new ByteArrayOutputStream();
            copy(in, text);
            JSONArray json = new JSONArray(text.toString("UTF-8"));
            List<Pack> packs = new ArrayList<>();
            for (int i = 0; i < json.length(); i++) packs.add(new Pack(json.getJSONObject(i)));
            return all = packs;
        } catch (IOException | JSONException e) {
            throw new IllegalStateException(e); // part of the APK
        }
    }

    static Pack get(Context context, String id) {
        for (Pack pack : all(context)) if (pack.id.equals(id)) return pack;
        throw new IllegalArgumentException(id);
    }

    /** s8_lock_blue and s8_live_blue are in the pack s8. */
    static String idOf(String name) {
        return name.substring(0, name.indexOf('_'));
    }

    private static final Map<String, Boolean> bundled = new ConcurrentHashMap<>();

    static boolean bundled(Context context, String id) {
        // Asked for every row of the list, and listing assets is slow.
        return bundled.computeIfAbsent(id, pack -> {
            try {
                String[] files = context.getAssets().list("bundled/" + pack);
                return files != null && files.length > 0;
            } catch (IOException e) {
                return false;
            }
        });
    }

    /** Whether the phone has a pack; one whose files are all in anim/ has none. */
    static boolean has(Context context, String id) {
        for (Pack pack : all(context)) if (pack.id.equals(id)) return true;
        return false;
    }

    static boolean ready(Context context, String id) {
        return bundled(context, id) || !has(context, id) || file(context, get(context, id)).exists();
    }

    /** The hash is in the name, so a new version of a pack is a new file. */
    private static File file(Context context, Pack pack) {
        return new File(context.getFilesDir(), pack.id + "-" + pack.sha256.substring(0, 12) + ".zip");
    }

    /** Whether a wallpaper of the list needs its phone's pack. The animated ones carry their files in the app (anim/). */
    static boolean needsPack(String name) {
        if (!name.contains("_live_")) return true;
        if (name.startsWith("s10_live_")) return true; // animates the lock pictures
        // the S20 bubbles are videos, only the petals are drawn
        return name.startsWith("s20_re_live_") && !name.endsWith("_white") && !name.endsWith("_black");
    }

    /** A picture by its name without ending. */
    static InputStream open(Context context, String id, String name) throws IOException {
        // the files of the animated wallpapers are in the app itself
        for (String ending : ENDINGS) {
            try {
                return context.getAssets().open("anim/" + name + ending, AssetManager.ACCESS_STREAMING);
            } catch (FileNotFoundException e) {
                // not one of them
            }
        }
        if (bundled(context, id)) {
            for (String ending : ENDINGS) {
                try {
                    return context.getAssets().open("bundled/" + id + "/" + name + ending, AssetManager.ACCESS_STREAMING);
                } catch (FileNotFoundException e) {
                    // the other ending
                }
            }
            throw new FileNotFoundException(name);
        }
        ZipFile zip = new ZipFile(file(context, get(context, id)));
        for (String ending : ENDINGS) {
            ZipEntry entry = zip.getEntry(name + ending);
            if (entry == null) continue;
            return new FilterInputStream(zip.getInputStream(entry)) {
                @Override
                public void close() throws IOException {
                    super.close();
                    zip.close();
                }
            };
        }
        zip.close();
        throw new FileNotFoundException(name);
    }

    /** A video. The player needs a file, so from a downloaded pack it is copied once. */
    static AssetFileDescriptor video(Context context, String name) throws IOException {
        String id = idOf(name);
        if (bundled(context, id)) return context.getAssets().openFd("bundled/" + id + "/" + name + ".mp4");
        File pack = file(context, get(context, id));
        File copy = new File(context.getCacheDir(), pack.getName() + "-" + name + ".mp4");
        if (!copy.exists()) {
            File part = new File(copy.getPath() + ".part");
            try (ZipFile zip = new ZipFile(pack); FileOutputStream out = new FileOutputStream(part)) {
                ZipEntry entry = zip.getEntry(name + ".mp4");
                if (entry == null) throw new FileNotFoundException(name);
                copy(zip.getInputStream(entry), out);
            }
            if (!part.renameTo(copy)) throw new IOException("no access to the storage");
        }
        return new AssetFileDescriptor(ParcelFileDescriptor.open(copy, ParcelFileDescriptor.MODE_READ_ONLY), 0, copy.length());
    }

    static InputStream picture(Context context, String name) throws IOException {
        return open(context, idOf(name), name);
    }

    /** A texture of an animated wallpaper, by its number in {@link Tex}. */
    public static InputStream texture(Context context, int texture) {
        String name = Tex.NAMES[texture];
        String id = name.startsWith("infinity_") ? "s8" : name.startsWith("wallpaper_") ? "s9" : idOf(name);
        try {
            return open(context, id, name);
        } catch (IOException e) {
            throw new IllegalStateException(name, e); // LiveWallpaper checks the pack first
        }
    }

    // Downloads. Android's download manager continues without the app and after a lost connection.

    private static SharedPreferences running(Context context) {
        return context.getSharedPreferences("downloads", Context.MODE_PRIVATE);
    }

    static void download(Context context, String id) {
        if (running(context).contains(id) || ready(context, id)) return;
        Pack pack = get(context, id);
        String file = file(context, pack).getName();
        File old = new File(context.getExternalFilesDir(null), file);
        if (old.exists() && !old.delete()) return;
        long number = context.getSystemService(DownloadManager.class).enqueue(
                new DownloadManager.Request(Uri.parse(BuildConfig.PACKS_URL + file))
                        .setTitle(context.getString(R.string.app_name) + ": " + title(id))
                        .setDestinationInExternalFilesDir(context, null, file));
        running(context).edit().putLong(id, number).apply();
    }

    static void cancel(Context context, String id) {
        long number = running(context).getLong(id, -1);
        running(context).edit().remove(id).apply();
        if (number >= 0) context.getSystemService(DownloadManager.class).remove(number);
    }

    static boolean downloading(Context context, String id) {
        return running(context).contains(id);
    }

    static final int FAILED = -1, LOADED = 100;

    /** Percent, {@link #LOADED} when {@link #install} can be called, or {@link #FAILED}. */
    static int progress(Context context, String id) {
        DownloadManager.Query query = new DownloadManager.Query().setFilterById(running(context).getLong(id, -1));
        try (Cursor cursor = context.getSystemService(DownloadManager.class).query(query)) {
            if (cursor == null || !cursor.moveToFirst()) return FAILED;
            int status = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
            if (status == DownloadManager.STATUS_SUCCESSFUL) return LOADED;
            if (status == DownloadManager.STATUS_FAILED) return FAILED;
            long done = cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR));
            return (int) Math.max(0, Math.min(99, done * 100 / get(context, id).size));
        }
    }

    /** Checks the loaded file and keeps it. Not for the UI thread. */
    static void install(Context context, String id) throws IOException {
        Pack pack = get(context, id);
        File target = file(context, pack);
        File part = new File(context.getFilesDir(), target.getName() + ".part");
        DownloadManager manager = context.getSystemService(DownloadManager.class);
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            try (InputStream in = new DigestInputStream(new ParcelFileDescriptor.AutoCloseInputStream(
                    manager.openDownloadedFile(running(context).getLong(id, -1))), digest);
                 FileOutputStream out = new FileOutputStream(part)) {
                copy(in, out);
                out.getFD().sync();
            }
            StringBuilder hash = new StringBuilder();
            for (byte b : digest.digest()) hash.append(String.format("%02x", b));
            if (!hash.toString().equals(pack.sha256)) throw new IOException("damaged file");
            deleteFiles(context, id); // an older version
            if (!part.renameTo(target)) throw new IOException("no access to the storage");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e); // every Android has it
        } finally {
            part.delete();
            cancel(context, id); // also removes the loaded copy
        }
    }

    private static void deleteFiles(Context context, String id) {
        File[] files = context.getFilesDir().listFiles((dir, name) -> name.startsWith(id + "-") && name.endsWith(".zip"));
        if (files != null) for (File file : files) file.delete();
    }

    static void delete(Context context, String id) {
        deleteFiles(context, id);
        File[] videos = context.getCacheDir().listFiles((dir, name) -> name.startsWith(id + "-"));
        if (videos != null) for (File video : videos) video.delete();
    }

    /** Deletes what no wallpaper uses any more: packs of older versions, their videos, old petal caches. */
    static void cleanUp(Context context) {
        java.util.Set<String> current = new java.util.HashSet<>();
        for (Pack pack : all(context)) current.add(file(context, pack).getName());
        File[] packs = context.getFilesDir().listFiles((dir, name) -> name.endsWith(".zip") || name.endsWith(".zip.part"));
        if (packs != null) for (File file : packs) if (!current.contains(file.getName())) file.delete();
        File[] loaded = context.getExternalFilesDir(null) != null ? context.getExternalFilesDir(null).listFiles() : null;
        // finished or stopped downloads that were never installed
        if (loaded != null) for (File file : loaded) {
            int dash = file.getName().indexOf('-');
            if (dash < 0 || !running(context).contains(file.getName().substring(0, dash))) file.delete();
        }
        String petals = "petals-" + PetalRenderer.CACHE_VERSION + "-";
        File[] cache = context.getCacheDir().listFiles();
        if (cache != null) for (File file : cache) {
            String name = file.getName();
            int zip = name.indexOf(".zip-");
            boolean old = zip > 0 ? !current.contains(name.substring(0, zip + 4))
                    : name.startsWith("petals-") && !name.startsWith(petals);
            if (old) file.delete();
        }
    }

    static String title(String id) {
        return id.startsWith("n") ? "Note " + id.substring(1) : id.toUpperCase(java.util.Locale.ROOT);
    }

    private static void copy(InputStream in, java.io.OutputStream out) throws IOException {
        byte[] buffer = new byte[1 << 16];
        for (int n; (n = in.read(buffer)) > 0; ) out.write(buffer, 0, n);
    }
}
