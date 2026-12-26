package me.g255.arc.client.event.movement;

import net.minecraft.entity.MovementType;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class MoveEvent extends Event {
   private final MovementType movementType;
   private double event22;
   private double event23;
   private double event24;

   public MoveEvent(MovementType movementType2, Vec3d vec) {
      this.movementType = movementType2;
      this.event22 = vec.getX();
      this.event23 = vec.getY();
      this.event24 = vec.getZ();
   }

   public MovementType getMovementType() {
      return this.movementType;
   }

   public Vec3d createMovement31() {
      return new Vec3d(this.event22, this.event23, this.event24);
   }

   public double createMovement32() {
      return this.event22;
   }

   public void createVector42(double vector5) {
      this.event22 = vector5;
   }

   public double getAmount48() {
      return this.event23;
   }

   public void getValue98(double currentAmount) {
      this.event23 = currentAmount;
   }

   public double getAmount49() {
      return this.event24;
   }

   public void getValue99(double lastAmount) {
      this.event24 = lastAmount;
   }
}
