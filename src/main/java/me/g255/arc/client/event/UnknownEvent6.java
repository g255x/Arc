package me.g255.arc.client.event;

import java.awt.Color;

public class UnknownEvent6 extends Event {
   private int event13;

   public int computeEvent27() {
      return this.event13;
   }

   public void computeEvent28(Color color) {
      this.event13 = color.getRGB();
   }

   public void computeColor2(int color18) {
      this.event13 = color18;
   }
}
