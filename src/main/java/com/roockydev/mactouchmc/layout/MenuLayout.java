package com.roockydev.mactouchmc.layout;

import com.roockydev.mactouchmc.MacTouchMC;
import com.thizzer.jtouchbar.item.TouchBarItem;
import com.thizzer.jtouchbar.item.view.TouchBarTextField;
import net.minecraft.client.MinecraftClient;

/** Menu bar: the Minecraft version followed by the Buttons, Actions and Debug tabs. */
public class MenuLayout extends BaseLayout {
  public MenuLayout(MacTouchMC mod) {
    super("main");
    this.initWidgets(mod);
  }

  private void initWidgets(MacTouchMC mod) {
    TouchBarTextField tbtf = new TouchBarTextField();
    tbtf.setStringValue("Minecraft " + MinecraftClient.getInstance().getGameVersion());
    this.touchBar.addItem(new TouchBarItem("mactb_info", tbtf));
    for (var widget : BarWidgets.tabs(mod, null)) {
      this.addWidget(widget);
    }
  }
}
