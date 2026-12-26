package me.g255.arc.client.mixin;

import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.PigEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import me.g255.arc.client.event.IsAiDisabledEvent;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(MobEntity.class)
public class MobEntityMixin {
   @Inject(method = "isAiDisabled()Z", at = @At("HEAD"), cancellable = true)
   private void hookIsAiDisabled(CallbackInfoReturnable callbackInfoReturnable) {
      if ((Object)this instanceof PigEntity) {
         IsAiDisabledEvent isAiDisabledEvent = new IsAiDisabledEvent((PigEntity)(Object)this);
         EventBusImpl.INSTANCE.computeEvent2(isAiDisabledEvent);
         if (isAiDisabledEvent.isCancelled()) {
            callbackInfoReturnable.cancel();
            callbackInfoReturnable.setReturnValue(true);
         }
      }
   }
}
