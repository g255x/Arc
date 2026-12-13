package me.g255.arc.client.event.network;

import me.g255.arc.client.api.UnidentifiedInterface2;
import me.g255.arc.client.event.UnknownEvent10;

@UnidentifiedInterface2
public class SendMessageEvent extends UnknownEvent10 {
   public SendMessageEvent(String str) {
      super(str);
   }
}
