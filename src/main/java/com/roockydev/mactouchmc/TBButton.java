package com.roockydev.mactouchmc;

import com.thizzer.jtouchbar.common.Color;
import com.thizzer.jtouchbar.common.Image;
import com.thizzer.jtouchbar.item.view.TouchBarButton;
import com.thizzer.jtouchbar.item.view.TouchBarButton.ButtonType;
import com.thizzer.jtouchbar.item.view.action.TouchBarViewAction;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class TBButton {
   private ButtonType buttonType;
   private String title = "";
   private Boolean enabled;
   private Color color;
   private Image image;
   private Icons icon;
   private int imagePosition = 0;
   private int preferredWidth;
   private TouchBarViewAction action;

   public TBButton(@NotNull ButtonType buttonType) {
      this.buttonType = buttonType;
   }

   public TBButton setButtonType(@NotNull ButtonType buttonType) {
      this.buttonType = buttonType;
      return this;
   }

   @NotNull
   public ButtonType getButtonType() {
      return this.buttonType;
   }

   public TBButton setTitle(@Nullable String title) {
      this.title = title;
      return this;
   }

   @Nullable
   public String getTitle() {
      return this.title;
   }

   public TBButton setEnabled(boolean enabled) {
      this.enabled = enabled;
      this.title = Lang.tr(enabled ? "mactouchmc.state.enabled" : "mactouchmc.state.disabled");
      return this;
   }

   public Boolean getEnabled() {
      return this.enabled;
   }

   public TBButton setColor(@Nullable Color color) {
      this.color = color;
      return this;
   }

   @Nullable
   public Color getColor() {
      return this.color;
   }

   public TBButton setImage(@Nullable Image image) {
      this.image = image;
      return this;
   }

   @Nullable
   public Image getImage() {
      return this.image;
   }

   public TBButton setIcon(@Nullable Icons icon) {
      this.icon = icon;
      if (icon == null) {
         this.image = null;
      } else if (this.enabled != null) {
         this.image = icon.getIcon(this.enabled);
      } else {
         this.image = icon.getIcon();
      }

      return this;
   }

   @Nullable
   public Icons getIcon() {
      return this.icon;
   }

   public TBButton setImagePosition(int imagePosition) {
      this.imagePosition = imagePosition;
      return this;
   }

   public int getImagePosition() {
      return this.imagePosition;
   }

   public TBButton setPreferredWidth(int preferredWidth) {
      this.preferredWidth = preferredWidth;
      return this;
   }

   public TBButton setAction(@Nullable TouchBarViewAction action) {
      this.action = action;
      return this;
   }

   @Nullable
   public TouchBarViewAction getAction() {
      return this.action;
   }

   public TouchBarButton build() {
      TouchBarButton btn = new TouchBarButton();
      if (this.title != null) {
         btn.setTitle(this.title);
      }

      if (this.buttonType != null) {
         btn.setType(this.buttonType);
      }

      if (this.color != null) {
         btn.setBezelColor(this.color);
      }

      if (this.image != null) {
         btn.setImage(this.image);
      }

      btn.setImagePosition(this.imagePosition);
      if (this.preferredWidth > 0) {
         btn.setPreferredWidth(this.preferredWidth);
      }

      if (this.action != null) {
         btn.setAction(this.action);
      }

      return btn;
   }
}
