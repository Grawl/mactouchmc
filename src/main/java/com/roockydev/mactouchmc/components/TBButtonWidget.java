package com.roockydev.mactouchmc.components;

import com.roockydev.mactouchmc.TBButton;
import com.roockydev.mactouchmc.api.TouchBarWidget;
import com.thizzer.jtouchbar.item.TouchBarItem;
import com.thizzer.jtouchbar.item.view.TouchBarButton;
import net.minecraft.client.MinecraftClient;

public class TBButtonWidget implements TouchBarWidget {
   private final String id;
   private final TouchBarItem item;
   private final TouchBarButton buttonView;
   private final TBButton builder;

   public TBButtonWidget(String id, TBButton builder) {
      this.id = id;
      this.builder = builder;
      this.buttonView = builder.build();
      this.item = new TouchBarItem(id, this.buttonView);
   }

   @Override
   public String getID() {
      return this.id;
   }

   @Override
   public TouchBarItem getTouchBarItem() {
      return this.item;
   }

   @Override
   public void update(MinecraftClient client) {
   }

   public TouchBarButton getView() {
      return this.buttonView;
   }
}
