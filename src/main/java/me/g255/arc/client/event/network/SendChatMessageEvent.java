package me.g255.arc.client.event.network;

import me.g255.arc.client.api.UnidentifiedInterface2;
import me.g255.arc.client.event.UnknownEvent10;

@UnidentifiedInterface2
public class SendChatMessageEvent extends UnknownEvent10 {
   public SendChatMessageEvent(String str) {
      super(str);
   }

   public static boolean dc;
}
