// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0
package app.chatgpt.flow;

/** Miuix About page parameters, adapted from BgEffectPainter and BgEffectBackground. */
public final class MiuixOs3Backdrop {
    private static final float FULL_SIZE = .8f;
    private static final float DAMPING = .9f;
    private static final double NATURAL_FREQUENCY = Math.sqrt(35f);
    private static final double DECAY = DAMPING * NATURAL_FREQUENCY;
    private static final double FREQUENCY = NATURAL_FREQUENCY * Math.sqrt(1 - DAMPING * (double) DAMPING);
    private static final double SINE_COEFFICIENT = DECAY / FREQUENCY;
    private static final long SPRING_MS = (long) (1000 *
            Math.log(Math.hypot(1, SINE_COEFFICIENT) / .01f) / DECAY);

    final float[] resolution = new float[2];
    final float[] bound = new float[4];
    final float[] colors = new float[16];
    final float[] pointsAnim = new float[8];
    final float[] time = new float[1];
    MiuixOs3Preset preset;

    void update(float w, float h, boolean pad, boolean dark, long elapsedMs, int speed) {
        preset = pad ? (dark ? MiuixOs3Preset.PAD_DARK : MiuixOs3Preset.PAD_LIGHT)
                : (dark ? MiuixOs3Preset.PHONE_DARK : MiuixOs3Preset.PHONE_LIGHT);
        resolution[0] = w;
        resolution[1] = h;
        float heightRatio = h * FULL_SIZE / h;
        bound[0] = 0f;
        bound[1] = w <= h ? 1f - heightRatio : 1f - heightRatio / 2f - (w / h) / 2f;
        bound[2] = 1f;
        bound[3] = w <= h ? heightRatio : w / h;

        long adjustedMs = Math.max(0L, Math.round(elapsedMs * (speed / 55.0)));
        time[0] = adjustedMs / 1000f;
        for (int i = 0; i < 4; i++) {
            float srcX = preset.points[i * 3];
            float srcY = preset.points[i * 3 + 1];
            float animX = srcX + (float) Math.sin(time[0] + srcY) * preset.pointOffset;
            float animY = srcY + (float) Math.cos(time[0] + animX) * preset.pointOffset;
            pointsAnim[i * 2] = animX;
            pointsAnim[i * 2 + 1] = animY;
        }

        float stage = colorStage(adjustedMs, (long) (preset.colorInterval * 500));
        int floor = (int) stage;
        float t = stage - floor;
        float[] from = preset.colorsAt(floor);
        float[] to = preset.colorsAt(floor + 1);
        for (int i = 0; i < colors.length; i++) colors[i] = from[i] + (to[i] - from[i]) * t;
    }

    // Miuix holds each color, then animates between stages with its Compose spring.
    static float colorStage(long elapsedMs, long holdMs) {
        long period = holdMs + SPRING_MS;
        long step = elapsedMs / period;
        long springMs = elapsedMs % period - holdMs;
        if (springMs <= 0) return step % 4;
        double t = springMs / 1000.0;
        float progress = (float) (1 - Math.exp(-DECAY * t) *
                (Math.cos(FREQUENCY * t) + SINE_COEFFICIENT * Math.sin(FREQUENCY * t)));
        return step % 4 + progress;
    }

    static boolean usePad(float widthDp, float heightDp) {
        return widthDp >= 840f || (widthDp >= 600f && heightDp / widthDp < 1.2f);
    }

    static int surface(boolean dark) {
        return dark ? 0xff000000 : 0xfff7f7f7;
    }
}
