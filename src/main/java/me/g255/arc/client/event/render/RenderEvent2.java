package me.g255.arc.client.event.render;

import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class RenderEvent2 extends Event {
   private int event64;

   public int getEvent56() {
      return this.event64;
   }

   public void getEvent57(int event241) {
      this.event64 = event241;
   }
}
