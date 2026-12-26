package me.g255.arc.client.event.render;

import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class GetFovEvent extends Event {
   private double event54;
   public static boolean isEvent107;

   public double getEvent() {
      return this.event54;
   }

   public void getEvent2(double event228) {
      this.event54 = event228;
   }
}
