package me.g255.arc.client.mixin;

import net.minecraft.entity.passive.AbstractHorseEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import me.g255.arc.client.event.IsSaddledEvent;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(AbstractHorseEntity.class)
public class AbstractHorseEntityMixin {
   @Inject(method = "isSaddled()Z", at = @At("HEAD"), cancellable = true)
   private void hookIsSaddled(CallbackInfoReturnable callbackInfoReturnable) {
      IsSaddledEvent isSaddledEvent = new IsSaddledEvent();
      EventBusImpl.INSTANCE.computeEvent2(isSaddledEvent);
      if (isSaddledEvent.isCancelled()) {
         callbackInfoReturnable.cancel();
         callbackInfoReturnable.setReturnValue(true);
      }
   }
}
