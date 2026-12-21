package com.roockydev.mactouchmc.layout;

import com.roockydev.mactouchmc.api.TouchBarLayout;
import com.thizzer.jtouchbar.JTouchBar;

public class LayoutManager {
   private static LayoutManager instance;
   private TouchBarLayout currentLayout;
   private long windowHandle;

   private LayoutManager() {
   }

   public static LayoutManager getInstance() {
      if (instance == null) {
         instance = new LayoutManager();
      }

      return instance;
   }

   public void setWindowHandle(long handle) {
      this.windowHandle = handle;
   }

   public void setLayout(TouchBarLayout layout) {
      if (layout != null) {
         if (this.currentLayout != layout) {
            System.out.println("[DEBUG] LayoutManager: Switching layout to " + layout.getClass().getSimpleName());
            this.currentLayout = layout;
            this.show(layout.getTouchBar());
         }
      }
   }

   private void show(JTouchBar touchBar) {
      if (this.windowHandle != 0L) {
         touchBar.show(this.windowHandle);
      }
   }

   public void forceShow() {
      if (this.currentLayout != null) {
         this.show(this.currentLayout.getTouchBar());
      }
   }

   public void update() {
      if (this.currentLayout != null) {
      }
   }

   public TouchBarLayout getCurrentLayout() {
      return this.currentLayout;
   }
}
