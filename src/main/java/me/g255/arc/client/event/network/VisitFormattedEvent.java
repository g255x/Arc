package me.g255.arc.client.event.network;

import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class VisitFormattedEvent extends Event {
   private String text;
   public static boolean isEvent82;

   public VisitFormattedEvent(String str) {
      this.text = str;
   }

   public String getText() {
      return this.text;
   }

   public void setText(String str) {
      this.text = str;
   }
}
