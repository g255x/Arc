package me.g255.arc.client.event.render;

import me.g255.arc.client.api.UnidentifiedInterface2;
import me.g255.arc.client.event.Event;

@UnidentifiedInterface2
public class RenderEvent2 extends Event {
   private int a;

   public int gI() {
      return this.a;
   }

   public void gJ(int n) {
      this.a = n;
   }
}
