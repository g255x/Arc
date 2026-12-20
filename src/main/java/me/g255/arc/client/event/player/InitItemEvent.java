package me.g255.arc.client.event.player;

import me.g255.arc.client.api.UnidentifiedInterface2;
import me.g255.arc.client.event.Event;

@UnidentifiedInterface2
public class InitItemEvent extends Event {
   private int a;

   public InitItemEvent(int n) {
      this.a = n;
   }

   public int abL() {
      return Math.max(0, this.a);
   }

   public int abM() {
      return this.a;
   }

   public void abN(int n) {
      this.a = n;
   }
}
