package me.g255.arc.client.mixin;

import net.minecraft.client.gui.hud.MessageIndicator;
import net.minecraft.client.gui.hud.ChatHudLine.Visible;
import net.minecraft.text.OrderedText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import me.g255.arc.client.Mc;
import me.g255.arc.client.api.VisibleMessageIdAccess;
import me.g255.arc.client.event.InitEvent;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(Visible.class)
public class ChatHudLineVisibleMixin implements VisibleMessageIdAccess {
   @Unique
   private int t;

   @Inject(method = "<init>", at = @At("RETURN"))
   private void hookInit(int event430, OrderedText orderedText, MessageIndicator messageIndicator, boolean isEvent175, CallbackInfo callbackInfo) {
      InitEvent initEvent = new InitEvent((Visible)(Object)this, -Mc.client.textRenderer.getWidth(orderedText));
      EventBusImpl.INSTANCE.computeEvent2(initEvent);
   }

   @Override
   public int createEvent() {
      return this.t;
   }

   @Override
   public void createEvent2(int event431) {
      this.t = event431;
   }
}
