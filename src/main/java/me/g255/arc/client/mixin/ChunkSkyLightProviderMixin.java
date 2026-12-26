package me.g255.arc.client.mixin;

import net.minecraft.world.chunk.light.ChunkSkyLightProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import me.g255.arc.client.event.RecalculateLevelEvent;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(ChunkSkyLightProvider.class)
public class ChunkSkyLightProviderMixin {
   @Inject(method = "method_51531", at = @At("HEAD"), cancellable = true)
   private void hookRecalculateLevel(long event450, long event451, int event452, CallbackInfo callbackInfo) {
      RecalculateLevelEvent recalculateLevelEvent = new RecalculateLevelEvent();
      EventBusImpl.INSTANCE.computeEvent2(recalculateLevelEvent);
      if (recalculateLevelEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }
}
