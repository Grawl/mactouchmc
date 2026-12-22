package com.roockydev.mactouchmc.layout;

import com.roockydev.mactouchmc.Helper;
import com.roockydev.mactouchmc.IconCatalog;
import com.roockydev.mactouchmc.MacTouchMC;
import com.roockydev.mactouchmc.TBButton;
import com.roockydev.mactouchmc.components.TBButtonWidget;
import com.thizzer.jtouchbar.common.ImagePosition;
import com.thizzer.jtouchbar.item.view.TouchBarButton.ButtonType;
import com.thizzer.jtouchbar.item.view.action.TouchBarViewAction;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.debug.DebugHudEntries;
import net.minecraft.command.DefaultPermissions;

/** F3 debug actions in the bug popover: chunks, hitboxes, boundaries, copy data, gamemode and resource reload. */
public class DebugLayout extends BaseLayout {
  private static final int BUTTON_WIDTH = 40;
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
            "pixel:reload",
            ButtonType.MOMENTARY_PUSH_IN,
            view -> {
              this.mcc.worldRenderer.reload();
              this.mod.debugWarn("debug.reload_chunks.message");
            }));
    boolean hitboxes = this.mcc.debugHudEntryList.isEntryVisible(DebugHudEntries.ENTITY_HITBOXES);
    TBButtonWidget showHitboxes =
        this.createWidget("f3_show_hitboxes", "pixel:frame", ButtonType.MOMENTARY_PUSH_IN);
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
            "f3_show_chunk_boundaries", "pixel:grid-2x2-2", ButtonType.MOMENTARY_PUSH_IN);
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
            "pixel:copy",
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
            "pixel:shuffle",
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
            "pixel:refresh",
            ButtonType.MOMENTARY_PUSH_IN,
            view -> {
              this.mod.debugWarn("debug.reload_resourcepacks.message");
              this.mcc.reloadResources();
              this.mod.reload();
            }));
  }

  private TBButtonWidget createWidget(String id, String icon, ButtonType type) {
    TBButton builder =
        new TBButton(type)
            .setImage(IconCatalog.image(icon))
            .setImagePosition(ImagePosition.ONLY)
            .setPreferredWidth(BUTTON_WIDTH);
    return new TBButtonWidget(id, builder);
  }

  private TBButtonWidget createButton(
      String id, String icon, ButtonType type, TouchBarViewAction action) {
    TBButtonWidget widget = this.createWidget(id, icon, type);
    widget.getView().setAction(action);
    return widget;
  }
}
