package me.g255.arc.client.event.network;

import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.UnknownEvent10;

@CancellableEvent
public class SendChatMessageEvent extends UnknownEvent10 {
   public SendChatMessageEvent(String str) {
      super(str);
   }

   public static boolean isEvent77;
}
