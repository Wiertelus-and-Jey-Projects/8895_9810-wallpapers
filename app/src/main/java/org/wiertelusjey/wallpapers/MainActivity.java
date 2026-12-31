package org.wiertelusjey.wallpapers;

import android.app.Activity;
import android.app.WallpaperManager;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Outline;
import android.os.Bundle;
import android.util.LruCache;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** The grid. It has as many columns as fit, from a small phone to a tablet. */
public class MainActivity extends Activity {
    private static final int CELL_DP = 170;
    private static final int MAX_COLUMNS = 6; // no section has more pictures

    private final ExecutorService loader = Executors.newFixedThreadPool(2);
    private final LruCache<String, Bitmap> thumbs = new LruCache<>(48);
    /** A String is a header, a String[] is one row of pictures. */
    private final List<Object> rows = new ArrayList<>();
    private int columns;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        columns = Math.max(2, Math.min(MAX_COLUMNS, getResources().getConfiguration().screenWidthDp / CELL_DP));
        for (Catalog.Section section : Catalog.SECTIONS) {
            rows.add(section.title);
            for (int i = 0; i < section.names.length; i += columns) {
                String[] row = new String[Math.min(columns, section.names.length - i)];
                System.arraycopy(section.names, i, row, 0, row.length);
                rows.add(row);
            }
        }
        ListView list = new ListView(this);
        list.setId(android.R.id.list); // keeps the scroll position on rotation
        list.setDivider(null);
        list.setSelector(android.R.color.transparent);
        list.setItemsCanFocus(true);
        list.setClipToPadding(false);
        list.setAdapter(new Rows());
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

    @Override
    protected void onDestroy() {
        loader.shutdownNow();
        super.onDestroy();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void open(String name) {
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
        @Override public int getViewTypeCount() { return 2; }
        @Override public int getItemViewType(int i) { return rows.get(i) instanceof String ? 0 : 1; }
        @Override public boolean areAllItemsEnabled() { return false; }
        @Override public boolean isEnabled(int i) { return false; }

        @Override
        public View getView(int i, View old, ViewGroup parent) {
            Object row = rows.get(i);
            if (row instanceof String) {
                TextView header = old != null ? (TextView) old : header();
                header.setText((String) row);
                return header;
            }
            LinearLayout line = old != null ? (LinearLayout) old : line();
            String[] names = (String[]) row;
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
                load(cell, name);
            }
            return line;
        }

        private TextView header() {
            TextView text = new TextView(MainActivity.this);
            text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
            text.setTextColor(0xFFFFFFFF);
            text.setPadding(dp(8), dp(24), dp(8), dp(8));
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
