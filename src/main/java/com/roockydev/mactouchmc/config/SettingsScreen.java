package com.roockydev.mactouchmc.config;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Shared settings shell: title, panel geometry and the Buttons / Actions / Debug tabs. */
public abstract class SettingsScreen extends Screen {
  public enum Tab {
    GENERAL("mactouchmc.settings.tab.general"),
    BUTTONS("mactouchmc.settings.tab.buttons"),
    ACTIONS("mactouchmc.settings.tab.actions"),
    DEBUG("mactouchmc.settings.tab.debug");

    private final String labelKey;

    Tab(String labelKey) {
      this.labelKey = labelKey;
    }

    public String labelKey() {
      return this.labelKey;
    }
  }

  private static final int PANEL_WIDTH = 440;
  protected static final int TITLE_Y = 5;
  private static final int PANEL_TOP = 17;
  private static final int TAB_TOP = 20;
  private static final int TAB_HEIGHT = 16;
  private static final int TAB_GAP = 4;
  private final Screen parent;
  private final Tab activeTab;
  private final List<ButtonWidget> tabButtons = new ArrayList<>();

  protected SettingsScreen(Screen parent, Tab activeTab) {
    super(Text.literal(settingsTitle()));
    this.parent = parent;
    this.activeTab = activeTab;
  }

  /** Title shows the mod name and the running mod version. */
  private static String settingsTitle() {
    return FabricLoader.getInstance()
        .getModContainer("mactouchmc")
        .map(container -> "MACtouchMC " + container.getMetadata().getVersion().getFriendlyString())
        .orElse("MACtouchMC");
  }

  protected Screen parent() {
    return this.parent;
  }

  protected int panelWidth() {
    return Math.min(PANEL_WIDTH, this.width - 16);
  }

  protected int panelLeft() {
    return (this.width - this.panelWidth()) / 2;
  }

  protected int bottomY() {
    return Math.max(196, this.height - 28);
  }

  protected int contentTop() {
    return TAB_TOP + TAB_HEIGHT + 6;
  }

  /** Adds the three tab buttons; call at the start of init(). */
  protected void initTabs() {
    this.tabButtons.clear();
    int left = this.panelLeft();
    Tab[] tabs = Tab.values();
    int tabWidth = (this.panelWidth() - (tabs.length - 1) * TAB_GAP) / tabs.length;
    for (int index = 0; index < tabs.length; index++) {
      Tab tab = tabs[index];
      ButtonWidget button =
          ButtonWidget.builder(
                  Text.translatable(tab.labelKey()),
                  pressed -> {
                    if (tab != this.activeTab) {
                      this.onTabLeaving();
                      this.client.setScreen(openTab(this.parent, tab));
                    }
                  })
              .position(left + index * (tabWidth + TAB_GAP), TAB_TOP)
              .size(tabWidth, TAB_HEIGHT)
              .build();
      this.tabButtons.add(button);
      this.addDrawableChild(button);
    }
  }

  /** Called before switching to another tab; pages with unsaved edits persist them here. */
  protected void onTabLeaving() {}

  private static Screen openTab(Screen parent, Tab tab) {
    return switch (tab) {
      case GENERAL -> new GeneralSettingsScreen(parent);
      case BUTTONS -> new ButtonEditorScreen(parent);
      case ACTIONS -> new ActionSettingsScreen(parent);
      case DEBUG -> new DebugSettingsScreen(parent);
    };
  }

  protected void drawSettingsBackground(DrawContext context) {
    context.fill(0, 0, this.width, this.height, 0xC0101014);
    int left = this.panelLeft();
    int panelWidth = this.panelWidth();
    context.fill(
        left - 6,
        PANEL_TOP,
        left + panelWidth + 6,
        Math.min(this.height, this.bottomY() + 24),
        0x90000000);
  }

  /** Draws the window title with a margin from the top edge and from the panel below it. */
  protected void drawSettingsTitle(DrawContext context) {
    context.drawCenteredTextWithShadow(
        this.textRenderer, this.title, this.width / 2, TITLE_Y, 0xFFFFFFFF);
  }

  /** Highlights the active tab after the widgets are drawn. */
  protected void highlightActiveTab(DrawContext context) {
    ButtonWidget active = this.tabButtons.get(this.activeTab.ordinal());
    context.fill(
        active.getX() + 2,
        active.getY() + 2,
        active.getX() + active.getWidth() - 2,
        active.getY() + active.getHeight() - 2,
        0x500A84FF);
    UiDraw.outline(context, active.getX(), active.getY(), active.getWidth(), active.getHeight(), 2);
  }
}
