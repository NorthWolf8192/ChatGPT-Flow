package app.chatgpt.flow;

import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.View;

/** Shows the same backdrop and input material used by the chat hooks. */
final class ThemePreview extends View {
    private final SettingsViews ui;
    private final SharedPreferences prefs;
    private final FlowRenderer renderer = new FlowRenderer();
    private final GlassRenderer glass = new GlassRenderer();
    private final Path outline = new Path();
    private final RectF viewport = new RectF();
    private final RectF composer = new RectF();
    private final Paint fallback = new Paint(Paint.ANTI_ALIAS_FLAG);

    ThemePreview(SettingsViews ui, SharedPreferences prefs) {
        super(ui.context);
        this.ui = ui;
        this.prefs = prefs;
        setContentDescription("聊天背景与输入框实时预览");
    }

    @Override protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        int base = ui.dark ? 0xff212121 : 0xfff9f9f9;
        boolean enabled = prefs.getBoolean("enabled", true);
        BackgroundTheme theme = SettingsProvider.theme(prefs);
        int speed = SettingsProvider.speed(prefs, theme);
        int strength = SettingsProvider.strength(prefs, theme);
        long time = SystemClock.uptimeMillis();
        int save = canvas.save();
        try {
            viewport.set(0, 0, w, h);
            outline.reset();
            outline.addRoundRect(viewport, ui.dp(23), ui.dp(23), Path.Direction.CW);
            canvas.clipPath(outline);
            renderer.setTheme(theme);
            renderer.drawAt(canvas, w, h, base, base, enabled, speed, strength, time);

            int inset = ui.dp(16), radius = ui.dp(20);
            composer.set(inset, h - inset - ui.dp(42), w - inset, h - inset);
            if (composer.width() > 0 && composer.top >= 0) {
                if (!enabled || !prefs.getBoolean("glass_enabled", true)
                        || !glass.draw(canvas, composer, radius, radius, 0, 0, renderer, w, h, base, base,
                        speed, strength, time, getResources().getDisplayMetrics().density,
                        prefs.getInt("glass_blur", 22), prefs.getInt("glass_tint", 38), false)) {
                    fallback.setColor(ui.dark ? 0x66434858 : 0xaaffffff);
                    canvas.drawRoundRect(composer, radius, radius, fallback);
                }
            }
        } finally {
            canvas.restoreToCount(save);
        }
        if (enabled && strength > 0 && hasWindowFocus() && isShown()) {
            postInvalidateDelayed(theme.frameDelayMillis());
        }
    }

    @Override public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (focused) invalidate();
    }
}
