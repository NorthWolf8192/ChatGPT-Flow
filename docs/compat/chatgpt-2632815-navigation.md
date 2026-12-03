# 2632815 redesigned bottom navigation — 2026-12-03

User supplied ChatGPT_1.2026.328.apks and screenshot 10621.jpg. Archive SHA256 5194e319c6d6de6b504b589099a038d722a53821adea17f269c25eb0aa489c66. Actual base manifest com.openai.chatgpt / 1.2026.328 / 2632815. Base SHA256 4f9f043d852dd27b064d2bb1eed9105487871fc3012cb2c0e9f460d85178a09a is byte-identical to the previously audited original. Base and arm64_v8a / xxhdpi / zh splits all pass apksigner verify; APK signer SHA256 b24f4bfbb3cf293f938703b9d87027c1102cc36dc4fa206910e08927db40473c matches the trusted original. This upload does not establish a Play stable/Beta channel.

Baseline main 0733f1e1ce130921ed83d037434a98397c510c7a already recognizes this build. The screenshot shows newly enabled bottom tabs, rather than a changed package version. DEX inspection identifies a separate drawing path missed by the old footer adapter:

- rhm0.a(fy31,ym61,dim0,j7s,int) attaches MainTabBarHost and draws its own theme background via l8h0.x(dep0,long,n061).
- qhm0.invoke(Object,Object,Object) attaches MainTabBarHost to the bottom-aligned container and calls j0e0.M(dep0,long,c7b0).
- j0e0.M creates k8b and appends a draw-with-cache element via u7f1.v. This is independent of the uu60 scroll fade path. The n660 element creates/updates wpc; wpc.W0(rai0) draws its cached callback.
- cim0.d attaches MainTabBarContent and calls cim0.c for tab layout, icons and selection. These are retained.

Module 1.0.33 (34) adds a NAVIGATION_HOST role only for MainTabBarHost's own node. The role never inherits into descendant pages, cards or icon nodes. Full-coverage opaque host surfaces use existing glass material; geometry guards preserve glyphs, selected tab pills and translucent decorations.

The qhm0 scope records only newly added n660 elements from j0e0.M (identity difference from input modifier). FooterGradientRegistry binds those elements to created/updated wpc nodes and removes ownership on unrelated reuse. At draw time, only owned nodes with effects collecting bypass the cached mask and invoke rai0.a() to preserve content. Disabling effects runs the original cached drawing, allowing live preference changes without deleting modifiers. Owned nodes are tracked for invalidation; registries clear on destruction. rhm0 and qhm0 are deoptimized for their intercepted drawing/tag calls. New hooks are installed only when their build aliases exist; previous build mappings are retained.

Validation: original archive/signatures verified; retained DEX fingerprints and instruction references resolve all added descriptors. Project build runs all five tests; GlassPolicyTest now covers host-only role inheritance, full host and bottom-strip bounds, icon/selected-pill/translucent exclusions. Existing registry tests cover unrelated gradients and node reuse. Local debug APK ZIP, manifest, signature and embedded-source checks precede publication; CI and signed Release checks are recorded in the PR.

No Android/LSPosed device is connected. Actual visual removal of the reported mask, bottom-tab transitions, keyboard behavior and on-device effect toggling remain unverified.
