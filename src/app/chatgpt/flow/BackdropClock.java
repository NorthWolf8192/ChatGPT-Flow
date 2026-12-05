package app.chatgpt.flow;

/** Changing the rate keeps the currently visible points and colors in phase. */
public final class BackdropClock {
    private long lastFrame = Long.MIN_VALUE;
    private int lastSpeed = BackgroundTheme.DEFAULT_SPEED;
    private double elapsed;

    public long elapsedAt(long time, int speed) {
        if (lastFrame != Long.MIN_VALUE && time < lastFrame) return Math.round(elapsed);
        if (lastFrame != Long.MIN_VALUE) {
            elapsed += (time - lastFrame) * (lastSpeed / (double) BackgroundTheme.DEFAULT_SPEED);
        }
        lastFrame = time;
        lastSpeed = speed;
        return Math.round(elapsed);
    }

    public void reset() {
        lastFrame = Long.MIN_VALUE;
        elapsed = 0;
    }
}
