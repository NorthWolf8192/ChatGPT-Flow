package app.chatgpt.flow;

import java.util.Arrays;

class MiuixOs3Test {
    public static void main(String[] args) {
        MiuixOs3Backdrop effect = new MiuixOs3Backdrop();
        effect.update(1080, 2400, false, false, 0, 55);
        near(effect.bound[1], .2f);
        near(effect.bound[3], .8f);
        same(effect.colors, new float[]{.58f, .74f, 1, 1, 1, .9f, .93f, 1,
                .74f, .76f, 1, 1, .97f, .77f, .84f, 1});
        float x = .8f + (float) Math.sin(.2f) * .2f;
        near(effect.pointsAnim[0], x);
        near(effect.pointsAnim[1], .2f + (float) Math.cos(x) * .2f);
        effect.update(1080, 2400, false, false, 2500, 55);
        near(effect.colors[0], .58f);
        effect.update(1080, 2400, false, false, 3000, 55);
        if (effect.colors[0] <= .58f || effect.colors[0] > 1) {
            throw new AssertionError("Phone light palette did not spring toward its next stage");
        }
        effect.update(1080, 2400, false, true, 3999, 55);
        near(effect.colors[0], .07f);
        near(effect.preset.pointOffset, .4f);
        effect.update(2400, 1200, true, true, 0, 55);
        near(effect.bound[1], -.4f);
        near(effect.bound[3], 2f);
        near(effect.colors[0], .07f);
        near(effect.preset.pointOffset, .2f);
        effect.update(1200, 2400, true, false, 0, 55);
        near(effect.colors[0], .66f);
        if (MiuixOs3Backdrop.surface(true) != 0xff000000
                || MiuixOs3Backdrop.surface(false) != 0xfff7f7f7
                || MiuixOs3Backdrop.usePad(599, 300)
                || MiuixOs3Backdrop.usePad(600, 720)
                || !MiuixOs3Backdrop.usePad(600, 719)
                || !MiuixOs3Backdrop.usePad(840, 1500)) {
            throw new AssertionError("Upstream surface or window classification differs");
        }
        if (Palette.mixOpaque(0xff212121, MiuixOs3Backdrop.surface(true), 0) != 0xff212121
                || Palette.mixOpaque(0xff212121, MiuixOs3Backdrop.surface(true), 100) != 0xff000000
                || Palette.mixOpaque(0xfff9f9f9, MiuixOs3Backdrop.surface(false), 100) != 0xfff7f7f7) {
            throw new AssertionError("Theme strength endpoints must preserve host and upstream surfaces");
        }
        System.out.println("PASS: Miuix default surfaces, four preset selections, placement, trajectory and spring timing");
    }

    private static void near(float actual, float expected) {
        if (Math.abs(actual - expected) > 1e-5f) throw new AssertionError(actual + " != " + expected);
    }

    private static void same(float[] actual, float[] expected) {
        if (!Arrays.equals(actual, expected)) throw new AssertionError(Arrays.toString(actual));
    }
}
