package me.g255.arc.client.event.render;

import me.g255.arc.client.api.UnidentifiedInterface2;
import me.g255.arc.client.event.Event;

@UnidentifiedInterface2
public class BeginRenderTickEvent extends Event {
   private float a;
   public static boolean ew;

   public float qS() {
      return this.a;
   }

   public void qT(float f) {
      this.a = f;
   }
}
