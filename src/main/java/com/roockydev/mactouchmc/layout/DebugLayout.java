package com.roockydev.mactouchmc.layout;

import com.mojang.blaze3d.platform.TextureUtil;
import com.roockydev.mactouchmc.Helper;
import com.roockydev.mactouchmc.IconCatalog;
import com.roockydev.mactouchmc.MacTouchMC;
import com.roockydev.mactouchmc.TBButton;
import com.roockydev.mactouchmc.components.TBButtonWidget;
import com.roockydev.mactouchmc.config.ActionButton;
import java.nio.file.Path;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.debug.DebugHudEntries;
import net.minecraft.client.gui.screen.DebugOptionsScreen;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.GameModeSwitcherScreen;
import net.minecraft.command.DefaultPermissions;
import net.minecraft.server.command.VersionCommand;

/** F3 debug actions in the Debug bar: chunks, hitboxes, boundaries, copy data, resources, pause and the remaining vanilla debug keys. */
public class DebugLayout extends BaseLayout {
  private final MacTouchMC mod;
  private static final int COMPACT_WIDTH = (int) CustomBarLayout.COMPACT_WIDTH;
  private static final int BUTTON_WIDTH = ActionWidgets.BUTTON_WIDTH;
  private static final int MAX_FULL_WIDTH_BUTTONS = 14;
  private final MinecraftClient mcc = MinecraftClient.getInstance();
  private final List<ActionButton> actions;
  private final int buttonWidth;
  private TBButtonWidget backWidget;

  public DebugLayout(MacTouchMC mod, boolean standalone) {
    super("debug");
    this.mod = mod;
    this.actions = ActionButton.enabled(ActionButton.Group.DEBUG);
    int visibleWidgets = this.actions.size() + (standalone ? 1 : 0);
    this.buttonWidth = visibleWidgets > MAX_FULL_WIDTH_BUTTONS ? COMPACT_WIDTH : BUTTON_WIDTH;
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
    for (ActionButton action : this.actions) {
      switch (action) {
        case RELOAD_CHUNKS -> this.initReloadChunks();
        case SHOW_HITBOXES -> this.initHitboxes();
        case SHOW_CHUNK_BOUNDARIES -> this.initChunkBoundaries();
        case COPY_DATA -> this.initCopyData();
        case RELOAD_RESOURCE_PACKS -> this.initReloadResources();
        case PAUSE_WITHOUT_PAUSE_MENU -> this.initPause();
        case GAME_MODE_SWITCHER -> this.initGameModeSwitcher();
        case DEBUG_OPTIONS -> this.initDebugOptions();
        case DUMP_DYNAMIC_TEXTURES -> this.initDumpDynamicTextures();
        case PROFILING -> this.initProfiling();
        case VERSION_INFO -> this.initVersionInfo();
        case PROFILING_CHART -> this.initProfilingChart();
        case FPS_CHARTS -> this.initFpsCharts();
        case NETWORK_CHARTS -> this.initNetworkCharts();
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
    widget.getView().setAction(view -> this.mcc.setScreen(new GameMenuScreen(false)));
    this.addWidget(widget);
  }

  private void initGameModeSwitcher() {
    TBButtonWidget widget = this.iconButton(ActionButton.GAME_MODE_SWITCHER);
    widget
        .getView()
        .setAction(
            view -> {
              if (this.mcc.player != null
                  && this.mcc.canSwitchGameMode()
                  && this.mcc
                      .player
                      .getPermissions()
                      .hasPermission(DefaultPermissions.GAMEMASTERS)) {
                this.mcc.setScreen(new GameModeSwitcherScreen());
              } else {
                this.mod.debugWarn("debug.gamemodes.error");
              }
            });
    this.addWidget(widget);
  }

  private void initDebugOptions() {
    TBButtonWidget widget = this.iconButton(ActionButton.DEBUG_OPTIONS);
    widget.getView().setAction(view -> this.mcc.setScreen(new DebugOptionsScreen()));
    this.addWidget(widget);
  }

  private void initDumpDynamicTextures() {
    TBButtonWidget widget = this.iconButton(ActionButton.DUMP_DYNAMIC_TEXTURES);
    widget
        .getView()
        .setAction(
            view -> {
              Path directory =
                  TextureUtil.getDebugTexturePath(this.mcc.runDirectory.toPath().toAbsolutePath());
              this.mcc.getTextureManager().dumpDynamicTextures(directory);
              this.mod.debugWarn("debug.dump_dynamic_textures", directory.toString());
            });
    this.addWidget(widget);
  }

  private void initProfiling() {
    TBButtonWidget widget = this.iconButton(ActionButton.PROFILING);
    widget
        .getView()
        .setAction(
            view -> {
              boolean started =
                  this.mcc.toggleDebugProfiler(
                      message -> this.mcc.inGameHud.getChatHud().addMessage(message));
              if (started) {
                this.mod.debugWarn(
                    "debug.profiling.start",
                    10,
                    this.mcc.options.debugModifierKey.getBoundKeyLocalizedText(),
                    this.mcc.options.debugProfilingKey.getBoundKeyLocalizedText());
              }
            });
    this.addWidget(widget);
  }

  private void initVersionInfo() {
    TBButtonWidget widget = this.iconButton(ActionButton.VERSION_INFO);
    widget
        .getView()
        .setAction(
            view ->
                VersionCommand.acceptInfo(
                    text -> this.mcc.inGameHud.getChatHud().addMessage(text)));
    this.addWidget(widget);
  }

  private void initProfilingChart() {
    this.initChartToggle(
        ActionButton.PROFILING_CHART,
        () -> this.mcc.getDebugHud().shouldShowRenderingChart(),
        () -> this.mcc.getDebugHud().toggleRenderingChart());
  }

  private void initFpsCharts() {
    this.initChartToggle(
        ActionButton.FPS_CHARTS,
        () -> this.mcc.getDebugHud().shouldRenderTickCharts(),
        () -> this.mcc.getDebugHud().toggleRenderingAndTickCharts());
  }

  private void initNetworkCharts() {
    this.initChartToggle(
        ActionButton.NETWORK_CHARTS,
        () -> this.mcc.getDebugHud().shouldShowPacketSizeAndPingCharts(),
        () -> this.mcc.getDebugHud().togglePacketSizeAndPingCharts());
  }

  private void initChartToggle(ActionButton action, BooleanSupplier state, Runnable toggler) {
    TBButtonWidget widget = this.iconButton(action);
    TBButton.setActive(widget.getView(), state.getAsBoolean());
    widget
        .getView()
        .setAction(
            view -> {
              toggler.run();
              TBButton.setActive(widget.getView(), state.getAsBoolean());
            });
    this.addWidget(widget);
  }

  private TBButtonWidget iconButton(ActionButton action) {
    return ActionWidgets.create(action, this.buttonWidth);
  }
}
