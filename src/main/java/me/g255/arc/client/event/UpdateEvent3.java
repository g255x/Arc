package me.g255.arc.client.event;

import me.g255.arc.client.api.CancellableEvent;

@CancellableEvent
public class UpdateEvent3 extends Event {
   private int event16;

   public UpdateEvent3(int event278) {
      this.event16 = event278;
   }

   public int getEvent37() {
      return this.event16;
   }

   public void getEvent38() {
      this.event16 = -1;
   }
}
