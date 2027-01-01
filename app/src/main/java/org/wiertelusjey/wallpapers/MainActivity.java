package org.wiertelusjey.wallpapers;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.WallpaperInfo;
import android.app.WallpaperManager;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Outline;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.format.Formatter;
import android.util.LruCache;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * First a short list of the phones, then the grid of the chosen one. The grid
 * has as many columns as fit, from a small phone to a tablet.
 */
public class MainActivity extends Activity {
    private static final int CELL_DP = 170;
    private static final int MAX_COLUMNS = 6; // no section has more pictures
    private static final String STATE_PHONE = "phone";

    /** Newest first: what is on the screen now, before what was scrolled past. */
    private final ExecutorService loader = new ThreadPoolExecutor(2, 2, 0, TimeUnit.SECONDS,
            new LinkedBlockingDeque<Runnable>() {
                @Override
                public boolean offer(Runnable task) {
                    return offerFirst(task);
                }
            });
    private final LruCache<String, Bitmap> thumbs = new LruCache<>(64);
    /** A Card in the phone list; or a Phone, a String for a section, or a String[] for one row of pictures. */
    private final List<Object> rows = new ArrayList<>();
    /** The phone whose pictures are shown, null for the list of phones. */
    private Catalog.Phone current;
    private ListView list;
    private int columns;
    private final Rows adapter = new Rows();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable watch = this::watchDownloads;
    /** Outlives the activity, so turning the device does not start it twice. UI thread only. */
    private static final Set<String> installing = new HashSet<>();

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        columns = Math.max(2, Math.min(MAX_COLUMNS, getResources().getConfiguration().screenWidthDp / CELL_DP));
        String id = state != null ? state.getString(STATE_PHONE) : null;
        for (Catalog.Phone phone : Catalog.PHONES) {
            if (phone.id.equals(id)) current = phone;
        }
        fillRows();
        list = new ListView(this);
        list.setId(android.R.id.list); // keeps the scroll position on rotation
        list.setDivider(null);
        list.setSelector(android.R.color.transparent);
        list.setItemsCanFocus(true);
        list.setClipToPadding(false);
        LinearLayout headerBar = new LinearLayout(this);
        headerBar.setOrientation(LinearLayout.HORIZONTAL);
        headerBar.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        headerBar.setPadding(dp(8), dp(8), dp(8), 0);

        Button aodButton = new Button(this, null, android.R.attr.borderlessButtonStyle);
        aodButton.setAllCaps(false);
        aodButton.setTextColor(0xFF8AB4F8);
        updateAodButton(aodButton);
        aodButton.setOnClickListener(v -> chooseAod(aodButton));
        headerBar.addView(aodButton);

        Button darkButton = new Button(this, null, android.R.attr.borderlessButtonStyle);
        darkButton.setAllCaps(false);
        darkButton.setTextColor(0xFF8AB4F8);
        updateDarkButton(darkButton);
        darkButton.setOnClickListener(v -> chooseDark(darkButton));
        headerBar.addView(darkButton);

        Button shakeButton = new Button(this, null, android.R.attr.borderlessButtonStyle);
        shakeButton.setAllCaps(false);
        shakeButton.setTextColor(0xFF8AB4F8);
        updateShakeButton(shakeButton);
        shakeButton.setOnClickListener(v -> chooseShake(shakeButton));
        headerBar.addView(shakeButton);

        list.addHeaderView(headerBar, null, false);
        list.setAdapter(adapter);
        // Pictures may pass below the gesture bar, but not behind the clock.
        FrameLayout root = new FrameLayout(this);
        root.addView(list);
        int side = dp(8);
        list.setOnApplyWindowInsetsListener((v, in) -> {
            root.setPadding(0, in.getSystemWindowInsetTop(), 0, 0);
            v.setPadding(side + in.getSystemWindowInsetLeft(), 0,
                    side + in.getSystemWindowInsetRight(), side + in.getSystemWindowInsetBottom());
            return in;
        });
        list.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        setContentView(root);
    }

    /** The list of phones, or the sections of the current one. */
    private void fillRows() {
        rows.clear();
        if (current == null) {
            for (Catalog.Phone phone : Catalog.PHONES) rows.add(new Card(phone));
            return;
        }
        rows.add(current);
        for (Catalog.Section section : current.sections) {
            rows.add(section.title);
            for (int i = 0; i < section.names.length; i += columns) {
                String[] row = new String[Math.min(columns, section.names.length - i)];
                System.arraycopy(section.names, i, row, 0, row.length);
                rows.add(row);
            }
        }
    }

    private void showPhone(Catalog.Phone phone) {
        current = phone;
        fillRows();
        adapter.notifyDataSetChanged();
        list.setSelection(0);
    }

    @Override
    public void onBackPressed() {
        if (current != null) {
            showPhone(null);
            return;
        }
        super.onBackPressed();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        if (current != null) state.putString(STATE_PHONE, current.id);
    }

    @Override
    protected void onDestroy() {
        loader.shutdownNow();
        super.onDestroy();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onStart() {
        super.onStart();
        watchDownloads();
    }

    @Override
    protected void onStop() {
        handler.removeCallbacks(watch);
        super.onStop();
    }

    /** Shows the progress and puts finished packs in place. */
    private void watchDownloads() {
        handler.removeCallbacks(watch);
        boolean any = false;
        for (Catalog.Phone phone : Catalog.PHONES) {
            String id = phone.id;
            any |= installing.contains(id);
            if (!Packs.downloading(this, id) || installing.contains(id)) continue;
            int progress = Packs.progress(this, id);
            if (progress == Packs.FAILED) {
                Packs.cancel(this, id);
                toast(getString(R.string.download_failed, phone.title));
            } else if (progress == Packs.LOADED) {
                install(phone);
                any = true;
            } else {
                any = true;
            }
        }
        adapter.notifyDataSetChanged();
        if (any) handler.postDelayed(watch, 700);
    }

    private void install(Catalog.Phone phone) {
        installing.add(phone.id);
        new Thread(() -> {
            String error = null;
            try {
                Packs.install(getApplicationContext(), phone.id);
            } catch (IOException | RuntimeException e) {
                error = e.getMessage();
            }
            String result = error;
            runOnUiThread(() -> {
                installing.remove(phone.id);
                if (result != null) toast(getString(R.string.download_failed, phone.title) + ": " + result);
                adapter.notifyDataSetChanged();
            });
        }).start();
    }

    private void askDownload(Catalog.Phone phone) {
        new AlertDialog.Builder(this)
                .setTitle(phone.title)
                .setMessage(getString(R.string.download_ask, Formatter.formatShortFileSize(this, Packs.get(this, phone.id).size)))
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.download, (d, w) -> {
                    Packs.download(this, phone.id);
                    watchDownloads();
                })
                .show();
    }

    private void askRemove(Catalog.Phone phone) {
        WallpaperInfo info = WallpaperManager.getInstance(this).getWallpaperInfo();
        boolean used = info != null && info.getPackageName().equals(getPackageName())
                && info.getComponent().getClassName().contains("." + phone.id.toUpperCase(Locale.ROOT) + "Live");
        if (used) {
            toast(getString(R.string.remove_used));
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(phone.title)
                .setMessage(R.string.remove_ask)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.remove, (d, w) -> {
                    Packs.delete(this, phone.id);
                    adapter.notifyDataSetChanged();
                })
                .show();
    }

    private void updateAodButton(Button button) {
        boolean on = AodSetting.isEnabled(this);
        button.setText(getString(R.string.aod_value, getString(on ? R.string.aod_on : R.string.aod_off)));
    }

    private void chooseAod(Button button) {
        boolean on = AodSetting.isEnabled(this);
        new AlertDialog.Builder(this)
                .setTitle(R.string.aod_title)
                .setMessage(R.string.aod_note)
                .setPositiveButton(on ? R.string.aod_turn_off : R.string.aod_turn_on, (d, w) -> {
                    AodSetting.setEnabled(this, !on);
                    updateAodButton(button);
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void updateShakeButton(Button button) {
        boolean on = ShakeSetting.isEnabled(this);
        button.setText(getString(R.string.shake_value, getString(on ? R.string.aod_on : R.string.aod_off)));
    }

    private void chooseShake(Button button) {
        boolean on = ShakeSetting.isEnabled(this);
        new AlertDialog.Builder(this)
                .setTitle(R.string.shake_title)
                .setMessage(R.string.shake_note)
                .setPositiveButton(on ? R.string.aod_turn_off : R.string.aod_turn_on, (d, w) -> {
                    ShakeSetting.setEnabled(this, !on);
                    updateShakeButton(button);
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void updateDarkButton(Button button) {
        int m = DarkEdition.mode(this);
        int label = m == DarkEdition.ALWAYS ? R.string.dark_always
                : m == DarkEdition.OFF ? R.string.dark_off
                : m == DarkEdition.BLACK ? R.string.dark_black : R.string.dark_auto_short;   // short: three buttons share the row
        button.setText(getString(R.string.dark_edition_value, getString(label)));
    }

    private void chooseDark(Button button) {
        String[] choices = {
            getString(R.string.dark_auto),
            getString(R.string.dark_always),
            getString(R.string.dark_off),
            getString(R.string.dark_black),
        };
        int current = DarkEdition.mode(this);
        new AlertDialog.Builder(this)
                .setTitle(R.string.dark_edition)
                .setSingleChoiceItems(choices, current, (d, which) -> {
                    DarkEdition.setMode(this, which);
                    updateDarkButton(button);
                    d.dismiss();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_LONG).show();
    }

    private void open(String name) {
        for (Catalog.Phone phone : Catalog.PHONES) {
            if (!phone.id.equals(Packs.idOf(name)) || Packs.ready(this, phone.id)) continue;
            if (!Packs.downloading(this, phone.id)) askDownload(phone);
            return;
        }
        ComponentName live = Catalog.live(this, name);
        if (live == null) {
            startActivity(new Intent(this, PreviewActivity.class).putExtra(PreviewActivity.NAME, name));
            return;
        }
        // Only the system may set a live wallpaper; it shows its own preview.
        try {
            startActivity(new Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER)
                    .putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, live));
        } catch (ActivityNotFoundException e) {
            try {
                startActivity(new Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER));
            } catch (ActivityNotFoundException none) {
                Toast.makeText(this, R.string.no_live, Toast.LENGTH_LONG).show();
            }
        }
    }

    private void load(ImageView view, String name) {
        view.setTag(name);
        Bitmap ready = thumbs.get(name);
        view.setImageBitmap(ready);
        if (ready != null) return;
        loader.execute(() -> {
            if (!name.equals(view.getTag())) return; // scrolled away
            try (InputStream in = getAssets().open(Catalog.thumb(name))) {
                Bitmap bitmap = BitmapFactory.decodeStream(in);
                runOnUiThread(() -> {
                    thumbs.put(name, bitmap);
                    // The row may show another picture by now.
                    if (name.equals(view.getTag())) view.setImageBitmap(bitmap);
                });
            } catch (IOException e) {
                throw new IllegalStateException(name, e); // part of the APK
            }
        });
    }

    private final class Rows extends BaseAdapter {
        @Override public int getCount() { return rows.size(); }
        @Override public Object getItem(int i) { return rows.get(i); }
        @Override public long getItemId(int i) { return i; }
        @Override public int getViewTypeCount() { return 4; }

        @Override
        public int getItemViewType(int i) {
            Object row = rows.get(i);
            return row instanceof String ? 0 : row instanceof String[] ? 1 : row instanceof Card ? 3 : 2;
        }
        @Override public boolean areAllItemsEnabled() { return false; }
        @Override public boolean isEnabled(int i) { return false; }

        @Override
        public View getView(int i, View old, ViewGroup parent) {
            Object row = rows.get(i);
            if (row instanceof Card) {
                LinearLayout card = old != null ? (LinearLayout) old : card();
                showCard(card, ((Card) row).phone);
                return card;
            }
            if (row instanceof String) {
                TextView header = old != null ? (TextView) old : header();
                header.setText((String) row);
                return header;
            }
            if (row instanceof Catalog.Phone) {
                LinearLayout title = old != null ? (LinearLayout) old : phoneTitle();
                show(title, (Catalog.Phone) row);
                return title;
            }
            LinearLayout line = old != null ? (LinearLayout) old : line();
            String[] names = (String[]) row;
            boolean ready = Packs.ready(MainActivity.this, Packs.idOf(names[0]));
            for (int c = 0; c < columns; c++) {
                ImageView cell = (ImageView) line.getChildAt(c);
                if (c >= names.length) {
                    cell.setVisibility(View.INVISIBLE);
                    cell.setTag(null);
                    continue;
                }
                String name = names[c];
                cell.setVisibility(View.VISIBLE);
                cell.setContentDescription(name.replace('_', ' '));
                cell.setOnClickListener(v -> open(name));
                cell.setAlpha(ready ? 1 : 0.5f);
                load(cell, name);
            }
            return line;
        }

        private LinearLayout phoneTitle() {
            LinearLayout line = new LinearLayout(MainActivity.this);
            line.setGravity(Gravity.CENTER_VERTICAL);
            line.setPadding(0, dp(16), dp(8), 0);
            TextView back = new TextView(MainActivity.this);
            back.setText("\u2039");
            back.setTextSize(34);
            back.setTextColor(0xFF8AB4F8);
            back.setPadding(dp(8), 0, dp(12), dp(4));
            back.setContentDescription(getString(R.string.back));
            back.setOnClickListener(v -> onBackPressed());
            line.addView(back);
            TextView title = new TextView(MainActivity.this);
            title.setTextSize(26);
            title.setTextColor(0xFFFFFFFF);
            line.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            Button button = new Button(MainActivity.this, null, android.R.attr.borderlessButtonStyle);
            button.setAllCaps(false);
            button.setTextColor(0xFF8AB4F8);
            line.addView(button);
            return line;
        }

        private void show(LinearLayout line, Catalog.Phone phone) {
            ((TextView) line.getChildAt(1)).setText(phone.title);
            bindButton((Button) line.getChildAt(2), phone);
        }

        /** One phone in the list: its first picture, the name, how many, download or remove. */
        private LinearLayout card() {
            LinearLayout card = new LinearLayout(MainActivity.this);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setPadding(dp(6), dp(6), dp(8), dp(6));
            TypedValue ripple = new TypedValue();
            getTheme().resolveAttribute(android.R.attr.selectableItemBackground, ripple, true);
            card.setBackgroundResource(ripple.resourceId);
            card.setFocusable(true);
            ImageView picture = new SquareImage();
            picture.setScaleType(ImageView.ScaleType.CENTER_CROP);
            picture.setBackgroundColor(0xFF202020);
            LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(dp(88), dp(88));
            size.setMargins(0, 0, dp(16), 0);
            card.addView(picture, size);
            LinearLayout texts = new LinearLayout(MainActivity.this);
            texts.setOrientation(LinearLayout.VERTICAL);
            TextView title = new TextView(MainActivity.this);
            title.setTextSize(22);
            title.setTextColor(0xFFFFFFFF);
            texts.addView(title);
            TextView count = new TextView(MainActivity.this);
            count.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            count.setTextColor(0xFF9AA0A6);
            texts.addView(count);
            card.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            Button button = new Button(MainActivity.this, null, android.R.attr.borderlessButtonStyle);
            button.setAllCaps(false);
            button.setTextColor(0xFF8AB4F8);
            card.addView(button);
            return card;
        }

        private void showCard(LinearLayout card, Catalog.Phone phone) {
            ImageView picture = (ImageView) card.getChildAt(0);
            picture.setAlpha(Packs.ready(MainActivity.this, phone.id) ? 1 : 0.5f);
            load(picture, phone.sections[0].names[0]);
            LinearLayout texts = (LinearLayout) card.getChildAt(1);
            ((TextView) texts.getChildAt(0)).setText(phone.title);
            int n = 0;
            for (Catalog.Section section : phone.sections) n += section.names.length;
            ((TextView) texts.getChildAt(1)).setText(getString(R.string.phone_count, n));
            card.setContentDescription(phone.title);
            card.setOnClickListener(v -> showPhone(phone));
            bindButton((Button) card.getChildAt(2), phone);
        }

        private void bindButton(Button button, Catalog.Phone phone) {
            MainActivity activity = MainActivity.this;
            button.setVisibility(Packs.bundled(activity, phone.id) ? View.GONE : View.VISIBLE);
            button.setEnabled(!installing.contains(phone.id));
            if (Packs.ready(activity, phone.id)) {
                button.setText(R.string.remove);
                button.setOnClickListener(v -> askRemove(phone));
            } else if (Packs.downloading(activity, phone.id)) {
                int progress = Math.max(0, Packs.progress(activity, phone.id));
                button.setText(getString(R.string.downloading, progress));
                button.setOnClickListener(v -> {
                    Packs.cancel(activity, phone.id);
                    watchDownloads();
                });
            } else {
                button.setText(getString(R.string.download_size,
                        Formatter.formatShortFileSize(activity, Packs.get(activity, phone.id).size)));
                button.setOnClickListener(v -> {
                    Packs.download(activity, phone.id);
                    watchDownloads();
                });
            }
        }

        private TextView header() {
            TextView text = new TextView(MainActivity.this);
            text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            text.setTextColor(0xFFFFFFFF);
            text.setPadding(dp(8), dp(16), dp(8), dp(4));
            return text;
        }

        private LinearLayout line() {
            LinearLayout line = new LinearLayout(MainActivity.this);
            for (int c = 0; c < columns; c++) {
                ImageView cell = new SquareImage();
                cell.setScaleType(ImageView.ScaleType.CENTER_CROP);
                cell.setBackgroundColor(0xFF202020);
                cell.setFocusable(true);
                LinearLayout.LayoutParams size =
                        new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
                size.setMargins(dp(6), dp(6), dp(6), dp(6));
                line.addView(cell, size);
            }
            return line;
        }
    }

    /** A phone in the first list, apart from the title above its pictures. */
    private static final class Card {
        final Catalog.Phone phone;

        Card(Catalog.Phone phone) {
            this.phone = phone;
        }
    }

    private final class SquareImage extends ImageView {
        SquareImage() {
            super(MainActivity.this);
            setClipToOutline(true);
            setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View v, Outline outline) {
                    outline.setRoundRect(0, 0, v.getWidth(), v.getHeight(), dp(16));
                }
            });
            TypedValue ripple = new TypedValue();
            getTheme().resolveAttribute(android.R.attr.selectableItemBackground, ripple, true);
            setForeground(MainActivity.this.getDrawable(ripple.resourceId));
        }

        @Override
        protected void onMeasure(int width, int height) {
            super.onMeasure(width, width);
        }
    }
}
