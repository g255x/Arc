package me.g255.arc.client.event;

import java.awt.Color;
import me.g255.arc.client.api.UnidentifiedInterface2;

@UnidentifiedInterface2
public class UpdateEvent2 extends Event {
   private Color color;

   public Color getColor() {
      return this.color;
   }

   public void setColor(Color color2) {
      this.color = color2;
   }
}
