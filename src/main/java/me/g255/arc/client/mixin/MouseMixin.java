package me.g255.arc.client.mixin;

import net.minecraft.client.Mouse;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import me.g255.arc.client.event.MouseButtonEvent;
import me.g255.arc.client.event.UpdateEvent;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(Mouse.class)
public class MouseMixin {
   @Inject(method = "onMouseButton(JIII)V", at = @At("HEAD"), cancellable = true)
   private void onMouseButton(long event658, int event659, int event660, int event661, CallbackInfo callbackInfo) {
      MouseButtonEvent mouseButtonEvent = new MouseButtonEvent(event659, event660);
      EventBusImpl.INSTANCE.computeEvent2(mouseButtonEvent);
      if (mouseButtonEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Redirect(method = "updateMouse(D)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;changeLookDirection(DD)V"))
   public void onUpdate(ClientPlayerEntity player, double event662, double event663) {
      UpdateEvent updateEvent = new UpdateEvent(event662, event663);
      EventBusImpl.INSTANCE.computeEvent2(updateEvent);
      if (!updateEvent.isCancelled()) {
         player.changeLookDirection(event662, event663);
      }
   }
}
