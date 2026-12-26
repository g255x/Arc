package me.g255.arc.client.event.world;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.event.Event;

public class CameraPositionVecEvent extends Event {
   private final float event81;
   private final Entity entity;
   private Vec3d vec;

   public CameraPositionVecEvent(Vec3d event283, Entity event284, float event285) {
      this.vec = event283;
      this.event81 = event285;
      this.entity = event284;
   }

   public float computeEvent99() {
      return this.event81;
   }

   public Vec3d getVec() {
      return this.vec;
   }

   public void setVec(Vec3d vector9) {
      this.vec = vector9;
   }

   public Entity getEntity() {
      return this.entity;
   }
}
