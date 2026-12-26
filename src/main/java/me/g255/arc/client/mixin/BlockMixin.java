package me.g255.arc.client.mixin;

import net.minecraft.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import me.g255.arc.client.event.GetSlipperinessEvent;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(Block.class)
public class BlockMixin {
   @Inject(method = "getSlipperiness()F", at = @At("RETURN"), cancellable = true)
   private void hookGetSlipperiness(CallbackInfoReturnable callbackInfoReturnable) {
      GetSlipperinessEvent getSlipperinessEvent = new GetSlipperinessEvent((Block)(Object)this, callbackInfoReturnable.getReturnValueF());
      EventBusImpl.INSTANCE.computeEvent2(getSlipperinessEvent);
      if (getSlipperinessEvent.isCancelled()) {
         callbackInfoReturnable.cancel();
         callbackInfoReturnable.setReturnValue(getSlipperinessEvent.computeEvent80());
      }
   }
}
