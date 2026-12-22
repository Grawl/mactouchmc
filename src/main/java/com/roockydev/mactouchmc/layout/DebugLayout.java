package com.roockydev.mactouchmc.layout;

import com.roockydev.mactouchmc.Helper;
import com.roockydev.mactouchmc.Icons;
import com.roockydev.mactouchmc.MacTouchMC;
import com.roockydev.mactouchmc.TBButton;
import com.roockydev.mactouchmc.components.TBButtonWidget;
import com.thizzer.jtouchbar.common.ImagePosition;
import com.thizzer.jtouchbar.item.view.TouchBarButton.ButtonType;
import com.thizzer.jtouchbar.item.view.action.TouchBarViewAction;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.debug.DebugHudEntries;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.command.DefaultPermissions;

public class DebugLayout extends BaseLayout {
  private final MacTouchMC mod;
  private final MinecraftClient mcc = MinecraftClient.getInstance();

  public DebugLayout(MacTouchMC mod) {
    super("debug");
    this.mod = mod;
    this.initWidgets();
  }

  private void initWidgets() {
    this.addWidget(
        this.createButton(
            "f3_reload_chunks",
            Icons.F3_RELOAD_CHUNKS,
            ButtonType.MOMENTARY_PUSH_IN,
            view -> {
              this.mcc.worldRenderer.reload();
              this.mod.debugWarn("debug.reload_chunks.message");
            }));
    boolean hitboxes = this.mcc.debugHudEntryList.isEntryVisible(DebugHudEntries.ENTITY_HITBOXES);
    TBButtonWidget showHitboxes =
        this.createWidget("f3_show_hitboxes", Icons.F3_SHOW_HITBOXES, ButtonType.MOMENTARY_PUSH_IN);
    TBButton.setActive(showHitboxes.getView(), hitboxes);
    showHitboxes
        .getView()
        .setAction(
            view -> {
              boolean newState =
                  this.mcc.debugHudEntryList.toggleVisibility(DebugHudEntries.ENTITY_HITBOXES);
              TBButton.setActive(showHitboxes.getView(), newState);
              this.mod.debugWarn(newState ? "debug.show_hitboxes.on" : "debug.show_hitboxes.off");
            });
    this.addWidget(showHitboxes);
    boolean chunkBorders = this.mcc.debugHudEntryList.isEntryVisible(DebugHudEntries.CHUNK_BORDERS);
    TBButtonWidget chunkBoundaries =
        this.createWidget(
            "f3_show_chunk_boundaries",
            Icons.F3_SHOW_CHUNK_BOUNDARIES,
            ButtonType.MOMENTARY_PUSH_IN);
    TBButton.setActive(chunkBoundaries.getView(), chunkBorders);
    chunkBoundaries
        .getView()
        .setAction(
            view -> {
              boolean show =
                  this.mcc.debugHudEntryList.toggleVisibility(DebugHudEntries.CHUNK_BORDERS);
              TBButton.setActive(chunkBoundaries.getView(), show);
              this.mod.debugWarn(show ? "debug.chunk_boundaries.on" : "debug.chunk_boundaries.off");
            });
    this.addWidget(chunkBoundaries);
    this.addWidget(
        this.createButton(
            "f3_copy_data",
            Icons.F3_COPY_DATA,
            ButtonType.MOMENTARY_PUSH_IN,
            view -> {
              if (this.mcc.player != null && !this.mcc.player.hasReducedDebugInfo()) {
                String message =
                    Helper.copyLookAt(
                        this.mcc
                            .player
                            .getPermissions()
                            .hasPermission(DefaultPermissions.GAMEMASTERS));
                if (message != null) {
                  this.mod.debugWarn(message);
                }
              }
            }));
    this.addWidget(
        this.createButton(
            "f3_cycle_gamemode",
            Icons.F3_CYCLE_GAMEMODE,
            ButtonType.SWITCH,
            view -> {
              if (this.mcc.player != null) {
                if (!this.mcc
                    .player
                    .getPermissions()
                    .hasPermission(DefaultPermissions.GAMEMASTERS)) {
                  this.mod.debugWarn("debug.creative_spectator.error");
                } else if (this.mcc.player.isCreative()) {
                  this.mcc.player.networkHandler.sendChatCommand("gamemode spectator");
                } else if (this.mcc.player.isSpectator()
                    || !this.mcc.player.isCreative() && !this.mcc.player.isSpectator()) {
                  this.mcc.player.networkHandler.sendChatCommand("gamemode creative");
                }
              }
            }));
    this.addWidget(
        this.createButton(
            "f3_reload_resource_packs",
            Icons.F3_RELOAD_RESOURCE_PACKS,
            ButtonType.MOMENTARY_PUSH_IN,
            view -> {
              this.mod.debugWarn("debug.reload_resourcepacks.message");
              this.mcc.reloadResources();
              this.mod.reload();
            }));
    this.addWidget(
        this.createButton(
            "f3_pause_without_pause_menu",
            Icons.F3_PAUSE_WITHOUT_PAUSE_MENU,
            ButtonType.MOMENTARY_PUSH_IN,
            view -> this.mcc.setScreen(new GameMenuScreen(true))));
  }

  private TBButtonWidget createWidget(String id, Icons icon, ButtonType type) {
    TBButton builder = new TBButton(type).setIcon(icon).setImagePosition(ImagePosition.ONLY);
    return new TBButtonWidget(id, builder);
  }

  private TBButtonWidget createButton(
      String id, Icons icon, ButtonType type, TouchBarViewAction action) {
    TBButtonWidget widget = this.createWidget(id, icon, type);
    widget.getView().setAction(action);
    return widget;
  }
}
