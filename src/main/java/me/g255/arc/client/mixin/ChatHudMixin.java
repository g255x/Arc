package me.g255.arc.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.client.gui.hud.MessageIndicator;
import net.minecraft.client.gui.hud.ChatHud.ChatState;
import net.minecraft.client.gui.hud.ChatHudLine.Visible;
import net.minecraft.network.message.MessageSignatureData;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import me.g255.arc.client.api.MessageIdAccess;
import me.g255.arc.client.api.VisibleMessageIdAccess;
import me.g255.arc.client.event.ClearEvent;
import me.g255.arc.client.event.network.AddMessageEvent;
import me.g255.arc.client.event.network.AddVisibleMessageEvent;
import me.g255.arc.client.event.render.DrawTextWithShadowHookEvent;
import me.g255.arc.client.event.render.DrawTextWithShadowHookEvent2;
import me.g255.arc.client.event.render.RenderEvent13;
import me.g255.arc.client.handler.TextHandler;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.utils.chat.StyleFormattingUtils;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(ChatHud.class)
public abstract class ChatHudMixin implements TextHandler {
   @Shadow
   @Final
   private List messages;
   @Shadow
   @Final
   private List visibleMessages;
   @Unique
   private Visible j = null;
   @Unique
   private int n;

   @Shadow
   public abstract int getWidth();

   @Shadow
   public abstract void addMessage(Text chat29, @Nullable MessageSignatureData chat30, @Nullable MessageIndicator chat31);

   @Inject(method = "render(Lnet/minecraft/client/gui/DrawContext;IIIZ)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/hud/ChatHudLine$Visible;addedTime()I"))
   private void hookTimeAdded(CallbackInfo callbackInfo, @Local(ordinal = 13) int chat32) {
      try {
         this.j = (Visible)this.visibleMessages.get(chat32);
      } catch (Exception exception) {
      }
   }

   @WrapOperation(
      method = "render(Lnet/minecraft/client/gui/DrawContext;IIIZ)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawTextWithShadow(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/OrderedText;III)I")
   )
   private int drawTextWithShadowHook(DrawContext context, TextRenderer textRenderer, OrderedText orderedText, int event432, int event433, int event434, Operation operation) {
      DrawTextWithShadowHookEvent2 drawTextWithShadowHookEvent2 = new DrawTextWithShadowHookEvent2(this.j);
      EventBusImpl.INSTANCE.computeEvent2(drawTextWithShadowHookEvent2);
      DrawTextWithShadowHookEvent drawTextWithShadowHookEvent = new DrawTextWithShadowHookEvent();
      EventBusImpl.INSTANCE.computeEvent2(drawTextWithShadowHookEvent);
      if (drawTextWithShadowHookEvent2.isCancelled()) {
         if (drawTextWithShadowHookEvent2.isFlag20()) {
            if (drawTextWithShadowHookEvent.isCancelled()) {
               RenderUtils.computeGlyph3(context, StyleFormattingUtils.createText3(orderedText), (int)drawTextWithShadowHookEvent2.getEvent17(), event433, event434);
               return RenderUtils.getTextWidth(StyleFormattingUtils.createText3(orderedText));
            } else {
               return context.drawTextWithShadow(textRenderer, orderedText, (int)drawTextWithShadowHookEvent2.getEvent17(), event433, event434);
            }
         } else {
            float event435 = (float)MathHelper.clamp(drawTextWithShadowHookEvent2.getEvent17(), 0.0, 1.0);
            float event436 = event434 >> 24 & 0xFF;
            event435 = Math.clamp(event435, 0.0F, 1.0F);
            int event437 = Math.max(10, (int)(event436 * event435));
            int event438 = event435 == 1.0F ? event434 : event437 << 24 | event434 & 16777215;
            if (drawTextWithShadowHookEvent.isCancelled()) {
               RenderUtils.computeGlyph3(context, StyleFormattingUtils.createText3(orderedText), 0.0F, event433, event438);
               return RenderUtils.getTextWidth(StyleFormattingUtils.createText3(orderedText));
            } else {
               return context.drawTextWithShadow(textRenderer, orderedText, 0, event433, event438);
            }
         }
      } else if (drawTextWithShadowHookEvent.isCancelled()) {
         RenderUtils.computeGlyph3(context, StyleFormattingUtils.createText3(orderedText), 0.0F, event433, event434);
         return RenderUtils.getTextWidth(StyleFormattingUtils.createText3(orderedText));
      } else {
         return (Integer)operation.call(new Object[]{context, textRenderer, orderedText, event432, event433, event434});
      }
   }

   @WrapOperation(method = "render(Lnet/minecraft/client/gui/DrawContext;IIIZ)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/hud/ChatHudLine$Visible;indicator()Lnet/minecraft/client/gui/hud/MessageIndicator;"))
   private MessageIndicator hookRender(Visible visible, Operation operation) {
      RenderEvent13 renderEvent13 = new RenderEvent13();
      EventBusImpl.INSTANCE.computeEvent2(renderEvent13);
      return renderEvent13.isCancelled() ? null : (MessageIndicator)operation.call(new Object[]{visible});
   }

   @Inject(method = "clear(Z)V", at = @At("HEAD"), cancellable = true)
   private void onClear(boolean isEvent176, CallbackInfo callbackInfo) {
      if (isEvent176) {
         ClearEvent clearEvent = new ClearEvent();
         EventBusImpl.INSTANCE.computeEvent2(clearEvent);
         if (clearEvent.isCancelled()) {
            callbackInfo.cancel();
         }
      }
   }

   @Inject(method = "restoreChatState(Lnet/minecraft/client/gui/hud/ChatHud$ChatState;)V", at = @At("HEAD"), cancellable = true)
   private void onRestore(ChatState chatState, CallbackInfo callbackInfo) {
      ClearEvent clearEvent = new ClearEvent();
      EventBusImpl.INSTANCE.computeEvent2(clearEvent);
      if (clearEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Inject(method = "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V", at = @At("HEAD"))
   private void addMessage$Head(Text event439, MessageSignatureData messageSignatureData, MessageIndicator messageIndicator, CallbackInfo callbackInfo) {
      if (this.n != 0) {
         try {
            this.visibleMessages.removeIf(visible -> ((VisibleMessageIdAccess)(Object)visible).createEvent() == this.n);
            this.messages.removeIf(chatHudLine -> ((MessageIdAccess)(Object)chatHudLine).getChat() == this.n);
         } catch (Exception exception) {
            exception.printStackTrace();
         }
      }
   }

   @WrapOperation(method = "addVisibleMessage(Lnet/minecraft/client/gui/hud/ChatHudLine;)V", at = @At(value = "INVOKE", target = "Ljava/util/List;size()I", ordinal = 2))
   public int addVisibleMessage$size(List list, Operation operation) {
      AddVisibleMessageEvent addVisibleMessageEvent = new AddVisibleMessageEvent();
      EventBusImpl.INSTANCE.computeEvent2(addVisibleMessageEvent);
      boolean isEvent177 = addVisibleMessageEvent.isCancelled();
      return isEvent177 ? -2147483647 : (Integer)operation.call(new Object[]{list});
   }

   @WrapOperation(method = "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V", at = @At(value = "NEW", target = "Lnet/minecraft/client/gui/hud/ChatHudLine;"))
   private ChatHudLine addMessage$new(int event440, Text event441, MessageSignatureData messageSignatureData, MessageIndicator messageIndicator, Operation operation) {
      AddMessageEvent addMessageEvent = new AddMessageEvent(event441);
      EventBusImpl.INSTANCE.computeEvent2(addMessageEvent);
      return (ChatHudLine)operation.call(new Object[]{event440, addMessageEvent.getText(), messageSignatureData, messageIndicator});
   }

   @WrapOperation(method = "addMessage(Lnet/minecraft/client/gui/hud/ChatHudLine;)V", at = @At(value = "INVOKE", target = "Ljava/util/List;size()I"))
   public int addMessage$size(List list, Operation operation) {
      AddVisibleMessageEvent addVisibleMessageEvent = new AddVisibleMessageEvent();
      EventBusImpl.INSTANCE.computeEvent2(addVisibleMessageEvent);
      boolean isEvent178 = addVisibleMessageEvent.isCancelled();
      return isEvent178 ? -2147483647 : (Integer)operation.call(new Object[]{list});
   }

   @WrapOperation(method = "addVisibleMessage(Lnet/minecraft/client/gui/hud/ChatHudLine;)V", at = @At(value = "NEW", target = "Lnet/minecraft/client/gui/hud/ChatHudLine$Visible;"))
   private Visible addVisibleMessage$addChatLine(int event442, OrderedText orderedText, MessageIndicator messageIndicator, boolean isEvent179, Operation operation) {
      Visible visible = (Visible)operation.call(new Object[]{event442, orderedText, messageIndicator, isEvent179});
      ((VisibleMessageIdAccess)(Object)visible).createEvent2(this.n);
      return visible;
   }

   @Override
   public void createChat2(Text chat33, MessageIndicator messageIndicator, int chat34) {
      this.n = chat34;
      this.addMessage(chat33, null, messageIndicator);
      this.n = 0;
   }
}
