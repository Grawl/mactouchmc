package com.roockydev.mactouchmc.config;

import net.minecraft.client.gui.DrawContext;

/** Small drawing helpers shared by the editor screens. */
final class UiDraw {
  private UiDraw() {}

  /** Draws a rectangular outline of {@code thickness} pixels inside the given bounds. */
  static void outline(DrawContext context, int x, int y, int width, int height, int thickness) {
    context.fill(x, y, x + width, y + thickness, 0xFFFFFFFF);
    context.fill(x, y + height - thickness, x + width, y + height, 0xFFFFFFFF);
    context.fill(x, y, x + thickness, y + height, 0xFFFFFFFF);
    context.fill(x + width - thickness, y, x + width, y + height, 0xFFFFFFFF);
  }
}
