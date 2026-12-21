package com.roockydev.mactouchmc.layout;

import com.roockydev.mactouchmc.Lang;
import com.thizzer.jtouchbar.item.TouchBarItem;
import com.thizzer.jtouchbar.item.view.TouchBarTextField;

public class MenuLayout extends BaseLayout {
   public MenuLayout() {
      super("main");
      this.initWidgets();
   }

   private void initWidgets() {
      TouchBarTextField tbtf = new TouchBarTextField();
      tbtf.setStringValue(Lang.tr("mactouchmc.menu.title"));
      this.touchBar.addItem(new TouchBarItem("mactb_info", tbtf));
   }
}
