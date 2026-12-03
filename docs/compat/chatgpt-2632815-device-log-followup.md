# Composer runtime container matching — 2026-12-03

## Evidence supplied by the device

User supplied LSPosed_20261203_202849.zip after 1.0.37. The original archive remains private; this audit records only module diagnostics relevant to the regression, not device properties, other apps' logs or the full archive.

The latest verbose segment contains two ChatGPT initializations at 20:26:57 and 20:27:35 (device time). Both sequences include:

- Navigation cached mask draw adapter installed for build 2632815
- Composer outer backing adapter installed for build 2632815
- Composer scroll edge draw adapter installed for build 2632815
- Navigation fade factory observed; hostScope=true
- Navigation cached mask intercepted; registered=true, exact=true
- Bottom navigation frosted backing drawn
- Composer scroll edge intercepted

Neither sequence contains Composer outer backing drawn or a Frosted shader panel drawn marker. No ChatGPTFlow installation/drawing exception appears in these sequences. The log therefore confirms new code loaded, navigation handling executed and a shared scroll-edge interception executed. It does not establish which remaining native background caused the black strip; missing backing-draw markers can result from construction scope, tagging, geometry or paint eligibility. We do not treat lack of a marker as proof that the underlying composable was never invoked.

The 1.0.28 initialization message was a literal in FlowModule.java, independent of APK version metadata. The new adapter markers are present only in newer source. Fix this diagnostic identity separately from the rendering change.

## APK and DEX basis

Original com.openai.chatgpt 1.2026.328, versionCode 2632815, as reported by the device adapter and verified supplied APK. This is a regression follow-up, not a newly detected upstream build. Stable/Beta provenance remains unconfirmed for this APK; do not infer a channel from its version string.

Same original APKS from preceding audits: archive SHA-256 5194e319c6d6de6b504b589099a038d722a53821adea17f269c25eb0aa489c66; base SHA-256 4f9f043d852dd27b064d2bb1eed9105487871fc3012cb2c0e9f460d85178a09a, byte-identical to the previously verified APKPure original. Base and all three splits passed apksigner against trusted OpenAI signer b24f4bfbb3cf293f938703b9d87027c1102cc36dc4fa206910e08927db40473c.

The DEX call index confirms dfw.a (conversation bottom-area composable) constructs the actual ConversationBottomArea Sentry modifier; nqs.invoke also constructs a Composer tag. These existing native container tags can be read from attached LayoutNode modifiers at draw time, independently of the previous lai0.f construction scope. Feature query keys such as ComposerInputPanel and NovaConversationHomeFeedContent are not assumed to be Sentry layout tags.

## Changes in 1.0.38 / 39

- Give the actual ConversationBottomArea its own frosted backing on 2632815 and deoptimize its verified dfw.a caller so the Sentry insertion hook can be observed. Its own measured background is bounded to 1–600dp height; the role does not propagate into child controls. The previously working MainTabBar implementation is retained.
- At draw time, inspect currently unhandled neutral background fills (solid or native LinearGradient) close to the bottom of the viewport. Replacement requires a known composer container in attached node ancestry, full viewport width within margins, height 1–220dp, opaque neutral paint, normal SRC_OVER fill, no color filter, and a permitted role. This supplements factory ownership/tag interception instead of globally erasing every dark rectangle.
- Retain rounded-rectangle and convex-path clipping. Menus, scrims, buttons, selected tabs, the already fixed navigation role, chromatic/low-alpha paints, subpixel strokes, top bars and full-screen layers are excluded. A whole conversation page root alone never establishes composer ownership, preventing message/code-block backgrounds from becoming fallback targets.
- When a geometrically eligible bottom fill has no known composer ancestor, leave its original drawing untouched and report at most six distinct layout signatures. Diagnostics contain layout tags, node type, bounds and shader type, not chat text or screenshots. Matching and backing injection have distinct one-time hit markers.
- Generate BuildInfo.VERSION from package/apktool.yml in build.py and use it in initialization logs, removing the stale 1.0.28 literal. Generated source is included in the module source archive for inspection.

## Validation scope

Local build.py --debug runs the five project checks with additional container/role/geometry exclusions. APK assembly, signature, ZIP, embedded-source identity and generated runtime version text are checked. The latest PR head must pass Build ChatGPT Flow / build before expected-head-SHA merge; main signing/release and downloaded APK are checked afterward.

The supplied device log validates execution of 1.0.37 installation, navigation and scroll-edge paths only. No 1.0.38 phone execution or screenshot exists yet. The new container matching, final black-strip removal, home/chat, keyboard and theme transitions still require on-device confirmation. Material remains the project's shared flow-background blur, not whole-chat content capture.
