// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0
package app.chatgpt.flow;

/** Verbatim Miuix OS3_BG_FRAG body. */
final class MiuixOs3Shader {
    private MiuixOs3Shader() {}

    static final String SOURCE =
            "\n" +
            "    uniform vec2 uResolution;\n" +
            "    uniform float uAnimTime;\n" +
            "    uniform vec4 uBound;\n" +
            "    uniform float uTranslateY;\n" +
            "    uniform vec3 uPoints[4];\n" +
            "    uniform vec2 uPointsAnim[4];\n" +
            "    uniform vec4 uColors[4];\n" +
            "    uniform float uAlphaMulti;\n" +
            "    uniform float uNoiseScale;\n" +
            "    uniform float uPointRadiusMulti;\n" +
            "    uniform float uSaturateOffset;\n" +
            "    uniform float uLightOffset;\n" +
            "\n" +
            "    vec3 rgb2hsv(vec3 c) {\n" +
            "        vec4 K = vec4(0.0, -1.0 / 3.0, 2.0 / 3.0, -1.0);\n" +
            "        vec4 p = mix(vec4(c.bg, K.wz), vec4(c.gb, K.xy), step(c.b, c.g));\n" +
            "        vec4 q = mix(vec4(p.xyw, c.r), vec4(c.r, p.yzx), step(p.x, c.r));\n" +
            "        float d = q.x - min(q.w, q.y);\n" +
            "        float e = 1.0e-10;\n" +
            "        return vec3(abs(q.z + (q.w - q.y) / (6.0 * d + e)), d / (q.x + e), q.x);\n" +
            "    }\n" +
            "\n" +
            "    vec3 hsv2rgb(vec3 c) {\n" +
            "        vec4 K = vec4(1.0, 2.0 / 3.0, 1.0 / 3.0, 3.0);\n" +
            "        vec3 p = abs(fract(c.xxx + K.xyz) * 6.0 - K.www);\n" +
            "        return c.z * mix(K.xxx, clamp(p - K.xxx, 0.0, 1.0), c.y);\n" +
            "    }\n" +
            "\n" +
            "    float hash(vec2 p) {\n" +
            "        vec3 p3 = fract(vec3(p.xyx) * 0.13);\n" +
            "        p3 += dot(p3, p3.yzx + 3.333);\n" +
            "        return fract((p3.x + p3.y) * p3.z);\n" +
            "    }\n" +
            "\n" +
            "    float perlin(vec2 x) {\n" +
            "        vec2 i = floor(x); vec2 f = fract(x);\n" +
            "\n" +
            "        float a = hash(i); float b = hash(i + vec2(1.0, 0.0));\n" +
            "        float c = hash(i + vec2(0.0, 1.0)); float d = hash(i + vec2(1.0, 1.0));\n" +
            "\n" +
            "        vec2 u = f * f * (3.0 - 2.0 * f);\n" +
            "        return mix(a, b, u.x) + (c - a) * u.y * (1.0 - u.x) + (d - b) * u.x * u.y;\n" +
            "    }\n" +
            "\n" +
            "    float gradientNoise(in vec2 uv) {\n" +
            "        return fract(52.9829189 * fract(dot(uv, vec2(0.06711056, 0.00583715))));\n" +
            "    }\n" +
            "\n" +
            "    vec4 main(vec2 fragCoord){\n" +
            "        vec2 vUv = fragCoord/uResolution;\n" +
            "        vUv.y = 1.0-vUv.y;\n" +
            "        vec2 uv = vUv;\n" +
            "        uv -= vec2(0., uTranslateY);\n" +
            "        uv.xy -= uBound.xy;\n" +
            "        uv.xy /= uBound.zw;\n" +
            "\n" +
            "        vec4 color = vec4(0.0);\n" +
            "        float noiseValue = perlin(vUv * uNoiseScale + vec2(-uAnimTime, -uAnimTime));\n" +
            "\n" +
            "        for (int i = 0; i < 4; i++){\n" +
            "            vec4 pointColor = uColors[i];\n" +
            "            pointColor.rgb *= pointColor.a;\n" +
            "            vec2 point = uPointsAnim[i];\n" +
            "            float rad = uPoints[i].z * uPointRadiusMulti;\n" +
            "\n" +
            "            float d = distance(uv, point);\n" +
            "            float pct = smoothstep(rad, 0., d);\n" +
            "            color.rgb = mix(color.rgb, pointColor.rgb, pct);\n" +
            "            color.a = mix(color.a, pointColor.a, pct);\n" +
            "        }\n" +
            "\n" +
            "        float oppositeNoise = smoothstep(0., 1., noiseValue);\n" +
            "        color.rgb /= color.a;\n" +
            "        vec3 hsv = rgb2hsv(color.rgb);\n" +
            "        hsv.y = mix(hsv.y, 0.0, oppositeNoise * uSaturateOffset);\n" +
            "        color.rgb = hsv2rgb(hsv);\n" +
            "        color.rgb += oppositeNoise * uLightOffset;\n" +
            "\n" +
            "        color.a = clamp(color.a, 0., 1.);\n" +
            "        color.a *= uAlphaMulti;\n" +
            "\n" +
            "        color += (10.0 / 255.0) * gradientNoise(fragCoord.xy) - (5.0 / 255.0);\n" +
            "        return vec4(color.rgb * color.a, color.a);\n" +
            "    }\n";

    // Glass surfaces can extend past the scene when an inset or the IME resizes it.
    static final String CLAMPED_SOURCE = SOURCE.replace("vec4 main(vec2 fragCoord){",
            "vec4 main(vec2 fragCoord){\n"
            + "        fragCoord = clamp(fragCoord, vec2(0.0), uResolution);");
}
