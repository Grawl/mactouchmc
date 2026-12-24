package com.roockydev.mactouchmc.layout;

import com.roockydev.mactouchmc.Helper;
import com.roockydev.mactouchmc.IconCatalog;
import com.roockydev.mactouchmc.MacTouchMC;
import com.roockydev.mactouchmc.TBButton;
import com.roockydev.mactouchmc.components.TBButtonWidget;
import com.roockydev.mactouchmc.config.ActionButton;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.debug.DebugHudEntries;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.command.DefaultPermissions;

/** F3 debug actions in the bug popover: chunks, hitboxes, boundaries, copy data, resources and pause. */
public class DebugLayout extends BaseLayout {
  private final MacTouchMC mod;
  private final MinecraftClient mcc = MinecraftClient.getInstance();
  private TBButtonWidget backWidget;

  public DebugLayout(MacTouchMC mod, boolean standalone) {
    super("debug");
    this.mod = mod;
    this.initWidgets();
    if (standalone) {
      this.backWidget = BarWidgets.back(mod);
      this.addWidget(this.backWidget);
    }
  }

  /** Shows the back cross dimmed while this bar is only a preview of a settings tab. */
  public void setBackDisabled(boolean disabled) {
    if (this.backWidget != null) {
      this.backWidget.getView().setImage(IconCatalog.popoverCloseImage(disabled));
    }
  }

  private void initWidgets() {
    for (ActionButton action : ActionButton.enabled(ActionButton.Group.DEBUG)) {
      switch (action) {
        case RELOAD_CHUNKS -> this.initReloadChunks();
        case SHOW_HITBOXES -> this.initHitboxes();
        case SHOW_CHUNK_BOUNDARIES -> this.initChunkBoundaries();
        case COPY_DATA -> this.initCopyData();
        case RELOAD_RESOURCE_PACKS -> this.initReloadResources();
        case PAUSE_WITHOUT_PAUSE_MENU -> this.initPause();
        default -> {}
      }
    }
  }

  private void initReloadChunks() {
    TBButtonWidget widget = this.iconButton(ActionButton.RELOAD_CHUNKS);
    widget
        .getView()
        .setAction(
            view -> {
              this.mcc.worldRenderer.reload();
              this.mod.debugWarn("debug.reload_chunks.message");
            });
    this.addWidget(widget);
  }

  private void initHitboxes() {
    TBButtonWidget widget = this.iconButton(ActionButton.SHOW_HITBOXES);
    boolean hitboxes = this.mcc.debugHudEntryList.isEntryVisible(DebugHudEntries.ENTITY_HITBOXES);
    TBButton.setActive(widget.getView(), hitboxes);
    widget
        .getView()
        .setAction(
            view -> {
              boolean newState =
                  this.mcc.debugHudEntryList.toggleVisibility(DebugHudEntries.ENTITY_HITBOXES);
              TBButton.setActive(widget.getView(), newState);
              this.mod.debugWarn(newState ? "debug.show_hitboxes.on" : "debug.show_hitboxes.off");
            });
    this.addWidget(widget);
  }

  private void initChunkBoundaries() {
    TBButtonWidget widget = this.iconButton(ActionButton.SHOW_CHUNK_BOUNDARIES);
    boolean chunkBorders = this.mcc.debugHudEntryList.isEntryVisible(DebugHudEntries.CHUNK_BORDERS);
    TBButton.setActive(widget.getView(), chunkBorders);
    widget
        .getView()
        .setAction(
            view -> {
              boolean show =
                  this.mcc.debugHudEntryList.toggleVisibility(DebugHudEntries.CHUNK_BORDERS);
              TBButton.setActive(widget.getView(), show);
              this.mod.debugWarn(show ? "debug.chunk_boundaries.on" : "debug.chunk_boundaries.off");
            });
    this.addWidget(widget);
  }

  private void initCopyData() {
    TBButtonWidget widget = this.iconButton(ActionButton.COPY_DATA);
    widget
        .getView()
        .setAction(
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
                } else {
                  this.mod.debugWarn("mactouchmc.message.nothing_copied");
                }
              } else {
                this.mod.debugWarn("mactouchmc.message.nothing_copied");
              }
            });
    this.addWidget(widget);
  }

  private void initReloadResources() {
    TBButtonWidget widget = this.iconButton(ActionButton.RELOAD_RESOURCE_PACKS);
    widget
        .getView()
        .setAction(
            view -> {
              this.mod.debugWarn("debug.reload_resourcepacks.message");
              this.mcc.reloadResources();
              this.mod.reload();
            });
    this.addWidget(widget);
  }

  private void initPause() {
    TBButtonWidget widget = this.iconButton(ActionButton.PAUSE_WITHOUT_PAUSE_MENU);
    widget.getView().setAction(view -> this.mcc.setScreen(new GameMenuScreen(true)));
    this.addWidget(widget);
  }

  private TBButtonWidget iconButton(ActionButton action) {
    return ActionWidgets.create(action);
  }
}
