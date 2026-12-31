package org.wiertelusjey.wallpapers;

import android.app.Activity;
import android.app.WallpaperManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.IOException;
import java.io.InputStream;

/**
 * Shows the picture as large as it will be. The pictures are square, so on a
 * phone the visible part can be chosen by dragging.
 */
public class PreviewActivity extends Activity {
    static final String NAME = "name";
    private static final String SHIFT = "shift";

    private String name;
    private ImageView picture;
    private LinearLayout buttons;
    private Bitmap bitmap;
    private int size; // of the full picture, 0 until it is loaded; the bitmap may be smaller
    private float shift = 0.5f; // visible part: 0 left or top end, 1 the other end
    private boolean busy;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        name = getIntent().getStringExtra(NAME);
        if (state != null) shift = state.getFloat(SHIFT, shift);

        FrameLayout root = new FrameLayout(this);
        picture = new ImageView(this);
        picture.setScaleType(ImageView.ScaleType.MATRIX);
        picture.setContentDescription(name.replace('_', ' '));
        picture.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> place());
        if (!isTablet()) picture.setOnTouchListener(this::drag);
        root.addView(picture, new FrameLayout.LayoutParams(-1, -1));

        buttons = new LinearLayout(this);
        addButton(R.string.home, WallpaperManager.FLAG_SYSTEM);
        addButton(R.string.lock, WallpaperManager.FLAG_LOCK);
        addButton(R.string.both, WallpaperManager.FLAG_SYSTEM | WallpaperManager.FLAG_LOCK);
        FrameLayout.LayoutParams bottom = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        root.addView(buttons, bottom);
        root.setOnApplyWindowInsetsListener((v, in) -> {
            bottom.bottomMargin = dp(24) + in.getSystemWindowInsetBottom();
            buttons.setLayoutParams(bottom);
            return in;
        });
        root.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        setContentView(root);

        // Something to look at until the large one is ready.
        try (InputStream in = getAssets().open(Catalog.thumb(name))) {
            bitmap = BitmapFactory.decodeStream(in);
            picture.setImageBitmap(bitmap);
        } catch (IOException e) {
            throw new IllegalStateException(name, e); // part of the APK
        }

        int longSide = Math.max(getResources().getDisplayMetrics().heightPixels,
                getResources().getDisplayMetrics().widthPixels);
        new Thread(() -> load(longSide)).start();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putFloat(SHIFT, shift);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private boolean isTablet() {
        return getResources().getConfiguration().smallestScreenWidthDp >= 600;
    }

    private void addButton(int text, int which) {
        TextView button = new TextView(this);
        button.setText(text);
        button.setTextColor(0xFFFFFFFF);
        button.setTextSize(16);
        button.setGravity(Gravity.CENTER);
        button.setMinWidth(dp(88));
        button.setMinHeight(dp(48));
        button.setPadding(dp(16), 0, dp(16), 0);
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(dp(24));
        shape.setColor(0xB0202020);
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(0x40FFFFFF), shape, null));
        button.setFocusable(true);
        button.setOnClickListener(v -> set(which));
        LinearLayout.LayoutParams margin = new LinearLayout.LayoutParams(-2, -2);
        margin.setMargins(dp(6), 0, dp(6), 0);
        buttons.addView(button, margin);
    }

    private void load(int longSide) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        try {
            options.inJustDecodeBounds = true;
            try (InputStream in = getAssets().open(Catalog.full(name))) {
                BitmapFactory.decodeStream(in, null, options);
            }
            int full = options.outWidth;
            options.inJustDecodeBounds = false;
            // Not more pixels than the screen has: a full picture needs 35 MB.
            options.inSampleSize = Math.max(1, full / longSide);
            Bitmap loaded;
            try (InputStream in = getAssets().open(Catalog.full(name))) {
                loaded = BitmapFactory.decodeStream(in, null, options);
            }
            runOnUiThread(() -> {
                size = full;
                bitmap = loaded;
                picture.setImageBitmap(loaded);
                place();
            });
        } catch (IOException e) {
            throw new IllegalStateException(name, e); // part of the APK
        }
    }

    private void place() {
        if (bitmap == null || picture.getWidth() == 0) return;
        int w = picture.getWidth(), h = picture.getHeight();
        float scale = Math.max(w, h) / (float) bitmap.getWidth();
        Matrix matrix = new Matrix();
        matrix.setScale(scale, scale);
        float hidden = Math.abs(h - w) * shift;
        matrix.postTranslate(h > w ? -hidden : 0, h > w ? 0 : -hidden);
        picture.setImageMatrix(matrix);
    }

    private float lastX, lastY;

    private boolean drag(View v, MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_MOVE && !busy) {
            int w = v.getWidth(), h = v.getHeight();
            float moved = h > w ? event.getX() - lastX : event.getY() - lastY;
            if (h != w) shift = Math.max(0, Math.min(1, shift - moved / Math.abs(h - w)));
            place();
        }
        lastX = event.getX();
        lastY = event.getY();
        return true;
    }

    /** The part on the screen, in pixels of the full picture. */
    private Rect visiblePart() {
        // A tablet is turned around often: give it the whole square, and the
        // system cuts out the middle for either direction.
        if (isTablet()) return null;
        int w = picture.getWidth(), h = picture.getHeight();
        int cut = Math.round(size * (Math.min(w, h) / (float) Math.max(w, h)));
        int start = Math.round((size - cut) * shift);
        return h > w ? new Rect(start, 0, start + cut, size) : new Rect(0, start, size, start + cut);
    }

    private void set(int which) {
        if (busy || size == 0) return;
        WallpaperManager manager = WallpaperManager.getInstance(this);
        if (!manager.isWallpaperSupported() || !manager.isSetWallpaperAllowed()) {
            toast(getString(R.string.blocked));
            return;
        }
        busy = true;
        buttons.setAlpha(0.4f);
        toast(getString(R.string.setting));
        Rect part = visiblePart();
        // Takes a second or two for the large ones.
        new Thread(() -> {
            String message;
            try (InputStream in = getAssets().open(Catalog.full(name))) {
                manager.setStream(in, part, true, which);
                message = getString(R.string.done);
            } catch (IOException | RuntimeException e) {
                message = getString(R.string.failed, e.getMessage());
            }
            String result = message;
            runOnUiThread(() -> {
                busy = false;
                buttons.setAlpha(1);
                toast(result);
            });
        }).start();
    }

    private Toast shown;

    private void toast(String text) {
        if (shown != null) shown.cancel();
        shown = Toast.makeText(getApplicationContext(), text, Toast.LENGTH_SHORT);
        shown.show();
    }
}
