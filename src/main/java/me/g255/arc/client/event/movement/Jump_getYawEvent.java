package me.g255.arc.client.event.movement;

import me.g255.arc.client.api.UnidentifiedInterface2;
import me.g255.arc.client.event.Event;

@UnidentifiedInterface2
public final class Jump_getYawEvent extends Event {
   private float a;

   public Jump_getYawEvent(float f) {
      this.a = f;
   }

   public float On() {
      return this.a;
   }

   public void Oo(float f) {
      this.a = f;
   }
}
