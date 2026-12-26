package me.g255.arc.client.mixin;

import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.ShulkerBoxSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import me.g255.arc.client.event.CanInsertEvent;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(ShulkerBoxSlot.class)
public class ShulkerBoxSlotMixin {
   @Inject(method = "canInsert(Lnet/minecraft/item/ItemStack;)Z", at = @At("HEAD"), cancellable = true)
   private void hookCanInsert(ItemStack stack, CallbackInfoReturnable callbackInfoReturnable) {
      CanInsertEvent canInsertEvent = new CanInsertEvent();
      EventBusImpl.INSTANCE.computeEvent2(canInsertEvent);
      if (canInsertEvent.isCancelled()) {
         callbackInfoReturnable.cancel();
         callbackInfoReturnable.setReturnValue(true);
      }
   }
}
