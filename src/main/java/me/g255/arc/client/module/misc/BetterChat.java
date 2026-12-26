package me.g255.arc.client.module.misc;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.hud.ChatHudLine.Visible;
import net.minecraft.text.Text;
import me.g255.arc.client.event.ClearEvent;
import me.g255.arc.client.event.InitEvent;
import me.g255.arc.client.event.network.AddMessageEvent;
import me.g255.arc.client.event.network.AddVisibleMessageEvent;
import me.g255.arc.client.event.render.DrawTextWithShadowHookEvent;
import me.g255.arc.client.event.render.DrawTextWithShadowHookEvent2;
import me.g255.arc.client.event.render.RenderEvent13;
import me.g255.arc.client.model.chat.BetterChatNormalGrayMode;
import me.g255.arc.client.model.render.BetterChatSlideFadeMode;
import me.g255.arc.client.model.render.Easing;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.chat.BetterChatHelper;
import me.g255.arc.client.utils.chat.StyleFormattingUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class BetterChat extends ClientModule {
   public final Map map = new HashMap();
   Setting chatFont = this.registerSetting(new BooleanSetting("ChatFont", "Uses custom font for chat text", false));
   Setting timestamp = this.registerSetting(new EnumSetting("Timestamp", "Shows chat timestamps", BetterChatNormalGrayMode.nextCOLOR, BetterChatNormalGrayMode.values()));
   Setting animation = this.registerSetting(new EnumSetting("Animation", "Animates the chat", BetterChatSlideFadeMode.targetCHAT, BetterChatSlideFadeMode.values()));
   Setting animTime = this.registerSetting(new NumberSetting("Anim-Time", "Time for the animation", 0, 200, 1000));
   Setting noSignatureIndicator = this.registerSetting(new BooleanSetting("NoSignatureIndicator", "Removes the message signature indicator", false));
   Setting infinite = this.registerSetting(new BooleanSetting("Infinite", "Makes chat length infinite", false));
   Setting keepChat = this.registerSetting(new BooleanSetting("KeepChat", "Maintains chat history", false));

   public BetterChat() {
      super("BetterChat", "Modifications for the chat", ModuleCategory.MOVEMENT25);
   }

   @EventListener
   public void createSetting125(AddMessageEvent addMessageEvent) {
      if (this.timestamp.getValue() != BetterChatNormalGrayMode.nextCOLOR) {
         String str = StyleFormattingUtils.createText2(addMessageEvent.getText());
         if (!str.contains("§s[Arc] §r")) {
            String event966 = getColor().format(new Date());
            String event967 = switch ((BetterChatNormalGrayMode)this.timestamp.getValue()) {
               case NORMAL -> "<" + event966 + ">§r ";
               case otherCOLOR -> "§8<§7" + event966 + "§8>§r ";
               case COLOR -> "§s<" + event966 + ">§r ";
               case nextCOLOR -> "";
            };
            addMessageEvent.cancel();
            addMessageEvent.setText(Text.of(event967 + str));
         }
      }
   }

   @EventListener
   public void onInit(InitEvent initEvent) {
      if (this.animation.getValue() != BetterChatSlideFadeMode.targetCHAT) {
         BetterChatHelper betterChatHelper = createChat10(initEvent.computeEvent12(), ((Integer)this.animTime.getValue()).intValue(), Easing.CUBIC_IN_OUT);
         Map event968 = this.map;
         Visible visible = initEvent.getVisible();
         event968.put(visible, betterChatHelper);
         betterChatHelper.getTimestamp13();
      }
   }

   @EventListener
   public void computeEvent84(DrawTextWithShadowHookEvent2 drawTextWithShadowHookEvent2) {
      if (this.animation.getValue() != BetterChatSlideFadeMode.targetCHAT && drawTextWithShadowHookEvent2.getVisible() != null) {
         Map event969 = this.map;
         Visible visible = drawTextWithShadowHookEvent2.getVisible();
         BetterChatHelper betterChatHelper = (BetterChatHelper)event969.getOrDefault(visible, null);
         if (betterChatHelper != null) {
            drawTextWithShadowHookEvent2.cancel();
            if (this.animation.getValue() == BetterChatSlideFadeMode.SLIDE) {
               drawTextWithShadowHookEvent2.computeEvent18(betterChatHelper.getTimestamp16());
            } else {
               drawTextWithShadowHookEvent2.computeEvent18(betterChatHelper.getTimestamp14());
            }

            boolean isEvent210;
            if (this.animation.getValue() == BetterChatSlideFadeMode.SLIDE) {
               isEvent210 = true;
            } else {
               isEvent210 = false;
            }

            drawTextWithShadowHookEvent2.computeValue(isEvent210);
         }
      }
   }

   @EventListener
   public void onRenderEvent13(RenderEvent13 renderEvent13) {
      if ((Boolean)this.noSignatureIndicator.getValue()) {
         renderEvent13.cancel();
      }
   }

   @EventListener
   public void onClear(ClearEvent clearEvent) {
      if ((Boolean)this.keepChat.getValue()) {
         clearEvent.cancel();
      }
   }

   @EventListener
   public void getEvent63(AddVisibleMessageEvent addVisibleMessageEvent) {
      if ((Boolean)this.infinite.getValue()) {
         addVisibleMessageEvent.cancel();
      }
   }

   @EventListener
   public void createEvent74(DrawTextWithShadowHookEvent drawTextWithShadowHookEvent) {
      if ((Boolean)this.chatFont.getValue()) {
         drawTextWithShadowHookEvent.cancel();
      }
   }

   private static MatchException createSetting() {
      return new MatchException(null, null);
   }

   private static SimpleDateFormat getColor() {
      return new SimpleDateFormat("k:mm");
   }

   private static BetterChatHelper createChat10(double chat61, float chat62, Easing easing) {
      return new BetterChatHelper(chat61, 0.0, chat62, easing);
   }
}
