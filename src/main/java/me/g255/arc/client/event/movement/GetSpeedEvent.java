package me.g255.arc.client.event.movement;

import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public final class GetSpeedEvent extends Event {
   float event19;

   public float getEvent43() {
      return this.event19;
   }

   public void as() {
      this.event19 = 0.0F;
   }
}
