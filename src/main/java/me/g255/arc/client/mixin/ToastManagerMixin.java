package me.g255.arc.client.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.toast.ToastManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import me.g255.arc.client.event.render.DrawEvent;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(ToastManager.class)
public class ToastManagerMixin {
   @Inject(method = "draw(Lnet/minecraft/client/gui/DrawContext;)V", at = @At("HEAD"), cancellable = true)
   private void hookDraw(DrawContext context, CallbackInfo callbackInfo) {
      DrawEvent drawEvent = new DrawEvent();
      EventBusImpl.INSTANCE.computeEvent2(drawEvent);
      if (drawEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }
}
