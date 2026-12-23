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

## Pixelarticons

Button, editor and popover icons include the [Pixelarticons](https://github.com/halfmage/pixelarticons) pack; Minecraft item icons and hotbar icons are rendered from Minecraft item models, and the circular close button is drawn in code (`pixel_icons.txt` and `assets/mactouchmc/textures/gui/icons/pixel/*.png`); the old built-in icons were removed and their config names are mapped to pack icons. Used under the MIT License:

```
MIT License

Copyright (c) 2019 Gerrit Halfmann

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

## Material Design Icons

The 48 px white icon pack comes from [Material Design Icons](https://github.com/Templarian/MaterialDesign) by Pictogrammers (`mdi_icons.txt`, `assets/mactouchmc/textures/gui/icons/mdi/*.png` and the license texts in `assets/mactouchmc/LICENSE-mdi.txt`). Upstream package metadata declares Apache-2.0 while the repository ships the Pictogrammers Free License; `LICENSE-mdi.txt` includes the source header, the Pictogrammers notice and the full Apache License 2.0 text. The icons are rasterized from the `@mdi/svg` 7.4.47 package.
