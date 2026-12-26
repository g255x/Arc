package me.g255.arc.client.mixin;

import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import me.g255.arc.client.event.player.InitItemEvent;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
   @Shadow
   public abstract int getDamage();

   @Shadow
   public abstract void setDamage(int event616);

   @Inject(method = "<init>(Lnet/minecraft/item/ItemConvertible;I)V", at = @At("RETURN"))
   private void hookInitItem(ItemConvertible itemConvertible, int event617, CallbackInfo callbackInfo) {
      InitItemEvent initItemEvent = new InitItemEvent(this.getDamage());
      EventBusImpl.INSTANCE.computeEvent2(initItemEvent);
      if (initItemEvent.isCancelled()) {
         this.setDamage(initItemEvent.getEvent32());
      }
   }
}
