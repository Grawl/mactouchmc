package com.roockydev.mactouchmc.mixin;

import java.util.List;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.item.model.special.SpecialModelRenderer;
import net.minecraft.client.render.model.json.Transformation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ItemRenderState.LayerRenderState.class)
public interface LayerRenderStateAccessor {
   @Accessor("quads")
   List<BakedQuad> getQuads();

   @Accessor("transform")
   Transformation getTransform();

   @Accessor("specialModelType")
   SpecialModelRenderer<?> getSpecialModelType();

   @Accessor("tints")
   int[] getTints();
}
