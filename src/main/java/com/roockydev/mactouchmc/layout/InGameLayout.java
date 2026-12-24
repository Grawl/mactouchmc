package com.roockydev.mactouchmc.layout;

import com.roockydev.mactouchmc.HotbarIconRenderer;
import com.roockydev.mactouchmc.IconCatalog;
import com.roockydev.mactouchmc.Logger;
import com.roockydev.mactouchmc.MacTouchMC;
import com.roockydev.mactouchmc.PngDpi;
import com.roockydev.mactouchmc.TBButton;
import com.roockydev.mactouchmc.components.TBButtonWidget;
import com.roockydev.mactouchmc.config.ActionButton;
import com.roockydev.mactouchmc.config.DefaultTouchBar;
import com.thizzer.jtouchbar.common.Image;
import com.thizzer.jtouchbar.common.ImagePosition;
import com.thizzer.jtouchbar.item.PopoverTouchBarItem;
import com.thizzer.jtouchbar.item.view.TouchBarButton.ButtonType;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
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
  private static final int ITEM_SIZE = 56;
  private final MinecraftClient mcc = MinecraftClient.getInstance();
  private final TBButtonWidget[] hotbarWidgets = new TBButtonWidget[HOTBAR_SLOTS];
  private final String[] hotbarSignatures = new String[HOTBAR_SLOTS];
  private final boolean[] hotbarSelected = new boolean[HOTBAR_SLOTS];
  private final Map<String, Image> iconCache = new HashMap<>();
  private final Map<String, BufferedImage> itemIcons = new HashMap<>();

  private final ActionsLayout actionsLayout;

  public InGameLayout(ActionsLayout actionsLayout) {
    super("inGame");
    this.actionsLayout = actionsLayout;
    this.initCustomButton();
    this.initHotbar();
    this.initActionsPopover(actionsLayout);
    this.initDebugButton();
    this.initSettingsButton();
  }

  /** Keeps the quick actions in the sliders popover in sync with Shift while in game. */
  public void updateModifiers() {
    this.actionsLayout.updateModifiers();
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

  /** The buttons editor entry: a gamepad icon to the left of the hotbar slots. */
  private void initCustomButton() {
    TBButton builder =
        new TBButton(ButtonType.MOMENTARY_PUSH_IN)
            .setImage(IconCatalog.image("lucide:gamepad-2"))
            .setImagePosition(ImagePosition.ONLY)
            .setPreferredWidth(SLOT_WIDTH);
    TBButtonWidget widget = new TBButtonWidget("custom_menu", builder);
    widget.getView().setAction(view -> MacTouchMC.getInstance().showBar(DefaultTouchBar.CUSTOM));
    this.addWidget(widget);
  }

  private void initActionsPopover(ActionsLayout actionsLayout) {
    if (actionsLayout.isEmpty()) {
      return;
    }

    PopoverTouchBarItem popover = new PopoverTouchBarItem("more");
    popover.setCollapsedRepresentation(
        new TBButton(ButtonType.MOMENTARY_PUSH_IN)
            .setImage(IconCatalog.image("lucide:sliders-horizontal"))
            .setImagePosition(ImagePosition.ONLY)
            .setPreferredWidth(SLOT_WIDTH)
            .build());
    popover.setShowsCloseButton(true);
    popover.setPopoverTouchBar(actionsLayout.getTouchBar());
    this.touchBar.addItem(popover);
  }

  /** Opens the full Debug bar, where every F3 action fits; its cross returns to the hotbar. */
  private void initDebugButton() {
    if (ActionButton.enabled(ActionButton.Group.DEBUG).isEmpty()) {
      return;
    }

    TBButton builder =
        new TBButton(ButtonType.MOMENTARY_PUSH_IN)
            .setImage(IconCatalog.image("lucide:bug"))
            .setImagePosition(ImagePosition.ONLY)
            .setPreferredWidth(SLOT_WIDTH);
    TBButtonWidget widget = new TBButtonWidget("debug_menu", builder);
    widget.getView().setAction(view -> MacTouchMC.getInstance().showBar(DefaultTouchBar.DEBUG));
    this.addWidget(widget);
  }

  private void initSettingsButton() {
    TBButtonWidget widget = BarWidgets.settings(MacTouchMC.getInstance());
    this.addWidget(widget);
  }

  private void selectSlot(int slot) {
    if (this.mcc.player != null) {
      this.mcc.player.getInventory().setSelectedSlot(slot);
      this.updateHotbar();
    }
  }

  /** Mirrors the nine hotbar stacks on the Touch Bar and highlights the selected slot. Safe to call every tick. */
  public void updateHotbar() {
    if (this.mcc.getOverlay() != null) {
      return;
    }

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

      IconResult icon = this.iconFor(stack, stateKey, itemId, dynamic);
      this.hotbarWidgets[slotIndex].getView().setImage(icon.image());
      this.hotbarSignatures[slotIndex] =
          icon.ready() ? signature : signature + "|retry:" + dynamicBucket;
    }
  }

  private record IconResult(Image image, boolean ready) {}

  /** Compass, clock and recovery compass models depend on the world or player state and are re-rendered once a second. */
  private static boolean isDynamic(String itemId) {
    return "minecraft:compass".equals(itemId)
        || "minecraft:clock".equals(itemId)
        || "minecraft:recovery_compass".equals(itemId);
  }

  private IconResult iconFor(ItemStack stack, String stateKey, String itemId, boolean dynamic) {
    if (!dynamic) {
      Image cached = this.iconCache.get(stateKey);
      if (cached != null) {
        return new IconResult(cached, true);
      }
    }

    BufferedImage canvas =
        new BufferedImage(SLOT_CANVAS_WIDTH, SLOT_CANVAS_HEIGHT, BufferedImage.TYPE_INT_ARGB);
    boolean ready = true;
    if (!itemId.isEmpty()) {
      BufferedImage icon;
      if (dynamic) {
        icon = HotbarIconRenderer.render(stack, ITEM_SIZE);
      } else {
        icon =
            this.itemIcons.computeIfAbsent(
                stateKey, ignored -> HotbarIconRenderer.render(stack, ITEM_SIZE));
      }

      ready = icon != null;
      if (!ready) {
        icon = HotbarIconRenderer.placeholder(ITEM_SIZE);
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
    if (!dynamic && ready) {
      this.iconCache.put(stateKey, image);
    }

    return new IconResult(image, ready);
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
