package app.chatgpt.flow;

/** Color and timing math shared by the hook and the settings preview. */
public final class Palette {
    private Palette() {}
    public static int clamp(int n, int low, int high) {
        return Math.max(low, Math.min(high, n));
    }
    public static boolean isDark(int color) {
        return (((color >> 16) & 255) * 299 + ((color >> 8) & 255) * 587
                + (color & 255) * 114) < 128000;
    }
    static int mixOpaque(int from, int to, int percent) {
        int color = 0xff000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            int a = (from >>> shift) & 255;
            int b = (to >>> shift) & 255;
            color |= ((a * (100 - percent) + b * percent + 50) / 100) << shift;
        }
        return color;
    }

    public static long durationMs(int speed) {
        return Math.round(60000.0 / (.5 + clamp(speed, 1, 100) * .055));
    }
}
