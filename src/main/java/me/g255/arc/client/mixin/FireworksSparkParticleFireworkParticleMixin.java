package me.g255.arc.client.mixin;

import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.client.particle.FireworksSparkParticle.FireworkParticle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import me.g255.arc.client.event.render.AddExplosionParticleEvent;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(FireworkParticle.class)
public class FireworksSparkParticleFireworkParticleMixin {
   @Inject(method = "addExplosionParticle(DDDDDDLit/unimi/dsi/fastutil/ints/IntList;Lit/unimi/dsi/fastutil/ints/IntList;ZZ)V", at = @At("HEAD"), cancellable = true)
   private void addExplosionParticle(
      double event534,
      double event535,
      double event536,
      double event537,
      double event538,
      double event539,
      IntList intList,
      IntList intList2,
      boolean isEvent188,
      boolean isEvent189,
      CallbackInfo callbackInfo
   ) {
      AddExplosionParticleEvent addExplosionParticleEvent = new AddExplosionParticleEvent();
      EventBusImpl.INSTANCE.computeEvent2(addExplosionParticleEvent);
      if (addExplosionParticleEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }
}
