package me.g255.arc.client.event.player;

import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public final class GetHandSwingDurationEvent extends Event {
   int event34;
   boolean isEvent86;

   public int getEvent22() {
      return this.event34;
   }

   public void getEvent23(int event195) {
      this.event34 = event195;
   }

   public boolean isFlag21() {
      return this.isEvent86;
   }

   public void getValue27(boolean isFlag81) {
      this.isEvent86 = isFlag81;
   }
}
