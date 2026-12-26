package me.g255.arc.client.mixin;

import java.util.Optional;
import net.minecraft.world.biome.BiomeEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import me.g255.arc.client.event.render.GetParticleConfigEvent;
import me.g255.arc.client.event.render.GetSkyColorEvent;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(BiomeEffects.class)
public class BiomeEffectsMixin {
   @Inject(method = "getSkyColor()I", at = @At("HEAD"), cancellable = true)
   private void hookGetSkyColor(CallbackInfoReturnable callbackInfoReturnable) {
      GetSkyColorEvent getSkyColorEvent = new GetSkyColorEvent();
      EventBusImpl.INSTANCE.computeEvent2(getSkyColorEvent);
      if (getSkyColorEvent.isCancelled()) {
         callbackInfoReturnable.cancel();
         callbackInfoReturnable.setReturnValue(getSkyColorEvent.createColor31());
      }
   }

   @Inject(method = "getParticleConfig()Ljava/util/Optional;", at = @At("HEAD"), cancellable = true)
   private void hookGetParticleConfig(CallbackInfoReturnable callbackInfoReturnable) {
      GetParticleConfigEvent getParticleConfigEvent = new GetParticleConfigEvent();
      EventBusImpl.INSTANCE.computeEvent2(getParticleConfigEvent);
      if (getParticleConfigEvent.isCancelled()) {
         callbackInfoReturnable.cancel();
         callbackInfoReturnable.setReturnValue(Optional.ofNullable(getParticleConfigEvent.getBiomeParticleConfig()));
      }
   }
}
