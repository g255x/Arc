package me.g255.arc.client.mixin;

import net.minecraft.client.gui.screen.GameMenuScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import me.g255.arc.client.event.DisconnectEvent2;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(GameMenuScreen.class)
public class GameMenuScreenMixin {
   @Inject(method = "disconnect()V", at = @At("HEAD"), cancellable = true)
   private void hookDisconnect(CallbackInfo callbackInfo) {
      DisconnectEvent2 disconnectEvent2 = new DisconnectEvent2();
      EventBusImpl.INSTANCE.computeEvent2(disconnectEvent2);
      if (disconnectEvent2.isCancelled()) {
         callbackInfo.cancel();
      }
   }
}
