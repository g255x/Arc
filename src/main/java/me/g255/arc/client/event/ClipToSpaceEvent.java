package me.g255.arc.client.event;

import me.g255.arc.client.api.CancellableEvent;

@CancellableEvent
public class ClipToSpaceEvent extends Event {
   private float otherEvent;
   public static boolean currentIsEvent;

   public ClipToSpaceEvent(float event150) {
      this.otherEvent = event150;
   }

   public float getEvent24() {
      return this.otherEvent;
   }

   public void getEvent25(float event151) {
      this.otherEvent = event151;
   }
}
