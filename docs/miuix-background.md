# Miuix background effect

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
