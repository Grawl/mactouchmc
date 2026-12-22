package com.roockydev.mactouchmc.layout;

import com.roockydev.mactouchmc.Icons;
import com.roockydev.mactouchmc.Lang;
import com.roockydev.mactouchmc.MacTouchMC;
import com.roockydev.mactouchmc.TBButton;
import com.roockydev.mactouchmc.components.TBButtonWidget;
import com.roockydev.mactouchmc.config.ConfigParser;
import com.roockydev.mactouchmc.config.ModConfig;
import com.roockydev.mactouchmc.config.TouchBarButtonConfig;
import com.roockydev.mactouchmc.input.VirtualInputHandler;
import com.thizzer.jtouchbar.JTouchBar;
import com.thizzer.jtouchbar.common.Color;
import com.thizzer.jtouchbar.common.ImagePosition;
import com.thizzer.jtouchbar.item.view.TouchBarButton.ButtonType;
import java.util.List;
import java.util.Locale;

public class CustomLayout extends BaseLayout {
  private final MacTouchMC mod;

  public CustomLayout(MacTouchMC mod) {
    super("custom");
    this.mod = mod;
    this.initWidgets();
  }

  private void initWidgets() {
    TBButtonWidget backWidget =
        new TBButtonWidget(
            "back",
            new TBButton(ButtonType.MOMENTARY_PUSH_IN).setTitle(Lang.tr("mactouchmc.button.back")));
    backWidget
        .getView()
        .setAction(view -> LayoutManager.getInstance().setLayout(this.mod.getInGameLayout()));
    this.addWidget(backWidget);
    List<String> defs = ModConfig.getInstance().buttonDefinitions;

    for (int definitionIndex = 0; definitionIndex < defs.size(); definitionIndex++) {
      String def = defs.get(definitionIndex);
      TouchBarButtonConfig btnConfig = ConfigParser.parse(def);
      ButtonType type =
          btnConfig.type == TouchBarButtonConfig.ActionType.TOGGLE
              ? ButtonType.ON_OFF
              : ButtonType.MOMENTARY_PUSH_IN;
      Icons icon = Icons.TOGGLE_HUD;

      try {
        if (btnConfig.icon != null && !btnConfig.icon.isBlank()) {
          icon = Icons.valueOf(btnConfig.icon.trim().toUpperCase(Locale.ROOT));
        }
      } catch (IllegalArgumentException var10) {
      }

      TBButton builder =
          new TBButton(type)
              .setTitle(btnConfig.name)
              .setIcon(icon)
              .setImagePosition(ImagePosition.LEFT);
      Color color = ConfigParser.parseColor(btnConfig.color);
      if (color != null) {
        builder.setColor(color);
      }

      TBButtonWidget widget =
          new TBButtonWidget(
              "custom_"
                  + definitionIndex
                  + "_"
                  + btnConfig.name.toLowerCase(Locale.ROOT).replace(" ", "_"),
              builder);
      int keyId =
          btnConfig.keyId >= 0 && btnConfig.keyId <= TouchBarButtonConfig.MAX_KEY_ID
              ? btnConfig.keyId
              : 0;
      widget
          .getView()
          .setAction(
              view -> {
                VirtualInputHandler.handleButtonPress(keyId, true);
              });
      this.addWidget(widget);
    }
  }

  public void refresh() {
    this.widgets.clear();
    this.touchBar = new JTouchBar();
    this.touchBar.setCustomizationIdentifier("custom");
    this.initWidgets();
  }
}
