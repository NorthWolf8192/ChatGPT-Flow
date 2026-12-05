package app.chatgpt.flow;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

/** Common settings components for the module's native Android UI. */
final class SettingsViews {
    interface IntChange { void accept(int value); }
    interface BooleanChange { void accept(boolean value); }

    final Context context;
    final boolean dark;
    final int background, surface, text, muted, accent, accentSoft, divider, pressed;
    private final float density;

    SettingsViews(Context context, boolean dark) {
        this.context = context;
        this.dark = dark;
        density = context.getResources().getDisplayMetrics().density;
        background = dark ? 0xff0f151a : 0xffeff3f4;
        surface = dark ? 0xff182228 : 0xfffdfefe;
        text = dark ? 0xffedf4f6 : 0xff17252b;
        muted = dark ? 0xffa6bac1 : 0xff4f666f;
        accent = dark ? 0xff98dcce : 0xff1b6255;
        accentSoft = dark ? 0xff233b3b : 0xffdcf0e9;
        divider = dark ? 0xff2b3b42 : 0xffe5ecee;
        pressed = dark ? 0xff273941 : 0xffeaf2ee;
    }

    int dp(float value) {
        return Math.round(value * density);
    }

    LinearLayout column() {
        LinearLayout view = new LinearLayout(context);
        view.setOrientation(LinearLayout.VERTICAL);
        return view;
    }

    LinearLayout row() {
        LinearLayout view = new LinearLayout(context);
        view.setGravity(Gravity.CENTER_VERTICAL);
        return view;
    }

    TextView label(CharSequence value, int size, int color, boolean emphasis) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setLineSpacing(dp(2), 1);
        if (emphasis) view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return view;
    }

    void heading(LinearLayout parent, String name) {
        TextView title = label(name, 35, text, true);
        parent.addView(title);
    }

    void section(LinearLayout parent, String name) {
        gap(parent, 24);
        TextView label = label(name, 13, muted, true);
        label.setPadding(dp(5), 0, 0, 0);
        parent.addView(label);
        gap(parent, 8);
    }

    LinearLayout group(LinearLayout parent) {
        LinearLayout card = column();
        card.setBackground(round(surface, 22));
        parent.addView(card, new LinearLayout.LayoutParams(-1, -2));
        return card;
    }

    void divider(LinearLayout parent) {
        View rule = new View(context);
        rule.setBackgroundColor(divider);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(1));
        lp.leftMargin = dp(15);
        lp.rightMargin = dp(15);
        parent.addView(rule, lp);
    }

    void footnote(LinearLayout parent, String message) {
        TextView caption = label(message, 13, muted, false);
        caption.setPadding(dp(5), dp(9), dp(5), 0);
        parent.addView(caption);
    }

    void gap(LinearLayout parent, int height) {
        parent.addView(new View(context), new LinearLayout.LayoutParams(1, dp(height)));
    }

    GradientDrawable round(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    StateListDrawable button(int normal, int active, int radius) {
        StateListDrawable drawable = new StateListDrawable();
        drawable.addState(new int[]{android.R.attr.state_pressed}, round(active, radius));
        drawable.addState(new int[]{android.R.attr.state_focused}, round(active, radius));
        drawable.addState(new int[]{}, round(normal, radius));
        return drawable;
    }

    private LinearLayout item(LinearLayout group, String title, String detail) {
        LinearLayout row = row();
        row.setPadding(dp(17), dp(13), dp(15), dp(13));
        row.setMinimumHeight(dp(64));
        LinearLayout copy = column();
        copy.addView(label(title, 16, text, true));
        if (detail != null) copy.addView(label(detail, 13, muted, false));
        row.addView(copy, new LinearLayout.LayoutParams(0, -2, 1));
        group.addView(row, new LinearLayout.LayoutParams(-1, -2));
        return row;
    }

    void link(LinearLayout group, String title, String detail, Runnable action) {
        LinearLayout row = item(group, title, detail);
        Chevron arrow = new Chevron(false);
        arrow.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        row.addView(arrow, new LinearLayout.LayoutParams(dp(28), dp(30)));
        activate(row, action);
    }

    View backButton(Runnable action) {
        Chevron icon = new Chevron(true);
        icon.setContentDescription("返回");
        icon.setBackground(button(surface, pressed, 24));
        icon.setFocusable(true);
        icon.setOnClickListener(v -> action.run());
        return icon;
    }

    void action(LinearLayout parent, String title, Runnable action) {
        TextView button = label(title, 16, dark ? 0xff102b25 : 0xffffffff, true);
        button.setGravity(Gravity.CENTER);
        button.setMinimumHeight(dp(54));
        button.setPadding(dp(18), dp(10), dp(18), dp(10));
        button.setBackground(button(accent, dark ? 0xff7fc6b4 : 0xff114a40, 22));
        button.setFocusable(true);
        button.setOnClickListener(v -> action.run());
        parent.addView(button, new LinearLayout.LayoutParams(-1, -2));
    }

    void info(LinearLayout group, String title, String detail) {
        item(group, title, detail);
    }

    void toggle(LinearLayout group, String title, String detail, boolean checked, BooleanChange change) {
        LinearLayout row = item(group, title, detail);
        Switch toggle = new Switch(context);
        toggle.setTextOn("");
        toggle.setTextOff("");
        toggle.setChecked(checked);
        toggle.setContentDescription(title);
        styleSwitch(toggle);
        toggle.setOnCheckedChangeListener((view, next) -> change.accept(next));
        row.addView(toggle, new LinearLayout.LayoutParams(-2, dp(48)));
        row.setOnClickListener(view -> toggle.toggle());
    }

    private void styleSwitch(Switch toggle) {
        toggle.setSwitchMinWidth(dp(44));
        GradientDrawable knob = round(0xffffffff, 20);
        knob.setSize(dp(18), dp(18));
        knob.setStroke(dp(1), dark ? 0xffc5d7d3 : 0xffe5edea);
        toggle.setThumbDrawable(new android.graphics.drawable.InsetDrawable(knob, dp(3)));

        GradientDrawable on = round(accent, 24);
        GradientDrawable off = round(dark ? 0xff3b4d51 : 0xffd8e2df, 24);
        on.setSize(dp(44), dp(24));
        off.setSize(dp(44), dp(24));
        StateListDrawable track = new StateListDrawable();
        track.addState(new int[]{android.R.attr.state_checked}, on);
        track.addState(new int[]{}, off);
        toggle.setTrackDrawable(track);
        keepTrackContinuous(toggle);
    }

    void choice(LinearLayout group, String title, String detail, boolean selected, boolean available, Runnable action) {
        LinearLayout row = item(group, title, detail);
        RadioButton radio = new RadioButton(context);
        radio.setChecked(selected);
        radio.setEnabled(available);
        radio.setContentDescription(title);
        colorSetter(radio, "setButtonTintList", ColorStateList.valueOf(selected ? accent : muted));
        row.addView(radio, new LinearLayout.LayoutParams(dp(44), dp(48)));
        if (available) {
            activate(row, action);
            if (selected) row.setBackground(button(accentSoft, pressed, 16));
            radio.setOnClickListener(v -> action.run());
        }
    }

    void slider(LinearLayout group, String title, int value, int min, int max, String unit, IntChange change) {
        LinearLayout pane = column();
        pane.setPadding(dp(17), dp(14), dp(17), dp(4));
        LinearLayout labels = row();
        labels.addView(label(title, 16, text, true), new LinearLayout.LayoutParams(0, -2, 1));
        TextView number = label(value + unit, 13, accent, true);
        number.setGravity(Gravity.CENTER);
        number.setMinWidth(dp(51));
        number.setPadding(dp(10), dp(4), dp(10), dp(4));
        number.setBackground(round(accentSoft, 12));
        labels.addView(number);
        pane.addView(labels);
        SeekBar slider = new SeekBar(context);
        slider.setMax(max - min);
        slider.setPadding(dp(14), 0, dp(14), 0);
        slider.setProgressDrawable(sliderTrack());
        slider.setThumb(sliderThumb());
        keepTrackContinuous(slider);
        slider.setThumbOffset(dp(8));
        slider.setProgress(value - min);
        slider.setContentDescription(title);
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar view, int progress, boolean fromUser) {
                int next = progress + min;
                number.setText(next + unit);
                if (fromUser) change.accept(next);
            }
            @Override public void onStartTrackingTouch(SeekBar view) {}
            @Override public void onStopTrackingTouch(SeekBar view) {}
        });
        pane.addView(slider, new LinearLayout.LayoutParams(-1, dp(48)));
        group.addView(pane);
    }

    private Drawable sliderTrack() {
        LayerDrawable drawable = new LayerDrawable(new Drawable[]{new SliderRail()});
        drawable.setId(0, android.R.id.progress);
        return drawable;
    }

    private Drawable sliderThumb() {
        GradientDrawable normal = round(0xfff9fffc, 24);
        normal.setSize(dp(16), dp(16));
        normal.setStroke(dp(1), dark ? 0xffc8e0d7 : 0xff9ab8ab);
        GradientDrawable active = round(accentSoft, 24);
        active.setSize(dp(16), dp(16));
        active.setStroke(dp(2), accent);
        StateListDrawable thumb = new StateListDrawable();
        thumb.addState(new int[]{android.R.attr.state_pressed}, active);
        thumb.addState(new int[]{android.R.attr.state_focused}, active);
        thumb.addState(new int[]{}, normal);
        return thumb;
    }

    private final class SliderRail extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rail = new RectF();

        @Override public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            float radius = dp(10);
            float center = bounds.exactCenterY();
            rail.set(bounds.left - radius, center - radius, bounds.right + radius, center + radius);
            paint.setColor(dark ? 0xff334447 : 0xffe1ebe6);
            canvas.drawRoundRect(rail, radius, radius, paint);
            rail.right = bounds.left + bounds.width() * (getLevel() / 10000f) + radius;
            paint.setColor(accent);
            canvas.drawRoundRect(rail, radius, radius, paint);
        }

        @Override protected boolean onLevelChange(int level) {
            invalidateSelf();
            return true;
        }

        @Override public int getIntrinsicHeight() { return dp(20); }
        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); invalidateSelf(); }
        @Override public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); invalidateSelf(); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    private final class Chevron extends View {
        private final boolean back;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        Chevron(boolean back) {
            super(context);
            this.back = back;
            paint.setColor(accent);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(2));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override protected void onDraw(Canvas canvas) {
            float x = getWidth() / 2f, y = getHeight() / 2f;
            path.reset();
            if (back) {
                path.moveTo(x - dp(1), y - dp(5));
                path.lineTo(x - dp(6), y);
                path.lineTo(x - dp(1), y + dp(5));
                path.moveTo(x - dp(6), y);
                path.lineTo(x + dp(7), y);
            } else {
                path.moveTo(x - dp(2), y - dp(4));
                path.lineTo(x + dp(2), y);
                path.lineTo(x - dp(2), y + dp(4));
            }
            canvas.drawPath(path, paint);
        }
    }

    // The framework can clip the entire thumb rectangle from a custom track.
    private static void keepTrackContinuous(View control) {
        try {
            control.getClass().getMethod("setSplitTrack", boolean.class).invoke(control, false);
        } catch (ReflectiveOperationException ignored) {}
    }

    private static void colorSetter(View control, String method, ColorStateList colors) {
        try {
            control.getClass().getMethod(method, ColorStateList.class).invoke(control, colors);
        } catch (ReflectiveOperationException ignored) {
            // The framework applies the current Activity theme if tinting is unavailable.
        }
    }

    private void activate(View view, Runnable action) {
        view.setFocusable(true);
        view.setBackground(button(0x00000000, pressed, 15));
        view.setOnClickListener(v -> action.run());
    }
}
