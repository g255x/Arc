package me.g255.arc.client.event.movement;

import me.g255.arc.client.api.UnidentifiedInterface2;
import me.g255.arc.client.event.Event;

@UnidentifiedInterface2
public final class GetSpeedEvent extends Event {
   float a;

   public float ar() {
      return this.a;
   }

   public void as() {
      this.a = 0.0F;
   }
}
