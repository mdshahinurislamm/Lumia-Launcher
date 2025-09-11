package com.example.lumialauncher;

import android.app.WallpaperManager;
import android.content.ClipData;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.util.TypedValue;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity implements TileAdapter.Callbacks {

    private RecyclerView recyclerView;
    private TileAdapter adapter;
    private List<TileItem> tileList = new ArrayList<>();
    private SharedPreferences prefs;
    private final int SPAN_COUNT = 4; // grid columns (smaller tile = span 1, big = span 2)
    private int spacingPx;

    // For picking images (SAF)
    private String currentPickPackage = null;
    private final ActivityResultContracts.StartActivityForResult pickImageContract =
            new ActivityResultContracts.StartActivityForResult();

    private final androidx.activity.result.ActivityResultLauncher<Intent> pickImageLauncher =
            registerForActivityResult(pickImageContract, result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null && currentPickPackage != null) {
                        // persist permission
                        final int takeFlags = result.getData().getFlags() &
                                (Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                        getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);

                        prefs.edit().putString("icon_uri_" + currentPickPackage, uri.toString()).apply();
                        // update in-memory tile
                        for (TileItem t : tileList) {
                            if (t.getPackageName().equals(currentPickPackage)) {
                                t.setCustomIconUri(uri.toString());
                                break;
                            }
                        }
                        adapter.notifyDataSetChanged();
                        currentPickPackage = null;
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = getSharedPreferences("tiles_prefs", Context.MODE_PRIVATE);
        spacingPx = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 8, getResources().getDisplayMetrics());

        // wallpaper
        ImageView wallpaperView = findViewById(R.id.wallpaperView);
        try {
            WallpaperManager wm = WallpaperManager.getInstance(this);
            // Use wallpaper drawable (may be large)
            wallpaperView.setImageDrawable(wm.getDrawable());
        } catch (Exception ignored) {}

        recyclerView = findViewById(R.id.recyclerView);

        // Load apps
        tileList = loadInstalledApps();

        // Restore saved colors / spans / icons
        restoreTilePreferences();

        // Sort alphabetically for predictable layout
        Collections.sort(tileList, Comparator.comparing(TileItem::getLabel, String.CASE_INSENSITIVE_ORDER));

        // Grid with spanCount columns
        GridLayoutManager glm = new GridLayoutManager(this, SPAN_COUNT);
        glm.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                TileItem t = tileList.get(position);
                // tile span for width = t.getSpanSize(); ensure not greater than SPAN_COUNT


                // Example: every 5th item is 2x2
                if (tileList.get(position).isBigTile()) {
                    return 2;  // takes 2 columns
                } else {
                    return 1;  // normal size
                }



                return Math.min(t.getSpanSize(), SPAN_COUNT);

            }
        });

        recyclerView.setLayoutManager(glm);
        adapter = new TileAdapter(this, tileList, this);
        adapter.setSpanCount(SPAN_COUNT);
        recyclerView.setAdapter(adapter);

        // spacing & square size calculation
        recyclerView.addItemDecoration(new RecyclerSpacingItemDecoration(spacingPx));
        recyclerView.post(() -> {
            int totalWidth = recyclerView.getWidth();
            int totalSpacing = spacingPx * (SPAN_COUNT + 1);
            int baseTilePx = (totalWidth - totalSpacing) / SPAN_COUNT;
            adapter.setBaseTilePx(baseTilePx);
        });

        // drag & drop reorder
        ItemTouchHelper.Callback callback = new ItemTouchHelper.Callback() {
            @Override
            public int getMovementFlags(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh) {
                int dragFlags = ItemTouchHelper.UP | ItemTouchHelper.DOWN | ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT;
                return makeMovementFlags(dragFlags, 0);
            }

            @Override
            public boolean onMove(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder v1, @NonNull RecyclerView.ViewHolder v2) {
                int from = v1.getAdapterPosition();
                int to = v2.getAdapterPosition();
                if (from < 0 || to < 0) return false;
                Collections.swap(tileList, from, to);
                adapter.notifyItemMoved(from, to);
                // You might want to persist order here
                persistOrder();
                return true;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                // no swipe actions
            }
        };
        new ItemTouchHelper(callback).attachToRecyclerView(recyclerView);
    }

    // Load all launchable apps
    private List<TileItem> loadInstalledApps() {
        List<TileItem> list = new ArrayList<>();
        final Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
        mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> infos = getPackageManager().queryIntentActivities(mainIntent, 0);

        for (ResolveInfo info : infos) {
            String label = info.loadLabel(getPackageManager()).toString();
            String pkg = info.activityInfo.packageName;
            TileItem t = new TileItem(label, pkg);

            // heuristic: make obvious big tiles (you can customize based on known packages)
            if (pkg.toLowerCase().contains("camera") || pkg.toLowerCase().contains("gallery") ||
                    pkg.toLowerCase().contains("photos") || pkg.toLowerCase().contains("com.google.android.apps.photos")) {
                t.setSpanSize(2); // photo-style larger
            } else {
                t.setSpanSize(1);
            }
            list.add(t);
        }
        return list;
    }

    // Restore persisted settings (color, span, custom icon)
    private void restoreTilePreferences() {
        for (TileItem t : tileList) {
            String keyColor = "color_" + t.getPackageName();
            int color = prefs.getInt(keyColor, -1);
            if (color != -1) t.setBackgroundColor(color);

            String keySpan = "span_" + t.getPackageName();
            int span = prefs.getInt(keySpan, t.getSpanSize());
            t.setSpanSize(span);

            String keyIcon = "icon_uri_" + t.getPackageName();
            String uri = prefs.getString(keyIcon, null);
            if (uri != null) t.setCustomIconUri(uri);

            boolean photo = prefs.getBoolean("photo_" + t.getPackageName(), false);
            t.setPhotoTile(photo);
        }
    }

    private void persistTile(TileItem t) {
        SharedPreferences.Editor e = prefs.edit();
        e.putInt("color_" + t.getPackageName(), t.getBackgroundColor());
        e.putInt("span_" + t.getPackageName(), t.getSpanSize());
        if (t.getCustomIconUri() != null) e.putString("icon_uri_" + t.getPackageName(), t.getCustomIconUri());
        e.putBoolean("photo_" + t.getPackageName(), t.isPhotoTile());
        e.apply();
    }

    private void persistOrder() {
        // simple order persistence: save list of package names in order
        StringBuilder sb = new StringBuilder();
        for (TileItem t : tileList) {
            sb.append(t.getPackageName()).append(";");
        }
        prefs.edit().putString("order", sb.toString()).apply();
    }

    @Override
    public void onTileClick(TileItem item) {
        // launch app
        Intent launch = getPackageManager().getLaunchIntentForPackage(item.getPackageName());
        if (launch != null) startActivity(launch);
        else Toast.makeText(this, "Cannot launch " + item.getLabel(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onTileLongClick(TileItem item, View anchor) {
        // show customization dialog
        showTileOptions(item);
    }

    private void showTileOptions(TileItem item) {
        String[] options = new String[]{"Toggle size (1×1 / 2×2)", "Change color", "Pick image for tile", "Make/Unset Photo Tile"};
        new AlertDialog.Builder(this)
                .setTitle(item.getLabel())
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            int newSpan = item.getSpanSize() == 1 ? 2 : 1;
                            item.setSpanSize(newSpan);
                            persistTile(item);
                            recyclerView.getLayoutManager().requestLayout();
                            adapter.notifyDataSetChanged();
                            break;
                        case 1:
                            showColorPicker(item);
                            break;
                        case 2:
                            // pick image via SAF
                            currentPickPackage = item.getPackageName();
                            Intent choose = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                            choose.addCategory(Intent.CATEGORY_OPENABLE);
                            choose.setType("image/*");
                            choose.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, false);
                            // launch
                            pickImageLauncher.launch(choose);
                            break;
                        case 3:
                            boolean p = !item.isPhotoTile();
                            item.setPhotoTile(p);
                            persistTile(item);
                            adapter.notifyDataSetChanged();
                            break;
                    }
                }).show();
    }

    private void showColorPicker(TileItem item) {
        // simple hard-coded palette
        int[] colors = new int[]{
                0xFF2D89EF, // blue
                0xFF00ABA9, // teal
                0xFFE51400, // red
                0xFF339933, // green
                0xFF9F00A7  // purple
        };
        String[] names = new String[]{"Blue", "Teal", "Red", "Green", "Purple"};
        new AlertDialog.Builder(this).setTitle("Choose color")
                .setItems(names, (d, which) -> {
                    item.setBackgroundColor(colors[which]);
                    persistTile(item);
                    adapter.notifyDataSetChanged();
                }).show();
    }
}
