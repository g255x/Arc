package me.g255.arc.client.mixin;

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.block.BlockState;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.entity.Entity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import me.g255.arc.client.event.AddEmitterEvent;
import me.g255.arc.client.event.render.AddParticleEvent;
import me.g255.arc.client.event.world.AddBlockBreakParticlesEvent;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(ParticleManager.class)
public class ParticleManagerMixin {
   @Shadow
   @Final
   private Object2IntOpenHashMap groupCounts;

   @Inject(method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;", at = @At("HEAD"), cancellable = true)
   private void hookAddParticle(
      ParticleEffect particleEffect, double event664, double event665, double event666, double event667, double event668, double event669, CallbackInfoReturnable callbackInfoReturnable
   ) {
      AddParticleEvent addParticleEvent = new AddParticleEvent(particleEffect);
      EventBusImpl.INSTANCE.computeEvent2(addParticleEvent);
      if (addParticleEvent.isCancelled()) {
         callbackInfoReturnable.setReturnValue(null);
         callbackInfoReturnable.cancel();
      }
   }

   @Inject(method = "addEmitter(Lnet/minecraft/entity/Entity;Lnet/minecraft/particle/ParticleEffect;I)V", at = @At("HEAD"), cancellable = true)
   private void hookAddEmitter(Entity event670, ParticleEffect particleEffect, int event671, CallbackInfo callbackInfo) {
      AddEmitterEvent addEmitterEvent = new AddEmitterEvent(particleEffect);
      EventBusImpl.INSTANCE.computeEvent2(addEmitterEvent);
      if (addEmitterEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Inject(method = "addBlockBreakParticles(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;)V", at = @At("HEAD"), cancellable = true)
   private void onAddBlockBreakParticles(BlockPos pos, BlockState state, CallbackInfo callbackInfo) {
      AddBlockBreakParticlesEvent addBlockBreakParticlesEvent = new AddBlockBreakParticlesEvent();
      EventBusImpl.INSTANCE.computeEvent2(addBlockBreakParticlesEvent);
      if (addBlockBreakParticlesEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Inject(method = "addBlockBreakingParticles(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;)V", at = @At("HEAD"), cancellable = true)
   private void onAddBlockBreakingParticles(BlockPos pos, Direction direction, CallbackInfo callbackInfo) {
      AddBlockBreakParticlesEvent addBlockBreakParticlesEvent = new AddBlockBreakParticlesEvent();
      EventBusImpl.INSTANCE.computeEvent2(addBlockBreakParticlesEvent);
      if (addBlockBreakParticlesEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }
}
