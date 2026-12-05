package app.chatgpt.flow;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;

/** Public, read-only visual preferences; no permissions or message data. */
public final class SettingsProvider extends ContentProvider {
    public static final Uri URI = Uri.parse("content://" + BuildInfo.PACKAGE + ".settings/config");
    public static final String PREFS = "appearance";
    static BackgroundTheme theme(SharedPreferences prefs) {
        return BackgroundTheme.resolve(prefs.getInt(BackgroundTheme.KEY, BackgroundTheme.CLASSIC.id),
                android.os.Build.VERSION.SDK_INT);
    }
    static int speed(SharedPreferences prefs, BackgroundTheme theme) {
        return Palette.clamp(prefs.getInt(theme.speedKey, BackgroundTheme.DEFAULT_SPEED), 1, 100);
    }
    static int strength(SharedPreferences prefs, BackgroundTheme theme) {
        return Palette.clamp(prefs.getInt(theme.strengthKey, theme.defaultStrength), 0, 100);
    }
    static AppearanceSettings snapshot(SharedPreferences p) {
        BackgroundTheme theme = theme(p);
        return new AppearanceSettings(new int[]{p.getBoolean("enabled", true) ? 1 : 0,
                speed(p, theme),
                strength(p, theme),
                p.getBoolean("ime_compat", false) ? 1 : 0,
                p.getBoolean("glass_enabled", true) ? 1 : 0,
                p.getInt("glass_blur", 22),
                p.getInt("glass_tint", 38),
                p.getBoolean("footer_frosted", true) ? 1 : 0,
                theme.id}, android.os.Build.VERSION.SDK_INT);
    }
    @Override public boolean onCreate() { return true; }
    @Override public Cursor query(Uri uri, String[] projection, String selection, String[] args, String sort) {
        if (!URI.equals(uri)) throw new IllegalArgumentException("Unknown URI");
        int[] values = snapshot(getContext().getSharedPreferences(PREFS, 0)).values();
        MatrixCursor c = new MatrixCursor(AppearanceSettings.COLUMNS);
        MatrixCursor.RowBuilder row = c.newRow();
        for (int value : values) row.add(value);
        c.setNotificationUri(getContext().getContentResolver(), URI);
        return c;
    }
    @Override public String getType(Uri uri) { return "vnd.android.cursor.item/vnd.chatgpt.flow.config"; }
    @Override public Uri insert(Uri u, ContentValues v) { throw new UnsupportedOperationException("Read only"); }
    @Override public int delete(Uri u, String s, String[] a) { throw new UnsupportedOperationException("Read only"); }
    @Override public int update(Uri u, ContentValues v, String s, String[] a) { throw new UnsupportedOperationException("Read only"); }
}
