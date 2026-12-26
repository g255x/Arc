package me.g255.arc.client.event.render;

import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class ApplyFogEvent extends Event {
   private final float event46;
   private float event47;
   private float event48;

   public ApplyFogEvent(float event221) {
      this.event46 = event221;
   }

   public float getEvent27() {
      return this.event46;
   }

   public float getEvent28() {
      return this.event47;
   }

   public void getValue42(float newAmount) {
      this.event47 = newAmount;
   }

   public float getAmount13() {
      return this.event48;
   }

   public void getValue43(float oldAmount) {
      this.event48 = oldAmount;
   }
}
