package app.chatgpt.flow;

/** Color and timing math shared by the hook and the settings preview. */
public final class Palette {
    // Deep navy/cobalt with a restrained violet glow, following the supplied reference.
    // Index 1 follows the renderer's right-side trajectory; warm/green lobes are removed.
    private static final int[] DARK_GLOWS = {0xff1643ac, 0xff47216b, 0xff0a349c, 0xff071d50};
    private static final int[] LIGHT_GLOWS = {0xffffcaec, 0xffdbc5f8, 0xff969aff, 0xfffff0fb};
    private static final float[] DARK_OPACITY = {.72f, .44f, .76f, .36f};
    private static final float[] LIGHT_OPACITY = {.72f, .50f, .95f, .88f};
    private Palette() {}
    public static int clamp(int n, int low, int high) {
        return Math.max(low, Math.min(high, n));
    }
    public static boolean isDark(int color) {
        return (((color >> 16) & 255) * 299 + ((color >> 8) & 255) * 587
                + (color & 255) * 114) < 128000;
    }
    public static int blend(int a, int b, float f) {
        f = Math.max(0f, Math.min(1f, f));
        int r = Math.round(((a >> 16) & 255) * (1-f) + ((b >> 16) & 255) * f);
        int g = Math.round(((a >> 8) & 255) * (1-f) + ((b >> 8) & 255) * f);
        int bl = Math.round((a & 255) * (1-f) + (b & 255) * f);
        return 0xff000000 | (r << 16) | (g << 8) | bl;
    }
    public static int[] meshBase(int base, int strength) {
        boolean dark = isDark(base);
        float amount = clamp(strength, 0, 100) / 100f;
        int top = dark ? 0xff101c3e : 0xffffe0ee;
        int middle = dark ? 0xff07143c : 0xffffeaf5;
        int bottom = dark ? 0xff040f2d : 0xffffeffb;
        return new int[]{blend(base, top, amount), blend(base, middle, amount), blend(base, bottom, amount)};
    }
    public static int[] meshGlows(int base, int strength) {
        boolean dark = isDark(base);
        int[] colors = dark ? DARK_GLOWS : LIGHT_GLOWS;
        float[] opacity = dark ? DARK_OPACITY : LIGHT_OPACITY;
        float amount = clamp(strength, 0, 100) / 100f;
        int[] glows = new int[colors.length];
        for (int i = 0; i < glows.length; i++) {
            int alpha = Math.round(255 * opacity[i] * amount);
            glows[i] = (alpha << 24) | (colors[i] & 0xffffff);
        }
        return glows;
    }
    public static long durationMs(int speed) {
        return Math.round(60000.0 / (.5 + clamp(speed, 1, 100) * .055));
    }
}
