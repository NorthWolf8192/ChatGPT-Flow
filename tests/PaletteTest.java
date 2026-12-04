package app.chatgpt.flow;

class PaletteTest {
    private static double luminance(int color) {
        double[] weights = {.2126, .7152, .0722};
        double sum = 0;
        for (int channel = 0; channel < weights.length; channel++) {
            double component = ((color >>> (16 - channel * 8)) & 255) / 255.;
            sum += weights[channel] * (component <= .04045
                    ? component / 12.92 : Math.pow((component + .055) / 1.055, 2.4));
        }
        return sum;
    }

    public static void main(String[] args) {
        MiuixBackdrop effect = new MiuixBackdrop();
        int tested = 0;
        for (int base : new int[]{0xff000000, 0xff171717, 0xff212121, 0xfff9f9f9, 0xffffffff}) {
            for (int speed : new int[]{1, 55, 100}) {
                long duration = Palette.durationMs(speed);
                for (int strength : new int[]{0, 50, 70, 100}) {
                    int first = 0;
                    boolean animated = false;
                    for (int phase = 0; phase < 12; phase++) {
                        effect.prepare(base, strength, duration * phase / 3, speed);
                        int center = effect.sample(.5f, .5f, 540f, 1200f);
                        if (phase == 0) first = center;
                        animated |= center != first;
                        for (int row = 0; row <= 16; row++) {
                            for (int col = 0; col <= 8; col++) {
                                float x = col / 8f;
                                float y = row / 16f;
                                int color = effect.sample(x, y, x * 1080, y * 2400);
                                double light = luminance(color);
                                double contrast = Palette.isDark(base)
                                        ? 1.05 / (light + .05) : (light + .05) / .05;
                                if (contrast < 4.5) throw new AssertionError("Contrast: " + contrast);
                                if ((color >>> 24) != 255) throw new AssertionError("Opaque background required");
                                if (strength == 0 && color != base) throw new AssertionError("Zero strength");
                                tested++;
                            }
                        }
                    }
                    if (strength > 0 && !animated) throw new AssertionError("Color cycle did not animate");
                }
            }
        }
        for (int speed = 2; speed <= 100; speed++) {
            if (Palette.durationMs(speed) >= Palette.durationMs(speed - 1)) {
                throw new AssertionError("Increasing speed must shorten the cycle");
            }
        }
        long cycle = 64 * Palette.durationMs(55);
        effect.prepare(0xff212121, 100, 0, 55);
        int start = effect.sample(.43f, .67f, 464f, 1608f);
        effect.prepare(0xff212121, 100, cycle, 55);
        if (start != effect.sample(.43f, .67f, 464f, 1608f)) {
            throw new AssertionError("Clock wrap changed the first sample");
        }
        System.out.println("PASS: " + tested + " gradient samples, text contrast and animation settings");
    }
}
