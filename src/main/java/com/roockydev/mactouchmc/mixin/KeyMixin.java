package com.roockydev.mactouchmc.mixin;

import com.roockydev.mactouchmc.config.ConfigParser;
import com.roockydev.mactouchmc.config.ModConfig;
import com.roockydev.mactouchmc.config.TouchBarButtonConfig;
import com.roockydev.mactouchmc.input.VirtualInputHandler;
import net.minecraft.client.util.InputUtil.Key;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Key.class})
public abstract class KeyMixin {
   @Shadow
   private int code;

   @Inject(
      method = {"getLocalizedText"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void localizeCustomKeys(CallbackInfoReturnable<Text> cir) {
      int minCode = VirtualInputHandler.BASE_KEY;
      int maxCode = VirtualInputHandler.BASE_KEY + TouchBarButtonConfig.MAX_KEY_ID;
      if (this.code < minCode || this.code > maxCode) {
         return;
      }

      try {
         int keyId = this.code - minCode;
         if (ModConfig.getInstance() != null) {
            for (String def : ModConfig.getInstance().buttonDefinitions) {
               TouchBarButtonConfig config = ConfigParser.parse(def);
               if (config.keyId == keyId) {
                  cir.setReturnValue(Text.of(config.name));
                  return;
               }
            }
         }
      } catch (RuntimeException error) {
         // A broken config must never break the Controls screen.
      }
   }
}
