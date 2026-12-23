package com.roockydev.mactouchmc.layout;

import com.roockydev.mactouchmc.api.TouchBarLayout;
import com.roockydev.mactouchmc.api.TouchBarWidget;
import com.thizzer.jtouchbar.JTouchBar;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;

public abstract class BaseLayout implements TouchBarLayout {
  protected JTouchBar touchBar = new JTouchBar();
  protected final List<TouchBarWidget> widgets;

  public BaseLayout(String id) {
    this.touchBar.setCustomizationIdentifier(id);
    this.widgets = new ArrayList<>();
  }

  protected void addWidget(TouchBarWidget widget) {
    this.widgets.add(widget);
    this.touchBar.addItem(widget.getTouchBarItem());
  }

  public boolean isEmpty() {
    return this.widgets.isEmpty();
  }

  @Override
  public JTouchBar getTouchBar() {
    return this.touchBar;
  }

  @Override
  public void update(MinecraftClient client) {
    for (TouchBarWidget widget : this.widgets) {
      widget.update(client);
    }
  }
}
