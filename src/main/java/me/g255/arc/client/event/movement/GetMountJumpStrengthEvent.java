package me.g255.arc.client.event.movement;

import me.g255.arc.client.api.UnidentifiedInterface2;
import me.g255.arc.client.event.Event;

@UnidentifiedInterface2
public class GetMountJumpStrengthEvent extends Event {
   private float a;

   public float Dc() {
      return this.a;
   }

   public void Dd(float f) {
      this.a = f;
   }
}
