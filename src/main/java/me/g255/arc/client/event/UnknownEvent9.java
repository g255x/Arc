package me.g255.arc.client.event;

import java.awt.Color;
import net.minecraft.util.math.Vec3d;

public class UnknownEvent9 extends Event {
   private Color color;
   public static boolean x;

   public Color getColor() {
      return this.color;
   }

   public void setColor(Color event274) {
      this.color = event274;
   }

   public Vec3d createColor30() {
      return new Vec3d(this.color.getRed() / 255.0, this.color.getGreen() / 255.0, this.color.getBlue() / 255.0);
   }

   public int createColor31() {
      return this.color.getRGB();
   }
}
