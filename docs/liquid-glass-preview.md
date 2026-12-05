# Liquid Glass experimental preview

Preview 4 replaces the preview 3 PixelCopy path with a GPU-only Android 13+ RenderEffect. The activity content View's RenderNode supplies the shader input; supported small Compose control fills are omitted from that scene. The shader applies bounded signed-distance lenses, refraction, dispersion and rim lighting. Geometry updates during the existing spring animation. The dragged subtree is recorded to a separate decor overlay above the content View, so the effect samples the scene without the moving foreground. Stationary foreground icons remain in the content scene; the center of stationary lenses is preserved. This is an experimental integration, not a fully separated native compositor. Maximum 12 concurrent lenses. Popup windows and unsupported view hierarchies use the existing backdrop fallback. No screenshot API or pixel readback is used. Android 12L uses original frost. No release signing, main branch merge or device validation.

Reference: https://github.com/bilalgursen/liquid-glass/blob/main/src/components/liquid-glass/engine.ts (blob 4bc0db781272fc6697fe35e4310e7cedfaf6234a). Independently adapted AGSL implementation.

## Upstream license

MIT License

Copyright (c) 2026 Bilal Abdullah Gürşen

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
