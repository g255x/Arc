package me.g255.arc.client.event;

import me.g255.arc.client.api.CancellableEvent;

@CancellableEvent
public class OnKeyEvent extends Event {
   private final int event4;
   private final int event5;
   public static boolean isEvent47;

   public OnKeyEvent(int event190, int event191) {
      this.event4 = event190;
      this.event5 = event191;
   }

   public int getEvent18() {
      return this.event4;
   }

   public int getEvent19() {
      return this.event5;
   }
}
