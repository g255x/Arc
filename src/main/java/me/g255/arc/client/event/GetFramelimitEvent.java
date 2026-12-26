package me.g255.arc.client.event;

import me.g255.arc.client.api.CancellableEvent;

@CancellableEvent
public class GetFramelimitEvent extends Event {
   private int firstEvent;
   public static boolean oldIsEvent;

   public int getEvent46() {
      return this.firstEvent;
   }

   public void getEvent47(int event161) {
      this.firstEvent = event161;
   }
}
