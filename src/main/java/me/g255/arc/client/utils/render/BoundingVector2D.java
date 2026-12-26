package me.g255.arc.client.utils.render;

public class BoundingVector2D {
   public double nextDistance;
   public double targetDistance;
   public double prevDistance;
   public double currentDistance;
   public double lastDistance;
   public static boolean isFlag76;

   public BoundingVector2D(double distance185, double distance186) {
      this.lastDistance = Math.sqrt(distance185 * distance185 + distance186 * distance186);
   }
}
