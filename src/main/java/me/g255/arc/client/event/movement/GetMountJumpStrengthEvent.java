package me.g255.arc.client.event.movement;

import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class GetMountJumpStrengthEvent extends Event {
   private float event18;

   public float getEvent6() {
      return this.event18;
   }

   public void getEvent7(float event168) {
      this.event18 = event168;
   }
}
