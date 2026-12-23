package com.roockydev.mactouchmc;

import com.roockydev.mactouchmc.api.TouchBarLayout;
import com.roockydev.mactouchmc.config.ActionButton;
import com.roockydev.mactouchmc.config.ActionSettingsScreen;
import com.roockydev.mactouchmc.config.ButtonEditorScreen;
import com.roockydev.mactouchmc.config.ColorPickerScreen;
import com.roockydev.mactouchmc.config.DebugSettingsScreen;
import com.roockydev.mactouchmc.config.DefaultTouchBar;
import com.roockydev.mactouchmc.config.GeneralSettingsScreen;
import com.roockydev.mactouchmc.config.IconPickerScreen;
import com.roockydev.mactouchmc.config.ModConfig;
import com.roockydev.mactouchmc.input.KeyReleaseManager;
import com.roockydev.mactouchmc.layout.ActionsLayout;
import com.roockydev.mactouchmc.layout.CustomLayout;
import com.roockydev.mactouchmc.layout.DebugLayout;
import com.roockydev.mactouchmc.layout.InGameLayout;
import com.roockydev.mactouchmc.layout.LayoutManager;
import com.roockydev.mactouchmc.layout.MenuLayout;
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
  private TouchBarLayout previewLayout;
  private TouchBarLayout currentBaseLayout;
  private String previousGamemode;
  private String expectedGamemode;
  private String lastLanguage;
  private boolean languageReady;
  private MenuLayout menuLayout;
  private InGameLayout inGameLayout;
  private CustomLayout customLayout;
  private ActionsLayout actionsLayout;
  private DebugLayout debugLayout;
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

                              TouchBarLayout preview = this.previewLayoutFor(client.currentScreen);
                              if (preview != null) {
                                if (preview != this.previewLayout) {
                                  this.previewLayout = preview;
                                  if (preview == this.customLayout) {
                                    this.customLayout.refresh();
                                  }

                                  layoutManager.setLayout(preview);
                                  layoutManager.forceShow();
                                } else {
                                  layoutManager.setLayout(preview);
                                }

                                if (this.actionsLayout != null) {
                                  this.actionsLayout.updateModifiers();
                                }

                                if (preview == this.inGameLayout && this.inGameLayout != null) {
                                  this.inGameLayout.updateHotbar();
                                }

                                KeyReleaseManager.tick();
                              } else {
                                boolean leftPreview = this.previewLayout != null;
                                this.previewLayout = null;
                                TouchBarLayout base = this.baseLayoutFor(client.currentScreen);
                                if (base != this.currentBaseLayout || leftPreview) {
                                  this.currentBaseLayout = base;
                                  boolean refreshed = base == this.customLayout;
                                  if (refreshed) {
                                    this.customLayout.refresh();
                                  }

                                  layoutManager.setLayout(base);
                                  if (refreshed && layoutManager.getCurrentLayout() == base) {
                                    layoutManager.forceShow();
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
    TouchBarLayout preview = this.previewLayoutFor(mcClient.currentScreen);
    this.previewLayout = preview;
    if (preview != null) {
      if (preview == this.customLayout) {
        this.customLayout.refresh();
      }

      layoutManager.setLayout(preview);
      layoutManager.forceShow();
    } else {
      this.currentBaseLayout = this.baseLayoutFor(mcClient.currentScreen);
      boolean refreshed = this.currentBaseLayout == this.customLayout;
      if (refreshed) {
        this.customLayout.refresh();
      }

      layoutManager.setLayout(this.currentBaseLayout);
      if (refreshed && layoutManager.getCurrentLayout() == this.currentBaseLayout) {
        layoutManager.forceShow();
      }
    }

    Logger.log(Level.INFO, "Reload complete.");
  }

  /** Returns from the custom bar to the default bar chosen on the General tab. */
  public void showDefaultBar() {
    LayoutManager.getInstance().setLayout(this.defaultLayout());
  }

  /** Shows the default bar after the General tab changed it. */
  public void refreshDefaultBar() {
    if (mcClient == null) {
      return;
    }

    LayoutManager layoutManager = LayoutManager.getInstance();
    TouchBarLayout preview = this.previewLayoutFor(mcClient.currentScreen);
    if (preview != null) {
      this.previewLayout = preview;
      if (preview == this.customLayout) {
        this.customLayout.refresh();
      }

      layoutManager.setLayout(preview);
      layoutManager.forceShow();
    } else {
      this.currentBaseLayout = this.baseLayoutFor(mcClient.currentScreen);
      if (this.currentBaseLayout == this.customLayout) {
        this.customLayout.refresh();
      }

      layoutManager.setLayout(this.currentBaseLayout);
      layoutManager.forceShow();
    }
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

  /** Previous game mode the Shift game mode button should return to; null after external changes or before any switch. */
  public String previousGamemode() {
    return this.previousGamemode;
  }

  /** Remembers the mode a game mode switch started from and the mode that was requested. */
  public void rememberGamemodeChange(String current, String target) {
    this.previousGamemode = current;
    this.expectedGamemode = target;
  }

  /** Forgets the remembered mode when the actual game mode changed outside the button (command, server, F3+F4). */
  public void forgetStaleGamemode(String current) {
    if (this.expectedGamemode != null && !this.expectedGamemode.equals(current)) {
      this.previousGamemode = null;
      this.expectedGamemode = null;
    }
  }

  /** Rebuilds the toggled action group and updates the preview bar while its settings page is open. */
  public void refreshActionPreview(ActionButton.Group group) {
    if (this.customLayout == null || this.actionsLayout == null || this.debugLayout == null) {
      return;
    }

    if (group == ActionButton.Group.QUICK) {
      this.actionsLayout = new ActionsLayout(this);
    } else {
      this.debugLayout = new DebugLayout(this);
    }

    this.inGameLayout = new InGameLayout(this.actionsLayout, this.debugLayout, this.customLayout);
    LayoutManager layoutManager = LayoutManager.getInstance();
    TouchBarLayout preview =
        this.previewLayoutFor(mcClient == null ? null : mcClient.currentScreen);
    if (preview != null) {
      this.previewLayout = preview;
      layoutManager.setLayout(preview);
      layoutManager.forceShow();
    } else if (mcClient != null) {
      this.currentBaseLayout = this.baseLayoutFor(mcClient.currentScreen);
      layoutManager.setLayout(this.currentBaseLayout);
      layoutManager.forceShow();
    }
  }

  /**
   * Touch Bar preview for the open screen: the selected default bar on the General tab; the custom bar for the
   * editor, pickers and Controls; the quick actions on the Actions tab; the debug buttons on the Debug tab.
   * Other screens, including other mods' dialogs such as Meteor, use the default bar from the General tab.
   */
  private TouchBarLayout previewLayoutFor(Screen screen) {
    if (screen == null) {
      return null;
    }

    if (screen instanceof GeneralSettingsScreen) {
      return this.defaultLayout();
    }

    if (screen instanceof ActionSettingsScreen) {
      return this.actionsLayout;
    }

    if (screen instanceof DebugSettingsScreen) {
      return this.debugLayout;
    }

    if (screen instanceof KeybindsScreen
        || screen instanceof ControlsOptionsScreen
        || screen instanceof ButtonEditorScreen
        || screen instanceof IconPickerScreen
        || screen instanceof ColorPickerScreen) {
      return this.customLayout;
    }

    return null;
  }

  /**
   * Title, world select, create world, multiplayer and the main Options screen keep the Minecraft version label; in
   * game, in the pause menu, on Options sub-screens and on other mods' screens the default bar is shown.
   */
  private TouchBarLayout baseLayoutFor(Screen screen) {
    Screens active = Screens.of(screen);
    if (active != null && active != Screens.INGAME && active != Screens.GAME_MENU) {
      return this.menuLayout;
    }

    return this.defaultLayout();
  }

  /** Default bar chosen on the General tab. */
  private TouchBarLayout defaultLayout() {
    return switch (DefaultTouchBar.normalize(ModConfig.getInstance().defaultTouchBar)) {
      case CUSTOM -> this.customLayout;
      case ACTIONS -> this.actionsLayout;
      case DEBUG -> this.debugLayout;
      case HOTBAR -> this.inGameLayout;
    };
  }

  private void buildLayouts() {
    this.menuLayout = new MenuLayout();
    this.debugLayout = new DebugLayout(this);
    this.customLayout = new CustomLayout(this);
    this.actionsLayout = new ActionsLayout(this);
    this.inGameLayout = new InGameLayout(this.actionsLayout, this.debugLayout, this.customLayout);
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
