package me.g255.arc.client.mixin;

import net.minecraft.client.particle.EmitterParticle;
import net.minecraft.entity.Entity;
import net.minecraft.particle.ParticleEffect;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import me.g255.arc.client.Mc;
import me.g255.arc.client.event.TickEvent22;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(EmitterParticle.class)
public abstract class EmitterParticleMixin extends ParticleMixin {
   @Shadow
   @Final
   private ParticleEffect parameters;
   @Shadow
   @Final
   private Entity entity;
   @Shadow
   private int emitterAge;
   @Mutable
   @Shadow
   @Final
   private int maxEmitterAge;

   @Inject(method = "tick()V", at = @At("HEAD"), cancellable = true)
   private void onTick(CallbackInfo callbackInfo) {
      TickEvent22 tickEvent22 = new TickEvent22(this.parameters, 16, 30);
      EventBusImpl.INSTANCE.computeEvent2(tickEvent22);
      if (tickEvent22.isCancelled()) {
         callbackInfo.cancel();
         this.maxEmitterAge = tickEvent22.createSetting2();

         for (int index66 = 0; index66 < tickEvent22.computeEvent70(); index66++) {
            double event501 = Mc.random.nextFloat() * 2.0F - 1.0F;
            double event502;
            double event503;
            if (!(event501 * event501 + (event503 = Mc.random.nextFloat() * 2.0F - 1.0F) * event503 + (event502 = Mc.random.nextFloat() * 2.0F - 1.0F) * event502 > 1.0)) {
               double event504 = this.entity.offsetX(event501 / 4.0);
               double event505 = this.entity.getBodyY(0.5 + event503 / 4.0);
               double event506 = this.entity.offsetZ(event502 / 4.0);
               Mc.client.world.addParticle(this.parameters, false, event504, event505, event506, event501, event503 + 0.2, event502);
            }
         }

         this.emitterAge++;
         if (this.emitterAge >= this.maxEmitterAge) {
            this.markDead();
         }
      }
   }
}
