package me.g255.arc.client.event.movement;

import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public final class Jump_getYawEvent extends Event {
   private float event21;

   public Jump_getYawEvent(float event170) {
      this.event21 = event170;
   }

   public float computeEvent34() {
      return this.event21;
   }

   public void computeEvent35(float event171) {
      this.event21 = event171;
   }
}
