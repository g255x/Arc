package me.g255.arc.client.utils.render;

import java.awt.Color;
import me.g255.arc.client.model.render.Easing;

public class ColorHelper2 {
   private Color color;
   private Color color7;
   private final AnimationTimer unidentifiedHelper2 = new AnimationTimer();

   public Color createColor32(Color color690, long color691, Easing easing) {
      if (this.color == null) {
         this.color = color690;
         this.color7 = color690;
      } else {
         Color color692 = this.color7;
         if (!color690.equals(color692)) {
            this.color = this.createColor33(easing);
            this.color7 = color690;
            this.unidentifiedHelper2.getTimestamp18();
         }
      }

      this.unidentifiedHelper2.getTimestamp20(color691);
      return this.createColor33(easing);
   }

   private Color createColor33(Easing easing) {
      double color693 = this.unidentifiedHelper2.getAmount38(easing);
      int color694 = this.createColor34(this.color.getRed(), this.color7.getRed(), color693);
      int color695 = this.createColor34(this.color.getGreen(), this.color7.getGreen(), color693);
      int color696 = this.createColor34(this.color.getBlue(), this.color7.getBlue(), color693);
      int color697 = this.createColor34(this.color.getAlpha(), this.color7.getAlpha(), color693);
      return new Color(color694, color695, color696, color697);
   }

   private int createColor34(int color698, int color699, double color700) {
      return (int)(color698 + (color699 - color698) * color700);
   }
}
