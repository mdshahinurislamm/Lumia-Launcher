package com.example.lumialauncher;

import android.graphics.drawable.Drawable;

public class TileItem {
    private String label;
    private String packageName;
    private Drawable icon;
    private int spanSize; // 1 = normal, 2 = double width

    public TileItem(String label, String packageName, Drawable icon) {
        this(label, packageName, icon, 1);
    }

    public TileItem(String label, String packageName, Drawable icon, int spanSize) {
        this.label = label;
        this.packageName = packageName;
        this.icon = icon;
        this.spanSize = spanSize;
    }

    public String getLabel() { return label; }
    public String getPackageName() { return packageName; }
    public Drawable getIcon() { return icon; }
    public int getSpanSize() { return spanSize; }
}
