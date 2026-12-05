package app.chatgpt.flow;

import android.graphics.Shader;
import android.os.Build;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/** Binds the Miuix AGSL and its edge sampling to the Android SDK at runtime. */
final class MiuixRuntimeShader {
    private static final float[] ZERO = {0f};
    private static final float[] ONE = {1f};
    private static final float[] NOISE_SCALE = {1.5f};

    final Shader shader;
    private MiuixOs3Preset previousPreset;
    private float width, height;
    private final float[] scalar = new float[1];

    MiuixRuntimeShader() throws ReflectiveOperationException {
        if (Build.VERSION.SDK_INT < 33) throw new ClassNotFoundException("RuntimeShader requires Android 13");
        shader = (Shader) Api.CONSTRUCTOR.newInstance(MiuixOs3Shader.CLAMPED_SOURCE);
        set("uTranslateY", ZERO);
        set("uAlphaMulti", ONE);
        set("uPointRadiusMulti", ONE);
        set("uNoiseScale", NOISE_SCALE);
    }

    void update(MiuixOs3Backdrop backdrop) throws ReflectiveOperationException {
        if (width != backdrop.resolution[0] || height != backdrop.resolution[1]) {
            set("uResolution", backdrop.resolution);
            set("uBound", backdrop.bound);
            width = backdrop.resolution[0];
            height = backdrop.resolution[1];
        }
        MiuixOs3Preset preset = backdrop.preset;
        if (previousPreset != preset) {
            set("uPoints", preset.points);
            scalar[0] = preset.light;
            set("uLightOffset", scalar);
            scalar[0] = preset.saturation;
            set("uSaturateOffset", scalar);
            previousPreset = preset;
        }
        set("uAnimTime", backdrop.time);
        set("uPointsAnim", backdrop.pointsAnim);
        set("uColors", backdrop.colors);
    }

    private void set(String name, float[] values) throws ReflectiveOperationException {
        Api.SET_FLOAT.invoke(shader, name, values);
    }

    private static final class Api {
        static final Constructor<?> CONSTRUCTOR;
        static final Method SET_FLOAT;
        static {
            try {
                Class<?> type = Class.forName("android.graphics.RuntimeShader");
                CONSTRUCTOR = type.getConstructor(String.class);
                SET_FLOAT = type.getMethod("setFloatUniform", String.class, float[].class);
            } catch (ReflectiveOperationException error) {
                throw new ExceptionInInitializerError(error);
            }
        }
    }
}
