package org.wiertelusjey.wallpapers;

import android.content.res.AssetFileDescriptor;
import android.media.MediaPlayer;
import android.util.Log;
import android.view.MotionEvent;
import android.view.SurfaceHolder;

import java.io.IOException;

/**
 * The Note 10+ wallpaper, a video as in the original: 15 seconds forward and the
 * same backward. It runs on the lock screen. After unlocking it goes on to the
 * end and rests there, where it looks as at the start.
 */
public abstract class N10Live extends LiveWallpaper {
    private final String color;

    N10Live(String color) {
        this.color = color;
    }

    public static final class Silver extends N10Live { public Silver() { super("silver"); } }
    public static final class Black extends N10Live { public Black() { super("black"); } }

    @Override
    String picture() {
        return "n10_live_" + color;
    }

    @Override
    Scene createScene(SurfaceHolder holder) {
        return new Bubble();
    }

    private final class Bubble implements Scene {
        private MediaPlayer player; // while there is a surface
        private boolean prepared;
        private boolean visible;
        private boolean loop;
        /** Nothing left to play until the lock screen comes back. */
        private boolean rests;
        private int position; // when the surface was lost

        @Override
        public void surface(SurfaceHolder holder) {
            if (player != null) return; // only a new size, the video is cut to fit
            MediaPlayer next = new MediaPlayer();
            player = next;
            try (AssetFileDescriptor video = Packs.video(N10Live.this, "n10_video_" + color)) {
                next.setDataSource(video.getFileDescriptor(), video.getStartOffset(), video.getLength());
                // Not setDisplay: that wants to keep the screen on, which a wallpaper must not.
                next.setSurface(holder.getSurface());
                next.setVolume(0, 0);
                next.setOnPreparedListener(p -> {
                    p.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING);
                    prepared = true;
                    p.seekTo(position); // also shows the picture when nothing plays
                    update();
                });
                next.setOnCompletionListener(p -> rests = true);
                next.setOnErrorListener((p, what, extra) -> {
                    Log.w("N10Live", "video error " + what + " " + extra);
                    surfaceGone();
                    return true;
                });
                next.prepareAsync();
            } catch (IOException | RuntimeException e) {
                Log.w("N10Live", e);
                surfaceGone();
            }
        }

        @Override
        public void surfaceGone() {
            if (player == null) return;
            if (prepared) position = rests ? 0 : player.getCurrentPosition();
            prepared = false;
            player.release();
            player = null;
        }

        private void update() {
            if (!prepared) return;
            player.setLooping(loop);
            boolean play = visible && !rests;
            if (play && !player.isPlaying()) player.start();
            else if (!play && player.isPlaying()) player.pause();
        }

        @Override
        public void visible(boolean visible) {
            this.visible = visible;
            update();
        }

        @Override
        public void black() {
            loop = false;
            if (prepared && player.isPlaying()) player.pause();
        }

        @Override
        public void lock() {
            loop = true;
            rests = false;
            update();
        }

        @Override
        public void home() {
            loop = false;
            update();
        }

        @Override
        public void touch(MotionEvent event) {}

        @Override
        public void destroy() {
            surfaceGone();
        }
    }
}
