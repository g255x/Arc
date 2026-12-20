package me.g255.arc.client.event.render;

import me.g255.arc.client.api.UnidentifiedInterface2;
import me.g255.arc.client.event.Event;

@UnidentifiedInterface2
public class GetFovEvent extends Event {
   private double a;
   public static boolean cy;

   public double Ab() {
      return this.a;
   }

   public void Ac(double d) {
      this.a = d;
   }
}
