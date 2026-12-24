package com.roockydev.mactouchmc.layout;

import com.roockydev.mactouchmc.IconCatalog;
import com.roockydev.mactouchmc.MacTouchMC;
import com.roockydev.mactouchmc.TBButton;
import com.roockydev.mactouchmc.components.TBButtonWidget;
import com.roockydev.mactouchmc.config.ButtonEditorScreen;
import com.roockydev.mactouchmc.config.ColorPickerScreen;
import com.roockydev.mactouchmc.config.ConfigParser;
import com.roockydev.mactouchmc.config.IconPickerScreen;
import com.roockydev.mactouchmc.config.ModConfig;
import com.roockydev.mactouchmc.config.TouchBarButtonConfig;
import com.roockydev.mactouchmc.input.VirtualInputHandler;
import com.thizzer.jtouchbar.JTouchBar;
import com.thizzer.jtouchbar.common.Color;
import com.thizzer.jtouchbar.common.ImagePosition;
import com.thizzer.jtouchbar.item.view.TouchBarButton.ButtonType;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;

/** Custom buttons bar: a close button plus the configured buttons, with labels hidden when the bar is tight. */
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
            new TBButton(ButtonType.MOMENTARY_PUSH_IN)
                .setImage(IconCatalog.popoverCloseImage(this.mod.isPreviewActive()))
                .setImagePosition(ImagePosition.ONLY)
                .setPreferredWidth((int) CustomBarLayout.BACK_WIDTH)
                .setTransparent(true));
    backWidget.getView().setAction(view -> this.mod.leaveBar());
    this.addWidget(backWidget);

    List<TouchBarButtonConfig> configs = new ArrayList<>();
    List<String> names = new ArrayList<>();
    List<Integer> definitionIndexes = new ArrayList<>();
    List<String> definitions = ModConfig.getInstance().buttonDefinitions;
    for (int definitionIndex = 0; definitionIndex < definitions.size(); definitionIndex++) {
      TouchBarButtonConfig config = ConfigParser.parse(definitions.get(definitionIndex));
      if (config.keyId >= 0 && config.keyId <= TouchBarButtonConfig.MAX_KEY_ID) {
        configs.add(config);
        names.add(config.name);
        definitionIndexes.add(definitionIndex);
      }
    }

    CustomBarLayout.Fit fit = CustomBarLayout.fit(names);
    for (int index = 0; index < configs.size(); index++) {
      TouchBarButtonConfig config = configs.get(index);
      ButtonType type =
          config.type == TouchBarButtonConfig.ActionType.TOGGLE
              ? ButtonType.ON_OFF
              : ButtonType.MOMENTARY_PUSH_IN;
      Color bezel = ConfigParser.parseColor(config.color);
      boolean dark = ConfigParser.isLightColor(config.color);
      TBButton builder = new TBButton(type).setImage(IconCatalog.image(config.icon, dark));
      if (fit.mode() == CustomBarLayout.Mode.FULL) {
        builder.setTitle(config.name).setImagePosition(ImagePosition.LEFT);
      } else {
        builder.setImagePosition(ImagePosition.ONLY).setPreferredWidth((int) fit.width(index));
      }

      if (dark) {
        builder.setTitleColor(IconCatalog.DARK_FOREGROUND);
      }

      if (bezel != null) {
        builder.setColor(bezel);
      }

      int keyId = config.keyId;
      int definitionIndex = definitionIndexes.get(index);
      TBButtonWidget widget =
          new TBButtonWidget(
              "custom_" + index + "_" + config.name.toLowerCase(Locale.ROOT).replace(" ", "_"),
              builder);
      widget
          .getView()
          .setAction(view -> this.handleCustomButton(definitionIndex, keyId, config.name));
      this.addWidget(widget);
    }
  }

  /** In the editor and its pickers a custom button opens that button in the editor instead of pressing its key. */
  private void handleCustomButton(int definitionIndex, int keyId, String name) {
    Screen screen = MinecraftClient.getInstance().currentScreen;
    if (screen instanceof ButtonEditorScreen editor) {
      editor.selectButton(definitionIndex);
      return;
    }

    if (screen instanceof IconPickerScreen picker) {
      picker.openButton(definitionIndex);
      return;
    }

    if (screen instanceof ColorPickerScreen picker) {
      picker.openButton(definitionIndex);
      return;
    }

    String feedback = customButtonFeedback(name, screen != null);
    if (feedback != null) {
      this.mod.debugWarn("mactouchmc.message.button", feedback);
    }

    VirtualInputHandler.handleButtonPress(keyId, true);
  }

  /** Action-bar note shown for a custom button in game; silent while a screen such as Controls is open. */
  static String customButtonFeedback(String name, boolean screenOpen) {
    return screenOpen ? null : name;
  }

  public void refresh() {
    this.widgets.clear();
    this.touchBar = new JTouchBar();
    this.touchBar.setCustomizationIdentifier("custom");
    this.initWidgets();
  }
}
