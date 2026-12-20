package com.ahmadrezagh671.lyrixplayer.utilities;

import android.app.Activity;

import android.view.View;
import android.widget.TextView;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;

import com.ahmadrezagh671.lyrixplayer.R;

/**
 * Landscape player. Switches between
 * <ul>
 *   <li>lyrics closed: artwork on the left half, title and controls on the right half</li>
 *   <li>lyrics open: lyrics on the whole screen, controls shrink to a small floating bar</li>
 * </ul>
 * "Closed" is whatever layout-land/activity_player.xml describes; "open" comes from the two
 * constraints_player_* layouts. Visibility of views that PlayerActivity and LyricsPanel manage
 * themselves is never touched here.
 */
public final class LandscapePlayerLayout {

    private final ConstraintLayout root;
    private final ConstraintLayout bar;
    private final TextView songTitle;

    private final ConstraintSet rootClosed = new ConstraintSet();
    private final ConstraintSet rootOpen = new ConstraintSet();
    private final ConstraintSet barClosed = new ConstraintSet();
    private final ConstraintSet barOpen = new ConstraintSet();

    /** Call while the lyrics are closed, right after the layout was inflated. */
    public LandscapePlayerLayout(Activity activity) {
        root = activity.findViewById(R.id.layoutPlayerRoot);
        bar = activity.findViewById(R.id.layoutBottom);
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
        songTitle.setVisibility(lyricsOpen ? View.VISIBLE : View.GONE);
        (lyricsOpen ? rootOpen : rootClosed).applyTo(root);
        (lyricsOpen ? barOpen : barClosed).applyTo(bar);
        bar.setBackgroundResource(lyricsOpen ? R.drawable.bg_player_floating : 0);
    }
}
