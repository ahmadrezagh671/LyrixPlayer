package com.ahmadrezagh671.lyrixplayer.utilities;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.widget.TextView;

import java.util.function.BooleanSupplier;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;

import com.ahmadrezagh671.lyrixplayer.R;

/**
 * Landscape player layout.
 * <ul>
 *   <li>Lyrics closed: artwork on the left, title and controls on the right.</li>
 *   <li>Lyrics open: lyrics fill the screen and the controls become a small floating bar.
 *       The bar fades out after {@link #IDLE_HIDE_MS} without a touch, if {@code canHide} allows it.</li>
 * </ul>
 */
public final class LandscapePlayerLayout {

    private static final long IDLE_HIDE_MS = 10_000;
    private static final long FADE_OUT_MS = 300;
    private static final long FADE_IN_MS = 150;

    private final ConstraintLayout root;
    private final ConstraintLayout bar;
    private final View topBar;
    private final View helper;
    private final TextView songTitle;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private BooleanSupplier canHide;
    private final Runnable hideControls = () -> {
        if (canHide.getAsBoolean()) {
            setControlsShown(false, true);
        } else {
            restartIdleTimer();
        }
    };

    private final ConstraintSet rootClosed = new ConstraintSet();
    private final ConstraintSet rootOpen = new ConstraintSet();
    private final ConstraintSet barClosed = new ConstraintSet();
    private final ConstraintSet barOpen = new ConstraintSet();

    private boolean lyricsOpen;
    private boolean controlsShown = true;
    private boolean fingerDown;

    /**
     * Call while the lyrics are closed, right after the layout was inflated.
     *
     * @param canHide asked when the idle time is over: false keeps the controls on screen
     *                (music paused, a line is looping, ...) and the timer starts over
     */
    public LandscapePlayerLayout(Activity activity, BooleanSupplier canHide) {
        this.canHide = canHide;
        root = activity.findViewById(R.id.layoutPlayerRoot);
        bar = activity.findViewById(R.id.layoutBottom);
        topBar = activity.findViewById(R.id.layoutTopBar);
        helper = activity.findViewById(R.id.lyricHelper);
        songTitle = activity.findViewById(R.id.tvTopSong);

        rootClosed.clone(root);
        rootOpen.clone(activity, R.layout.constraints_player_lyrics);
        barClosed.clone(bar);
        barOpen.clone(activity, R.layout.constraints_player_bar_lyrics);

        rootClosed.setVisibilityMode(R.id.ivArtwork, ConstraintSet.VISIBILITY_MODE_IGNORE);
        rootClosed.setVisibilityMode(R.id.layoutLyrics, ConstraintSet.VISIBILITY_MODE_IGNORE);
        barClosed.setVisibilityMode(R.id.lyricHelper, ConstraintSet.VISIBILITY_MODE_IGNORE);
        barOpen.setVisibilityMode(R.id.lyricHelper, ConstraintSet.VISIBILITY_MODE_IGNORE);
    }

    /** The song name shown in the top bar while the lyrics are open (the title is hidden then). */
    public void setSongTitle(CharSequence title) {
        songTitle.setText(title);
    }

    public void show(boolean lyricsOpen) {
        this.lyricsOpen = lyricsOpen;
        cancelFades();
        songTitle.setVisibility(lyricsOpen ? View.VISIBLE : View.GONE);
        (lyricsOpen ? rootOpen : rootClosed).applyTo(root);
        (lyricsOpen ? barOpen : barClosed).applyTo(bar);
        bar.setBackgroundResource(lyricsOpen ? R.drawable.bg_player_floating : 0);
        if (!lyricsOpen) {
            // the loop helper belongs to the lyrics; LyricsPanel decides when it shows while they are open
            helper.setVisibility(View.GONE);
        }
        controlsShown = true;
        restartIdleTimer();
    }

    /**
     * Feed every touch of the screen in here. The touch itself is never held back: a drag on the
     * hidden controls scrolls the lyrics as usual, and the controls come back right after it.
     */
    public void onTouch(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                fingerDown = true;
                handler.removeCallbacks(hideControls);
                if (lyricsOpen && !controlsShown) {
                    // after this touch was dispatched, so it can't press a button that just reappeared
                    handler.post(() -> setControlsShown(true, true));
                }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                fingerDown = false;
                restartIdleTimer();
                break;
            default:
                break;
        }
    }

    /** Show the controls and start the idle time over (music paused, resumed or changed). */
    public void wake() {
        setControlsShown(true, true);
        restartIdleTimer();
    }

    /** The screen left the foreground: no timer, and the controls are back when it returns. */
    public void pauseAutoHide() {
        handler.removeCallbacks(hideControls);
    }

    public void resumeAutoHide() {
        setControlsShown(true, false);
        restartIdleTimer();
    }

    private void restartIdleTimer() {
        handler.removeCallbacks(hideControls);
        if (lyricsOpen && !fingerDown) {
            handler.postDelayed(hideControls, IDLE_HIDE_MS);
        }
    }

    private void setControlsShown(boolean shown, boolean animate) {
        controlsShown = shown;
        for (View view : new View[]{topBar, bar}) {
            view.animate().cancel();
            if (shown) {
                view.setVisibility(View.VISIBLE);
                if (animate) {
                    view.animate().alpha(1f).setDuration(FADE_IN_MS);
                } else {
                    view.setAlpha(1f);
                }
            } else {
                // INVISIBLE, not just transparent: hidden buttons must not catch touches
                view.animate().alpha(0f).setDuration(FADE_OUT_MS)
                        .withEndAction(() -> view.setVisibility(View.INVISIBLE));
            }
        }
    }

    private void cancelFades() {
        topBar.animate().cancel();
        bar.animate().cancel();
    }
}
