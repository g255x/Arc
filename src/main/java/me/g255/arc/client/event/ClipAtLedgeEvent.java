package me.g255.arc.client.event;

import me.g255.arc.client.api.CancellableEvent;

@CancellableEvent
public class ClipAtLedgeEvent extends Event {
   private boolean prevIsEvent;

   public boolean isEvent33() {
      return this.prevIsEvent;
   }

   public void getEvent66() {
      this.prevIsEvent = true;
   }
}
