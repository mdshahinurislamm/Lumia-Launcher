package com.example.lumialauncher;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TileAdapter extends RecyclerView.Adapter<TileAdapter.TileVH> {

    public interface Callbacks {
        void onTileClick(TileItem item);
        void onTileLongClick(TileItem item, View anchor);
    }

    private final Context ctx;
    private final List<TileItem> items;
    private final Callbacks callbacks;
    private int baseTilePx = 0; // width of one column
    private int spanCount = 4;  // must match GridLayoutManager in Activity

    public TileAdapter(Context ctx, List<TileItem> items, Callbacks callbacks) {
        this.ctx = ctx;
        this.items = items;
        this.callbacks = callbacks;
    }

    public void setBaseTilePx(int px) {
        this.baseTilePx = px;
        notifyDataSetChanged();
    }

    public void setSpanCount(int spanCount) {
        this.spanCount = spanCount;
    }

    @NonNull
    @Override
    public TileVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.tile_item, parent, false);
        return new TileVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull TileVH holder, int position) {
        TileItem t = items.get(position);

        // dynamic height: make square * spanSize (height = baseTilePx * span)
        if (baseTilePx > 0) {
            ViewGroup.LayoutParams lp = holder.itemView.getLayoutParams();
            if (lp != null) {
                int h = baseTilePx * t.getSpanSize();
                lp.height = h;
                holder.itemView.setLayoutParams(lp);
            }
        }

        // if photo tile -> show bgImage using customIconUri (or placeholder)
        if (t.isPhotoTile() && t.getCustomIconUri() != null) {
            holder.bgImage.setVisibility(View.VISIBLE);
            holder.icon.setVisibility(View.GONE);
            holder.bgImage.setImageURI(Uri.parse(t.getCustomIconUri()));
        } else {
            holder.bgImage.setVisibility(View.GONE);
            holder.icon.setVisibility(View.VISIBLE);

            // custom icon?
            if (t.getCustomIconUri() != null) {
                holder.icon.setImageURI(Uri.parse(t.getCustomIconUri()));
            } else {
                // load system app icon if possible
                try {
                    Drawable icon = ctx.getPackageManager().getApplicationIcon(t.getPackageName());
                    holder.icon.setImageDrawable(icon);
                } catch (PackageManager.NameNotFoundException e) {
                    holder.icon.setImageResource(android.R.drawable.sym_def_app_icon);
                }
            }
        }

        // background color (use semi-transparent overlay)
        CardView card = holder.cardRoot;
        int bg = t.getBackgroundColor();
        card.setCardBackgroundColor(bg);

        // label
        holder.label.setText(t.getLabel());

        holder.itemView.setOnClickListener(v -> {
            if (callbacks != null) callbacks.onTileClick(t);
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (callbacks != null) callbacks.onTileLongClick(t, v);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class TileVH extends RecyclerView.ViewHolder {
        final CardView cardRoot;
        final ImageView icon;
        final TextView label;
        final ImageView bgImage;
        TileVH(@NonNull View itemView) {
            super(itemView);
            cardRoot = itemView.findViewById(R.id.cardRoot);
            icon = itemView.findViewById(R.id.icon);
            label = itemView.findViewById(R.id.label);
            bgImage = itemView.findViewById(R.id.bgImage);
        }
    }
}
