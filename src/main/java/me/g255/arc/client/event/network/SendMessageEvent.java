package me.g255.arc.client.event.network;

import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.UnknownEvent10;

@CancellableEvent
public class SendMessageEvent extends UnknownEvent10 {
   public SendMessageEvent(String str) {
      super(str);
   }
}
