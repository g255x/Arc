package me.g255.arc.client.mixin;

import net.minecraft.entity.LimbAnimator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import me.g255.arc.client.event.movement.GetSpeedEvent;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(LimbAnimator.class)
public final class LimbAnimatorMixin {
   @Inject(method = "getSpeed()F", at = @At("HEAD"), cancellable = true)
   private void hookGetSpeed(CallbackInfoReturnable callbackInfoReturnable) {
      GetSpeedEvent getSpeedEvent = new GetSpeedEvent();
      EventBusImpl.INSTANCE.computeEvent2(getSpeedEvent);
      if (getSpeedEvent.isCancelled()) {
         callbackInfoReturnable.cancel();
         callbackInfoReturnable.setReturnValue(getSpeedEvent.getEvent43());
      }
   }

   @Inject(method = "getSpeed(F)F", at = @At("HEAD"), cancellable = true)
   private void hookGetSpeed(float event629, CallbackInfoReturnable callbackInfoReturnable) {
      GetSpeedEvent getSpeedEvent = new GetSpeedEvent();
      EventBusImpl.INSTANCE.computeEvent2(getSpeedEvent);
      if (getSpeedEvent.isCancelled()) {
         callbackInfoReturnable.cancel();
         callbackInfoReturnable.setReturnValue(getSpeedEvent.getEvent43());
      }
   }
}
