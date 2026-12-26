package me.g255.arc.client.event.world;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.event.Event;

public final class GetCameraPosVecEvent extends Event {
   private final Entity entity;
   private final float event84;
   private Vec3d vec;
   public static boolean isEvent141;

   public GetCameraPosVecEvent(float event289, Entity event290, Vec3d event291) {
      this.entity = event290;
      this.event84 = event289;
      this.vec = event291;
   }

   public Entity getEntity() {
      return this.entity;
   }

   public float computeEvent36() {
      return this.event84;
   }

   public Vec3d getVec() {
      return this.vec;
   }

   public void setVec(Vec3d vector10) {
      this.vec = vector10;
   }
}
