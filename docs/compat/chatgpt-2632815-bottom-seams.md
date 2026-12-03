# 2632815 bottom seams follow-up — 2026-12-03

Baseline 7c82a243cf837ea4cb5080db9e9672918bc3d171 (module 1.0.33). User screenshots 10633.jpg / 10635.jpg show residual composer/IME edge seams and an opaque strip between composer and tabs. Uses the same verified user-supplied original APK recorded in chatgpt-2632815-navigation.md; no additional upstream build/channel is inferred.

The previous host material required height >=28dp and nearly full scope height. This excludes a 1–24dp full-width band even inside an otherwise matched host. The revised policy accepts opaque full-width bands down to 1dp on the host's own node, including a band inside a taller scope. It retains width/alpha limits, subpixel stroke exclusion, own-node-only inheritance, icon and selection-pill protection. ComposerInputPanelHost gets the same backing-only role; ComposerInputPanel gets the existing input role.

Actual 2632815 DEX page tags/calls inspected:
- wln1.a: ComposerInputPanelHost; t53.u: ComposerInputPanel.
- sg0.t: NovaConversationHomeFeedContent; rol.invoke(Object,Object): NovaHomeKeyboardTransition.
- pdl1.a: ConversationHomeFeedContent and two txg.y gradients.
- ren1.d(int,j7s,dep0,ab41): DotsNavigationBarScrim, builds txg.y with its scroll state.

Root boundary recognition now includes the exact new home/feed/keyboard tags. The navigation scrim is scoped explicitly while constructing its gradient; its exact tag no longer requires a legacy conversation draw node. Other Scrim tags, settings and menus remain excluded. Deoptimization covers the newly audited home/input panel callers.

Optional IME compatibility previously required an attached legacy conversation scaffold. When that scaffold is absent, 328 now checks attached tracked draw nodes for an exact home root ancestor. This uses a bounded ancestor walk and a per-frame cache, reset on settings change/destruction. Master enable, IME preference, resumed lifecycle, IME visibility and window-focus conditions still apply. No new setting is enabled automatically.

Module 1.0.34 (35). Regression cases cover a thin strip inside a taller nav node, full-height panel keyboard boundary, all exact root tags, unrelated sheet scrims, scope/alpha limits and preserved glyphs/pills. Build runs the five project tests; local and released APK integrity, manifest, signatures and embedded source are checked. CI and release outcomes are recorded in the PR.

No LSPosed device is connected. These changes address statically identified omissions; screenshot appearance and keyboard transitions still require on-device verification. Input-method-owned rounded corners cannot be established from ChatGPT DEX or changed by these app-side hooks.
