package com.roockydev.mactouchmc.layout;

import com.roockydev.mactouchmc.IconCatalog;
import com.roockydev.mactouchmc.MacTouchMC;
import com.roockydev.mactouchmc.TBButton;
import com.roockydev.mactouchmc.components.TBButtonWidget;
import com.thizzer.jtouchbar.common.ImagePosition;
import com.thizzer.jtouchbar.item.view.TouchBarButton.ButtonType;
import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.text.Text;

/** Quick actions in the "•••" popover: HUD, screenshot and the F3 actions that are useful mid-game. */
public class ActionsLayout extends BaseLayout {
  private static final int BUTTON_WIDTH = 40;
  private final MacTouchMC mod;
  private final MinecraftClient mcc = MinecraftClient.getInstance();

  public ActionsLayout(MacTouchMC mod) {
    super("actions");
    this.mod = mod;
    this.initWidgets();
  }

  private void initWidgets() {
    TBButtonWidget hudWidget = this.iconButton("toggle_hud", "pixel:eye");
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

    TBButtonWidget screenshotWidget = this.iconButton("screenshot", "pixel:camera");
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

    TBButtonWidget copyLocationWidget = this.iconButton("copy_location", "pixel:map-pin");
    copyLocationWidget
        .getView()
        .setAction(
            view -> {
              if (this.mcc.player != null) {
                String coordinates =
                    String.format(
                        Locale.ROOT,
                        "%.2f %.2f %.2f",
                        this.mcc.player.getX(),
                        this.mcc.player.getY(),
                        this.mcc.player.getZ());
                this.mcc.keyboard.setClipboard(coordinates);
                this.mcc.player.sendMessage(
                    Text.translatable("mactouchmc.message.copied_location", coordinates), true);
              }
            });
    this.addWidget(copyLocationWidget);

    TBButtonWidget clearChatWidget = this.iconButton("clear_chat", "pixel:trash");
    clearChatWidget.getView().setAction(view -> this.mcc.inGameHud.getChatHud().clear(true));
    this.addWidget(clearChatWidget);

    TBButtonWidget renderDistanceWidget = this.iconButton("cycle_render_distance", "pixel:expand");
    renderDistanceWidget
        .getView()
        .setAction(
            view -> {
              SimpleOption<Integer> option = this.mcc.options.getViewDistance();
              int next = option.getValue() >= 32 ? 2 : option.getValue() + 1;
              option.setValue(next);
              this.mod.debugWarn("mactouchmc.message.render_distance", next);
            });
    this.addWidget(renderDistanceWidget);

    TBButtonWidget tooltipsWidget = this.iconButton("advanced_tooltips", "pixel:info-box");
    TBButton.setActive(tooltipsWidget.getView(), this.mcc.options.advancedItemTooltips);
    tooltipsWidget
        .getView()
        .setAction(
            view -> {
              boolean enabled = !this.mcc.options.advancedItemTooltips;
              this.mcc.options.advancedItemTooltips = enabled;
              TBButton.setActive(tooltipsWidget.getView(), enabled);
              this.mod.debugWarn(
                  enabled ? "debug.advanced_tooltips.on" : "debug.advanced_tooltips.off");
            });
    this.addWidget(tooltipsWidget);

    TBButtonWidget autoPauseWidget = this.iconButton("auto_pause", "pixel:pause");
    TBButton.setActive(autoPauseWidget.getView(), this.mcc.options.pauseOnLostFocus);
    autoPauseWidget
        .getView()
        .setAction(
            view -> {
              boolean enabled = !this.mcc.options.pauseOnLostFocus;
              this.mcc.options.pauseOnLostFocus = enabled;
              TBButton.setActive(autoPauseWidget.getView(), enabled);
              this.mod.debugWarn(enabled ? "debug.pause_focus.on" : "debug.pause_focus.off");
            });
    this.addWidget(autoPauseWidget);
  }

  private TBButtonWidget iconButton(String id, String icon) {
    TBButton builder =
        new TBButton(ButtonType.MOMENTARY_PUSH_IN)
            .setImage(IconCatalog.image(icon))
            .setImagePosition(ImagePosition.ONLY)
            .setPreferredWidth(BUTTON_WIDTH);
    return new TBButtonWidget(id, builder);
  }
}
