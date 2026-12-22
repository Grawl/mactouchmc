package com.roockydev.mactouchmc.layout;

import com.roockydev.mactouchmc.Icons;
import com.roockydev.mactouchmc.Lang;
import com.roockydev.mactouchmc.MacTouchMC;
import com.roockydev.mactouchmc.TBButton;
import com.roockydev.mactouchmc.components.TBButtonWidget;
import com.thizzer.jtouchbar.common.ImagePosition;
import com.thizzer.jtouchbar.item.view.TouchBarButton.ButtonType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.ScreenshotRecorder;

/** Buttons shown inside the "•••" popover in game: the buttons panel, HUD toggle and screenshot. */
public class ActionsLayout extends BaseLayout {
  private final MinecraftClient mcc = MinecraftClient.getInstance();
  private final MacTouchMC mod;

  public ActionsLayout(MacTouchMC mod) {
    super("actions");
    this.mod = mod;
    this.initWidgets();
  }

  private void initWidgets() {
    TBButton customBuilder =
        new TBButton(ButtonType.MOMENTARY_PUSH_IN).setTitle(Lang.tr("mactouchmc.button.custom"));
    TBButtonWidget customWidget = new TBButtonWidget("custom_menu", customBuilder);
    customWidget
        .getView()
        .setAction(
            view -> {
              this.mod.getCustomLayout().refresh();
              LayoutManager.getInstance().setLayout(this.mod.getCustomLayout());
            });
    this.addWidget(customWidget);
    TBButton hudBuilder =
        new TBButton(ButtonType.MOMENTARY_PUSH_IN)
            .setIcon(Icons.TOGGLE_HUD)
            .setImagePosition(ImagePosition.ONLY);
    TBButtonWidget hudWidget = new TBButtonWidget("toggle_hud", hudBuilder);
    TBButton.setActive(hudWidget.getView(), this.mcc.options.hudHidden);
    hudWidget
        .getView()
        .setAction(
            view -> {
              boolean hidden = !this.mcc.options.hudHidden;
              this.mcc.options.hudHidden = hidden;
              TBButton.setActive(hudWidget.getView(), hidden);
            });
    this.addWidget(hudWidget);
    TBButton screenshotBuilder =
        new TBButton(ButtonType.MOMENTARY_PUSH_IN)
            .setTitle(Lang.tr("mactouchmc.button.screenshot"))
            .setIcon(Icons.SCREENSHOT)
            .setImagePosition(ImagePosition.ONLY);
    TBButtonWidget screenshotWidget = new TBButtonWidget("screenshot", screenshotBuilder);
    screenshotWidget
        .getView()
        .setAction(
            view ->
                ScreenshotRecorder.saveScreenshot(
                    this.mcc.runDirectory,
                    this.mcc.getFramebuffer(),
                    text ->
                        this.mcc.execute(() -> this.mcc.inGameHud.getChatHud().addMessage(text))));
    this.addWidget(screenshotWidget);
  }
}
