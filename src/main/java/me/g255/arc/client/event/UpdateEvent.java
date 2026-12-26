package me.g255.arc.client.event;

import me.g255.arc.client.api.CancellableEvent;

@CancellableEvent
public class UpdateEvent extends Event {
   private final double event14;
   private final double event15;

   public UpdateEvent(double event275, double event276) {
      this.event14 = event275;
      this.event15 = event276;
   }

   public double getEvent61() {
      return this.event14;
   }

   public double getEvent62() {
      return this.event15;
   }
}
