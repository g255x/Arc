package me.g255.arc.client.event;

import me.g255.arc.client.api.UnidentifiedInterface2;

@UnidentifiedInterface2
public class ClipAtLedgeEvent extends Event {
   private boolean a;

   public boolean pZ() {
      return this.a;
   }

   public void qa() {
      this.a = true;
   }
}
