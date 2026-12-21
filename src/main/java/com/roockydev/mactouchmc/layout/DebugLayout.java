package com.roockydev.mactouchmc.layout;

import com.roockydev.mactouchmc.Helper;
import com.roockydev.mactouchmc.Icons;
import com.roockydev.mactouchmc.Lang;
import com.roockydev.mactouchmc.MacTouchMC;
import com.roockydev.mactouchmc.TBButton;
import com.roockydev.mactouchmc.components.TBButtonWidget;
import com.thizzer.jtouchbar.item.view.TouchBarButton.ButtonType;
import com.thizzer.jtouchbar.item.view.action.TouchBarViewAction;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.debug.DebugHudEntries;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.command.DefaultPermissions;
import org.lwjgl.glfw.GLFW;

public class DebugLayout extends BaseLayout {
   private final MacTouchMC mod;
   private final MinecraftClient mcc = MinecraftClient.getInstance();

   public DebugLayout(MacTouchMC mod) {
      super("debug");
      this.mod = mod;
      this.initWidgets();
   }

   private void initWidgets() {
      this.addWidget(this.createButton("f3_reload_chunks", Lang.tr("mactouchmc.button.reload_chunks"), Icons.F3_RELOAD_CHUNKS, ButtonType.MOMENTARY_PUSH_IN, view -> {
         this.mcc.worldRenderer.reload();
         this.mod.debugWarn("debug.reload_chunks.message");
      }));
      boolean hitboxes = this.mcc.debugHudEntryList.isEntryVisible(DebugHudEntries.ENTITY_HITBOXES);
      TBButtonWidget showHitboxes = this.createWidget("f3_show_hitboxes", Lang.tr(hitboxes ? "mactouchmc.state.enabled" : "mactouchmc.state.disabled"), Icons.F3_SHOW_HITBOXES, ButtonType.ON_OFF);
      showHitboxes.getView().setImage(Icons.F3_SHOW_HITBOXES.getDefaultIcon(hitboxes));
      showHitboxes.getView().setAction(view -> {
         boolean newState = this.mcc.debugHudEntryList.toggleVisibility(DebugHudEntries.ENTITY_HITBOXES);
         showHitboxes.getView().setTitle(Lang.tr(newState ? "mactouchmc.state.enabled" : "mactouchmc.state.disabled"));
         showHitboxes.getView().setImage(Icons.F3_SHOW_HITBOXES.getDefaultIcon(newState));
         this.mod.debugWarn(newState ? "debug.show_hitboxes.on" : "debug.show_hitboxes.off");
      });
      this.addWidget(showHitboxes);
      boolean chunkBorders = this.mcc.debugHudEntryList.isEntryVisible(DebugHudEntries.CHUNK_BORDERS);
      TBButtonWidget chunkBoundaries = this.createWidget(
         "f3_show_chunk_boundaries", Lang.tr(chunkBorders ? "mactouchmc.state.enabled" : "mactouchmc.state.disabled"), Icons.F3_SHOW_CHUNK_BOUNDARIES, ButtonType.ON_OFF
      );
      chunkBoundaries.getView().setImage(Icons.F3_SHOW_CHUNK_BOUNDARIES.getDefaultIcon(chunkBorders));
      chunkBoundaries.getView().setAction(view -> {
         boolean show = this.mcc.debugHudEntryList.toggleVisibility(DebugHudEntries.CHUNK_BORDERS);
         chunkBoundaries.getView().setTitle(Lang.tr(show ? "mactouchmc.state.enabled" : "mactouchmc.state.disabled"));
         chunkBoundaries.getView().setImage(Icons.F3_SHOW_CHUNK_BOUNDARIES.getDefaultIcon(show));
         this.mod.debugWarn(show ? "debug.chunk_boundaries.on" : "debug.chunk_boundaries.off");
      });
      this.addWidget(chunkBoundaries);
      this.addWidget(this.createButton("f3_copy_data", Lang.tr("mactouchmc.button.copy_data"), Icons.F3_COPY_DATA, ButtonType.MOMENTARY_PUSH_IN, view -> {
         if (this.mcc.player != null && !this.mcc.player.hasReducedDebugInfo()) {
            Helper.copyLookAt(this.mcc.player.getPermissions().hasPermission(DefaultPermissions.GAMEMASTERS), !InputUtil.isKeyPressed(this.mcc.getWindow(), GLFW.GLFW_KEY_LEFT_SHIFT));
         }
      }));
      this.addWidget(this.createButton("f3_cycle_gamemode", Lang.tr("mactouchmc.button.cycle_gamemode"), Icons.F3_CYCLE_GAMEMODE, ButtonType.SWITCH, view -> {
         if (this.mcc.player != null) {
            if (!this.mcc.player.getPermissions().hasPermission(DefaultPermissions.GAMEMASTERS)) {
               this.mod.debugWarn("debug.creative_spectator.error");
            } else if (this.mcc.player.isCreative()) {
               this.mcc.player.networkHandler.sendChatCommand("gamemode spectator");
            } else if (this.mcc.player.isSpectator() || !this.mcc.player.isCreative() && !this.mcc.player.isSpectator()) {
               this.mcc.player.networkHandler.sendChatCommand("gamemode creative");
            }
         }
      }));
      this.addWidget(this.createButton("f3_reload_resource_packs", Lang.tr("mactouchmc.button.reload_resources"), Icons.F3_RELOAD_RESOURCE_PACKS, ButtonType.MOMENTARY_PUSH_IN, view -> {
         this.mod.debugWarn("debug.reload_resourcepacks.message");
         this.mcc.reloadResources();
         this.mod.reload();
      }));
      this.addWidget(
         this.createButton(
            "f3_pause_without_pause_menu",
            Lang.tr("mactouchmc.button.pause_without_menu"),
            Icons.F3_PAUSE_WITHOUT_PAUSE_MENU,
            ButtonType.MOMENTARY_PUSH_IN,
            view -> this.mcc.setScreen(new GameMenuScreen(true))
         )
      );
   }

   private TBButtonWidget createWidget(String id, String title, Icons icon, ButtonType type) {
      TBButton builder = new TBButton(type).setTitle(title).setIcon(icon).setImagePosition(1);
      return new TBButtonWidget(id, builder);
   }

   private TBButtonWidget createButton(String id, String title, Icons icon, ButtonType type, TouchBarViewAction action) {
      TBButtonWidget widget = this.createWidget(id, title, icon, type);
      widget.getView().setAction(action);
      return widget;
   }
}
