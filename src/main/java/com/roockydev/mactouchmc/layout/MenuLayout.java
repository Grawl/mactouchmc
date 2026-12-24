package com.roockydev.mactouchmc.layout;

import com.roockydev.mactouchmc.MacTouchMC;
import com.roockydev.mactouchmc.components.TBButtonWidget;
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
    for (TBButtonWidget widget : BarWidgets.tabs(mod)) {
      this.addWidget(widget);
    }

    this.addWidget(BarWidgets.settings(mod));
  }
}
