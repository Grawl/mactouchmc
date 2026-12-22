package com.roockydev.mactouchmc.layout;

import com.roockydev.mactouchmc.HotbarIconRenderer;
import com.roockydev.mactouchmc.Icons;
import com.roockydev.mactouchmc.Lang;
import com.roockydev.mactouchmc.Logger;
import com.roockydev.mactouchmc.PngDpi;
import com.roockydev.mactouchmc.TBButton;
import com.roockydev.mactouchmc.components.TBButtonWidget;
import com.thizzer.jtouchbar.common.Image;
import com.thizzer.jtouchbar.common.ImagePosition;
import com.thizzer.jtouchbar.item.PopoverTouchBarItem;
import com.thizzer.jtouchbar.item.view.TouchBarButton.ButtonType;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import org.apache.logging.log4j.Level;

public class InGameLayout extends BaseLayout {
  private static final int HOTBAR_SLOTS = 9;
  private static final int SLOT_WIDTH = 40;
  private static final int SLOT_CANVAS_WIDTH = 80;
  private static final int SLOT_CANVAS_HEIGHT = 60;
  private static final int ITEM_SIZE = 48;
  private static final int MORE_ICON_SIZE = 56;
  private final MinecraftClient mcc = MinecraftClient.getInstance();
  private final TBButtonWidget[] hotbarWidgets = new TBButtonWidget[HOTBAR_SLOTS];
  private final String[] hotbarSignatures = new String[HOTBAR_SLOTS];
  private final boolean[] hotbarSelected = new boolean[HOTBAR_SLOTS];
  private final Map<String, Image> iconCache = new HashMap<>();
  private final Map<String, BufferedImage> itemIcons = new HashMap<>();

  public InGameLayout(
      ActionsLayout actionsLayout, DebugLayout debugLayout, CustomLayout customLayout) {
    super("inGame");
    this.initHotbar();
    this.initCustomButton(customLayout);
    this.initActionsPopover(actionsLayout);
    this.initDebugPopover(debugLayout);
  }

  private void initHotbar() {
    for (int slotIndex = 0; slotIndex < HOTBAR_SLOTS; slotIndex++) {
      int slot = slotIndex;
      TBButton builder =
          new TBButton(ButtonType.MOMENTARY_PUSH_IN)
              .setImagePosition(ImagePosition.ONLY)
              .setPreferredWidth(SLOT_WIDTH);
      TBButtonWidget widget = new TBButtonWidget("hotbar_slot_" + slotIndex, builder);
      widget.getView().setAction(view -> this.selectSlot(slot));
      this.hotbarWidgets[slotIndex] = widget;
      this.addWidget(widget);
    }
  }

  /**
   * The buttons editor entry: an icon-only button next to the hotbar so the ellipsis popover stays
   * small.
   */
  private void initCustomButton(CustomLayout customLayout) {
    TBButton builder =
        new TBButton(ButtonType.MOMENTARY_PUSH_IN)
            .setIcon(Icons.CUSTOM_BUTTONS)
            .setImagePosition(ImagePosition.ONLY)
            .setPreferredWidth(SLOT_WIDTH);
    TBButtonWidget widget = new TBButtonWidget("custom_menu", builder);
    widget
        .getView()
        .setAction(
            view -> {
              customLayout.refresh();
              LayoutManager.getInstance().setLayout(customLayout);
            });
    this.addWidget(widget);
  }

  private void initActionsPopover(ActionsLayout actionsLayout) {
    PopoverTouchBarItem popover = new PopoverTouchBarItem("more");
    popover.setCollapsedRepresentation(
        new TBButton(ButtonType.MOMENTARY_PUSH_IN)
            .setImage(toImage(this.moreIcon()))
            .setImagePosition(ImagePosition.ONLY)
            .setPreferredWidth(SLOT_WIDTH)
            .build());
    popover.setShowsCloseButton(true);
    popover.setPopoverTouchBar(actionsLayout.getTouchBar());
    this.touchBar.addItem(popover);
  }

  /**
   * Opens the F3 debug actions; a top-level popover because AppKit closes a popover nested in
   * another popover right away.
   */
  private void initDebugPopover(DebugLayout debugLayout) {
    PopoverTouchBarItem popover = new PopoverTouchBarItem("debug_popover");
    popover.setCollapsedRepresentation(
        new TBButton(ButtonType.MOMENTARY_PUSH_IN)
            .setTitle(Lang.tr("mactouchmc.button.debug"))
            .build());
    popover.setShowsCloseButton(true);
    popover.setPopoverTouchBar(debugLayout.getTouchBar());
    this.touchBar.addItem(popover);
  }

  private BufferedImage moreIcon() {
    BufferedImage canvas =
        new BufferedImage(MORE_ICON_SIZE, MORE_ICON_SIZE, BufferedImage.TYPE_INT_ARGB);
    Graphics2D graphics = canvas.createGraphics();
    graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    graphics.setColor(new Color(240, 242, 245, 255));
    for (int dotIndex = 0; dotIndex < 3; dotIndex++) {
      float centerX = MORE_ICON_SIZE * 0.25F + dotIndex * MORE_ICON_SIZE * 0.25F;
      float radius = MORE_ICON_SIZE * 0.09F;
      graphics.fill(
          new Ellipse2D.Float(
              centerX - radius, MORE_ICON_SIZE * 0.5F - radius, radius * 2.0F, radius * 2.0F));
    }
    graphics.dispose();
    return canvas;
  }

  private void selectSlot(int slot) {
    if (this.mcc.player != null) {
      this.mcc.player.getInventory().setSelectedSlot(slot);
      this.updateHotbar();
    }
  }

  /**
   * Mirrors the nine hotbar stacks on the Touch Bar and highlights the selected slot. Safe to call
   * every tick.
   */
  public void updateHotbar() {
    PlayerInventory inventory = this.mcc.player == null ? null : this.mcc.player.getInventory();
    int selected = inventory == null ? -1 : inventory.getSelectedSlot();
    long dynamicBucket = this.mcc.world == null ? 0L : this.mcc.world.getTimeOfDay() / 20L;

    for (int slotIndex = 0; slotIndex < HOTBAR_SLOTS; slotIndex++) {
      ItemStack stack = inventory == null ? ItemStack.EMPTY : inventory.getStack(slotIndex);
      String itemId = stack.isEmpty() ? "" : Registries.ITEM.getId(stack.getItem()).toString();
      boolean isSelected = slotIndex == selected;
      boolean dynamic = isDynamic(itemId);
      String stateKey =
          itemId.isEmpty() ? "" : itemId + "#" + stack.getComponentChanges().hashCode();
      String signature = stateKey + "|" + (dynamic ? dynamicBucket : 0L);
      if (isSelected != this.hotbarSelected[slotIndex]) {
        this.hotbarSelected[slotIndex] = isSelected;
        TBButton.setActive(this.hotbarWidgets[slotIndex].getView(), isSelected);
      }

      if (signature.equals(this.hotbarSignatures[slotIndex])) {
        continue;
      }

      this.hotbarSignatures[slotIndex] = signature;
      this.hotbarWidgets[slotIndex]
          .getView()
          .setImage(this.iconFor(stack, stateKey, itemId, dynamic));
    }
  }

  /**
   * Compass, clock and recovery compass models depend on the world or player state and are
   * re-rendered once a second.
   */
  private static boolean isDynamic(String itemId) {
    return "minecraft:compass".equals(itemId)
        || "minecraft:clock".equals(itemId)
        || "minecraft:recovery_compass".equals(itemId);
  }

  private Image iconFor(ItemStack stack, String stateKey, String itemId, boolean dynamic) {
    if (!dynamic) {
      Image cached = this.iconCache.get(stateKey);
      if (cached != null) {
        return cached;
      }
    }

    BufferedImage canvas =
        new BufferedImage(SLOT_CANVAS_WIDTH, SLOT_CANVAS_HEIGHT, BufferedImage.TYPE_INT_ARGB);
    if (!itemId.isEmpty()) {
      BufferedImage icon;
      if (dynamic) {
        icon = HotbarIconRenderer.render(stack, ITEM_SIZE);
      } else {
        icon =
            this.itemIcons.computeIfAbsent(
                stateKey, ignored -> HotbarIconRenderer.render(stack, ITEM_SIZE));
      }

      Graphics2D graphics = canvas.createGraphics();
      graphics.setRenderingHint(
          RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
      int offsetX = (SLOT_CANVAS_WIDTH - ITEM_SIZE) / 2;
      int offsetY = (SLOT_CANVAS_HEIGHT - ITEM_SIZE) / 2;
      graphics.drawImage(icon, offsetX, offsetY, null);
      graphics.dispose();
    }

    Image image = toImage(canvas);
    if (!dynamic) {
      this.iconCache.put(stateKey, image);
    }

    return image;
  }

  private static Image toImage(BufferedImage image) {
    try {
      ByteArrayOutputStream output = new ByteArrayOutputStream();
      ImageIO.write(image, "png", output);
      return new Image(PngDpi.withDpi(output.toByteArray(), 144));
    } catch (IOException error) {
      Logger.log(Level.ERROR, "Unable to encode Touch Bar icon: " + error.getMessage());
      return new Image(new byte[0]);
    }
  }
}
