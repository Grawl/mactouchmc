package com.roockydev.mactouchmc;

import com.roockydev.mactouchmc.config.ActionSettingsScreen;
import com.roockydev.mactouchmc.config.ButtonEditorScreen;
import com.roockydev.mactouchmc.config.ColorPickerScreen;
import com.roockydev.mactouchmc.config.IconPickerScreen;
import com.roockydev.mactouchmc.input.KeyReleaseManager;
import com.roockydev.mactouchmc.layout.ActionsLayout;
import com.roockydev.mactouchmc.layout.CustomLayout;
import com.roockydev.mactouchmc.layout.DebugLayout;
import com.roockydev.mactouchmc.layout.InGameLayout;
import com.roockydev.mactouchmc.layout.LayoutManager;
import com.roockydev.mactouchmc.layout.MenuLayout;
import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.ControlsOptionsScreen;
import net.minecraft.client.gui.screen.option.KeybindsScreen;
import net.minecraft.text.Text;
import org.apache.logging.log4j.Level;
import org.lwjgl.glfw.GLFWNativeCocoa;

public class MacTouchMC implements ClientModInitializer {
  private static MacTouchMC instance;
  private static MinecraftClient mcClient;
  private static long windowHandle;
  private Screens activeScreen;
  private boolean configLayoutShown;
  private String lastLanguage;
  private boolean languageReady;
  private MenuLayout menuLayout;
  private InGameLayout inGameLayout;
  private CustomLayout customLayout;
  private ActionsLayout actionsLayout;
  public static boolean IS_MAC = System.getProperty("os.name").toLowerCase().contains("mac");

  public static MacTouchMC getInstance() {
    return instance;
  }

  public void onInitializeClient() {
    instance = this;
    if (IS_MAC) {
      Logger.log(Level.INFO, "Initialised MACtouchMC - Validating environment...");
      mcClient = MinecraftClient.getInstance();
      Logger.log(Level.INFO, "Waiting for Minecraft Window to be ready...");
      Executors.newSingleThreadScheduledExecutor()
          .schedule(
              () -> {
                try {
                  Helper.init(this);
                  Logger.log(Level.INFO, "Loading icons from textures/gui/icons/pixel...");
                  Logger.log(Level.INFO, "Creating TouchBar layouts...");
                  LayoutManager layoutManager = LayoutManager.getInstance();
                  this.buildLayouts();
                  this.lastLanguage = mcClient.getLanguageManager().getLanguage();
                  Logger.log(Level.INFO, "TouchBar content created successfully.");
                  if (mcClient.getWindow() != null) {
                    windowHandle =
                        GLFWNativeCocoa.glfwGetCocoaWindow(mcClient.getWindow().getHandle());
                    layoutManager.setWindowHandle(windowHandle);
                    Logger.log(Level.INFO, "Showing Default Info TouchBar.");
                    layoutManager.setLayout(this.menuLayout);
                    ClientTickEvents.END_CLIENT_TICK.register(
                        (EndTick)
                            client -> {
                              String language = client.getLanguageManager().getLanguage();
                              if (!this.languageReady) {
                                if (Lang.isReady()) {
                                  this.languageReady = true;
                                  this.lastLanguage = language;
                                  this.reload();
                                }
                              } else if (!language.equals(this.lastLanguage)) {
                                this.lastLanguage = language;
                                this.reload();
                              }

                              boolean inConfig = isCustomBarScreen(client.currentScreen);
                              if (inConfig) {
                                if (!this.configLayoutShown) {
                                  this.customLayout.refresh();
                                }

                                layoutManager.setLayout(this.customLayout);
                                if (!this.configLayoutShown) {
                                  layoutManager.forceShow();
                                }
                              } else {
                                Screens active = Screens.getActive();
                                if (this.activeScreen != active || this.configLayoutShown) {
                                  this.activeScreen = active;
                                  Logger.log(
                                      Level.DEBUG, "Screen switched to: " + this.activeScreen);
                                  if (this.activeScreen != Screens.INGAME
                                      && this.activeScreen != Screens.GAME_MENU) {
                                    layoutManager.setLayout(this.menuLayout);
                                  } else {
                                    layoutManager.setLayout(this.inGameLayout);
                                  }
                                }

                                KeyReleaseManager.tick();
                                if (this.inGameLayout != null) {
                                  this.inGameLayout.updateHotbar();
                                }

                                if (this.actionsLayout != null) {
                                  this.actionsLayout.updateModifiers();
                                }
                              }

                              this.configLayoutShown = inConfig;
                            });
                  } else {
                    Logger.log(
                        Level.ERROR,
                        "CRITICAL: Minecraft Window handle is null. Touch Bar cannot be attached.");
                  }
                } catch (Exception var3) {
                  Logger.log(Level.ERROR, "Failed to initialize Touch Bar: " + var3.getMessage());
                  var3.printStackTrace();
                }
              },
              5L,
              TimeUnit.SECONDS);
    } else {
      Logger.log(Level.FATAL, "Aborting MACtouchMC initialization: OS is not macOS.");
    }
  }

  public void reload() {
    Logger.log(Level.INFO, "Reloading MACtouchMC assets and layouts...");
    this.buildLayouts();
    LayoutManager layoutManager = LayoutManager.getInstance();
    Screens active = Screens.getActive();
    this.activeScreen = active;
    if (isCustomBarScreen(mcClient.currentScreen)) {
      this.customLayout.refresh();
      layoutManager.setLayout(this.customLayout);
      layoutManager.forceShow();
    } else if (active != null && active != Screens.INGAME && active != Screens.GAME_MENU) {
      layoutManager.setLayout(this.menuLayout);
    } else {
      layoutManager.setLayout(this.inGameLayout);
    }

    Logger.log(Level.INFO, "Reload complete.");
  }

  /** Rebuilds the custom bar if it is on screen and shows it again, so saved buttons update without flicker. */
  public void refreshCustomBar() {
    if (this.customLayout == null) {
      return;
    }

    this.customLayout.refresh();
    LayoutManager layoutManager = LayoutManager.getInstance();
    if (layoutManager.getCurrentLayout() == this.customLayout) {
      layoutManager.forceShow();
    }
  }

  /**
   * Screens where the custom bar replaces the normal Touch Bar: Controls/Key Binds for binding, our editor and
   * pickers, and other mod config screens whose simple class name contains config, keybind or controls (YACL
   * screens are not matched); Minecraft screens are matched by type because their runtime class names are
   * intermediary.
   */
  private static boolean isCustomBarScreen(Screen screen) {
    if (screen == null) {
      return false;
    }

    if (screen instanceof KeybindsScreen
        || screen instanceof ControlsOptionsScreen
        || screen instanceof ButtonEditorScreen
        || screen instanceof ActionSettingsScreen
        || screen instanceof IconPickerScreen
        || screen instanceof ColorPickerScreen) {
      return true;
    }

    String screenName = screen.getClass().getSimpleName().toLowerCase(Locale.ROOT);
    return screenName.contains("config")
        || screenName.contains("keybind")
        || screenName.contains("controls");
  }

  private void buildLayouts() {
    this.menuLayout = new MenuLayout();
    DebugLayout debugLayout = new DebugLayout(this);
    this.customLayout = new CustomLayout(this);
    this.actionsLayout = new ActionsLayout(this);
    this.inGameLayout = new InGameLayout(this.actionsLayout, debugLayout, this.customLayout);
  }

  public void debugWarn(String string, Object... arr) {
    if (mcClient.inGameHud != null) {
      Text message = Text.translatable(string, arr);
      mcClient.inGameHud.setOverlayMessage(message, false);
      Logger.log(Level.INFO, "[Debug] " + message.getString());
    }
  }

  public InGameLayout getInGameLayout() {
    return this.inGameLayout;
  }
}
