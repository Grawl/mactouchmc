package com.roockydev.mactouchmc;

import com.roockydev.mactouchmc.mixin.ItemRenderStateAccessor;
import com.roockydev.mactouchmc.mixin.LayerRenderStateAccessor;
import com.roockydev.mactouchmc.mixin.RenderLayerAccessor;
import com.roockydev.mactouchmc.mixin.RenderSetupAccessor;
import com.roockydev.mactouchmc.mixin.SpriteContentsAccessor;
import com.roockydev.mactouchmc.mixin.TextureSpecAccessor;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.imageio.ImageIO;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.block.MovingBlockRenderState;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.command.RenderCommandQueue;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.render.item.model.special.SpecialModelRenderer;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.BlockStateModel;
import net.minecraft.client.render.model.json.Transformation;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.resource.Resource;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.apache.logging.log4j.Level;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/** Renders inventory-style item icons from the game's own baked item models so the Touch Bar hotbar matches the screen. */
public final class HotbarIconRenderer {
   private HotbarIconRenderer() {
   }

   /** Returns an ARGB icon of the given square size with a transparent background. */
   public static BufferedImage render(ItemStack stack, int size) {
      if (stack == null || stack.isEmpty()) {
         return new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
      }

      try {
         BufferedImage baked = renderFromModel(stack, Math.max(size * 2, 64));
         if (baked != null) {
            return resize(baked, size);
         }
      } catch (RuntimeException | LinkageError error) {
         Identifier id = Registries.ITEM.getId(stack.getItem());
         Logger.log(Level.WARN, "Model icon failed for " + id, error);
      }

      return fallback(stack, size);
   }

   private static BufferedImage renderFromModel(ItemStack stack, int outSize) {
      MinecraftClient client = MinecraftClient.getInstance();
      ItemRenderState state = new ItemRenderState();
      client.getItemModelManager().clearAndUpdate(state, stack, ItemDisplayContext.GUI, client.world, client.player, 0);
      ItemRenderState.LayerRenderState[] layers = ((ItemRenderStateAccessor)state).getLayers();
      if (layers == null) {
         return null;
      }

      List<Quad> quads = new ArrayList<>();
      Map<Identifier, NativeImage> textures = new HashMap<>();
      float minX = Float.MAX_VALUE;
      float maxX = -Float.MAX_VALUE;
      float minY = Float.MAX_VALUE;
      float maxY = -Float.MAX_VALUE;
      float minZ = Float.MAX_VALUE;
      float maxZ = -Float.MAX_VALUE;

      for (ItemRenderState.LayerRenderState layer : layers) {
         if (layer == null) {
            continue;
         }

         LayerRenderStateAccessor accessor = (LayerRenderStateAccessor) layer;
         Transformation transform = accessor.getTransform();
         MatrixStack matrices = new MatrixStack();
         matrices.push();
         if (transform != null) {
            transform.apply(false, matrices.peek());
         }

         if (accessor.getSpecialModelType() != null) {
            Identifier specialId = Registries.ITEM.getId(stack.getItem());
            SpecialModelRenderer<Object> renderer = "minecraft:conduit".equals(specialId.toString()) ? null : asObjectRenderer(accessor.getSpecialModelType());
            if (renderer != null) {
               renderer.render(renderer.getData(stack), ItemDisplayContext.GUI, matrices, new CaptureQueue(quads, textures), 15728880, 0, false, 0);
            }

            matrices.pop();
            continue;
         }

         List<BakedQuad> layerQuads = accessor.getQuads();
         if (layerQuads == null || layerQuads.isEmpty()) {
            matrices.pop();
            continue;
         }

         int[] tints = accessor.getTints();
         Matrix4f matrix = new Matrix4f(matrices.peek().getPositionMatrix());
         matrices.pop();

         for (BakedQuad quad : layerQuads) {
            Quad out = new Quad();
            out.sprite = quad.sprite();
            out.image = ((SpriteContentsAccessor)out.sprite.getContents()).getImage();
            if (out.image == null) {
               continue;
            }

            out.imageWidth = out.image.getWidth();
            out.imageHeight = out.image.getHeight();
            out.face = quad.face();
            out.shade = quad.shade();
            out.tint = 0xFFFFFFFF;
            if (quad.tintIndex() >= 0 && tints != null && quad.tintIndex() < tints.length && tints[quad.tintIndex()] != 0) {
               out.tint = tints[quad.tintIndex()] | 0xFF000000;
            }

            float spriteWidth = out.sprite.getMaxU() - out.sprite.getMinU();
            float spriteHeight = out.sprite.getMaxV() - out.sprite.getMinV();
            for (int corner = 0; corner < 4; corner++) {
               Vector3fc position = quad.getPosition(corner);
               Vector3f transformed = matrix.transformPosition(position, new Vector3f());
               out.x[corner] = transformed.x;
               out.y[corner] = transformed.y;
               out.z[corner] = transformed.z;
               minX = Math.min(minX, transformed.x);
               maxX = Math.max(maxX, transformed.x);
               minY = Math.min(minY, transformed.y);
               maxY = Math.max(maxY, transformed.y);
               minZ = Math.min(minZ, transformed.z);
               maxZ = Math.max(maxZ, transformed.z);

               long packed = quad.getTexcoords(corner);
               float atlasU = Float.intBitsToFloat((int)(packed >>> 32));
               float atlasV = Float.intBitsToFloat((int)packed);
               out.u[corner] = spriteWidth == 0.0F ? 0.0F : (atlasU - out.sprite.getMinU()) / spriteWidth;
               out.v[corner] = spriteHeight == 0.0F ? 0.0F : (atlasV - out.sprite.getMinV()) / spriteHeight;
            }

            quads.add(out);
         }
      }

      for (Quad quad : quads) {
         if (quad.sprite == null) {
            for (int corner = 0; corner < 4; corner++) {
               minX = Math.min(minX, quad.x[corner]);
               maxX = Math.max(maxX, quad.x[corner]);
               minY = Math.min(minY, quad.y[corner]);
               maxY = Math.max(maxY, quad.y[corner]);
               minZ = Math.min(minZ, quad.z[corner]);
               maxZ = Math.max(maxZ, quad.z[corner]);
            }
         }
      }

      if (quads.isEmpty()) {
         return null;
      }

      float extent = Math.max(maxX - minX, maxY - minY);
      if (extent < 1.0E-5F) {
         return null;
      }

      boolean flat = maxZ - minZ < 1.0E-4F;
      float padding = Math.max(1.0F, outSize * 0.04F);
      float scale = (outSize - padding * 2.0F) / extent;
      float centerX = (minX + maxX) * 0.5F;
      float centerY = (minY + maxY) * 0.5F;
      float half = outSize * 0.5F;

      for (Quad quad : quads) {
         for (int corner = 0; corner < 4; corner++) {
            quad.sx[corner] = half + (quad.x[corner] - centerX) * scale;
            quad.sy[corner] = half - (quad.y[corner] - centerY) * scale;
         }

         quad.shadeFactor = 1.0F;
         if (!flat && quad.shade && quad.face != null) {
            quad.shadeFactor = faceShade(quad.face);
         }
      }

      BufferedImage canvas = new BufferedImage(outSize, outSize, BufferedImage.TYPE_INT_ARGB);
      int[] pixels = new int[outSize * outSize];
      float[] depth = new float[outSize * outSize];
      Arrays.fill(depth, -Float.MAX_VALUE);

      for (Quad quad : quads) {
         rasterize(quad, pixels, depth, outSize);
      }

      canvas.setRGB(0, 0, outSize, outSize, pixels, 0, outSize);
      return canvas;
   }

   private static void rasterize(Quad quad, int[] pixels, float[] depth, int size) {
      for (int triangle = 0; triangle < 2; triangle++) {
         int i0 = 0;
         int i1 = triangle == 0 ? 1 : 2;
         int i2 = triangle == 0 ? 2 : 3;
         float x0 = quad.sx[i0];
         float y0 = quad.sy[i0];
         float x1 = quad.sx[i1];
         float y1 = quad.sy[i1];
         float x2 = quad.sx[i2];
         float y2 = quad.sy[i2];
         float area = (x1 - x0) * (y2 - y0) - (x2 - x0) * (y1 - y0);
         if (Math.abs(area) < 1.0E-6F) {
            continue;
         }

         int minX = Math.max(0, (int)Math.floor(Math.min(x0, Math.min(x1, x2))));
         int maxX = Math.min(size - 1, (int)Math.ceil(Math.max(x0, Math.max(x1, x2))));
         int minY = Math.max(0, (int)Math.floor(Math.min(y0, Math.min(y1, y2))));
         int maxY = Math.min(size - 1, (int)Math.ceil(Math.max(y0, Math.max(y1, y2))));

         for (int py = minY; py <= maxY; py++) {
            for (int px = minX; px <= maxX; px++) {
               float sampleX = px + 0.5F;
               float sampleY = py + 0.5F;
               float w0 = ((x1 - sampleX) * (y2 - sampleY) - (x2 - sampleX) * (y1 - sampleY)) / area;
               float w1 = ((x2 - sampleX) * (y0 - sampleY) - (x0 - sampleX) * (y2 - sampleY)) / area;
               float w2 = 1.0F - w0 - w1;
               if (w0 < -1.0E-4F || w1 < -1.0E-4F || w2 < -1.0E-4F) {
                  continue;
               }

               float z = w0 * quad.z[i0] + w1 * quad.z[i1] + w2 * quad.z[i2];
               int index = py * size + px;
               if (z < depth[index] - 1.0E-5F) {
                  continue;
               }

               float u = w0 * quad.u[i0] + w1 * quad.u[i1] + w2 * quad.u[i2];
               float v = w0 * quad.v[i0] + w1 * quad.v[i1] + w2 * quad.v[i2];
               int texX = Math.max(0, Math.min(quad.imageWidth - 1, (int)(u * quad.imageWidth)));
               int texY = Math.max(0, Math.min(quad.imageHeight - 1, (int)(v * quad.imageWidth)));
               int argb = quad.image.getColorArgb(texX, texY);
               int alpha = argb >>> 24;
               if (alpha < 16) {
                  continue;
               }

               int red = (argb >> 16) & 0xFF;
               int green = (argb >> 8) & 0xFF;
               int blue = argb & 0xFF;
               int tintRed = (quad.tint >> 16) & 0xFF;
               int tintGreen = (quad.tint >> 8) & 0xFF;
               int tintBlue = quad.tint & 0xFF;
               red = (int)(red * (tintRed / 255.0F) * quad.shadeFactor);
               green = (int)(green * (tintGreen / 255.0F) * quad.shadeFactor);
               blue = (int)(blue * (tintBlue / 255.0F) * quad.shadeFactor);
               argb = (alpha << 24) | (Math.min(255, red) << 16) | (Math.min(255, green) << 8) | Math.min(255, blue);

               int destination = pixels[index];
               if (destination == 0 || alpha >= 250 || z > depth[index] + 1.0E-5F) {
                  pixels[index] = argb;
               } else {
                  pixels[index] = blend(argb, destination);
               }

               depth[index] = z;
            }
         }
      }
   }

   private static int blend(int source, int destination) {
      float sourceAlpha = (source >>> 24) / 255.0F;
      float destinationAlpha = (destination >>> 24) / 255.0F;
      float outAlpha = sourceAlpha + destinationAlpha * (1.0F - sourceAlpha);
      if (outAlpha <= 0.0F) {
         return 0;
      }

      int red = (int)(((source >> 16 & 0xFF) * sourceAlpha + (destination >> 16 & 0xFF) * destinationAlpha * (1.0F - sourceAlpha)) / outAlpha);
      int green = (int)(((source >> 8 & 0xFF) * sourceAlpha + (destination >> 8 & 0xFF) * destinationAlpha * (1.0F - sourceAlpha)) / outAlpha);
      int blue = (int)(((source & 0xFF) * sourceAlpha + (destination & 0xFF) * destinationAlpha * (1.0F - sourceAlpha)) / outAlpha);
      return ((int)(outAlpha * 255.0F) << 24) | (Math.min(255, red) << 16) | (Math.min(255, green) << 8) | Math.min(255, blue);
   }

   private static float faceShade(Direction face) {
      return switch (face) {
         case UP -> 1.0F;
         case DOWN -> 0.5F;
         case NORTH, SOUTH -> 0.8F;
         case WEST, EAST -> 0.6F;
      };
   }

   private static BufferedImage fallback(ItemStack stack, int size) {
      Identifier id = Registries.ITEM.getId(stack.getItem());
      if ("minecraft".equals(id.getNamespace()) && "shield".equals(id.getPath())) {
         BufferedImage shield = renderShield(size);
         if (shield != null) {
            return shield;
         }
      }

      BufferedImage texture = loadFlatTexture(id);
      if (texture != null) {
         return fitTexture(texture, size);
      }

      return placeholder(size);
   }

   private static BufferedImage loadFlatTexture(Identifier id) {
      for (String folder : new String[]{"item", "block"}) {
         Identifier sprite = Identifier.of(id.getNamespace(), "textures/" + folder + "/" + id.getPath() + ".png");
         BufferedImage loaded = loadSprite(sprite);
         if (loaded != null) {
            return cropFirstFrame(loaded);
         }
      }

      return null;
   }

   private static BufferedImage loadSprite(Identifier sprite) {
      Optional<Resource> resource = MinecraftClient.getInstance().getResourceManager().getResource(sprite);
      if (resource.isEmpty()) {
         return null;
      }

      try (InputStream stream = resource.get().getInputStream()) {
         return ImageIO.read(stream);
      } catch (IOException error) {
         Logger.log(Level.WARN, "Unable to read icon texture " + sprite + ": " + error.getMessage());
         return null;
      }
   }

   private static BufferedImage cropFirstFrame(BufferedImage image) {
      int width = image.getWidth();
      int height = image.getHeight();
      if (height > width && height % width == 0) {
         return image.getSubimage(0, 0, width, width);
      }

      return image;
   }

   private static BufferedImage fitTexture(BufferedImage texture, int size) {
      return drawFitted(texture, size, 1.0F, false);
   }

   private static BufferedImage renderShield(int size) {
      BufferedImage source = loadSprite(Identifier.of("minecraft", "textures/entity/shield_base.png"));
      if (source == null) {
         return null;
      }

      int panelWidth = 14;
      int panelHeight = 23;
      BufferedImage panel = new BufferedImage(panelWidth, panelHeight, BufferedImage.TYPE_INT_ARGB);
      for (int y = 0; y < panelHeight; y++) {
         for (int x = 0; x < panelWidth; x++) {
            int pixel = source.getRGB(x, y);
            int red = (pixel >> 16) & 0xFF;
            int green = (pixel >> 8) & 0xFF;
            int blue = pixel & 0xFF;
            if (red > 200 && green > 200 && blue > 200) {
               int woodX = 15 + (int)(x * 10.0F / panelWidth);
               int woodY = 2 + (int)(y * 20.0F / panelHeight);
               pixel = source.getRGB(woodX, woodY);
            }

            panel.setRGB(x, y, pixel);
         }
      }

      return drawFitted(panel, size, (size - 4.0F) / size, false);
   }

   private static BufferedImage placeholder(int size) {
      BufferedImage canvas = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
      Graphics2D graphics = canvas.createGraphics();
      graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      float inset = size * 0.28F;
      RoundRectangle2D shape = new RoundRectangle2D.Float(inset, inset, size - inset * 2.0F, size - inset * 2.0F, size * 0.25F, size * 0.25F);
      graphics.setColor(new Color(190, 195, 205, 220));
      graphics.fill(shape);
      graphics.dispose();
      return canvas;
   }

   private static BufferedImage resize(BufferedImage source, int size) {
      return drawFitted(source, size, 1.0F, true);
   }

   /** Draws the source image centered into a transparent square, keeping its aspect ratio within size * fillFactor. */
   private static BufferedImage drawFitted(BufferedImage source, int size, float fillFactor, boolean smooth) {
      BufferedImage canvas = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
      Graphics2D graphics = canvas.createGraphics();
      graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, smooth ? RenderingHints.VALUE_INTERPOLATION_BILINEAR : RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
      if (smooth) {
         graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
      }

      float limit = size * fillFactor;
      float scale = Math.min(limit / source.getWidth(), limit / source.getHeight());
      int width = Math.max(1, Math.round(source.getWidth() * scale));
      int height = Math.max(1, Math.round(source.getHeight() * scale));
      graphics.drawImage(source, (size - width) / 2, (size - height) / 2, width, height, null);
      graphics.dispose();
      return canvas;
   }

   @SuppressWarnings("unchecked")
   private static SpecialModelRenderer<Object> asObjectRenderer(SpecialModelRenderer<?> renderer) {
      return (SpecialModelRenderer<Object>) renderer;
   }

   private static void finishQuad(List<Quad> target, float[][] vertices, int[] colors, NativeImage image, int imageWidth, int imageHeight) {
      float maxU = 0.0F;
      float maxV = 0.0F;
      for (int corner = 0; corner < 4; corner++) {
         maxU = Math.max(maxU, Math.abs(vertices[corner][3]));
         maxV = Math.max(maxV, Math.abs(vertices[corner][4]));
      }

      boolean pixelUv = maxU > 1.5F || maxV > 1.5F;
      Quad quad = new Quad();
      quad.image = image;
      quad.imageWidth = imageWidth;
      quad.imageHeight = imageHeight;
      quad.tint = (colors[0] & 0xFFFFFF) == 0 ? 0xFFFFFFFF : colors[0] | 0xFF000000;
      for (int corner = 0; corner < 4; corner++) {
         quad.x[corner] = vertices[corner][0];
         quad.y[corner] = vertices[corner][1];
         quad.z[corner] = vertices[corner][2];
         quad.u[corner] = pixelUv ? vertices[corner][3] / imageWidth : vertices[corner][3];
         quad.v[corner] = pixelUv ? vertices[corner][4] / imageHeight : vertices[corner][4];
      }

      target.add(quad);
   }

   private static NativeImage spriteImage(Sprite sprite) {
      return sprite == null ? null : ((SpriteContentsAccessor)sprite.getContents()).getImage();
   }

   private static NativeImage layerTexture(RenderLayer layer, Map<Identifier, NativeImage> cache) {
      try {
         RenderSetup setup = ((RenderLayerAccessor)layer).getRenderSetup();
         for (Object spec : ((RenderSetupAccessor)(Object)setup).getTextures().values()) {
            Identifier location = ((TextureSpecAccessor)spec).location();
            if (cache.containsKey(location)) {
               return cache.get(location);
            }

            String path = location.getPath();
            if (!path.startsWith("textures/") || path.startsWith("textures/atlas/")) {
               cache.put(location, null);
               continue;
            }

            if (!path.endsWith(".png")) {
               path = path + ".png";
            }

            Identifier sprite = Identifier.of(location.getNamespace(), path);
            NativeImage image = null;
            Optional<Resource> resource = MinecraftClient.getInstance().getResourceManager().getResource(sprite);
            if (resource.isPresent()) {
               try (InputStream stream = resource.get().getInputStream()) {
                  image = NativeImage.read(stream);
               } catch (IOException error) {
                  Logger.log(Level.WARN, "Unable to read icon texture " + sprite, error);
               }
            }

            cache.put(location, image);
            if (image != null) {
               return image;
            }
         }
      } catch (RuntimeException | LinkageError error) {
         Logger.log(Level.WARN, "Unable to resolve texture for " + layer, error);
      }

      return null;
   }

   /** Captures model and model-part submissions from special item renderers so entity-model icons can be rasterized too. */
   private static final class CaptureQueue implements OrderedRenderCommandQueue {
      private final List<Quad> quads;
      private final Map<Identifier, NativeImage> textures;

      private CaptureQueue(List<Quad> quads, Map<Identifier, NativeImage> textures) {
         this.quads = quads;
         this.textures = textures;
      }

      @Override
      public RenderCommandQueue getBatchingQueue(int order) {
         return this;
      }

      @Override
      public void submitShadowPieces(MatrixStack matrices, float opacity, List<EntityRenderState.ShadowPiece> pieces) {
      }

      @Override
      public void submitLabel(MatrixStack matrices, Vec3d pos, int y, Text text, boolean shadow, int light, double distance, CameraRenderState state) {
      }

      @Override
      public void submitText(MatrixStack matrices, float x, float y, OrderedText text, boolean shadow, TextRenderer.TextLayerType layerType, int color, int light, int outlineColor, int outlineColor2) {
      }

      @Override
      public void submitFire(MatrixStack matrices, EntityRenderState state, Quaternionf rotation) {
      }

      @Override
      public void submitLeash(MatrixStack matrices, EntityRenderState.LeashData data) {
      }

      @Override
      @SuppressWarnings({"unchecked", "rawtypes"})
      public <S> void submitModel(Model<? super S> model, S state, MatrixStack matrices, RenderLayer layer, int light, int overlay, int outlineColor, Sprite sprite, int extra, ModelCommandRenderer.CrumblingOverlayCommand crumbling) {
         NativeImage image = spriteImage(sprite);
         if (image == null) {
            image = layerTexture(layer, this.textures);
         }

         if (image == null) {
            return;
         }

         CaptureVertexConsumer consumer = new CaptureVertexConsumer(this.quads, image);
         Model raw = model;
         raw.setAngles(state);
         raw.render(matrices, consumer, light, overlay, outlineColor);
         consumer.finish();
      }

      @Override
      public void submitModelPart(ModelPart part, MatrixStack matrices, RenderLayer layer, int light, int overlay, Sprite sprite, boolean crumble, boolean bl, int i, ModelCommandRenderer.CrumblingOverlayCommand crumbling, int j) {
         NativeImage image = spriteImage(sprite);
         if (image == null) {
            image = layerTexture(layer, this.textures);
         }

         if (image == null) {
            return;
         }

         CaptureVertexConsumer consumer = new CaptureVertexConsumer(this.quads, image);
         part.render(matrices, consumer, light, overlay);
         consumer.finish();
      }

      @Override
      public void submitBlock(MatrixStack matrices, BlockState state, int light, int overlay, int outlineColor) {
      }

      @Override
      public void submitMovingBlock(MatrixStack matrices, MovingBlockRenderState state) {
      }

      @Override
      public void submitBlockStateModel(MatrixStack matrices, RenderLayer layer, BlockStateModel model, float red, float green, float blue, int light, int overlay, int outlineColor) {
      }

      @Override
      public void submitItem(MatrixStack matrices, ItemDisplayContext context, int light, int overlay, int outlineColor, int[] tints, List<BakedQuad> quads, RenderLayer layer, ItemRenderState.Glint glint) {
      }

      @Override
      public void submitCustom(MatrixStack matrices, RenderLayer layer, OrderedRenderCommandQueue.Custom custom) {
      }

      @Override
      public void submitCustom(OrderedRenderCommandQueue.LayeredCustom custom) {
      }
   }

   private static final class CaptureVertexConsumer implements VertexConsumer {
      private final List<Quad> target;
      private final NativeImage image;
      private final float[][] vertices = new float[4][5];
      private final int[] colors = new int[4];
      private int pending;

      private CaptureVertexConsumer(List<Quad> target, NativeImage image) {
         this.target = target;
         this.image = image;
      }

      @Override
      public VertexConsumer vertex(float x, float y, float z) {
         if (this.pending == 4) {
            this.flush();
         }

         this.vertices[this.pending][0] = x;
         this.vertices[this.pending][1] = y;
         this.vertices[this.pending][2] = z;
         this.vertices[this.pending][3] = 0.0F;
         this.vertices[this.pending][4] = 0.0F;
         this.colors[this.pending] = 0xFFFFFFFF;
         this.pending++;
         return this;
      }

      @Override
      public VertexConsumer color(int red, int green, int blue, int alpha) {
         return this.color((alpha << 24) | (red << 16) | (green << 8) | blue);
      }

      @Override
      public VertexConsumer color(int argb) {
         if (this.pending > 0) {
            this.colors[this.pending - 1] = argb;
         }

         return this;
      }

      @Override
      public VertexConsumer texture(float u, float v) {
         if (this.pending > 0) {
            this.vertices[this.pending - 1][3] = u;
            this.vertices[this.pending - 1][4] = v;
         }

         return this;
      }

      @Override
      public VertexConsumer overlay(int u, int v) {
         return this;
      }

      @Override
      public VertexConsumer light(int u, int v) {
         return this;
      }

      @Override
      public VertexConsumer normal(float x, float y, float z) {
         return this;
      }

      @Override
      public VertexConsumer lineWidth(float width) {
         return this;
      }

      private void flush() {
         if (this.pending == 4) {
            finishQuad(this.target, this.vertices, this.colors, this.image, this.image.getWidth(), this.image.getHeight());
         }

         this.pending = 0;
      }

      private void finish() {
         this.flush();
      }
   }

   private static final class Quad {
      final float[] x = new float[4];
      final float[] y = new float[4];
      final float[] z = new float[4];
      final float[] u = new float[4];
      final float[] v = new float[4];
      final float[] sx = new float[4];
      final float[] sy = new float[4];
      Sprite sprite;
      NativeImage image;
      int imageWidth;
      int imageHeight;
      Direction face;
      boolean shade;
      int tint;
      float shadeFactor = 1.0F;
   }
}
