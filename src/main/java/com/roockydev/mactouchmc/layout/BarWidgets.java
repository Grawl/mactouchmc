package com.roockydev.mactouchmc.layout;

import com.roockydev.mactouchmc.IconCatalog;
import com.roockydev.mactouchmc.MacTouchMC;
import com.roockydev.mactouchmc.TBButton;
import com.roockydev.mactouchmc.components.TBButtonWidget;
import com.roockydev.mactouchmc.config.DefaultTouchBar;
import com.thizzer.jtouchbar.common.ImagePosition;
import com.thizzer.jtouchbar.item.view.TouchBarButton.ButtonType;
import java.util.ArrayList;
import java.util.List;

/** Touch Bar navigation: the three settings-tab buttons and the back cross that leaves a bar. */
final class BarWidgets {
  static final int TAB_WIDTH = 36;
  static final int BACK_WIDTH = (int) CustomBarLayout.BACK_WIDTH;

  private BarWidgets() {}

  /** Buttons for the Buttons, Actions and Debug bars, in settings-tab order. */
  static List<TBButtonWidget> tabs(MacTouchMC mod) {
    List<TBButtonWidget> widgets = new ArrayList<>();
    widgets.add(tab(mod, DefaultTouchBar.CUSTOM, "bar_tab_custom", "lucide:gamepad-2"));
    widgets.add(tab(mod, DefaultTouchBar.ACTIONS, "bar_tab_actions", "lucide:sliders-horizontal"));
    widgets.add(tab(mod, DefaultTouchBar.DEBUG, "bar_tab_debug", "lucide:bug"));
    return widgets;
  }

  private static TBButtonWidget tab(MacTouchMC mod, DefaultTouchBar bar, String id, String icon) {
    TBButtonWidget widget =
        new TBButtonWidget(
            id,
            new TBButton(ButtonType.MOMENTARY_PUSH_IN)
                .setImage(IconCatalog.image(icon))
                .setImagePosition(ImagePosition.ONLY)
                .setPreferredWidth(TAB_WIDTH));
    widget.getView().setAction(view -> mod.showBar(bar));
    return widget;
  }

  /** Gear that opens the mod settings from any bar. */
  static TBButtonWidget settings(MacTouchMC mod) {
    TBButtonWidget widget =
        new TBButtonWidget(
            "mod_settings",
            new TBButton(ButtonType.MOMENTARY_PUSH_IN)
                .setImage(IconCatalog.image("lucide:settings"))
                .setImagePosition(ImagePosition.ONLY)
                .setPreferredWidth(TAB_WIDTH));
    widget.getView().setAction(view -> mod.openSettings());
    return widget;
  }

  /** Circular cross that returns to the menu bar on menu screens and to the hotbar elsewhere. */
  static TBButtonWidget back(MacTouchMC mod) {
    TBButtonWidget widget =
        new TBButtonWidget(
            "bar_back",
            new TBButton(ButtonType.MOMENTARY_PUSH_IN)
                .setImage(IconCatalog.popoverCloseImage())
                .setImagePosition(ImagePosition.ONLY)
                .setPreferredWidth(BACK_WIDTH)
                .setTransparent(true));
    widget.getView().setAction(view -> mod.leaveBar());
    return widget;
  }
}
