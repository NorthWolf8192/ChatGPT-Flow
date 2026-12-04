// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0
// Adapted for ChatGPT Flow from Miuix OS3BgFrag.kt and BgEffectPainter.kt.
package app.chatgpt.flow;

/** Samples the Miuix gradient in normalized viewport coordinates. */
public final class MiuixBackdrop {
    private static final Preset DARK = new Preset(
            0xff111b40, .055f, .004f,
            new float[]{.06f, .15f, .85f, .53f, .29f, .83f, .53f, .82f, .76f, .99f, .72f, .78f},
            new int[][]{
                    {0xff07132f, 0xff10245b, 0xff142a62, 0xff2e1d51},
                    {0xff08132e, 0xff102760, 0xff15295f, 0xff2d1d4c},
                    {0xff081431, 0xff0d2665, 0xff172b61, 0xff301d53}
            });
    private static final Preset LIGHT = new Preset(
            0xfffbe3ef, .055f, .005f,
            new float[]{.09f, .15f, .97f, .30f, .75f, .84f, .64f, .94f, .74f, 1.06f, .31f, .83f},
            new int[][]{
                    {0xffaaaef1, 0xfffad2e9, 0xfffde6ef, 0xffffedf7},
                    {0xffabaef4, 0xfffbd3eb, 0xfffce4ee, 0xffffeef8},
                    {0xffa9acf1, 0xfffad1e8, 0xfffee6f0, 0xffffeef8}
            });

    private final float[] pointX = new float[4];
    private final float[] pointY = new float[4];
    private final float[] red = new float[4];
    private final float[] green = new float[4];
    private final float[] blue = new float[4];
    private Preset preset;
    private float time, amount;
    private int base;

    public void prepare(int base, int strength, long elapsed, int speed) {
        this.base = base;
        preset = Palette.isDark(base) ? DARK : LIGHT;
        amount = Palette.clamp(strength, 0, 100) / 100f;
        long duration = Palette.durationMs(speed);
        // The four-stage palette cycle is 2 → 1 → 2 → 3 → 2, as in Miuix.
        float stage = 4f * Math.floorMod(elapsed, 4 * duration) / (4 * duration);
        int index = (int) stage;
        float fraction = smooth(stage - index);
        int[] from = preset.colors[colorIndex(index)];
        int[] to = preset.colors[colorIndex(index + 1)];
        // Repeating integer periods avoid an abrupt jump in the noise field at wrap.
        time = 64f * Math.floorMod(elapsed, 64 * duration) / (64 * duration);
        double angle = 2 * Math.PI * time;
        for (int i = 0; i < 4; i++) {
            float x = preset.points[i * 3];
            float y = preset.points[i * 3 + 1];
            pointX[i] = x + (float) Math.sin(angle + y) * .032f;
            pointY[i] = y + (float) Math.cos(angle + pointX[i]) * .032f;
            red[i] = mix(channel(from[i], 16), channel(to[i], 16), fraction);
            green[i] = mix(channel(from[i], 8), channel(to[i], 8), fraction);
            blue[i] = mix(channel(from[i], 0), channel(to[i], 0), fraction);
        }
    }

    public int sample(float x, float topToBottom, float pixelX, float pixelY) {
        if (amount == 0f) return base;
        float y = 1f - topToBottom;
        float r = 0f, g = 0f, b = 0f, alpha = 0f;
        for (int i = 0; i < 4; i++) {
            float dx = x - pointX[i];
            float dy = y - pointY[i];
            float distance = (float) Math.sqrt(dx * dx + dy * dy);
            float weight = smooth(1f - distance / preset.points[i * 3 + 2]);
            r = mix(r, red[i], weight);
            g = mix(g, green[i], weight);
            b = mix(b, blue[i], weight);
            alpha = mix(alpha, 1f, weight);
        }

        // Scaling HSV saturation toward zero at fixed value is equivalent to
        // mixing the unpremultiplied RGB color toward its largest channel.
        float value = Math.max(r, Math.max(g, b));
        float noise = smooth(perlin(x * 1.5f - time, y * 1.5f - time));
        float desaturate = noise * preset.saturationOffset;
        float brighten = noise * preset.lightOffset * alpha;
        float dither = (fract(52.9829189f * fract(pixelX * .06711056f + pixelY * .00583715f))
                - .5f) / 255f;
        float remaining = 1f - alpha;
        int ri = composite(16, mix(r, value, desaturate) + brighten, remaining, dither);
        int gi = composite(8, mix(g, value, desaturate) + brighten, remaining, dither);
        int bi = composite(0, mix(b, value, desaturate) + brighten, remaining, dither);
        return 0xff000000 | (ri << 16) | (gi << 8) | bi;
    }

    private int composite(int shift, float color, float remaining, float dither) {
        float surface = channel(preset.surface, shift);
        float original = channel(base, shift);
        float result = mix(original, color + surface * remaining + dither, amount);
        return Math.round(255f * Math.max(0f, Math.min(1f, result)));
    }

    private static int colorIndex(int index) {
        switch (index % 4) {
            case 1: return 0;
            case 3: return 2;
            default: return 1;
        }
    }

    private static float channel(int color, int shift) {
        return ((color >>> shift) & 255) / 255f;
    }

    private static float mix(float start, float end, float amount) {
        return start + (end - start) * amount;
    }

    private static float smooth(float value) {
        float t = Math.max(0f, Math.min(1f, value));
        return t * t * (3f - 2f * t);
    }

    private static float fract(float value) {
        return value - (float) Math.floor(value);
    }

    private static float hash(float x, float y) {
        // Periodic lattice prevents a discontinuity when the animation clock wraps.
        x -= 64f * (float) Math.floor(x / 64f);
        y -= 64f * (float) Math.floor(y / 64f);
        float px = fract(x * .13f);
        float py = fract(y * .13f);
        float pz = px;
        float dot = px * (py + 3.333f) + py * (pz + 3.333f) + pz * (px + 3.333f);
        return fract((px + py + 2f * dot) * (pz + dot));
    }

    private static float perlin(float x, float y) {
        float ix = (float) Math.floor(x);
        float iy = (float) Math.floor(y);
        float fx = smooth(x - ix);
        float fy = smooth(y - iy);
        float top = mix(hash(ix, iy), hash(ix + 1f, iy), fx);
        float bottom = mix(hash(ix, iy + 1f), hash(ix + 1f, iy + 1f), fx);
        return mix(top, bottom, fy);
    }

    private static final class Preset {
        final int surface;
        final float saturationOffset, lightOffset;
        final float[] points;
        final int[][] colors;

        Preset(int surface, float saturationOffset, float lightOffset, float[] points, int[][] colors) {
            this.surface = surface;
            this.saturationOffset = saturationOffset;
            this.lightOffset = lightOffset;
            this.points = points;
            this.colors = colors;
        }
    }
}
