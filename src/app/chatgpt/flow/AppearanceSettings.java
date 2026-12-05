package app.chatgpt.flow;

import java.util.function.ToIntFunction;

/** One visual configuration, shared by the provider and LSPosed remote preferences. */
final class AppearanceSettings {
    static final String REMOTE_KEY = "config_v1";
    static final String[] COLUMNS = {"enabled", "speed", "strength", "ime_compat",
            "glass_enabled", "glass_blur", "glass_tint", "footer_frosted", BackgroundTheme.KEY};
    static final AppearanceSettings DEFAULTS = new AppearanceSettings(
            new int[]{1, BackgroundTheme.DEFAULT_SPEED, BackgroundTheme.CLASSIC.defaultStrength,
                    0, 1, 22, 38, 1, BackgroundTheme.CLASSIC.id}, 32);

    final boolean enabled, imeCompat, glassEnabled, footerFrosted;
    final int speed, strength, blur, tint;
    final BackgroundTheme theme;

    AppearanceSettings(int[] values, int sdkInt) {
        enabled = values[0] != 0;
        speed = Palette.clamp(values[1], 1, 100);
        strength = Palette.clamp(values[2], 0, 100);
        imeCompat = values[3] != 0;
        glassEnabled = values[4] != 0;
        blur = Palette.clamp(values[5], 0, 60);
        tint = Palette.clamp(values[6], 0, 100);
        footerFrosted = values[7] != 0;
        theme = BackgroundTheme.resolve(values[8], sdkInt);
    }

    static AppearanceSettings fromColumns(ToIntFunction<String> column, int sdkInt) {
        int[] values = DEFAULTS.values();
        for (int i = 0; i < values.length; i++) {
            int value = column.applyAsInt(COLUMNS[i]);
            if (value != Integer.MIN_VALUE) values[i] = value;
        }
        return new AppearanceSettings(values, sdkInt);
    }

    int[] values() {
        return new int[]{enabled ? 1 : 0, speed, strength, imeCompat ? 1 : 0,
                glassEnabled ? 1 : 0, blur, tint, footerFrosted ? 1 : 0, theme.id};
    }

    String encode() {
        StringBuilder result = new StringBuilder();
        for (int value : values()) {
            if (result.length() > 0) result.append(',');
            result.append(value);
        }
        return result.toString();
    }

    static AppearanceSettings decode(String saved, int sdkInt) {
        if (saved == null) return null;
        String[] parts = saved.split(",", -1);
        if (parts.length != COLUMNS.length) return null;
        int[] values = new int[parts.length];
        try {
            for (int i = 0; i < values.length; i++) values[i] = Integer.parseInt(parts[i]);
        } catch (NumberFormatException malformed) {
            return null;
        }
        return new AppearanceSettings(values, sdkInt);
    }
}
