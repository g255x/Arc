package me.g255.arc.client.event.player;

import me.g255.arc.client.api.UnidentifiedInterface2;
import me.g255.arc.client.event.Event;

@UnidentifiedInterface2
public final class GetHandSwingDurationEvent extends Event {
   int a;
   boolean b;

   public int Mv() {
      return this.a;
   }

   public void Mw(int n) {
      this.a = n;
   }

   public boolean Mx() {
      return this.b;
   }

   public void My(boolean flag) {
      this.b = flag;
   }
}
