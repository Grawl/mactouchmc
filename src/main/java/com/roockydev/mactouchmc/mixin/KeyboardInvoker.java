package com.roockydev.mactouchmc.mixin;

import net.minecraft.client.Keyboard;
import net.minecraft.client.input.KeyInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Exposes the private Keyboard.onKey so virtual Touch Bar keys go through the vanilla key pipeline.
 */
@Mixin(Keyboard.class)
public interface KeyboardInvoker {
  @Invoker("onKey")
  void invokeOnKey(long window, int action, KeyInput input);
}
