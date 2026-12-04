package app.chatgpt.flow;

import android.graphics.Canvas;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;

public final class FlowRenderer {
    private static final int SAMPLES_X = 56;
    private static final int SAMPLES_Y = 112;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Matrix scale = new Matrix();
    private final int[] pixels = new int[SAMPLES_X * SAMPLES_Y];
    private final MiuixBackdrop effect = new MiuixBackdrop();
    private final long start = SystemClock.uptimeMillis();
    private Bitmap bitmap;
    private BitmapShader background;
    private BackdropBlur blur;
    private boolean blurUnavailable;
    private float width, height;
    private int base, strength = -1;
    private long phaseTime = Long.MIN_VALUE;
    private int phaseSpeed;

    public void draw(Canvas canvas, float w, float h, int base, boolean enabled,
                     int speed, int intensity) {
        draw(canvas, w, h, base, base, enabled, speed, intensity);
    }

    public void draw(Canvas canvas, float w, float h, int base, int original, boolean enabled,
                     int speed, int intensity) {
        drawAt(canvas, w, h, base, original, enabled, speed, intensity, SystemClock.uptimeMillis());
    }

    public void drawAt(Canvas canvas, float w, float h, int base, int original, boolean enabled,
                       int speed, int intensity, long time) {
        if (w <= 0 || h <= 0) return;
        if (!enabled || intensity == 0) {
            fill(canvas, 0, 0, w, h, original);
            return;
        }
        prepare(w, h, base, intensity, time, speed);
        drawScene(canvas, 0, 0, w, h);
    }

    // The canvas is already clipped to the surface and translated to backdrop coordinates.
    void drawGlass(Canvas canvas, RectF bounds, float w, float h, int base, int intensity,
                   long time, int speed, float radius) {
        if (intensity == 0) {
            fill(canvas, bounds.left, bounds.top, bounds.right, bounds.bottom, base);
            return;
        }
        prepare(w, h, base, intensity, time, speed);
        if (radius > 0 && !blurUnavailable && canvas.isHardwareAccelerated()) {
            try {
                if (blur == null) blur = new BackdropBlur();
                blur.draw(canvas, this, w, h, radius, bounds);
                return;
            } catch (ReflectiveOperationException | LinkageError | RuntimeException error) {
                blurUnavailable = true;
                blur = null;
            }
        }
        drawScene(canvas, bounds.left, bounds.top, bounds.right, bounds.bottom);
    }

    void drawScene(Canvas canvas, float left, float top, float right, float bottom) {
        paint.setColor(0xffffffff);
        paint.setShader(background);
        canvas.drawRect(left, top, right, bottom, paint);
    }

    private void fill(Canvas canvas, float left, float top, float right, float bottom, int color) {
        paint.setShader(null);
        paint.setColor(color);
        canvas.drawRect(left, top, right, bottom, paint);
    }

    private void prepare(float w, float h, int base, int intensity, long time, int speed) {
        if (background == null) {
            bitmap = Bitmap.createBitmap(SAMPLES_X, SAMPLES_Y, Bitmap.Config.ARGB_8888);
            bitmap.setHasAlpha(false);
            background = new BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        }
        if (width != w || height != h) {
            blur = null;
            scale.setScale(w / SAMPLES_X, h / SAMPLES_Y);
            background.setLocalMatrix(scale);
        }
        if (width == w && height == h && this.base == base && strength == intensity
                && phaseTime == time && phaseSpeed == speed) return;
        width = w;
        height = h;
        this.base = base;
        strength = intensity;
        phaseTime = time;
        phaseSpeed = speed;
        effect.prepare(base, intensity, time - start, speed);
        for (int row = 0; row < SAMPLES_Y; row++) {
            float y = (row + .5f) / SAMPLES_Y;
            for (int column = 0; column < SAMPLES_X; column++) {
                float x = (column + .5f) / SAMPLES_X;
                pixels[row * SAMPLES_X + column] = effect.sample(x, y, x * w, y * h);
            }
        }
        bitmap.setPixels(pixels, 0, SAMPLES_X, 0, 0, SAMPLES_X, SAMPLES_Y);
        if (blur != null) blur.invalidate();
    }
}
