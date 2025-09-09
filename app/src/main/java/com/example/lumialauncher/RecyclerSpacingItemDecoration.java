package com.example.lumialauncher;

import android.graphics.Rect;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

public class RecyclerSpacingItemDecoration extends RecyclerView.ItemDecoration {
    private final int spacing;

    public RecyclerSpacingItemDecoration(int spacingPx) {
        this.spacing = spacingPx;
    }

    @Override
    public void getItemOffsets(Rect outRect, View view, RecyclerView parent,
                               RecyclerView.State state) {
        outRect.set(spacing, spacing, spacing, spacing);
    }
}
