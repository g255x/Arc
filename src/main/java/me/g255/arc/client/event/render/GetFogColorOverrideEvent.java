package me.g255.arc.client.event.render;

import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.UnknownEvent9;

@CancellableEvent
public class GetFogColorOverrideEvent extends UnknownEvent9 {
   private final float event53;

   public GetFogColorOverrideEvent(float event227) {
      this.event53 = event227;
   }

   public float computeEvent83() {
      return this.event53;
   }
}
