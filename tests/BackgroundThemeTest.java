package app.chatgpt.flow;

class BackgroundThemeTest {
    public static void main(String[] args) {
        BackgroundTheme classic = BackgroundTheme.resolve(0, 37);
        BackgroundTheme os3 = BackgroundTheme.resolve(1, 33);
        if (classic != BackgroundTheme.CLASSIC || os3 != BackgroundTheme.MIUIX
                || BackgroundTheme.resolve(1, 32) != classic || BackgroundTheme.resolve(19, 37) != classic) {
            throw new AssertionError("Invalid and unsupported themes must resolve to classic");
        }

        BackdropClock clock = new BackdropClock();
        check(clock.elapsedAt(40, 55), 0);
        check(clock.elapsedAt(540, 55), 500);
        check(clock.elapsedAt(540, 100), 500);
        check(clock.elapsedAt(1090, 55), 1500);
        check(clock.elapsedAt(1040, 55), 1500);
        check(clock.elapsedAt(1190, 55), 1600);
        clock.reset();
        check(clock.elapsedAt(1300, 55), 0);
        System.out.println("PASS: stable theme selection and continuous Miuix animation when changing speed");
    }

    private static void check(long actual, long expected) {
        if (actual != expected) throw new AssertionError(actual + " != " + expected);
    }
}
