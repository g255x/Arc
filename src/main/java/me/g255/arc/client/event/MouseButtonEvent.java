package me.g255.arc.client.event;

import me.g255.arc.client.api.CancellableEvent;

@CancellableEvent
public class MouseButtonEvent extends Event {
   private final int oldEvent;
   private final int event3;
   public static boolean isEvent44;

   public MouseButtonEvent(int event165, int event166) {
      this.oldEvent = event165;
      this.event3 = event166;
   }

   public int getEvent29() {
      return this.oldEvent;
   }

   public int getEvent30() {
      return this.event3;
   }
}
