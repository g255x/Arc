package me.g255.arc.client.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import me.g255.arc.client.event.FillEvent;
import me.g255.arc.client.event.network.SendMessageEvent;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(ChatScreen.class)
public class ChatScreenMixin extends ScreenMixin {
   @Shadow
   protected TextFieldWidget chatField;

   @Inject(method = "sendMessage(Ljava/lang/String;Z)V", at = @At("HEAD"), cancellable = true)
   private void hookSendMessage(String str, boolean isEvent180, CallbackInfo callbackInfo) {
      SendMessageEvent sendMessageEvent = new SendMessageEvent(str);
      EventBusImpl.INSTANCE.computeEvent2(sendMessageEvent);
      if (sendMessageEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Redirect(method = "render(Lnet/minecraft/client/gui/DrawContext;IIF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;fill(IIIII)V"))
   private void hookFill(DrawContext context, int event444, int event445, int event446, int event447, int event448) {
      FillEvent fillEvent = new FillEvent();
      EventBusImpl.INSTANCE.computeEvent2(fillEvent);
      float event449 = fillEvent.isCancelled() ? 12.0F * fillEvent.x() : 12.0F;
      context.fill(
         2,
         (int)(this.height - 2.0F),
         this.width - 2,
         (int)(this.height - 2.0F - event449),
         this.client.options.getTextBackgroundColor(Integer.MIN_VALUE)
      );
   }

   @Override
   protected Element addDrawableChild(Element element) {
      return null;
   }
}
