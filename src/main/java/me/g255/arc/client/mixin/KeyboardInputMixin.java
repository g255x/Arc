package me.g255.arc.client.mixin;

import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.Tick_PreEvent;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(KeyboardInput.class)
public class KeyboardInputMixin {
   @Inject(method = "tick(ZF)V", at = @At("HEAD"), cancellable = true)
   private void hookTick$Pre(boolean isEvent191, float event618, CallbackInfo callbackInfo) {
      Tick_PreEvent tickPreEvent = new Tick_PreEvent((Input)(Object)this);
      tickPreEvent.computeEvent63(EventPhase.EVENT);
      EventBusImpl.INSTANCE.computeEvent2(tickPreEvent);
      if (tickPreEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Inject(method = "tick(ZF)V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/input/KeyboardInput;sneaking:Z", shift = Shift.AFTER), cancellable = true)
   private void hookTick$Post(boolean isEvent192, float event619, CallbackInfo callbackInfo) {
      Tick_PreEvent tickPreEvent = new Tick_PreEvent((Input)(Object)this);
      tickPreEvent.computeEvent63(EventPhase.otherEVENT);
      EventBusImpl.INSTANCE.computeEvent2(tickPreEvent);
      if (tickPreEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }
}
