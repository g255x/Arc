package me.g255.arc.client.world;

import java.util.function.Predicate;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker.Builder;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Vec3d;

public class ProjectileEntityVec3dProjectileEntity extends ProjectileEntity {
   private final ProjectileEntity projectileEntity;
   public static boolean otherIsYaw;

   public ProjectileEntityVec3dProjectileEntity(ProjectileEntity projectileEntity2) {
      super(EntityType.ENDER_PEARL, MinecraftClient.getInstance().world);
      this.copyPositionAndRotation((Entity)projectileEntity2);
      float yaw180 = this.getYaw();
      this.prevYaw = yaw180;
      float yaw181 = this.getPitch();
      this.prevPitch = yaw181;
      boolean isYaw8 = projectileEntity2.isTouchingWater();
      this.touchingWater = isYaw8;
      Vec3d vec = projectileEntity2.getVelocity();
      this.setVelocity(vec);
      boolean isYaw9 = projectileEntity2.isOnGround();
      this.setOnGround(isYaw9);
      boolean isVelocity11 = projectileEntity2.isSneaking();
      this.setSneaking(isVelocity11);
      boolean isVelocity12 = projectileEntity2.isSwimming();
      this.setSwimming(isVelocity12);
      boolean isVelocity13 = projectileEntity2.isSprinting();
      this.setSprinting(isVelocity13);
      EntityPose entityPose = projectileEntity2.getPose();
      this.setPose(entityPose);
      this.setId(1603476961);
      int speed39 = projectileEntity2.age;
      this.age = speed39;
      this.projectileEntity = projectileEntity2;
   }

   protected void initDataTracker(Builder builder) {
   }

   public HitResult createSpeed3() {
      float speed40 = this.horizontalSpeed;
      this.prevHorizontalSpeed = speed40;
      this.updateWaterState();
      final ProjectileEntityVec3dProjectileEntity projectileEntityVec3dProjectileEntity = this;
      Predicate predicate = new Predicate() {
         @Override
         public boolean test(Object velocity124) {
            return ProjectileEntityVec3dProjectileEntity.isPosition44(projectileEntityVec3dProjectileEntity, (Entity)velocity124);
         }
      };
      HitResult hitResult = ProjectileUtil.getCollision((Entity)this, predicate);
      if (hitResult.getType() != Type.MISS) {
         this.discard();
         return hitResult;
      }

      Vec3d vec = this.getVelocity();
      double yaw182 = this.getX() + vec.x;
      double yaw183 = this.getY() + vec.y;
      double yaw184 = this.getZ() + vec.z;
      this.updateRotation();
      float yaw185;
      if (this.isTouchingWater()) {
         yaw185 = 0.8F;
      } else {
         yaw185 = 0.99F;
      }

      Vec3d yaw186 = vec;
      double yaw187 = yaw185;
      Vec3d yaw188 = yaw186.multiply(yaw187);
      this.setVelocity(yaw188);
      this.applyGravity();
      double velocity125 = this.getX();
      this.prevX = velocity125;
      double velocity126 = this.getY();
      this.prevY = velocity126;
      double velocity127 = this.getZ();
      this.prevZ = velocity127;
      this.setPosition(yaw182, yaw183, yaw184);
      return null;
   }

   protected double getGravity() {
      return this.projectileEntity instanceof ArrowEntity ? 0.05 : 0.03;
   }

   static boolean isPosition44(ProjectileEntityVec3dProjectileEntity projectileEntityVec3dProjectileEntity, Entity position754) {
      return projectileEntityVec3dProjectileEntity.canHit(position754);
   }
}
