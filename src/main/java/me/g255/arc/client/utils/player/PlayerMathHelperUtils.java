package me.g255.arc.client.utils.player;

import net.minecraft.util.math.MathHelper;
import me.g255.arc.client.Mc;
import me.g255.arc.client.utils.world.EntityBoxUtils;

public class PlayerMathHelperUtils {
   private static float otherEntity;
   private static float nextEntity;
   private static float targetEntity;
   private static float prevEntity;
   private static float currentEntity;
   private static float lastEntity;
   public static int firstEntity;

   public static void getPlayer6(float player34, float player35) {
      firstEntity = Mc.client.player.age;
      prevEntity = targetEntity;
      nextEntity = otherEntity;
      lastEntity = currentEntity;
      currentEntity = computePlayer9(player34, lastEntity);
      targetEntity = player34;
      otherEntity = player35;
   }

   private static float computePlayer9(float player36, float player37) {
      float player38 = player37;
      double player39 = Mc.client.player.getX() - Mc.client.player.prevX;
      double otherProgress = Mc.client.player.getZ() - Mc.client.player.prevZ;
      if (player39 * player39 + otherProgress * otherProgress > 0.0025000002F) {
         float nextProgress = (float)MathHelper.atan2(otherProgress, player39) * (180.0F / (float)Math.PI) - 90.0F;
         float targetProgress = MathHelper.abs(MathHelper.wrapDegrees(player36) - nextProgress);
         if (95.0F < targetProgress && targetProgress < 265.0F) {
            player38 = nextProgress - 180.0F;
         } else {
            player38 = nextProgress;
         }
      }

      if (Mc.client.player.handSwingProgress > 0.0F) {
         player38 = player36;
      }

      player38 = player37 + MathHelper.wrapDegrees(player38 - player37) * 0.3F;
      float prevProgress = MathHelper.wrapDegrees(player36 - player38);
      if (prevProgress < -75.0F) {
         prevProgress = -75.0F;
      } else if (prevProgress >= 75.0F) {
         prevProgress = 75.0F;
      }

      player38 = player36 - prevProgress;
      if (prevProgress * prevProgress > 2500.0F) {
         player38 += prevProgress * 0.2F;
      }

      return player38;
   }

   public static float getEntity5(float entity135) {
      return EntityBoxUtils.createVector2(lastEntity, currentEntity, entity135);
   }

   public static float getEntity6(float entity136) {
      return EntityBoxUtils.createVector2(prevEntity, targetEntity, entity136);
   }

   public static float getEntity7(float entity137) {
      return EntityBoxUtils.createVector2(nextEntity, otherEntity, entity137);
   }

   public static float getEntity8() {
      return otherEntity;
   }

   public static float getEntity9() {
      return targetEntity;
   }

   public static float getAmount43() {
      return currentEntity;
   }

   public static float getAmount44() {
      return nextEntity;
   }

   public static float getAmount45() {
      return prevEntity;
   }

   public static float getAmount46() {
      return lastEntity;
   }
}
