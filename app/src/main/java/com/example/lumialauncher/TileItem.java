package com.example.lumialauncher;

public class TileItem {
    private final String label;
    private final String packageName;
    private int spanSize;       // 1 = small (1x1), 2 = large (2x2)
    private int backgroundColor; // ARGB color (persisted)
    private String customIconUri; // optional SAF uri string for custom icon
    private boolean isPhotoTile;  // if true, show bg image

    public TileItem(String label, String packageName) {
        this.label = label;
        this.packageName = packageName;
        this.spanSize = 1;
        this.backgroundColor = 0xFF2D89EF; // default blue
        this.customIconUri = null;
        this.isPhotoTile = false;
    }

    // getters / setters
    public String getLabel() { return label; }
    public String getPackageName() { return packageName; }
    public int getSpanSize() { return spanSize; }
    public void setSpanSize(int s) { this.spanSize = s; }
    public int getBackgroundColor() { return backgroundColor; }
    public void setBackgroundColor(int backgroundColor) { this.backgroundColor = backgroundColor; }
    public String getCustomIconUri() { return customIconUri; }
    public void setCustomIconUri(String customIconUri) { this.customIconUri = customIconUri; }
    public boolean isPhotoTile() { return isPhotoTile; }
    public void setPhotoTile(boolean photoTile) { isPhotoTile = photoTile; }
}
