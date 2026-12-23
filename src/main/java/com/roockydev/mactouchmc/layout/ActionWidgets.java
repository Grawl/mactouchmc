package com.roockydev.mactouchmc.layout;

import com.roockydev.mactouchmc.IconCatalog;
import com.roockydev.mactouchmc.TBButton;
import com.roockydev.mactouchmc.components.TBButtonWidget;
import com.roockydev.mactouchmc.config.ActionButton;
import com.thizzer.jtouchbar.common.ImagePosition;
import com.thizzer.jtouchbar.item.view.TouchBarButton.ButtonType;

/** Factory for the 40pt icon-only button of a built-in action. */
final class ActionWidgets {
  static final int BUTTON_WIDTH = 40;

  private ActionWidgets() {}

  static TBButtonWidget create(ActionButton action) {
    TBButton builder =
        new TBButton(ButtonType.MOMENTARY_PUSH_IN)
            .setImage(IconCatalog.image(action.icon()))
            .setImagePosition(ImagePosition.ONLY)
            .setPreferredWidth(BUTTON_WIDTH);
    return new TBButtonWidget(action.id(), builder);
  }
}
