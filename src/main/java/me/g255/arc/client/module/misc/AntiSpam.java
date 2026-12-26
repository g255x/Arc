package me.g255.arc.client.module.misc;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class AntiSpam extends ClientModule {
   private final Map map = new HashMap();
   Setting unicode = this.registerSetting(new BooleanSetting("Unicode", "Prevents unicode characters from being rendered in chat", false));

   public AntiSpam() {
      super("AntiSpam", "Prevents players from spamming the game chat", ModuleCategory.MOVEMENT25);
   }

   @EventListener
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
      if (client.player != null) {
         Packet setting474 = channelRead0Event.getPacket();
         if (setting474 instanceof ChatMessageS2CPacket) {
            ChatMessageS2CPacket chatMessageS2CPacket = (ChatMessageS2CPacket)setting474;
            if ((Boolean)this.unicode.getValue()) {
               String str = ((ChatMessageS2CPacket)setting474).body().content();
               if (Pattern.compile("[^\\x00-\\x7F\\u0400-\\u04FF]+", 2).matcher(str).find()) {
                  channelRead0Event.cancel();
                  return;
               }
            }

            UUID event963 = chatMessageS2CPacket.sender();
            String event964 = chatMessageS2CPacket.body().content();
            String event965 = (String)this.map.get(event963);
            if (event964.equalsIgnoreCase(event965)) {
               channelRead0Event.cancel();
            } else if (event965 != null) {
               this.map.replace(event963, event964);
            } else {
               this.map.put(event963, event964);
            }
         }
      }
   }
}
