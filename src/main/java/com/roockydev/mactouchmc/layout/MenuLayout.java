package com.roockydev.mactouchmc.layout;

import com.thizzer.jtouchbar.item.TouchBarItem;
import com.thizzer.jtouchbar.item.view.TouchBarTextField;
import net.minecraft.client.MinecraftClient;

public class MenuLayout extends BaseLayout {
  public MenuLayout() {
    super("main");
    this.initWidgets();
  }

  private void initWidgets() {
    TouchBarTextField tbtf = new TouchBarTextField();
    tbtf.setStringValue("Minecraft " + MinecraftClient.getInstance().getGameVersion());
    this.touchBar.addItem(new TouchBarItem("mactb_info", tbtf));
  }
}
