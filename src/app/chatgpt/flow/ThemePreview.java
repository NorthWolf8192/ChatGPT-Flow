package app.chatgpt.flow;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.View;

/** Shows the same backdrop and input material used by the chat hooks. */
final class ThemePreview extends View {
    private AppearanceSettings appearance = AppearanceSettings.DEFAULTS;
    private boolean dark;
    private final FlowRenderer renderer = new FlowRenderer();
    private final GlassRenderer glass = new GlassRenderer();
    private final Path outline = new Path();
    private final RectF viewport = new RectF();
    private final RectF composer = new RectF();
    private final Paint fallback = new Paint(Paint.ANTI_ALIAS_FLAG);

    ThemePreview(Context context) {
        super(context);
        setContentDescription("聊天背景与输入框实时预览");
    }

    void updateAppearance(boolean dark, AppearanceSettings appearance) {
        if (this.dark == dark && this.appearance == appearance) return;
        this.dark = dark;
        this.appearance = appearance;
        invalidate();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        int base = dark ? 0xff212121 : 0xfff9f9f9;
        boolean enabled = appearance.enabled;
        BackgroundTheme theme = appearance.theme;
        int speed = appearance.speed;
        int strength = appearance.strength;
        long time = SystemClock.uptimeMillis();
        int save = canvas.save();
        try {
            viewport.set(0, 0, w, h);
            outline.reset();
            outline.addRoundRect(viewport, dp(23), dp(23), Path.Direction.CW);
            canvas.clipPath(outline);
            renderer.setTheme(theme);
            renderer.drawAt(canvas, w, h, base, base, enabled, speed, strength, time);

            int inset = dp(16), radius = dp(20);
            composer.set(inset, h - inset - dp(42), w - inset, h - inset);
            if (composer.width() > 0 && composer.top >= 0) {
                if (!enabled || !appearance.glassEnabled
                        || !glass.draw(canvas, composer, radius, radius, 0, 0, renderer, w, h, base, base,
                        speed, strength, time, getResources().getDisplayMetrics().density,
                        appearance.blur, appearance.tint, false)) {
                    fallback.setColor(dark ? 0x66434858 : 0xaaffffff);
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
