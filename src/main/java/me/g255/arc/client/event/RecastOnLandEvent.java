package me.g255.arc.client.event;

import me.g255.arc.client.api.CancellableEvent;

@CancellableEvent
public class RecastOnLandEvent extends Event {
   private boolean isEvent49;

   public RecastOnLandEvent(boolean isEvent167) {
      this.isEvent49 = isEvent167;
   }

   public boolean isEvent36() {
      return this.isEvent49;
   }

   public void getEvent69() {
      this.isEvent49 = true;
   }
}
