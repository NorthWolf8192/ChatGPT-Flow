# Liquid Glass experimental preview

References: https://github.com/bilalgursen/liquid-glass/blob/main/src/components/liquid-glass/engine.ts (blob 4bc0db781272fc6697fe35e4310e7cedfaf6234a). The AGSL implementation is independently adapted to the existing background shader. Preview 3 uses rate-limited, half-resolution PixelCopy samples around supported controls to refract nearby window content. Samples remain in memory, are cleared on pause, and secure windows are skipped. No files, logs, or network transmission of pixels. Android 13+; otherwise original frost. Preview 3 records the active draw subtree into a window overlay RenderNode, using the existing spring for visual translation and scaling. Hit testing remains in the original Compose layout. Actual rendering is device-dependent. Menu cohesion is not implemented. The experimental APK uses a separate application ID; disable the stable module while testing.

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
