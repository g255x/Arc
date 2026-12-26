package me.g255.arc.client.world;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.Flutterer;
import net.minecraft.entity.LimbAnimator;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.attribute.AttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.fluid.FluidState;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Arm;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class Vec3dLivingLivingEntity extends LivingEntity {
   public boolean nextIsYaw = false;
   LivingEntity living;
   public static boolean targetIsYaw;

   public Vec3dLivingLivingEntity(LivingEntity living2) {
      super(EntityType.PLAYER, MinecraftClient.getInstance().world);
      this.copyPositionAndRotation((Entity)living2);
      float yaw189 = this.getYaw();
      this.prevYaw = yaw189;
      float yaw190 = this.getPitch();
      this.prevPitch = yaw190;
      float yaw191 = living2.headYaw;
      this.headYaw = yaw191;
      float yaw192 = this.headYaw;
      this.prevHeadYaw = yaw192;
      float yaw193 = living2.bodyYaw;
      this.bodyYaw = yaw193;
      float speed41 = this.bodyYaw;
      this.prevBodyYaw = speed41;
      boolean isSpeed9 = living2.isTouchingWater();
      this.touchingWater = isSpeed9;
      LimbAnimator speed42 = this.limbAnimator;
      float speed43 = living2.limbAnimator.getPos();
      speed42.pos = speed43;
      speed42 = this.limbAnimator;
      float speed44 = living2.limbAnimator.getSpeed();
      speed42.setSpeed(speed44);
      float speed45 = living2.getMovementSpeed();
      this.setMovementSpeed(speed45);
      boolean isSpeed10 = living2.isOnGround();
      this.setOnGround(isSpeed10);
      AttributeContainer attributeContainer = this.getAttributes();
      AttributeContainer attributeContainer2 = living2.getAttributes();
      attributeContainer.setFrom(attributeContainer2);
      boolean isSpeed11 = living2.isSneaking();
      this.setSneaking(isSpeed11);
      boolean isSpeed12 = living2.isSwimming();
      this.setSwimming(isSpeed12);
      boolean isSpeed13 = living2.isSprinting();
      this.setSprinting(isSpeed13);
      EntityPose entityPose = living2.getPose();
      this.setPose(entityPose);
      float speed46 = living2.getHealth();
      this.setHealth(speed46);
      float speed47 = living2.getAbsorptionAmount();
      this.setAbsorptionAmount(speed47);
      this.setId(1603476961);
      this.age = 100;
      this.living = living2;
   }

   public void setSpeed2() {
      float speed48 = this.horizontalSpeed;
      this.prevHorizontalSpeed = speed48;
      float speed49 = this.getPitch();
      this.prevPitch = speed49;
      float speed50 = this.getYaw();
      this.prevYaw = speed50;
      this.updateWaterState();
      this.updateSwimming();
      this.bodyTrackingIncrements = 0;
      if (this.headTrackingIncrements > 0) {
         double velocity128 = this.serverHeadYaw;
         int velocity129 = this.headTrackingIncrements;
         this.lerpHeadYaw(velocity129, velocity128);
         int velocity130 = this.headTrackingIncrements - 1;
         this.headTrackingIncrements = velocity130;
      }

      Vec3d vec = this.getVelocity();
      double velocity131 = vec.x;
      double velocity132 = vec.y;
      double velocity133 = vec.z;
      if (Math.abs(vec.x) < 0.003) {
         velocity131 = 0.0;
      }

      if (Math.abs(vec.y) < 0.003) {
         velocity132 = 0.0;
      }

      if (Math.abs(vec.z) < 0.003) {
         velocity133 = 0.0;
      }

      this.setVelocity(velocity131, velocity132, velocity133);
      float yaw194 = this.sidewaysSpeed * 0.98F;
      this.sidewaysSpeed = yaw194;
      float yaw195 = this.forwardSpeed * 0.98F;
      this.forwardSpeed = yaw195;
      Vec3d yaw196 = new Vec3d(this.sidewaysSpeed, this.upwardSpeed, this.forwardSpeed);
      this.setYaw2(yaw196);
   }

   public void setYaw2(Vec3d vec) {
      label134:
      if (this.living.isSwimming()) {
         double yaw197 = this.living.getRotationVector().y;
         double yaw198;
         if (yaw197 < -0.2) {
            yaw198 = 0.085;
         } else {
            yaw198 = 0.06;
         }

         double yaw199 = yaw198;
         if (!(yaw197 <= 0.0) && !this.jumping) {
            World yaw200 = this.getWorld();
            BlockPos velocity134 = BlockPos.ofFloored(this.getX(), this.getY() + 1.0 - 0.1, this.getZ());
            if (yaw200.getBlockState(velocity134).getFluidState().isEmpty()) {
               break label134;
            }
         }

         Vec3d velocity135 = this.getVelocity();
         double velocity136 = (yaw197 - velocity135.y) * yaw199;
         Vec3d velocity137 = velocity135.add(0.0, velocity136, 0.0);
         this.setVelocity(velocity137);
      }

      double velocity138 = this.living.getFinalGravity();
      boolean isVelocity14;
      if (this.getVelocity().y <= 0.0) {
         isVelocity14 = true;
         RegistryEntry registryEntry = StatusEffects.SLOW_FALLING;
         if (this.living.hasStatusEffect(registryEntry)) {
            velocity138 = Math.min(velocity138, 0.01);
         }
      } else {
         isVelocity14 = false;
      }

      BlockPos velocity139 = this.getBlockPos();
      FluidState fluidState = this.getWorld().getFluidState(velocity139);
      if (this.living.isTouchingWater() && this.shouldSwimInFluids() && !this.living.canWalkOnFluid(fluidState)) {
         double speed51 = this.getY();
         float speed52;
         if (this.living.isSprinting()) {
            speed52 = 0.9F;
         } else {
            speed52 = this.getBaseMovementSpeedMultiplier();
         }

         float speed53 = speed52;
         float speed54 = 0.02F;
         RegistryEntry registryEntry2 = EntityAttributes.GENERIC_WATER_MOVEMENT_EFFICIENCY;
         float speed55 = (float)this.living.getAttributeValue(registryEntry2);
         if (!this.isOnGround()) {
            speed55 *= 0.5F;
         }

         if (speed55 > 0.0F) {
            speed53 += (0.54600006F - speed53) * speed55;
            speed54 = 0.02F + (this.living.getMovementSpeed() - 0.02F) * speed55;
         }

         RegistryEntry registryEntry3 = StatusEffects.DOLPHINS_GRACE;
         if (this.living.hasStatusEffect(registryEntry3)) {
            speed53 = 0.96F;
         }

         float velocity140 = speed54;
         this.updateVelocity(velocity140, vec);
         MovementType movementType = MovementType.SELF;
         Vec3d velocity141 = this.getVelocity();
         MovementType movementType2 = movementType;
         this.move(movementType2, velocity141);
         Vec3d velocity142 = this.getVelocity();
         if (this.horizontalCollision && this.isClimbing()) {
            velocity142 = new Vec3d(velocity142.x, 0.2, velocity142.z);
         }

         Vec3d velocity143 = velocity142;
         double velocity144;
         double velocity145 = velocity144 = speed53;
         Vec3d velocity146 = velocity143.multiply(velocity145, 0.8F, velocity144);
         this.setVelocity(velocity146);
         Vec3d velocity147 = this.getVelocity();
         boolean isVelocity15 = isVelocity14;
         Vec3d velocity148 = this.applyFluidMovingSpeed(velocity138, isVelocity15, velocity147);
         this.setVelocity(velocity148);
         if (this.horizontalCollision) {
            double velocity149 = velocity148.x;
            double velocity150 = velocity148.y + 0.6F - this.getY() + speed51;
            double velocity151 = velocity148.z;
            double velocity152 = velocity150;
            double velocity153 = velocity149;
            if (this.doesNotCollide(velocity153, velocity152, velocity151)) {
               double velocity154 = velocity148.z;
               double velocity155 = velocity148.x;
               this.setVelocity(velocity155, 0.3F, velocity154);
            }
         }
      } else if (this.living.isInLava() && this.shouldSwimInFluids() && !this.living.canWalkOnFluid(fluidState)) {
         double velocity156 = this.getY();
         this.updateVelocity(0.02F, vec);
         MovementType movementType3 = MovementType.SELF;
         Vec3d velocity157 = this.getVelocity();
         MovementType movementType4 = movementType3;
         this.move(movementType4, velocity157);
         TagKey tagKey = FluidTags.LAVA;
         if (this.living.getFluidHeight(tagKey) <= this.living.getSwimHeight()) {
            Vec3d velocity158 = this.getVelocity().multiply(0.5, 0.8F, 0.5);
            this.setVelocity(velocity158);
            Vec3d velocity159 = this.getVelocity();
            boolean isVelocity16 = isVelocity14;
            Vec3d velocity160 = this.applyFluidMovingSpeed(velocity138, isVelocity16, velocity159);
            this.setVelocity(velocity160);
         } else {
            Vec3d velocity161 = this.getVelocity().multiply(0.5);
            this.setVelocity(velocity161);
         }

         if (velocity138 != 0.0) {
            Vec3d velocity162 = this.getVelocity();
            double velocity163 = -velocity138 / 4.0;
            Vec3d velocity164 = velocity162.add(0.0, velocity163, 0.0);
            this.setVelocity(velocity164);
         }

         Vec3d velocity165 = this.getVelocity();
         if (this.horizontalCollision) {
            double velocity166 = velocity165.x;
            double velocity167 = velocity165.y + 0.6F - this.getY() + velocity156;
            double yaw201 = velocity165.z;
            double yaw202 = velocity167;
            double yaw203 = velocity166;
            if (this.doesNotCollide(yaw203, yaw202, yaw201)) {
               double yaw204 = velocity165.z;
               double yaw205 = velocity165.x;
               this.setVelocity(yaw205, 0.3F, yaw204);
            }
         }
      } else if (this.living.isFallFlying()) {
         Vec3d yaw206 = this.getVelocity();
         Vec3d yaw207 = this.living.getRotationVector();
         float yaw208 = this.getPitch() * (float) (Math.PI / 180.0);
         double yaw209 = Math.sqrt(yaw207.x * yaw207.x + yaw207.z * yaw207.z);
         double yaw210 = yaw206.horizontalLength();
         double yaw211 = yaw207.length();
         double yaw212 = Math.cos(yaw208);
         yaw212 = yaw212 * yaw212 * Math.min(1.0, yaw211 / 0.4);
         Vec3d yaw213 = this.getVelocity();
         double yaw214 = velocity138 * (-1.0 + yaw212 * 0.75);
         yaw206 = yaw213.add(0.0, yaw214, 0.0);
         if (yaw206.y < 0.0 && yaw209 > 0.0) {
            double velocity168 = yaw206.y * -0.1 * yaw212;
            yaw213 = yaw206;
            double velocity169 = yaw207.x * velocity168 / yaw209;
            double velocity170 = yaw207.z * velocity168 / yaw209;
            double velocity171 = velocity169;
            yaw206 = yaw213.add(velocity171, velocity168, velocity170);
         }

         if (yaw208 < 0.0F && yaw209 > 0.0) {
            double amount177 = yaw210 * -MathHelper.sin(yaw208) * 0.04;
            yaw213 = yaw206;
            double amount178 = -yaw207.x * amount177 / yaw209;
            double amount179 = amount177 * 3.2;
            double amount180 = -yaw207.z * amount177 / yaw209;
            double amount181 = amount179;
            double amount182 = amount178;
            yaw206 = yaw213.add(amount182, amount181, amount180);
         }

         if (yaw209 > 0.0) {
            yaw213 = yaw206;
            double velocity172 = (yaw207.x / yaw209 * yaw210 - yaw206.x) * 0.1;
            double velocity173 = (yaw207.z / yaw209 * yaw210 - yaw206.z) * 0.1;
            double velocity174 = velocity172;
            yaw206 = yaw213.add(velocity174, 0.0, velocity173);
         }

         Vec3d velocity175 = yaw206.multiply(0.99F, 0.98F, 0.99F);
         this.setVelocity(velocity175);
         MovementType movementType5 = MovementType.SELF;
         Vec3d velocity176 = this.getVelocity();
         MovementType movementType6 = movementType5;
         this.move(movementType6, velocity176);
      } else {
         BlockPos velocity177 = this.getVelocityAffectingPos();
         float velocity178 = this.getWorld().getBlockState(velocity177).getBlock().getSlipperiness();
         float velocity179;
         if (this.isOnGround() && !this.nextIsYaw) {
            velocity179 = velocity178 * 0.91F;
         } else {
            velocity179 = 0.91F;
         }

         float velocity180 = velocity179;
         Vec3d velocity181 = this.applyMovementInput(vec, velocity178);
         double velocity182 = velocity181.y;
         RegistryEntry registryEntry4 = StatusEffects.LEVITATION;
         if (this.living.hasStatusEffect(registryEntry4)) {
            RegistryEntry registryEntry5 = StatusEffects.LEVITATION;
            velocity182 += (0.05 * (this.living.getStatusEffect(registryEntry5).getAmplifier() + 1) - velocity181.y) * 0.2;
         } else if (!this.getWorld().isChunkLoaded(velocity177)) {
            if (this.getY() > this.getWorld().getBottomY()) {
               velocity182 = -0.1;
            } else {
               velocity182 = 0.0;
            }
         } else {
            velocity182 -= velocity138;
         }

         if (this.living.hasNoDrag()) {
            double velocity183 = velocity181.z;
            double velocity184 = velocity181.x;
            this.setVelocity(velocity184, velocity182, velocity183);
         } else {
            double velocity185 = velocity181.x * velocity180;
            boolean isVelocity17 = this instanceof Flutterer;
            double velocity186 = velocity185;
            double velocity187;
            if (isVelocity17) {
               velocity186 = velocity182 * velocity180;
               velocity187 = velocity186;
            } else {
               velocity186 = velocity182 * 0.98F;
               velocity187 = velocity186;
            }

            double velocity188 = velocity181.z * velocity180;
            this.setVelocity(velocity187, velocity186, velocity188);
         }
      }
   }

   protected float getVelocityMultiplier() {
      BlockPos velocity189 = this.getBlockPos();
      BlockState state = this.getWorld().getBlockState(velocity189);
      float velocity190 = state.getBlock().getVelocityMultiplier();
      BlockState velocity191 = state;
      Block block2 = Blocks.WATER;
      if (!velocity191.isOf(block2)) {
         velocity191 = state;
         Block block3 = Blocks.BUBBLE_COLUMN;
         if (!velocity191.isOf(block3)) {
            float velocity192;
            if (velocity190 == 1.0) {
               BlockPos velocity193 = this.getVelocityAffectingPos();
               velocity192 = this.getWorld().getBlockState(velocity193).getBlock().getVelocityMultiplier();
            } else {
               velocity192 = velocity190;
            }

            return velocity192;
         }
      }

      return velocity190;
   }

   public boolean isDead() {
      return false;
   }

   public Iterable getArmorItems() {
      return null;
   }

   public ItemStack getEquippedStack(EquipmentSlot slot659) {
      return null;
   }

   public void equipStack(EquipmentSlot slot660, ItemStack stack) {
   }

   public Arm getMainArm() {
      return null;
   }

   public void computeSlot15(Vec2f vec2f) {
      float slot661 = vec2f.x;
      this.forwardSpeed = slot661;
      float slot662 = vec2f.y;
      this.sidewaysSpeed = slot662;
   }
}
