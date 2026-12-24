# Third-party notices

This jar bundles [jTouchBar](https://github.com/Thizzer/jtouchbar) 1.0.0 (`libs/jtouchbar-1.0.0.jar`): the Java classes from Maven Central and the native `libJTouchBar.dylib` library, rebuilt for both x86_64 and arm64 from upstream commit `ee71253df2b49c50dc76b5330dd86648f774c4e6` with `scripts/patches/jtouchbar-button-tweaks.patch` (adds `TouchBarButton.setPreferredWidth`, a per-button title colour, a transparent bezel and clearing the bezel when no colour is set). `scripts/build-jtouchbar.sh` reproduces the library jar. Upstream publishes the library under the MIT License:

```
MIT License

Copyright (c) 2018 - 2019 thizzer.com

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
```

## Lucide Pixel

The 24 px white icon pack comes from [Lucide Pixel](https://github.com/Steellgold/lucide-pixel) (`@lucide-pixel/react` 0.2.3, `lucide_icons.txt`, `assets/mactouchmc/textures/gui/icons/lucide/*.png` and the license text in `assets/mactouchmc/LICENSE-lucide-pixel.txt`). Lucide Pixel is an independent fork of [Lucide](https://lucide.dev) and is distributed under the ISC License; some icons are derived from [Feather Icons](https://feathericons.com) under the MIT License. The PNG files were rendered at 24x24 from the 24px icon nodes with crisp edges and binary transparency; two icons without visible geometry (`ellipse`, `torus`) were omitted. The full license text is included in the jar.
