package com.example.lumialauncher;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TileAdapter extends RecyclerView.Adapter<TileAdapter.TileViewHolder> {

    public interface OnTileClickListener {
        void onTileClick(TileItem item);
    }

    private Context context;
    private List<TileItem> tileList;
    private OnTileClickListener listener;

    public TileAdapter(Context context, List<TileItem> tileList, OnTileClickListener listener) {
        this.context = context;
        this.tileList = tileList;
        this.listener = listener;
    }
    @Override
    public int getItemViewType(int position) {
        return tileList.get(position).getSpanSize(); // 1 or 2
    }

    @NonNull
    @Override
    public TileViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = (viewType == 2) ? R.layout.tile_item_large : R.layout.tile_item;
        View view = LayoutInflater.from(context).inflate(layout, parent, false);
        return new TileViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TileViewHolder holder, int position) {
        TileItem item = tileList.get(position);
        holder.icon.setImageDrawable(item.getIcon());
        holder.label.setText(item.getLabel());
        holder.itemView.setOnClickListener(v -> listener.onTileClick(item));
    }

    @Override
    public int getItemCount() {
        return tileList.size();
    }

    public static class TileViewHolder extends RecyclerView.ViewHolder {
        ImageView icon;
        TextView label;

        public TileViewHolder(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.tileIcon);
            label = itemView.findViewById(R.id.tileLabel);
        }
    }
}
