package app.chatgpt.flow;

/** Stable preference encoding shared by the settings app and the ChatGPT process. */
public enum BackgroundTheme {
    CLASSIC(0, "经典流光", "speed", "strength", 70),
    MIUIX(1, "Miuix 原版", "miuix_speed", "miuix_strength", 100);

    public static final String KEY = "background_theme";
    public static final int DEFAULT_SPEED = 55;
    public final int id;
    public final String title;
    final String speedKey, strengthKey;
    final int defaultStrength;

    BackgroundTheme(int id, String title, String speedKey, String strengthKey, int defaultStrength) {
        this.id = id;
        this.title = title;
        this.speedKey = speedKey;
        this.strengthKey = strengthKey;
        this.defaultStrength = defaultStrength;
    }

    public static BackgroundTheme resolve(int id, int sdkInt) {
        return id == MIUIX.id && sdkInt >= 33 ? MIUIX : CLASSIC;
    }

    long frameDelayMillis() {
        return this == MIUIX ? 16 : 33;
    }
}
