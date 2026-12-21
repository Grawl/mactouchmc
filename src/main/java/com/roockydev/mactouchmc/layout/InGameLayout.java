package com.roockydev.mactouchmc.layout;

import com.roockydev.mactouchmc.Icons;
import com.roockydev.mactouchmc.Lang;
import com.roockydev.mactouchmc.Logger;
import com.roockydev.mactouchmc.MacTouchMC;
import com.roockydev.mactouchmc.TBButton;
import com.roockydev.mactouchmc.components.TBButtonWidget;
import com.thizzer.jtouchbar.common.Image;
import com.thizzer.jtouchbar.common.ImagePosition;
import com.thizzer.jtouchbar.item.view.TouchBarButton.ButtonType;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import javax.imageio.ImageIO;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;
import org.apache.logging.log4j.Level;

public class InGameLayout extends BaseLayout {
   private static final int HOTBAR_SLOTS = 9;
   private static final int ICON_SIZE = 44;
   private static final int ITEM_SIZE = 32;
   private final MinecraftClient mcc = MinecraftClient.getInstance();
   private final MacTouchMC mod;
   private final TBButtonWidget[] hotbarWidgets = new TBButtonWidget[HOTBAR_SLOTS];
   private final String[] hotbarSignatures = new String[HOTBAR_SLOTS];
   private final Map<String, Image> iconCache = new HashMap<>();
   private final Map<String, BufferedImage> textureCache = new HashMap<>();

   public InGameLayout(MacTouchMC mod) {
      super("inGame");
      this.mod = mod;
      this.initHotbar();
      this.initWidgets();
      this.updateHotbar();
   }

   private void initHotbar() {
      for (int i = 0; i < HOTBAR_SLOTS; i++) {
         int slot = i;
         TBButton builder = new TBButton(ButtonType.MOMENTARY_PUSH_IN).setImagePosition(ImagePosition.ONLY);
         TBButtonWidget widget = new TBButtonWidget("hotbar_slot_" + i, builder);
         widget.getView().setAction(view -> this.selectSlot(slot));
         this.hotbarWidgets[i] = widget;
         this.addWidget(widget);
      }
   }

   private void selectSlot(int slot) {
      if (this.mcc.player != null) {
         this.mcc.player.getInventory().setSelectedSlot(slot);
         this.updateHotbar();
      }
   }

   /** Mirrors the nine hotbar stacks on the Touch Bar and highlights the selected slot. Safe to call every tick. */
   public void updateHotbar() {
      PlayerInventory inventory = this.mcc.player == null ? null : this.mcc.player.getInventory();
      int selected = inventory == null ? -1 : inventory.getSelectedSlot();

      for (int i = 0; i < HOTBAR_SLOTS; i++) {
         ItemStack stack = inventory == null ? ItemStack.EMPTY : inventory.getStack(i);
         String itemId = stack.isEmpty() ? "" : Registries.ITEM.getId(stack.getItem()).toString();
         boolean isSelected = i == selected;
         String signature = itemId + "|" + isSelected;
         if (signature.equals(this.hotbarSignatures[i])) {
            continue;
         }

         this.hotbarSignatures[i] = signature;
         this.hotbarWidgets[i].getView().setImage(this.iconFor(itemId, isSelected));
      }
   }

   private Image iconFor(String itemId, boolean selected) {
      String key = itemId + "|" + selected;
      Image cached = this.iconCache.get(key);
      if (cached != null) {
         return cached;
      }

      BufferedImage canvas = new BufferedImage(ICON_SIZE, ICON_SIZE, BufferedImage.TYPE_INT_ARGB);
      Graphics2D graphics = canvas.createGraphics();
      graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

      if (selected) {
         RoundRectangle2D tile = new RoundRectangle2D.Float(3.0F, 3.0F, ICON_SIZE - 6.0F, ICON_SIZE - 6.0F, 12.0F, 12.0F);
         graphics.setColor(new Color(245, 247, 250, 235));
         graphics.fill(tile);
         graphics.setColor(new Color(10, 132, 255, 255));
         graphics.setStroke(new BasicStroke(2.0F));
         graphics.draw(tile);
      } else if (itemId.isEmpty()) {
         RoundRectangle2D tile = new RoundRectangle2D.Float(5.0F, 5.0F, ICON_SIZE - 10.0F, ICON_SIZE - 10.0F, 10.0F, 10.0F);
         graphics.setColor(new Color(255, 255, 255, 70));
         graphics.setStroke(new BasicStroke(1.5F));
         graphics.draw(tile);
      }

      if (!itemId.isEmpty()) {
         BufferedImage texture = this.loadItemTexture(itemId);
         int offset = (ICON_SIZE - ITEM_SIZE) / 2;
         if (texture != null) {
            graphics.drawImage(texture, offset, offset, ITEM_SIZE, ITEM_SIZE, null);
         } else {
            graphics.setColor(new Color(255, 255, 255, 110));
            graphics.fill(new RoundRectangle2D.Float(10.0F, 10.0F, 24.0F, 24.0F, 8.0F, 8.0F));
         }
      }

      graphics.dispose();
      Image image = toImage(canvas);
      this.iconCache.put(key, image);
      return image;
   }

   private BufferedImage loadItemTexture(String itemId) {
      if (this.textureCache.containsKey(itemId)) {
         return this.textureCache.get(itemId);
      }

      Identifier id = Identifier.tryParse(itemId);
      BufferedImage texture = null;
      if (id != null) {
         for (String folder : new String[]{"item", "block"}) {
            Identifier sprite = Identifier.of(id.getNamespace(), "textures/" + folder + "/" + id.getPath() + ".png");
            Optional<Resource> resource = this.mcc.getResourceManager().getResource(sprite);
            if (resource.isPresent()) {
               try (InputStream stream = resource.get().getInputStream()) {
                  BufferedImage loaded = ImageIO.read(stream);
                  if (loaded != null) {
                     texture = firstFrame(loaded);
                     break;
                  }
               } catch (IOException error) {
                  Logger.log(Level.WARN, "Unable to read hotbar texture " + sprite + ": " + error.getMessage());
               }
            }
         }
      }

      this.textureCache.put(itemId, texture);
      return texture;
   }

   /** Crops animated item spritesheets to their first frame so the icon is not squashed. */
   private static BufferedImage firstFrame(BufferedImage image) {
      int width = image.getWidth();
      int height = image.getHeight();
      if (height > width && height % width == 0) {
         return image.getSubimage(0, 0, width, width);
      }

      return image;
   }

   private static Image toImage(BufferedImage image) {
      try {
         ByteArrayOutputStream output = new ByteArrayOutputStream();
         ImageIO.write(image, "png", output);
         return new Image(output.toByteArray());
      } catch (IOException error) {
         Logger.log(Level.ERROR, "Unable to encode Touch Bar icon: " + error.getMessage());
         return new Image(new byte[0]);
      }
   }

   private void initWidgets() {
      TBButton customBuilder = new TBButton(ButtonType.MOMENTARY_PUSH_IN).setTitle(Lang.tr("mactouchmc.button.custom")).setImagePosition(1);
      TBButtonWidget customWidget = new TBButtonWidget("custom_menu", customBuilder);
      customWidget.getView().setAction(view -> {
         this.mod.getCustomLayout().refresh();
         LayoutManager.getInstance().setLayout(this.mod.getCustomLayout());
      });
      this.addWidget(customWidget);
      TBButton hudBuilder = new TBButton(ButtonType.ON_OFF).setEnabled(!this.mcc.options.hudHidden).setIcon(Icons.TOGGLE_HUD).setImagePosition(1);
      TBButtonWidget hudWidget = new TBButtonWidget("toggle_hud", hudBuilder);
      hudWidget.getView().setAction(view -> {
         boolean newState = !this.mcc.options.hudHidden;
         this.mcc.options.hudHidden = newState;
         hudWidget.getView().setTitle(Lang.tr(newState ? "mactouchmc.state.disabled" : "mactouchmc.state.enabled"));
         hudWidget.getView().setImage(Icons.TOGGLE_HUD.getDefaultIcon(!newState));
      });
      this.addWidget(hudWidget);
      TBButton screenshotBuilder = new TBButton(ButtonType.MOMENTARY_PUSH_IN).setTitle(Lang.tr("mactouchmc.button.screenshot")).setIcon(Icons.SCREENSHOT).setImagePosition(1);
      TBButtonWidget screenshotWidget = new TBButtonWidget("screenshot", screenshotBuilder);
      screenshotWidget.getView()
         .setAction(
            view -> ScreenshotRecorder.saveScreenshot(
               this.mcc.runDirectory, this.mcc.getFramebuffer(), text -> this.mcc.execute(() -> this.mcc.inGameHud.getChatHud().addMessage(text))
            )
         );
      this.addWidget(screenshotWidget);
   }
}
