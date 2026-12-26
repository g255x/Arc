package me.g255.arc.client.event;

import java.awt.Color;
import me.g255.arc.client.api.CancellableEvent;

@CancellableEvent
public class InitEvent2 extends Event {
   private Color color;
   public static boolean isEvent39;

   public Color getColor() {
      return this.color;
   }

   public void setColor(Color event164) {
      this.color = event164;
   }
}
