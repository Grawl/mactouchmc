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
import com.roockydev.mactouchmc.config.SettingsScreen;
import com.roockydev.mactouchmc.input.KeyReleaseManager;
import com.roockydev.mactouchmc.layout.ActionsLayout;
import com.roockydev.mactouchmc.layout.CustomLayout;
import com.roockydev.mactouchmc.layout.DebugLayout;
import com.roockydev.mactouchmc.layout.InGameLayout;
import com.roockydev.mactouchmc.layout.LayoutManager;
import com.roockydev.mactouchmc.layout.MenuLayout;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.reloader.SimpleResourceReloader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.ControlsOptionsScreen;
import net.minecraft.client.gui.screen.option.KeybindsScreen;
import net.minecraft.resource.ResourceReloader;
import net.minecraft.resource.ResourceType;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.apache.logging.log4j.Level;
import org.lwjgl.glfw.GLFWNativeCocoa;

public class MacTouchMC implements ClientModInitializer {
  private static MacTouchMC instance;
  private static MinecraftClient mcClient;
  private static long windowHandle;
  private TouchBarLayout previewLayout;
  private TouchBarLayout currentBaseLayout;
  private DefaultTouchBar barOverride;
  private boolean lastMenuScreen;
  private boolean initialized;
  private boolean initializationFailed;
  private int retryTicks;
  private volatile boolean resourceReloadPending;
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
    if (!IS_MAC) {
      Logger.log(Level.FATAL, "Aborting MACtouchMC initialization: OS is not macOS.");
      return;
    }

    Logger.log(Level.INFO, "Initialised MACtouchMC - Validating environment...");
    mcClient = MinecraftClient.getInstance();
    Logger.log(Level.INFO, "Waiting for Minecraft Window to be ready...");
    ClientTickEvents.END_CLIENT_TICK.register(client -> this.onClientTick(client));
    ResourceLoader.get(ResourceType.CLIENT_RESOURCES)
        .registerReloader(
            Identifier.of("mactouchmc", "resources"),
            new SimpleResourceReloader<Void>() {
              @Override
              protected Void prepare(ResourceReloader.Store store) {
                return null;
              }

              @Override
              protected void apply(Void prepared, ResourceReloader.Store store) {
                MacTouchMC.this.resourceReloadPending = true;
              }
            });
  }

  private void onClientTick(MinecraftClient client) {
    if (!this.initialized) {
      if (!this.initializationFailed) {
        this.tryInitialize(client);
      }

      return;
    }

    if (this.resourceReloadPending && client.getOverlay() == null && client.isFinishedLoading()) {
      this.resourceReloadPending = false;
      IconCatalog.clearCaches();
      this.reload();
    }

    if (client.getOverlay() == null
        && client.isFinishedLoading()
        && this.retryTicks++ % 20 == 0
        && IconCatalog.retryPendingMinecraftIcons()) {
      this.customLayout.refresh();
      LayoutManager layoutManager = LayoutManager.getInstance();
      if (layoutManager.getCurrentLayout() == this.customLayout) {
        layoutManager.forceShow();
      }
    }

    this.tick(client);
  }

  /** Builds the layouts on the render thread once the game has loaded its resources and item models. */
  private void tryInitialize(MinecraftClient client) {
    if (client.getWindow() == null || !client.isFinishedLoading() || client.getOverlay() != null) {
      return;
    }

    try {
      Helper.init(this);
      Logger.log(Level.INFO, "Loading Lucide Pixel icons from textures/gui/icons/lucide...");
      Logger.log(Level.INFO, "Creating TouchBar layouts...");
      LayoutManager layoutManager = LayoutManager.getInstance();
      this.buildLayouts();
      this.lastLanguage = client.getLanguageManager().getLanguage();
      Logger.log(Level.INFO, "TouchBar content created successfully.");
      windowHandle = GLFWNativeCocoa.glfwGetCocoaWindow(client.getWindow().getHandle());
      layoutManager.setWindowHandle(windowHandle);
      Logger.log(Level.INFO, "Showing Default Info TouchBar.");
      layoutManager.setLayout(this.menuLayout);
      this.resourceReloadPending = false;
      this.initialized = true;
    } catch (Exception error) {
      this.initializationFailed = true;
      Logger.log(Level.ERROR, "Failed to initialize Touch Bar: " + error.getMessage());
      error.printStackTrace();
    }
  }

  private void tick(MinecraftClient client) {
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

    Screens activeScreen = Screens.of(client.currentScreen);
    boolean menuScreen =
        activeScreen != null && activeScreen != Screens.INGAME && activeScreen != Screens.GAME_MENU;
    if (menuScreen != this.lastMenuScreen) {
      this.lastMenuScreen = menuScreen;
      this.barOverride = null;
    }

    LayoutManager layoutManager = LayoutManager.getInstance();
    TouchBarLayout preview = this.previewLayoutFor(client.currentScreen);
    if (preview != null) {
      if (preview != this.previewLayout) {
        this.previewLayout = preview;
        this.updatePreviewBack();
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

      if (this.inGameLayout != null) {
        this.inGameLayout.updateModifiers();
        if (preview == this.inGameLayout) {
          this.inGameLayout.updateHotbar();
        }
      }

      KeyReleaseManager.tick();
    } else {
      boolean leftPreview = this.previewLayout != null;
      this.previewLayout = null;
      if (leftPreview) {
        this.updatePreviewBack();
      }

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

      if (this.inGameLayout != null) {
        this.inGameLayout.updateModifiers();
      }
    }
  }

  /** The cross looks disabled on preview bars of the settings screens, where tapping it does nothing. */
  private void updatePreviewBack() {
    TouchBarLayout preview = this.previewLayout;
    if (this.actionsLayout != null) {
      this.actionsLayout.setBackDisabled(preview == this.actionsLayout);
    }

    if (this.debugLayout != null) {
      this.debugLayout.setBackDisabled(preview == this.debugLayout);
    }
  }

  /** True while a settings screen or picker shows a preview bar on the Touch Bar. */
  public boolean isPreviewActive() {
    return this.previewLayout != null;
  }

  public void reload() {
    Logger.log(Level.INFO, "Reloading MACtouchMC assets and layouts...");
    this.buildLayouts();
    LayoutManager layoutManager = LayoutManager.getInstance();
    TouchBarLayout preview = this.previewLayoutFor(mcClient.currentScreen);
    this.previewLayout = preview;
    this.updatePreviewBack();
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

  /** Opens the mod settings from the Touch Bar, or closes them like Esc when they are already open. */
  public void openSettings() {
    if (mcClient == null) {
      return;
    }

    if (mcClient.currentScreen instanceof SettingsScreen screen) {
      screen.close();
      return;
    }

    mcClient.setScreen(new GeneralSettingsScreen(mcClient.currentScreen));
  }

  /** Shows the requested bar from a Touch Bar tab; the saved default bar is not changed. */
  public void showBar(DefaultTouchBar bar) {
    this.barOverride = bar;
    this.applyBarLayout();
  }

  /** Back cross on a bar: returns to the menu bar on menu screens and to the hotbar elsewhere; previews stay as they are. */
  public void leaveBar() {
    if (mcClient == null || this.previewLayoutFor(mcClient.currentScreen) != null) {
      return;
    }

    Screens active = Screens.of(mcClient.currentScreen);
    boolean menu = active != null && active != Screens.INGAME && active != Screens.GAME_MENU;
    this.barOverride = menu ? null : DefaultTouchBar.HOTBAR;
    this.applyBarLayout();
  }

  /** Shows the default bar after the General tab changed it and forgets any bar picked from the Touch Bar. */
  public void refreshDefaultBar() {
    if (mcClient == null) {
      return;
    }

    this.barOverride = null;
    this.applyBarLayout();
  }

  /** Re-applies the preview or base bar for the current screen, forcing a redraw when the layout object is reused. */
  private void applyBarLayout() {
    LayoutManager layoutManager = LayoutManager.getInstance();
    TouchBarLayout preview = this.previewLayoutFor(mcClient.currentScreen);
    if (preview != null) {
      this.previewLayout = preview;
      this.updatePreviewBack();
      if (preview == this.customLayout) {
        this.customLayout.refresh();
      }

      layoutManager.setLayout(preview);
      layoutManager.forceShow();
      return;
    }

    this.previewLayout = null;
    this.updatePreviewBack();
    TouchBarLayout base = this.baseLayoutFor(mcClient.currentScreen);
    this.currentBaseLayout = base;
    if (base == this.customLayout) {
      this.customLayout.refresh();
    }

    layoutManager.setLayout(base);
    layoutManager.forceShow();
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
      this.actionsLayout = new ActionsLayout(this, true);
    } else {
      this.debugLayout = new DebugLayout(this, true);
    }

    this.inGameLayout = new InGameLayout(new ActionsLayout(this, false));
    LayoutManager layoutManager = LayoutManager.getInstance();
    TouchBarLayout preview =
        this.previewLayoutFor(mcClient == null ? null : mcClient.currentScreen);
    this.previewLayout = preview;
    this.updatePreviewBack();
    if (preview != null) {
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
   * Title, world select, create world, multiplayer and the main Options screen keep the Minecraft version label with
   * the three tab buttons unless a bar was picked from it; elsewhere the picked bar or the default bar is shown.
   */
  private TouchBarLayout baseLayoutFor(Screen screen) {
    Screens active = Screens.of(screen);
    boolean menu = active != null && active != Screens.INGAME && active != Screens.GAME_MENU;
    if (menu && this.barOverride == null) {
      return this.menuLayout;
    }

    DefaultTouchBar bar =
        this.barOverride != null
            ? this.barOverride
            : DefaultTouchBar.normalize(ModConfig.getInstance().defaultTouchBar);
    return this.layoutFor(bar);
  }

  /** Default bar chosen on the General tab. */
  private TouchBarLayout defaultLayout() {
    return this.layoutFor(DefaultTouchBar.normalize(ModConfig.getInstance().defaultTouchBar));
  }

  private TouchBarLayout layoutFor(DefaultTouchBar bar) {
    return switch (bar) {
      case CUSTOM -> this.customLayout;
      case ACTIONS -> this.actionsLayout;
      case DEBUG -> this.debugLayout;
      case HOTBAR -> this.inGameLayout;
    };
  }

  private void buildLayouts() {
    this.menuLayout = new MenuLayout(this);
    this.customLayout = new CustomLayout(this);
    this.actionsLayout = new ActionsLayout(this, true);
    this.debugLayout = new DebugLayout(this, true);
    this.inGameLayout = new InGameLayout(new ActionsLayout(this, false));
  }

  public void debugWarn(String string, Object... arr) {
    if (mcClient.inGameHud != null) {
      Text message = Text.translatable(string, arr);
      mcClient.inGameHud.setOverlayMessage(message, false);
      Logger.log(Level.INFO, "[Debug] " + message.getString());
    }
  }
}
