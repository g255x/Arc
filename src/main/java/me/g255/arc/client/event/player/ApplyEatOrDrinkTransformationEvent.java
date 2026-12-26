package me.g255.arc.client.event.player;

import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class ApplyEatOrDrinkTransformationEvent extends Event {
   private float event32;

   public float getEvent12() {
      return this.event32;
   }

   public void getEvent13(float event192) {
      this.event32 = event192;
   }
}
