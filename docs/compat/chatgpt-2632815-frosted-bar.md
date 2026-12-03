# Actual bottom bar and composer material — 2026-12-03

## Scope and original APK

Follow-up to user screenshot 10649.jpg: a black strip remains above the tabs and clear chat text appears behind tab icons. Target is original com.openai.chatgpt 1.2026.328 (2632815), with the server-enabled bottom navigation. This is a visual regression fix for an already supported versionCode, not a newly detected stable/Beta release. No channel inference is made from the version string.

User-supplied ChatGPT_1.2026.328.apks SHA-256: 5194e319c6d6de6b504b589099a038d722a53821adea17f269c25eb0aa489c66.
Base APK SHA-256: 4f9f043d852dd27b064d2bb1eed9105487871fc3012cb2c0e9f460d85178a09a, byte-identical to the previously verified original APKPure 2632815. The base and all three splits passed apksigner verification against original OpenAI signer SHA-256 b24f4bfbb3cf293f938703b9d87027c1102cc36dc4fa206910e08927db40473c. See preceding 2632815 audits for provenance. No new APK download is needed for this same build.

## Additional DEX evidence

The earlier audit covered rhm0.a (MainTabBarHost solid background) and qhm0.invoke -> j0e0.M (cached host gradient). It missed a separate background inside cim0.c:

- cim0.c(vm00,ArrayList,gim0,Function1,dep0,sm91,boolean,Function1,Function3,j7s,int,int) labels multiple layouts MainTabBar.
- The same method builds a 17-stop brush from the theme rcr.g background color via z12.p, sets fillMaxWidth with foundation/layout/b.g, fixes its height to float 20 (dp) using foundation/layout/b.i, and applies l8h0.w (brush background). It then draws that tagged layout through f741.x.
- A following MainTabBar layout uses l8h0.x (solid background). Both occur independently of the audited host cached draw.
- Therefore clearing only the host fade cannot remove every bottom strip. A shader-backed fill is also excluded by the existing solid-fill-only paint guard.

## Changes

1. Classify MainTabBar itself as a navigation-bar material, bounded to a full-width bar at most 180dp tall. Never inherit this role into child layouts: native icon vectors and selected tab pills retain their drawing.
2. Inject the existing GlassRenderer as a backing on actual MainTabBar layouts, including layouts without a solid fill. The backing draws before tab content, covers readable chat text underneath, and uses the shared blurred FlowRenderer plus tint.
3. Permit SRC_OVER shader paints only for geometrically complete MainTabBar or INPUT panels on build 2632815; existing rect/round-rect/path clipping is retained. Non-convex paths, strokes, color filters, blend masks, small icons and unrelated message gradients keep their original path.
4. Deoptimize the verified cim0.c caller so its Sentry tag hook can run. Old build mapping and paint rules remain unchanged (new role and shader acceptance are gated to 2632815).
5. Log once for the bar backing and shader-panel replacement, so a phone log can verify actual execution.

Material scope: this reuses the project's existing blurred **flow background** renderer. It is not a capture/blur of the whole chat UI. No PixelCopy, screenshot feedback, duplicate chat drawing or keyboard hooks are added. Foreground input text, buttons and tabs remain sharp.

## Validation

Project build.py --debug runs all five existing Java checks, including added geometry/ownership cases for the 20dp gradient, actual bar, expanded composer, selected pill, icon/stroke exclusions, non-bar page and unrelated scrims. Local module compilation, APK assembly, ZIP/source integrity and apksigner checks are performed. GitHub Actions build is required before an expected-head-SHA merge; main signing/release is checked after merge.

No connected Android/LSPosed runtime is available. Hook hit logs, light/dark mode, home/chat, keyboard transition, scrolling, multiline input and the final screenshot appearance still require phone validation. Compilation and policy tests do not establish visual success.
