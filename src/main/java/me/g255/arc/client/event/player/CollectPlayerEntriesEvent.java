package me.g255.arc.client.event.player;

import me.g255.arc.client.api.UnidentifiedInterface2;
import me.g255.arc.client.event.Event;

@UnidentifiedInterface2
public class CollectPlayerEntriesEvent extends Event {
   private int a;
   public static boolean eh;

   public int Au() {
      return this.a;
   }

   public void Av(int n) {
      this.a = n;
   }
}
