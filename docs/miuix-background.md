# Classic theme

`MiuixBackdrop.java` adapts the OS3 background effect from
[compose-miuix-ui/miuix](https://github.com/compose-miuix-ui/miuix/tree/main/example/shared/src/commonMain/kotlin/component/effect).
The upstream files are `OS3BgFrag.kt` (blob 5c3b8886db0c44273f2575ec5c31bde65f6ba434)
and `BgEffectPainter.kt` (blob adec69e3b546da7d34a9bd4e3a085ece2b2b9271).
Copyright 2026, compose-miuix-ui contributors. See [the Apache 2.0 license](miuix-background-LICENSE.txt).

This Java adaptation evaluates the four moving control points, premultiplied
smoothstep blending, animated value noise, saturation and lightness modulation,
and gradient noise on a small bitmap. It changes the presets, viewport bounds,
timing, dither strength, and final compositing for the ChatGPT Flow module.
The light and dark presets are based on screenshots of the LSPosed About page.

# Miuix original theme

The OS3 shader text in `MiuixOs3Shader.java` is copied verbatim from
[Miuix OS3BgFrag.kt](https://github.com/compose-miuix-ui/miuix/blob/d15a2e270566cab3c5348e2439f9404f3a00681a/example/shared/src/commonMain/kotlin/component/effect/OS3BgFrag.kt).
The four presets in `MiuixOs3Preset.java` come from the same revision of
`BgEffectConfig.kt`. Copyright 2026, compose-miuix-ui contributors.
See [the Apache 2.0 license](miuix-background-LICENSE.txt).

The Android adapter uses RuntimeShader. The default About page profile supplies
the full-size bounds, surface colors, point positions, saturation, lighting and
the four-stage palette cycle. The Miuix theme defaults to one second per second and 100% opacity. Adjustments to its speed and opacity are stored independently from the classic theme.
The Android Canvas and frame-clock adapters connect the effect to ChatGPT's
background and its existing glass layers. The runtime shader repeats the nearest
backdrop edge when a glass surface extends outside the viewport. This theme
needs Android 13 or newer.
