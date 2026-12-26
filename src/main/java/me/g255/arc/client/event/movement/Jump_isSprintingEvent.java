package me.g255.arc.client.event.movement;

import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public final class Jump_isSprintingEvent extends Event {
   private boolean isEvent63;

   public Jump_isSprintingEvent(boolean isEvent164) {
      this.isEvent63 = isEvent164;
   }

   public boolean isEvent4() {
      return this.isEvent63;
   }

   public void getEvent5(boolean isEvent165) {
      this.isEvent63 = isEvent165;
   }
}
