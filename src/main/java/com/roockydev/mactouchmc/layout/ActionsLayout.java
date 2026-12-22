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
import net.minecraft.command.DefaultPermissions;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Quick actions in the "•••" popover: HUD, screenshot, game mode and the F3 actions useful mid-game. */
public class ActionsLayout extends BaseLayout {
  private static final int BUTTON_WIDTH = 40;
  private final MacTouchMC mod;
  private final MinecraftClient mcc = MinecraftClient.getInstance();
  private TBButtonWidget renderDistanceWidget;
  private boolean renderDistanceDecrease;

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
              this.mod.debugWarn(
                  hidden ? "mactouchmc.message.hud_hidden" : "mactouchmc.message.hud_shown");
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
                        this.mcc.execute(
                            () -> {
                              this.mcc.inGameHud.getChatHud().addMessage(text);
                              this.mcc.inGameHud.setOverlayMessage(text, false);
                            })));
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
    clearChatWidget
        .getView()
        .setAction(
            view -> {
              this.mcc.inGameHud.getChatHud().clear(true);
              this.mod.debugWarn("mactouchmc.message.chat_cleared");
            });
    this.addWidget(clearChatWidget);

    this.renderDistanceWidget = this.iconButton("cycle_render_distance", "pixel:expand");
    this.renderDistanceWidget
        .getView()
        .setAction(
            view -> {
              SimpleOption<Integer> option = this.mcc.options.getViewDistance();
              int next = nextRenderDistance(option.getValue(), this.renderDistanceDecrease);
              option.setValue(next);
              this.mod.debugWarn("mactouchmc.message.render_distance", next);
            });
    this.addWidget(this.renderDistanceWidget);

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

    TBButtonWidget gameModeWidget = this.iconButton("cycle_gamemode", "pixel:shuffle");
    gameModeWidget
        .getView()
        .setAction(
            view -> {
              if (this.mcc.player != null) {
                if (!this.mcc
                    .player
                    .getPermissions()
                    .hasPermission(DefaultPermissions.GAMEMASTERS)) {
                  this.mod.debugWarn("debug.creative_spectator.error");
                } else {
                  String target = nextGamemode(this.mcc.player.isCreative());
                  this.mcc.player.networkHandler.sendChatCommand("gamemode " + target);
                  this.mod.debugWarn(
                      "mactouchmc.message.gamemode", Text.translatable("gameMode." + target));
                }
              }
            });
    this.addWidget(gameModeWidget);
  }

  /** Switches the render-distance button to decrease with the opposite icon while Shift is held. */
  public void updateModifiers() {
    long window = this.mcc.getWindow() == null ? 0L : this.mcc.getWindow().getHandle();
    if (window == 0L || this.renderDistanceWidget == null) {
      return;
    }

    boolean shift =
        GLFW.glfwGetKey(window, GLFW.GLFW_KEY_LEFT_SHIFT) == GLFW.GLFW_PRESS
            || GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
    if (shift == this.renderDistanceDecrease) {
      return;
    }

    this.renderDistanceDecrease = shift;
    this.renderDistanceWidget.getView().setImage(IconCatalog.image(renderDistanceIcon(shift)));
  }

  /** Next render distance for a tap: +1 normally, -1 with Shift; wraps between 2 and 32. */
  static int nextRenderDistance(int current, boolean decrease) {
    if (decrease) {
      return current <= 2 ? 32 : current - 1;
    }

    return current >= 32 ? 2 : current + 1;
  }

  /** Gamemode to switch to: creative and spectator alternate. */
  static String nextGamemode(boolean creative) {
    return creative ? "spectator" : "creative";
  }

  /** Icon that matches the current render-distance action. */
  static String renderDistanceIcon(boolean decrease) {
    return decrease ? "pixel:collapse" : "pixel:expand";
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
