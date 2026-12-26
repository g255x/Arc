package me.g255.arc.client.event.render;

import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class BeginRenderTickEvent extends Event {
   private float event49;
   public static boolean isEvent98;

   public float getEvent64() {
      return this.event49;
   }

   public void getEvent65(float event222) {
      this.event49 = event222;
   }
}
