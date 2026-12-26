package me.g255.arc.client.event;

import java.awt.Color;
import me.g255.arc.client.api.CancellableEvent;

@CancellableEvent
public class UpdateEvent2 extends Event {
   private Color color;

   public Color getColor() {
      return this.color;
   }

   public void setColor(Color event277) {
      this.color = event277;
   }
}
