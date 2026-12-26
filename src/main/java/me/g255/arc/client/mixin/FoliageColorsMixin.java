package me.g255.arc.client.mixin;

import net.minecraft.world.biome.FoliageColors;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import me.g255.arc.client.event.render.GetDefaultColorEvent;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(FoliageColors.class)
public class FoliageColorsMixin {
   @Inject(method = "getDefaultColor()I", at = @At("HEAD"), cancellable = true)
   private static void hookGetDefaultColor(CallbackInfoReturnable callbackInfoReturnable) {
      GetDefaultColorEvent getDefaultColorEvent = new GetDefaultColorEvent();
      EventBusImpl.INSTANCE.computeEvent2(getDefaultColorEvent);
      if (getDefaultColorEvent.isCancelled()) {
         callbackInfoReturnable.cancel();
         callbackInfoReturnable.setReturnValue(getDefaultColorEvent.computeEvent27());
      }
   }
}
