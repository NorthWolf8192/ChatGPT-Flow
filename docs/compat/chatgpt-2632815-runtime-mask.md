# Navigation mask runtime matching — 2026-12-03

User reports unchanged black strip on 1.0.34 with screenshots 10645.jpg and 10646.jpg. No device logs or connected Android runtime are available. This is a follow-up to the verified original 2632815 recorded in the two preceding audits; no new upstream channel/build is inferred.

Re-read full DEX instructions from the byte-identical uploaded original base:
- j0e0.M(dep0,long,c7b0) allocates k8b with discriminator a=0 and appends it through u7f1.v (drawWithCache).
- wpc.r holds the original cache builder Function1. wpc.W0(rai0) invokes a cached draw result via ypc.b -> ps.b -> Function1.invoke.
- The k8b cache-building branch computes density*4, creates a brush via j0e0.d0 and installs l8b(a=0,...). The draw callback translates by the negative offset, draws the brush, then restores the translation.
- qhm0.invoke labels the containing modifier MainTabBarHost before applying j0e0.M.

Previous versions recognized this cache draw only through construction-time element registration. Whether registration actually failed on the user's phone is unconfirmed. 1.0.35 (36) adds an independent draw-time match: wpc.r must have exact class k8b, discriminator zero, and an attached MainTabBarHost ancestor (bounded 32-level traversal). Only that verified callback path can supplement registration. Existing unrelated cache builders/variants keep original drawing. Module-disabled drawing still proceeds unchanged; content drawing is preserved.

One-time diagnostics distinguish adapter installation, factory scope, unmatched host ancestry, and actual draw interception (registered/exact). These allow an on-device LSPosed log to confirm or reject the proposed path instead of claiming visual success from compilation alone. Existing surface/IME rules and build mappings are retained.

Validation uses original DEX fields/methods plus five project tests and local debug/CI/released APK checks. Runtime interception and screenshot appearance remain unverified without the user's device. If black strip persists, the LSPosed ChatGPTFlow log containing Navigation cached mask diagnostics is the minimum next evidence needed.
