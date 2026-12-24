package com.roockydev.mactouchmc.layout;

import com.roockydev.mactouchmc.IconCatalog;
import com.roockydev.mactouchmc.MacTouchMC;
import com.roockydev.mactouchmc.TBButton;
import com.roockydev.mactouchmc.components.TBButtonWidget;
import com.roockydev.mactouchmc.config.ActionButton;
import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.command.DefaultPermissions;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Quick actions in the "•••" popover: HUD, screenshot, game mode and the F3 actions useful mid-game. */
public class ActionsLayout extends BaseLayout {
  private final MacTouchMC mod;
  private final MinecraftClient mcc = MinecraftClient.getInstance();
  private TBButtonWidget backWidget;
  private TBButtonWidget renderDistanceWidget;
  private TBButtonWidget gameModeWidget;
  private boolean shiftDown;
  private String gamemodeIconKey;

  public ActionsLayout(MacTouchMC mod, boolean standalone) {
    super("actions");
    this.mod = mod;
    if (standalone) {
      this.backWidget = BarWidgets.back(mod);
      this.addWidget(this.backWidget);
    }

    this.initWidgets();
  }

  /** Shows the back cross dimmed while this bar is only a preview of a settings tab. */
  public void setBackDisabled(boolean disabled) {
    if (this.backWidget != null) {
      this.backWidget.getView().setImage(IconCatalog.popoverCloseImage(disabled));
    }
  }

  private void initWidgets() {
    for (ActionButton action : ActionButton.enabled(ActionButton.Group.QUICK)) {
      switch (action) {
        case HUD -> this.initHud();
        case SCREENSHOT -> this.initScreenshot();
        case COPY_LOCATION -> this.initCopyLocation();
        case CLEAR_CHAT -> this.initClearChat();
        case RENDER_DISTANCE -> this.initRenderDistance();
        case ADVANCED_TOOLTIPS -> this.initAdvancedTooltips();
        case AUTO_PAUSE -> this.initAutoPause();
        case CYCLE_GAMEMODE -> this.initCycleGamemode();
        default -> {}
      }
    }
  }

  private void initHud() {
    TBButtonWidget hudWidget = this.iconButton(ActionButton.HUD);
    TBButton.setActive(hudWidget.getView(), !this.mcc.options.hudHidden);
    hudWidget
        .getView()
        .setAction(
            view -> {
              boolean hidden = !this.mcc.options.hudHidden;
              this.mcc.options.hudHidden = hidden;
              TBButton.setActive(hudWidget.getView(), !hidden);
              this.mcc
                  .inGameHud
                  .getChatHud()
                  .addMessage(
                      Text.translatable(
                          hidden
                              ? "mactouchmc.message.hud_hidden"
                              : "mactouchmc.message.hud_shown"));
            });
    this.addWidget(hudWidget);
  }

  private void initScreenshot() {
    TBButtonWidget screenshotWidget = this.iconButton(ActionButton.SCREENSHOT);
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

  private void initCopyLocation() {
    TBButtonWidget copyLocationWidget = this.iconButton(ActionButton.COPY_LOCATION);
    copyLocationWidget
        .getView()
        .setAction(
            view -> {
              if (this.mcc.player != null && this.mcc.world != null) {
                String command =
                    copyLocationCommand(
                        this.mcc.world.getRegistryKey().getValue().toString(),
                        this.mcc.player.getX(),
                        this.mcc.player.getY(),
                        this.mcc.player.getZ(),
                        this.mcc.player.getYaw(),
                        this.mcc.player.getPitch());
                this.mcc.keyboard.setClipboard(command);
                String coordinates =
                    String.format(
                        Locale.ROOT,
                        "%.2f %.2f %.2f",
                        this.mcc.player.getX(),
                        this.mcc.player.getY(),
                        this.mcc.player.getZ());
                this.mcc.player.sendMessage(
                    Text.translatable("mactouchmc.message.copied_location", coordinates), true);
              }
            });
    this.addWidget(copyLocationWidget);
  }

  private void initClearChat() {
    TBButtonWidget clearChatWidget = this.iconButton(ActionButton.CLEAR_CHAT);
    clearChatWidget
        .getView()
        .setAction(
            view -> {
              this.mcc.inGameHud.getChatHud().clear(true);
              this.mod.debugWarn("mactouchmc.message.chat_cleared");
            });
    this.addWidget(clearChatWidget);
  }

  private void initRenderDistance() {
    this.renderDistanceWidget = this.iconButton(ActionButton.RENDER_DISTANCE);
    this.renderDistanceWidget
        .getView()
        .setAction(
            view -> {
              SimpleOption<Integer> option = this.mcc.options.getViewDistance();
              int next = nextRenderDistance(option.getValue(), this.shiftDown);
              option.setValue(next);
              this.mod.debugWarn("mactouchmc.message.render_distance", next);
            });
    this.addWidget(this.renderDistanceWidget);
  }

  private void initAdvancedTooltips() {
    TBButtonWidget tooltipsWidget = this.iconButton(ActionButton.ADVANCED_TOOLTIPS);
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
  }

  private void initAutoPause() {
    TBButtonWidget autoPauseWidget = this.iconButton(ActionButton.AUTO_PAUSE);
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

  private void initCycleGamemode() {
    this.gameModeWidget = this.iconButton(ActionButton.CYCLE_GAMEMODE);
    this.gameModeWidget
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
                  String current = this.mcc.player.getGameMode().getId();
                  this.mod.forgetStaleGamemode(current);
                  String target =
                      gamemodeTarget(current, this.shiftDown, this.mod.previousGamemode());
                  this.mod.rememberGamemodeChange(current, target);
                  this.mcc.player.networkHandler.sendChatCommand("gamemode " + target);
                }
              }
            });
    this.addWidget(this.gameModeWidget);
    this.updateGameModeIcon();
  }

  /** Updates the render-distance and game-mode icons as Shift and the game mode change. */
  public void updateModifiers() {
    this.updateGameModeIcon();
    long window = this.mcc.getWindow() == null ? 0L : this.mcc.getWindow().getHandle();
    if (window == 0L || (this.renderDistanceWidget == null && this.gameModeWidget == null)) {
      return;
    }

    boolean shift =
        GLFW.glfwGetKey(window, GLFW.GLFW_KEY_LEFT_SHIFT) == GLFW.GLFW_PRESS
            || GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
    if (shift == this.shiftDown) {
      return;
    }

    this.shiftDown = shift;
    if (this.renderDistanceWidget != null) {
      this.renderDistanceWidget.getView().setImage(IconCatalog.image(renderDistanceIcon(shift)));
    }

    this.updateGameModeIcon();
  }

  private void updateGameModeIcon() {
    if (this.gameModeWidget == null) {
      return;
    }

    String current = this.mcc.player == null ? null : this.mcc.player.getGameMode().getId();
    String icon = gamemodeIcon(current, this.shiftDown, this.mod.previousGamemode());
    if (!icon.equals(this.gamemodeIconKey)) {
      this.gamemodeIconKey = icon;
      this.gameModeWidget.getView().setImage(IconCatalog.image(icon));
    }
  }

  /** Command copied by the coordinates button, in the same format as vanilla F3+C. */
  static String copyLocationCommand(
      String dimension, double x, double y, double z, double yaw, double pitch) {
    return String.format(
        Locale.ROOT,
        "/execute in %s run tp @s %.2f %.2f %.2f %.2f %.2f",
        dimension,
        x,
        y,
        z,
        yaw,
        pitch);
  }

  /** Next render distance for a tap: +1 normally, -1 with Shift; wraps between 2 and 32. */
  static int nextRenderDistance(int current, boolean decrease) {
    if (decrease) {
      return current <= 2 ? 32 : current - 1;
    }

    return current >= 32 ? 2 : current + 1;
  }

  /** Gamemode for a tap: survival, creative, adventure and spectator cycle; with Shift the previous gamemode comes back. */
  static String gamemodeTarget(String current, boolean shift, String previous) {
    if (shift && previous != null && !previous.equals(current)) {
      return previous;
    }

    return switch (current) {
      case "survival" -> "creative";
      case "creative" -> "adventure";
      case "adventure" -> "spectator";
      case "spectator" -> "survival";
      default -> "creative";
    };
  }

  /** Icon of the mode the button is about to act on: current mode normally, previous mode while Shift returns to it. */
  static String gamemodeIcon(String current, boolean shift, String previous) {
    String mode = shift && previous != null && !previous.equals(current) ? previous : current;
    return gamemodeIcon(mode);
  }

  /** Icon for a game mode, with a neutral fallback before the player is known. */
  static String gamemodeIcon(String mode) {
    if (mode == null) {
      return "lucide:shuffle";
    }

    return switch (mode) {
      case "survival" -> "lucide:heart";
      case "creative" -> "lucide:crown";
      case "adventure" -> "lucide:globe";
      case "spectator" -> "lucide:eye";
      default -> "lucide:shuffle";
    };
  }

  /** Icon that matches the current render-distance action. */
  static String renderDistanceIcon(boolean decrease) {
    return decrease ? "lucide:shrink" : "lucide:expand";
  }

  private TBButtonWidget iconButton(ActionButton action) {
    return ActionWidgets.create(action);
  }
}
