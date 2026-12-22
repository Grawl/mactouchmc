package com.roockydev.mactouchmc;

import com.thizzer.jtouchbar.common.Color;
import com.thizzer.jtouchbar.common.Image;
import com.thizzer.jtouchbar.item.view.TouchBarButton;
import com.thizzer.jtouchbar.item.view.TouchBarButton.ButtonType;
import com.thizzer.jtouchbar.item.view.action.TouchBarViewAction;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class TBButton {
  /** Blue background for the selected hotbar slot and active toggles. */
  public static final Color ACTIVE_COLOR = new Color(10.0F / 255.0F, 132.0F / 255.0F, 1.0F);

  private ButtonType buttonType;
  private String title = "";
  private Color color;
  private Image image;
  private Color titleColor;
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

  /** Colours the whole button with the active blue background when active, or returns it to the default dark button. */
  public static void setActive(TouchBarButton view, boolean active) {
    view.setBezelColor(active ? ACTIVE_COLOR : null);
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

  public TBButton setTitleColor(@Nullable Color titleColor) {
    this.titleColor = titleColor;
    return this;
  }

  @Nullable
  public Color getTitleColor() {
    return this.titleColor;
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

    if (this.titleColor != null) {
      btn.setTitleColor(this.titleColor);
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
