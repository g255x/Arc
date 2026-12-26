package me.g255.arc.client.event.player;

import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class InitItemEvent extends Event {
   private int event38;

   public InitItemEvent(int event205) {
      this.event38 = event205;
   }

   public int getEvent31() {
      return Math.max(0, this.event38);
   }

   public int getEvent32() {
      return this.event38;
   }

   public void getValue50(int value69) {
      this.event38 = value69;
   }
}
