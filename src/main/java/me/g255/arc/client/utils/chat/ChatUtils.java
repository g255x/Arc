package me.g255.arc.client.utils.chat;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.MessageIndicator;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import me.g255.arc.client.Mc;
import me.g255.arc.client.handler.TextHandler;
import me.g255.arc.client.module.ColorHelper3;
import me.g255.arc.client.module.Notification;

public class ChatUtils {
   public static final String module151 = "§s[Arc] §r";

   public static void sendMessage(String str) {
      sendMessageWithId(str, 0);
   }

   public static void sendMessageWithId(String str, int module349) {
      MinecraftClient module350 = Mc.client;
      final int chat93 = module349;
      final String chat94 = str;
      Runnable runnable = new Runnable() {
         @Override
         public void run() {
            ChatUtils.createColor19(chat94, chat93);
         }
      };
      module350.executeSync(runnable);
   }

   public static void createChat5(String str, Object... value) {
      sendMessage(String.format(str, value));
   }

   public static void createChat6(String str) {
      createChat7(str, 0);
   }

   public static void createChat7(String str, int chat95) {
      MinecraftClient chat96 = Mc.client;
      final int chat97 = chat95;
      final String chat98 = str;
      Runnable runnable = new Runnable() {
         @Override
         public void run() {
            ChatUtils.computeColor8(chat98, chat97);
         }
      };
      chat96.executeSync(runnable);
   }

   public static void createChat8(String str, Object... value) {
      createChat6(String.format(str, value));
   }

   public static void getChat3(String str) {
      if (Mc.client.player != null) {
         Mc.client.player.networkHandler.sendChatMessage(str);
      }
   }

   public static void computeChat(String str) {
      if (Mc.client.player != null) {
         Mc.client.player.networkHandler.sendChatCommand(str);
      }
   }

   public static void computeChat2(PlayerEntity chat99, String str) {
      if (Mc.client.player != null) {
         String chat100 = "/msg " + chat99.getName().getString() + " ";
         String chat101 = chat100 + str;
         Mc.client.player.networkHandler.sendChatMessage(chat101);
      }
   }

   public static void computeChat3(PlayerEntity chat102, String str, Object... value) {
      computeChat2(chat102, String.format(str, value));
   }

   public static void sendError(String str) {
      sendMessage(Formatting.RED + str);
   }

   public static void computeColor7(String str, Object... value) {
      createChat5(Formatting.RED + str, value);
   }

   static void computeColor8(String str, int color669) {
      Notification.INSTANCE.getSetting21(str, color669);
      if (Notification.INSTANCE.isSetting19()) {
         MessageIndicator messageIndicator = createColor23(ColorHelper3.getInstance().createSetting90(), Text.empty());
         ((TextHandler)Mc.client.inGameHud.getChatHud()).createChat2(Text.of(str), messageIndicator, color669);
      }
   }

   static void createColor19(String str, int color670) {
      Notification.INSTANCE.getSetting21(str, color670);
      if (Notification.INSTANCE.isSetting19()) {
         MessageIndicator messageIndicator = createColor23(ColorHelper3.getInstance().createSetting90(), Text.empty());
         ((TextHandler)Mc.client.inGameHud.getChatHud()).createChat2(Text.of("§s[Arc] §r" + str), messageIndicator, color670);
      }
   }

   private static MessageIndicator createColor23(int color671, Text color672) {
      return new MessageIndicator(color671, null, color672, null);
   }
}
