package me.g255.arc.client.mixin;

import net.minecraft.block.BlockState;
import net.minecraft.block.SlimeBlock;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import me.g255.arc.client.Mc;
import me.g255.arc.client.event.movement.OnSteppedOnEvent;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(SlimeBlock.class)
public class SlimeBlockMixin {
   @Inject(method = "onSteppedOn(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;Lnet/minecraft/entity/Entity;)V", at = @At("HEAD"), cancellable = true)
   private void hookOnSteppedOn(World world2, BlockPos pos, BlockState state, Entity event693, CallbackInfo callbackInfo) {
      OnSteppedOnEvent onSteppedOnEvent = new OnSteppedOnEvent();
      EventBusImpl.INSTANCE.computeEvent2(onSteppedOnEvent);
      if (onSteppedOnEvent.isCancelled() && event693 == Mc.client.player) {
         callbackInfo.cancel();
      }
   }
}
