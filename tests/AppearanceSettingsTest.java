package app.chatgpt.flow;

import java.util.Arrays;

class AppearanceSettingsTest {
    public static void main(String[] args) {
        int[] selected = {1, 39, 82, 1, 0, 17, 42, 0, BackgroundTheme.MIUIX.id};
        AppearanceSettings saved = new AppearanceSettings(selected, 37);

        // A fresh ChatGPT process can restore all settings from the framework's single value.
        AppearanceSettings restored = AppearanceSettings.decode(saved.encode(), 37);
        if (restored == null || restored.theme != BackgroundTheme.MIUIX
                || !Arrays.equals(selected, restored.values())) {
            throw new AssertionError("Cold start lost the saved Miuix theme or visual settings");
        }
        if (AppearanceSettings.decode(saved.encode(), 32).theme != BackgroundTheme.CLASSIC
                || AppearanceSettings.decode(null, 37) != null
                || AppearanceSettings.decode("1,39,82", 37) != null
                || AppearanceSettings.decode("1,39,82,1,0,17,42,0,broken", 37) != null) {
            throw new AssertionError("Older Android or an unavailable remote snapshot must fall back cleanly");
        }

        AppearanceSettings legacy = AppearanceSettings.fromColumns(key -> {
            if (key.equals("speed")) return 75;
            if (key.equals("strength")) return 20;
            return Integer.MIN_VALUE;
        }, 37);
        if (legacy.theme != BackgroundTheme.CLASSIC || legacy.speed != 75 || legacy.strength != 20
                || !legacy.glassEnabled || !legacy.footerFrosted) {
            throw new AssertionError("Older providers must retain their available preferences and defaults");
        }
        System.out.println("PASS: cold-start Miuix settings snapshot and legacy provider fallback");
    }
}
