package me.g255.arc.client.event.world;

import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.event.Event;

public class UpdatePositionEvent extends Event {
   private final float event86;
   private double event87;
   private double event88;
   private double event89;

   public UpdatePositionEvent(double event301, double event302, double event303, float event304) {
      this.event87 = event301;
      this.event88 = event302;
      this.event89 = event303;
      this.event86 = event304;
   }

   public double getEvent8() {
      return this.event87;
   }

   public void getValue6(double amount7) {
      this.event87 = amount7;
   }

   public double getAmount3() {
      return this.event88;
   }

   public void getValue4(double amount8) {
      this.event88 = amount8;
   }

   public double getAmount2() {
      return this.event89;
   }

   public void createVector10(double vector11) {
      this.event89 = vector11;
   }

   public float createVector11() {
      return this.event86;
   }

   public Vec3d createVector12() {
      return new Vec3d(this.event87, this.event88, this.event89);
   }

   public void createVector13(Vec3d vec) {
      this.event87 = vec.getX();
      this.event88 = vec.getY();
      this.event89 = vec.getZ();
   }
}
