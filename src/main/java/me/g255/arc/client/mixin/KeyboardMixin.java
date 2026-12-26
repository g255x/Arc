package me.g255.arc.client.mixin;

import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import me.g255.arc.client.event.OnKeyEvent;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(Keyboard.class)
public class KeyboardMixin {
   @Shadow
   @Final
   private MinecraftClient client;

   @Inject(method = "onKey(JIIII)V", at = @At("HEAD"), cancellable = true)
   private void hookOnKey(long event620, int event621, int event622, int event623, int event624, CallbackInfo callbackInfo) {
      if (this.client.getWindow().getHandle() == event620) {
         OnKeyEvent onKeyEvent = new OnKeyEvent(event621, event623);
         EventBusImpl.INSTANCE.computeEvent2(onKeyEvent);
         if (onKeyEvent.isCancelled()) {
            callbackInfo.cancel();
         }
      }
   }
}
