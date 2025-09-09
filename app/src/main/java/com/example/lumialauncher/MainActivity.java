package com.example.lumialauncher;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements TileAdapter.OnTileClickListener {

    private RecyclerView recyclerView;
    private TileAdapter adapter;
    private List<TileItem> tileList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);

        // Grid with 2 columns (supporting 2×2 big tiles later)
        GridLayoutManager glm = new GridLayoutManager(this, 2);
        glm.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return tileList.get(position).getSpanSize(); // 1 or 2
            }
        });
        recyclerView.setLayoutManager(glm);

        // Load apps
        tileList = loadInstalledApps();
        adapter = new TileAdapter(this, tileList, this);
        recyclerView.setAdapter(adapter);
    }

    // ✅ Replace your old method with this one
    private List<TileItem> loadInstalledApps() {
        List<TileItem> tiles = new ArrayList<>();
        PackageManager pm = getPackageManager();

        Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
        mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);

        // Needs <queries> in AndroidManifest.xml (added earlier)
        List<ResolveInfo> resolveInfos = pm.queryIntentActivities(mainIntent, 0);

        for (ResolveInfo info : resolveInfos) {
            String label = info.loadLabel(pm).toString();
            String pkg = info.activityInfo.packageName;

            // Default span = 1, make Phone/Camera bigger
            int span = (pkg.contains("dialer") || pkg.contains("camera")) ? 2 : 1;

            tiles.add(new TileItem(label, pkg, info.loadIcon(pm), span));
        }

        // Sort alphabetically
        tiles.sort((a, b) -> a.getLabel().compareToIgnoreCase(b.getLabel()));

        return tiles;
    }

    @Override
    public void onTileClick(TileItem item) {
        Intent launchIntent = getPackageManager().getLaunchIntentForPackage(item.getPackageName());
        if (launchIntent != null) {
            startActivity(launchIntent);
        } else {
            Toast.makeText(this, "Cannot launch " + item.getLabel(), Toast.LENGTH_SHORT).show();
        }
    }
}
