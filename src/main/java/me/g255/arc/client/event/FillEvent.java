package me.g255.arc.client.event;

import me.g255.arc.client.api.CancellableEvent;

@CancellableEvent
public class FillEvent extends Event {
   private float lastEvent;
   public static boolean newIsEvent;

   public float x() {
      return this.lastEvent;
   }

   public void y(float event159) {
      this.lastEvent = event159;
   }
}
