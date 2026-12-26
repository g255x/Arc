package me.g255.arc.client.mixin;

import java.awt.Color;
import net.minecraft.client.render.DimensionEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import me.g255.arc.client.event.render.GetFogColorOverrideEvent;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(DimensionEffects.class)
public class DimensionEffectsMixin {
   @Inject(method = "getFogColorOverride(FF)[F", at = @At("HEAD"), cancellable = true)
   private void hookGetFogColorOverride(float event499, float event500, CallbackInfoReturnable callbackInfoReturnable) {
      GetFogColorOverrideEvent getFogColorOverrideEvent = new GetFogColorOverrideEvent(event500);
      EventBusImpl.INSTANCE.computeEvent2(getFogColorOverrideEvent);
      if (getFogColorOverrideEvent.isCancelled()) {
         Color color = getFogColorOverrideEvent.getColor();
         callbackInfoReturnable.cancel();
         callbackInfoReturnable.setReturnValue(new float[]{color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, 1.0F});
      }
   }
}
