package me.g255.arc.client.event.player;

import me.g255.arc.client.api.UnidentifiedInterface2;
import me.g255.arc.client.event.Event;

@UnidentifiedInterface2
public class ApplyEatOrDrinkTransformationEvent extends Event {
   private float a;

   public float Fx() {
      return this.a;
   }

   public void Fy(float f) {
      this.a = f;
   }
}
