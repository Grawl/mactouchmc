package com.roockydev.mactouchmc.layout;

import com.roockydev.mactouchmc.IconCatalog;
import com.roockydev.mactouchmc.TBButton;
import com.roockydev.mactouchmc.components.TBButtonWidget;
import com.roockydev.mactouchmc.config.ActionButton;
import com.thizzer.jtouchbar.common.ImagePosition;
import com.thizzer.jtouchbar.item.view.TouchBarButton.ButtonType;

/** Factory for an icon-only built-in action button; the default width is 40 pt and callers can request a compact width. */
final class ActionWidgets {
  static final int BUTTON_WIDTH = 40;

  private ActionWidgets() {}

  static TBButtonWidget create(ActionButton action) {
    return create(action, BUTTON_WIDTH);
  }

  static TBButtonWidget create(ActionButton action, int preferredWidth) {
    TBButton builder =
        new TBButton(ButtonType.MOMENTARY_PUSH_IN)
            .setImage(IconCatalog.image(action.icon()))
            .setImagePosition(ImagePosition.ONLY)
            .setPreferredWidth(preferredWidth);
    return new TBButtonWidget(action.id(), builder);
  }
}
