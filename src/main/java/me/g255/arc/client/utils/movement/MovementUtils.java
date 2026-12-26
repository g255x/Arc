package me.g255.arc.client.utils.movement;

import net.minecraft.client.input.Input;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import me.g255.arc.client.Mc;
import me.g255.arc.client.utils.player.EnchantmentUtils;

public class MovementUtils {
   public static boolean otherIsSlot;

   public static boolean isSlot17() {
      boolean isMovement10;
      if (!Mc.client.options.forwardKey.isPressed()
         && !Mc.client.options.backKey.isPressed()
         && !Mc.client.options.leftKey.isPressed()
         && !Mc.client.options.rightKey.isPressed()) {
         isMovement10 = false;
      } else {
         isMovement10 = true;
      }

      return isMovement10;
   }

   public static boolean isMovement3() {
      boolean isMovement11;
      if (Mc.client.player.input.movementForward == 0.0F && Mc.client.player.input.movementSideways == 0.0F) {
         isMovement11 = false;
      } else {
         isMovement11 = true;
      }

      return isMovement11;
   }

   public static boolean isMovement4() {
      double movement107 = Mc.client.player.getX() - Mc.client.player.lastX;
      double player32 = Mc.client.player.getY() - Mc.client.player.lastBaseY;
      double player33 = Mc.client.player.getZ() - Mc.client.player.lastZ;
      boolean isSlot40;
      if (MathHelper.squaredMagnitude(movement107, player32, player33) > MathHelper.square(2.0E-4)) {
         isSlot40 = true;
      } else {
         isSlot40 = false;
      }

      return isSlot40;
   }

   public static void computeSlot24() {
      EquipmentSlot equipmentSlot = EquipmentSlot.FEET;
      float slot572 = MathHelper.clamp(0.3F + EnchantmentUtils.computeItemStack4(Mc.client.player.getEquippedStack(equipmentSlot), Enchantments.SWIFT_SNEAK) * 0.15F, 0.0F, 1.0F);
      float slot573 = Mc.client.player.input.movementForward * slot572;
      Mc.client.player.input.movementForward = slot573;
      float slot574 = Mc.client.player.input.movementSideways * slot572;
      Mc.client.player.input.movementSideways = slot574;
   }

   public static Vec2f computeSlot25(double slot575, double slot576) {
      double slot577 = slot575;
      double slot578 = slot576;
      float slot579 = -Mc.client.player.getStepHeight();
      if (!Mc.client.player.isOnGround()) {
         slot579 = -1.5F;
      }

      while (slot577 != 0.0) {
         ClientWorld box43 = Mc.client.world;
         ClientPlayerEntity box44 = Mc.client.player;
         Box box45 = Mc.client.player.getBoundingBox();
         double box46 = slot579;
         double box47 = slot577;
         Box box = box45.offset(box47, box46, 0.0);
         ClientPlayerEntity box48 = box44;
         if (!box43.isSpaceEmpty((Entity)box48, box)) {
            break;
         }

         if (slot577 < 0.05 && slot577 >= -0.05) {
            slot577 = 0.0;
         } else if (slot577 > 0.0) {
            slot577 -= 0.05;
         } else {
            slot577 += 0.05;
         }
      }

      while (slot578 != 0.0) {
         ClientWorld world2 = Mc.client.world;
         ClientPlayerEntity box49 = Mc.client.player;
         Box box50 = Mc.client.player.getBoundingBox();
         double box51 = slot579;
         double box52 = slot578;
         double box53 = box51;
         Box box54 = box50.offset(0.0, box53, box52);
         ClientPlayerEntity box55 = box49;
         if (!world2.isSpaceEmpty((Entity)box55, box54)) {
            break;
         }

         if (slot578 < 0.05 && slot578 >= -0.05) {
            slot578 = 0.0;
         } else if (slot578 > 0.0) {
            slot578 -= 0.05;
         } else {
            slot578 += 0.05;
         }
      }

      while (slot577 != 0.0 && slot578 != 0.0) {
         ClientWorld world3 = Mc.client.world;
         ClientPlayerEntity box56 = Mc.client.player;
         Box box57 = Mc.client.player.getBoundingBox();
         double box58 = slot579;
         double box59 = slot578;
         double box60 = box58;
         double box61 = slot577;
         Box box62 = box57.offset(box61, box60, box59);
         ClientPlayerEntity box63 = box56;
         if (!world3.isSpaceEmpty((Entity)box63, box62)) {
            break;
         }

         if (slot577 < 0.05 && slot577 >= -0.05) {
            slot577 = 0.0;
         } else if (slot577 > 0.0) {
            slot577 -= 0.05;
         } else {
            slot577 += 0.05;
         }

         if (slot578 < 0.05 && slot578 >= -0.05) {
            slot578 = 0.0;
         } else if (slot578 > 0.0) {
            slot578 -= 0.05;
         } else {
            slot578 += 0.05;
         }
      }

      return new Vec2f((float)slot577, (float)slot578);
   }

   public static float createMovement13(Input input2, float movement108) {
      if (input2.movementForward < 0.0F) {
         movement108 += 180.0F;
      }

      float movement109 = 1.0F;
      if (input2.movementForward < 0.0F) {
         movement109 = -0.5F;
      } else if (input2.movementForward > 0.0F) {
         movement109 = 0.5F;
      }

      float movement110 = input2.movementSideways;
      if (movement110 > 0.0F) {
         movement108 -= 90.0F * movement109;
      }

      if (movement110 < 0.0F) {
         movement108 += 90.0F * movement109;
      }

      return movement108;
   }
}
