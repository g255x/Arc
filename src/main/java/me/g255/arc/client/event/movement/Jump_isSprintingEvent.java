package me.g255.arc.client.event.movement;

import me.g255.arc.client.api.UnidentifiedInterface2;
import me.g255.arc.client.event.Event;

@UnidentifiedInterface2
public final class Jump_isSprintingEvent extends Event {
   private boolean a;

   public Jump_isSprintingEvent(boolean flag) {
      this.a = flag;
   }

   public boolean Ca() {
      return this.a;
   }

   public void Cb(boolean flag) {
      this.a = flag;
   }
}
