package me.g255.arc.client.model.combat;

import java.util.Comparator;
import java.util.function.ToDoubleFunction;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import me.g255.arc.client.Mc;
import me.g255.arc.client.utils.player.RotationUtils;
import me.g255.arc.client.utils.render.WorldUtils;

public enum TargetPriority implements Comparator {
   LowestDistance(Comparator.comparingDouble(new ToDoubleFunction() {
      @Override
      public double applyAsDouble(Object yaw13) {
         return WorldUtils.computePosition12((Entity)yaw13);
      }
   })),
   HighestDistance(new Comparator() {
      @Override
      public int compare(Object distance12, Object distance13) {
         return TargetPriority.createDistance4((Entity)distance12, (Entity)distance13);
      }
   }),
   LowestHealth(new Comparator() {
      @Override
      public int compare(Object distance14, Object distance15) {
         return TargetPriority.computeDamage3((Entity)distance14, (Entity)distance15);
      }
   }),
   HighestHealth(new Comparator() {
      @Override
      public int compare(Object otherDamage, Object nextDamage) {
         return TargetPriority.createDistance3((Entity)otherDamage, (Entity)nextDamage);
      }
   }),
   ClosestAngle(new Comparator() {
      @Override
      public int compare(Object prevDamage, Object currentDamage) {
         return TargetPriority.computeDamage4((Entity)prevDamage, (Entity)currentDamage);
      }
   });

   private final Comparator nextTarget;
   private static final TargetPriority[] targetTarget = createDistance2();

   TargetPriority(Comparator target9) {
      this.nextTarget = target9;
   }

   static int computeDamage3(Entity lastDamage, Entity firstDamage) {
      boolean otherIsDamage = lastDamage instanceof LivingEntity;
      boolean nextIsDamage = firstDamage instanceof LivingEntity;
      if (!otherIsDamage && !nextIsDamage) {
         return 0;
      } else if (otherIsDamage && !nextIsDamage) {
         return 1;
      } else {
         return !otherIsDamage ? -1 : Float.compare(((LivingEntity)lastDamage).getHealth(), ((LivingEntity)firstDamage).getHealth());
      }
   }

   static int computeDamage4(Entity yaw14, Entity yaw15) {
      boolean targetIsDamage = yaw14 instanceof LivingEntity;
      boolean prevIsDamage = yaw15 instanceof LivingEntity;
      if (!targetIsDamage && !prevIsDamage) {
         return 0;
      }

      if (targetIsDamage && !prevIsDamage) {
         return 1;
      }

      if (!targetIsDamage) {
         return -1;
      }

      double yaw16 = MathHelper.angleBetween(RotationUtils.createVector25(yaw14.getEyePos()), Mc.client.player.getYaw());
      double yaw17 = MathHelper.angleBetween(RotationUtils.createVector25(yaw15.getEyePos()), Mc.client.player.getYaw());
      double yaw18 = Math.abs(RotationUtils.createVector26(yaw14.getEyePos()) - Mc.client.player.getPitch());
      double yaw19 = Math.abs(RotationUtils.createVector26(yaw15.getEyePos()) - Mc.client.player.getPitch());
      return Double.compare(yaw16 * yaw16 + yaw18 * yaw18, yaw17 * yaw17 + yaw19 * yaw19);
   }

   public int createYaw3(Entity yaw20, Entity yaw21) {
      return this.nextTarget.compare(yaw20, yaw21);
   }

   @Override
   public int compare(Object yaw22, Object yaw23) {
      return this.createYaw3((Entity)yaw22, (Entity)yaw23);
   }

   private static TargetPriority[] createDistance2() {
      return new TargetPriority[]{LowestDistance, HighestDistance, LowestHealth, HighestHealth, ClosestAngle};
   }

   static int createDistance3(Entity distance16, Entity distance17) {
      return computeDamage3(distance17, distance16);
   }

   static int createDistance4(Entity distance18, Entity distance19) {
      return Double.compare(WorldUtils.computePosition12(distance19), WorldUtils.computePosition12(distance18));
   }
}
