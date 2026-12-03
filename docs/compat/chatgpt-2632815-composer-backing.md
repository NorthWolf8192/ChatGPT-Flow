# Composer outer backing — 2026-12-03

User screenshot 10653.jpg confirms the 1.0.36 bottom tab bar looks correct, while the full-width black backing around the composer remains. This follow-up preserves the MainTabBar implementation. No on-device LSPosed log has been supplied yet; the following findings are from the original APK's DEX, not observed hook hits.

## Target and provenance

com.openai.chatgpt 1.2026.328 / versionCode 2632815. This is a regression fix for an already supported build, not a new upstream release or newly confirmed Beta. Channel remains unconfirmed for the supplied APKS.

Same verified user-supplied ChatGPT_1.2026.328.apks recorded in preceding audits. Archive SHA-256 5194e319c6d6de6b504b589099a038d722a53821adea17f269c25eb0aa489c66; base SHA-256 4f9f043d852dd27b064d2bb1eed9105487871fc3012cb2c0e9f460d85178a09a, byte-identical to the previously verified APKPure original. Base and three splits passed apksigner against trusted OpenAI signer b24f4bfbb3cf293f938703b9d87027c1102cc36dc4fa206910e08927db40473c. No new upstream APK is inferred from the screenshot.

## Additional DEX findings

Full bodies of odw.invoke, j0e0.u, txg.y, t53.u and uu60.W0 were re-read from the original base.

- odw.invoke(Object,Object) constructs the conversation's composer subtree. It labels several of its layouts ConversationScreenContentScaffold. This is distinct from the outer page scaffold constructed by dfw.g.
- Near the end of odw.invoke, a conditional branch reads ier.c -> rcr.g and calls l8h0.x with the empty modifier and rectangle shape. It then labels that modifier with ConversationScreenContentScaffold through lai0.f and passes it to dvm0.k. The theme-color background here is an independent solid fill; removing the scroll gradient does not remove this background.
- Earlier in the same method, j0e0.u(dep0,ab41,long,boolean,boolean,j7s,int,int) returns a modifier built from txg.y with edge=2, followed by the su60 marker. txg.y appends an elevatedContentGradient Sentry tag and a vu60 element; its node is uu60.
- t53.u uses the string ComposerInputPanel as a feature lookup key through u7f1.Q. Its Sentry tag is literally invoke, not ComposerInputPanel. Therefore recognizing the feature-key string as a layout tag is insufficient for the new panel path.
- Relevant uu60 fields/methods and the shared factory signatures match the existing adapter: o:int, q:boolean, W0(rai0), v1():ab41; vu60 create():cep0/update(cep0); ab41 a():boolean/c():int/d():int. This rules out those particular static signature mismatches, not all possible device/runtime installation failures.

## Change

Hook the verified lai0.f(c7b0,boolean,aep0,String,dep0):dep0 backing-wrapper result on 2632815. Only while composing the verified odw footer wrapper and its String argument is ConversationScreenContentScaffold, retain the original tag and append FlowComposerOuterSurface. This targets the wrapper itself instead of relying on observing its internal Sentry helper call, which may have been inlined. The outer page scaffold and unrelated tags are unchanged. This additional role applies only to that layout's own sufficiently wide background fills (1–600dp high, with scope-coverage checks), including thin inset bands; it never propagates to child buttons, text or content. The fill uses the project's existing shared flow-background frosted renderer. Existing masks, filtered paints and subpixel strokes remain excluded.

Also collect gradient ownership directly from j0e0.u's result in the footer scope, supplementing txg.y interception. Resolve a drawing fallback's layout from the actual uu60 node when a parent drawing context is current or absent, rather than testing ancestry on that parent. No global removal of all gradients is introduced.

New one-time diagnostics: Composer outer backing drawn; Composer scroll edge intercepted; Composer scroll edge draw adapter installed for build. These distinguish the remaining solid backing from gradient interception on a phone.

## Validation and limitations

Module 1.0.37 (38). build.py --debug runs all five project checks; added regression cases cover footer-only tagging, preserved outer page/old builds/MainTabBar/scrims, own-node-only material ownership, thin/expanded/density-adjusted backing, full-page rejection, and retained controls/strokes/low-alpha paints. Local compilation, assembled APK, ZIP/source identity and apksigner are checked. PR build must succeed before expected-head-SHA merge; main signed release is verified afterward.

No connected Android/LSPosed runtime is available. The user's bottom-tab success is observed feedback for 1.0.36, not proof of the new composer change. Final black-mask removal, hook hits, dark/light themes, expanded input and keyboard transitions remain unverified on the phone. Material blur remains the existing flow-background blur, not whole-chat UI sampling.
