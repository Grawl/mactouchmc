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
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import javax.imageio.ImageIO;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;
import org.apache.logging.log4j.Level;

public enum Icons {
   TOGGLE_HUD,
   GAME_SWAP_HANDS,
   SCREENSHOT,
   DEBUG_SCREEN,
   F3_HELP,
   F3_RELOAD_CHUNKS,
   F3_SHOW_HITBOXES,
   F3_COPY_LOCATION,
   F3_CLEAR_CHAT,
   F3_CYCLE_RENDER_DISTANCE,
   F3_SHOW_CHUNK_BOUNDARIES,
   F3_ADVANCED_TOOLTIPS,
   F3_COPY_DATA,
   F3_CYCLE_GAMEMODE,
   F3_TOGGLE_AUTO_PAUSE,
   F3_RELOAD_RESOURCE_PACKS,
   F3_PAUSE_WITHOUT_PAUSE_MENU,
   DISABLE_SHADERS,
   CYCLE_CAMERA,
   STREAM_ON_OF,
   PAUSE_STREAM,
   TOGGLE_FULLSCREEN;

   private static Map<Icons, Image> icons;

   public static void init() {
      icons = new HashMap<>();

      for (Icons icon : values()) {
         icon.getDefaultIcon();
      }
   }

   public static void reload() {
      Logger.log(Level.INFO, "Reloading icons.");
      icons = new HashMap<>();

      for (Icons icon : values()) {
         icon.getIcon();
      }
   }

   /** White icon for every state: on/off buttons show their state with the blue Touch Bar background. */
   public Image getDefaultIcon() {
      if (icons.containsKey(this)) {
         return icons.get(this);
      }

      String assetPath = "/assets/mactouchmc/icons/" + this.name().toLowerCase(Locale.ROOT) + ".png";
      InputStream stream = MacTouchMC.class.getResourceAsStream(assetPath);
      if (stream == null) {
         Logger.log(Level.ERROR, "Stream null for " + assetPath);
         return new Image(new byte[0]);
      }

      try (InputStream input = stream) {
         Image image = this.getScaledImage(input);
         icons.put(this, image);
         return image;
      } catch (IOException error) {
         Logger.log(Level.ERROR, "Unable to load image \"" + assetPath + "\".");
         return new Image(new byte[0]);
      }
   }

   public Image getIcon() {
      if (icons.containsKey(this)) {
         return icons.get(this);
      }

      String fileName = "icons/" + this.name().toLowerCase(Locale.ROOT) + ".png";
      Identifier identifier = Identifier.of("mactouchmc", fileName);
      Optional<Resource> resource = MinecraftClient.getInstance().getResourceManager().getResource(identifier);
      if (resource.isEmpty()) {
         return this.getDefaultIcon();
      }

      try (InputStream stream = resource.get().getInputStream()) {
         Image image = this.getScaledImage(stream);
         icons.put(this, image);
         return image;
      } catch (IOException error) {
         Logger.log(Level.ERROR, "Unable to load image \"mactouchmc:" + fileName + "\", trying default image.");
         return this.getDefaultIcon();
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
