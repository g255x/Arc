package me.g255.arc.client.event.player;

import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class CollectPlayerEntriesEvent extends Event {
   private int event33;
   public static boolean isEvent83;

   public int getEvent3() {
      return this.event33;
   }

   public void getEvent4(int event193) {
      this.event33 = event193;
   }
}
