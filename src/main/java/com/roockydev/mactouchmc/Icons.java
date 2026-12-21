package com.roockydev.mactouchmc;

import com.thizzer.jtouchbar.common.Image;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import javax.imageio.ImageIO;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;
import org.apache.logging.log4j.Level;

public enum Icons {
   TOGGLE_HUD(true),
   GAME_SWAP_HANDS(true),
   SCREENSHOT,
   DEBUG_SCREEN(true),
   F3_HELP,
   F3_RELOAD_CHUNKS,
   F3_SHOW_HITBOXES,
   F3_COPY_LOCATION,
   F3_CLEAR_CHAT,
   F3_CYCLE_RENDER_DISTANCE(true),
   F3_SHOW_CHUNK_BOUNDARIES,
   F3_ADVANCED_TOOLTIPS(true),
   F3_COPY_DATA,
   F3_CYCLE_GAMEMODE,
   F3_TOGGLE_AUTO_PAUSE,
   F3_RELOAD_RESOURCE_PACKS,
   F3_PAUSE_WITHOUT_PAUSE_MENU,
   DISABLE_SHADERS,
   CYCLE_CAMERA,
   STREAM_ON_OF,
   PAUSE_STREAM,
   TOGGLE_FULLSCREEN(true);

   private boolean hasDisabled;
   private static Map<Icons, Image> enabledIcons;
   private static Map<Icons, Image> disabledIcons;

   private Icons() {
      this.hasDisabled = false;
   }

   private Icons(boolean hasDisabled) {
      this.hasDisabled = hasDisabled;
   }

   public boolean hasDisabled() {
      return this.hasDisabled;
   }

   public static void init() {
      enabledIcons = new HashMap<>();
      disabledIcons = new HashMap<>();

      for (Icons icon : values()) {
         icon.getDefaultIcon();
         if (icon.hasDisabled()) {
            icon.getDefaultIcon(false);
         }
      }
   }

   public static void reload() {
      Logger.log(Level.INFO, "Reloading icons.");
      enabledIcons = new HashMap<>();
      disabledIcons = new HashMap<>();

      for (Icons icon : values()) {
         icon.getIcon();
         if (icon.hasDisabled()) {
            icon.getIcon(false);
         }
      }
   }

   public Image getDefaultIcon() {
      return this.getDefaultIcon(true);
   }

   public Image getDefaultIcon(boolean enabled) {
      if (enabled && enabledIcons.containsKey(this)) {
         return enabledIcons.get(this);
      } else if (!enabled && disabledIcons.containsKey(this)) {
         return disabledIcons.get(this);
      } else {
         String assetPath = "/assets/mactouchmc/icons/" + this.name().toLowerCase() + (enabled ? "" : "_disabled") + ".png";
         InputStream stream = MacTouchMC.class.getResourceAsStream(assetPath);
         if (stream == null && !enabled) {
            assetPath = "/assets/mactouchmc/icons/" + this.name().toLowerCase() + ".png";
            stream = MacTouchMC.class.getResourceAsStream(assetPath);
         }

         try {
            if (stream == null) {
               Logger.log(Level.ERROR, "Stream null for " + assetPath);
               return new Image(new byte[0]);
            } else {
               InputStream s = stream;

               Image var6;
               try {
                  Image img = this.getScaledImage(s);
                  if (enabled) {
                     enabledIcons.put(this, img);
                  } else {
                     disabledIcons.put(this, img);
                  }

                  var6 = img;
               } catch (Throwable var8) {
                  if (stream != null) {
                     try {
                        s.close();
                     } catch (Throwable var7) {
                        var8.addSuppressed(var7);
                     }
                  }

                  throw var8;
               }

               if (stream != null) {
                  stream.close();
               }

               return var6;
            }
         } catch (IOException var9) {
            Logger.log(Level.ERROR, "Unable to load image \"" + assetPath + "\".");
            return new Image(new byte[0]);
         }
      }
   }

   public Image getIcon() {
      return this.getIcon(true);
   }

   public Image getIcon(boolean enabled) {
      if (enabled && enabledIcons.containsKey(this)) {
         return enabledIcons.get(this);
      } else if (!enabled && disabledIcons.containsKey(this)) {
         return disabledIcons.get(this);
      } else {
         String fileName = "icons/" + this.name().toLowerCase() + (enabled ? "" : "_disabled") + ".png";

         try {
            Identifier identifier = Identifier.of("mactouchmc", fileName);
            Optional<Resource> resource = MinecraftClient.getInstance().getResourceManager().getResource(identifier);
            if (resource.isEmpty() && !enabled) {
               identifier = Identifier.of("mactouchmc", "icons/" + this.name().toLowerCase() + ".png");
               resource = MinecraftClient.getInstance().getResourceManager().getResource(identifier);
            }

            if (resource.isPresent()) {
               Image var7;
               try (InputStream stream = resource.get().getInputStream()) {
                  Image img = this.getScaledImage(stream);
                  if (enabled) {
                     enabledIcons.put(this, img);
                  } else {
                     disabledIcons.put(this, img);
                  }

                  var7 = img;
               }

               return var7;
            } else {
               return this.getDefaultIcon(enabled);
            }
         } catch (IOException var10) {
            Logger.log(Level.ERROR, "Unable to load image \"mactouchmc:" + fileName + "\", trying default image.");
            return this.getDefaultIcon(enabled);
         }
      }
   }

   public Image getScaledImage(InputStream inputStream) throws IOException {
      ByteArrayOutputStream buffer = new ByteArrayOutputStream();
      byte[] data = new byte[16384];

      int nRead;
      while ((nRead = inputStream.read(data, 0, data.length)) != -1) {
         buffer.write(data, 0, nRead);
      }

      byte[] imageBytes = buffer.toByteArray();
      BufferedImage originalImage = ImageIO.read(new ByteArrayInputStream(imageBytes));
      if (originalImage == null) {
         return new Image(new byte[0]);
      } else {
         int imgSize = 44;
         int scaled = 32;
         if (originalImage.getWidth() >= imgSize) {
            return new Image(new ByteArrayInputStream(imageBytes));
         } else {
            BufferedImage newImage = new BufferedImage(imgSize, imgSize, 2);
            Graphics2D g2 = newImage.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2.drawImage(originalImage, (imgSize - scaled) / 2, (imgSize - scaled) / 2, scaled, scaled, null);
            g2.dispose();
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            ImageIO.write(newImage, "png", stream);
            return new Image(new ByteArrayInputStream(stream.toByteArray()));
         }
      }
   }
}
