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
  static final int BACK_WIDTH = 40;

  private BarWidgets() {}

  /** Buttons for the Buttons, Actions and Debug bars, in settings-tab order. */
  static List<TBButtonWidget> tabs(MacTouchMC mod, DefaultTouchBar active) {
    List<TBButtonWidget> widgets = new ArrayList<>();
    widgets.add(tab(mod, active, DefaultTouchBar.CUSTOM, "bar_tab_custom", "pixel:gamepad"));
    widgets.add(
        tab(mod, active, DefaultTouchBar.ACTIONS, "bar_tab_actions", "pixel:sliders-horizontal"));
    widgets.add(tab(mod, active, DefaultTouchBar.DEBUG, "bar_tab_debug", "pixel:bug"));
    return widgets;
  }

  private static TBButtonWidget tab(
      MacTouchMC mod, DefaultTouchBar active, DefaultTouchBar bar, String id, String icon) {
    TBButtonWidget widget =
        new TBButtonWidget(
            id,
            new TBButton(ButtonType.MOMENTARY_PUSH_IN)
                .setImage(IconCatalog.image(icon))
                .setImagePosition(ImagePosition.ONLY)
                .setPreferredWidth(TAB_WIDTH));
    TBButton.setActive(widget.getView(), bar == active);
    widget.getView().setAction(view -> mod.showBar(bar));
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
