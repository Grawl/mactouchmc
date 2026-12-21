package com.roockydev.mactouchmc;

import com.roockydev.mactouchmc.input.KeyReleaseManager;
import com.roockydev.mactouchmc.layout.ActionsLayout;
import com.roockydev.mactouchmc.layout.CustomLayout;
import com.roockydev.mactouchmc.layout.DebugLayout;
import com.roockydev.mactouchmc.layout.InGameLayout;
import com.roockydev.mactouchmc.layout.LayoutManager;
import com.roockydev.mactouchmc.layout.MenuLayout;
import com.thizzer.jtouchbar.JTouchBar;
import com.thizzer.jtouchbar.common.ImagePosition;
import com.thizzer.jtouchbar.item.PopoverTouchBarItem;
import com.thizzer.jtouchbar.item.view.TouchBarButton.ButtonType;
import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.apache.logging.log4j.Level;
import org.lwjgl.glfw.GLFWNativeCocoa;

public class MacTouchMC implements ClientModInitializer {
   private static MinecraftClient mcClient;
   private static long windowHandle;
   private Screens activeScreen;
   private int tickCounter = 0;
   private String lastLanguage;
   private boolean languageReady;
   private static JTouchBar inGameTouchBar;
   private static JTouchBar mainTouchBar;
   private MenuLayout menuLayout;
   private InGameLayout inGameLayout;
   private DebugLayout debugLayout;
   private CustomLayout customLayout;
   public static boolean IS_MAC = System.getProperty("os.name").toLowerCase().contains("mac");

   public void onInitializeClient() {
      if (IS_MAC) {
         Logger.log(Level.INFO, "Initialised MACtouchMC - Validating environment...");
         mcClient = MinecraftClient.getInstance();
         Logger.log(Level.INFO, "Waiting for Minecraft Window to be ready...");
         Executors.newSingleThreadScheduledExecutor()
            .schedule(
               () -> {
                  try {
                     Helper.init(this);
                     Logger.log(Level.INFO, "Loading icons from assets/mactouchmc/icons...");
                     Icons.init();
                     Logger.log(Level.INFO, "Creating TouchBar layouts...");
                     LayoutManager layoutManager = LayoutManager.getInstance();
                     this.buildLayouts();
                     this.lastLanguage = mcClient.getLanguageManager().getLanguage();
                     Logger.log(Level.INFO, "TouchBar content created successfully.");
                     if (mcClient.getWindow() != null) {
                        windowHandle = GLFWNativeCocoa.glfwGetCocoaWindow(mcClient.getWindow().getHandle());
                        layoutManager.setWindowHandle(windowHandle);
                        Logger.log(Level.INFO, "Showing Default Info TouchBar.");
                        layoutManager.setLayout(this.menuLayout);
                        ClientTickEvents.END_CLIENT_TICK
                           .register(
                              (EndTick)client -> {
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

                                 boolean inConfig = isConfigScreen(client.currentScreen);
                                 this.tickCounter++;
                                 if (inConfig) {
                                    if (this.tickCounter % 20 == 0) {
                                       this.customLayout.refresh();
                                       layoutManager.forceShow();
                                    }

                                    layoutManager.setLayout(this.customLayout);
                                 } else {
                                    if (this.activeScreen != Screens.getActive()) {
                                       this.activeScreen = Screens.getActive();
                                       Logger.log(Level.DEBUG, "Screen switched to: " + this.activeScreen);
                                       if (this.activeScreen != Screens.INGAME && this.activeScreen != Screens.GAME_MENU) {
                                          layoutManager.setLayout(this.menuLayout);
                                       } else {
                                          layoutManager.setLayout(this.inGameLayout);
                                       }
                                    }

                                    KeyReleaseManager.tick();
                                    if (this.inGameLayout != null) {
                                       this.inGameLayout.updateHotbar();
                                    }
                                 }
                              }
                           );
                     } else {
                        Logger.log(Level.ERROR, "CRITICAL: Minecraft Window handle is null. Touch Bar cannot be attached.");
                     }
                  } catch (Exception var3) {
                     Logger.log(Level.ERROR, "Failed to initialize Touch Bar: " + var3.getMessage());
                     var3.printStackTrace();
                  }
               },
               5L,
               TimeUnit.SECONDS
            );
      } else {
         Logger.log(Level.FATAL, "Aborting MACtouchMC initialization: OS is not macOS.");
      }
   }

   public void reload() {
      Logger.log(Level.INFO, "Reloading MACtouchMC assets and layouts...");
      Icons.reload();
      this.buildLayouts();
      LayoutManager layoutManager = LayoutManager.getInstance();
      Screens active = Screens.getActive();
      this.activeScreen = active;
      if (active != null && active != Screens.INGAME && active != Screens.GAME_MENU) {
         layoutManager.setLayout(this.menuLayout);
      } else {
         layoutManager.setLayout(this.inGameLayout);
         if (active == null && isConfigScreen(mcClient.currentScreen)) {
            layoutManager.setLayout(this.customLayout);
         }
      }

      Logger.log(Level.INFO, "Reload complete.");
   }

   /** Screens where the custom buttons should replace the normal bar so virtual keys can be bound. */
   private static boolean isConfigScreen(Screen screen) {
      if (screen == null) {
         return false;
      }

      String screenName = screen.getClass().getName().toLowerCase(Locale.ROOT);
      return screenName.contains("config") || screenName.contains("yacl") || screenName.contains("keybind") || screenName.contains("controls");
   }

   private void buildLayouts() {
      this.menuLayout = new MenuLayout();
      this.debugLayout = new DebugLayout(this);
      ActionsLayout actionsLayout = new ActionsLayout(this);
      this.inGameLayout = new InGameLayout(actionsLayout);
      this.customLayout = new CustomLayout(this);
      PopoverTouchBarItem popover = new PopoverTouchBarItem("popover");
      popover.setCollapsedRepresentation(
         new TBButton(ButtonType.MOMENTARY_PUSH_IN).setTitle(Lang.tr("mactouchmc.button.debug")).setIcon(Icons.DEBUG_SCREEN).setImagePosition(ImagePosition.LEFT).build()
      );
      popover.setCollapsedRepresentationLabel(Lang.tr("mactouchmc.button.debug"));
      popover.setShowsCloseButton(true);
      popover.setPopoverTouchBar(this.debugLayout.getTouchBar());
      actionsLayout.getTouchBar().addItem(popover);
   }

   void show(JTouchBar touchBar) {
      if (IS_MAC && windowHandle != 0L) {
         touchBar.show(windowHandle);
      }
   }

   public void debugWarn(String string, Object... arr) {
      if (mcClient.inGameHud != null) {
         Text message = Text.translatable(string, arr);
         mcClient.inGameHud.setOverlayMessage(message, false);
         Logger.log(Level.INFO, "[Debug] " + message.getString());
      }
   }

   public CustomLayout getCustomLayout() {
      return this.customLayout;
   }

   public InGameLayout getInGameLayout() {
      return this.inGameLayout;
   }

   public MenuLayout getMenuLayout() {
      return this.menuLayout;
   }
}
