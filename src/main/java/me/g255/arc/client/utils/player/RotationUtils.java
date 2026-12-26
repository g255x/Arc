package me.g255.arc.client.utils.player;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.Mc;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.player.DisableLimitMode;
import me.g255.arc.client.module.HitResultWorldHelper;
import me.g255.arc.client.utils.world.PlacementUtils;

public class RotationUtils {
   public static void getModule9(float module367, float module368) {
      Managers.movementTracker.setEntity3(module367, module368);
   }

   public static void getModule10(Vec3d vec) {
      float[] module369 = createVector24(vec);
      getModule9(module369[0], module369[1]);
   }

   public static void getYaw2(BlockPos pos, Direction direction) {
      getModule10(PlacementUtils.computePosition4(pos, direction));
   }

   public static void getMovement6() {
      if (HitResultWorldHelper.getInstance().getSetting14() == DisableLimitMode.Force) {
         Managers.movementTracker.setPlayer();
      }
   }

   public static float[] createMovement27(Vec3d vec, Vec3d movement114) {
      double movement115 = movement114.x - vec.x;
      double movement116 = movement114.y - vec.y;
      double movement117 = movement114.z - vec.z;
      double movement118 = Math.sqrt(movement115 * movement115 + movement117 * movement117);
      float movement119 = (float)Math.toDegrees(Math.atan2(movement117, movement115)) - 90.0F;
      float movement120 = (float)(-Math.toDegrees(Math.atan2(movement116, movement118)));
      float vector206 = MathHelper.wrapDegrees(movement119 - Mc.client.player.getYaw()) + Mc.client.player.getYaw();
      return new float[]{vector206, MathHelper.wrapDegrees(movement120)};
   }

   public static float[] createVector24(Vec3d vec) {
      return createMovement27(Mc.client.player.getEyePos(), vec);
   }

   public static float createVector25(Vec3d vec) {
      Vec3d vector207 = Mc.client.player.getEyePos();
      double vector208 = vec.x - vector207.x;
      return MathHelper.wrapDegrees((float)Math.toDegrees(Math.atan2(vec.z - vector207.z, vector208)) - 90.0F);
   }

   public static float createVector26(Vec3d vec) {
      Vec3d vector209 = Mc.client.player.getEyePos();
      double vector210 = vec.x - vector209.x;
      double vector211 = vec.y - vector209.y;
      double vector212 = vec.z - vector209.z;
      double vector213 = Math.sqrt(vector210 * vector210 + vector212 * vector212);
      return MathHelper.wrapDegrees((float)(-Math.toDegrees(Math.atan2(vector211, vector213))));
   }

   public static float[] createVector27(float[] vector214, float[] vector215, float vector216) {
      float vector217 = (1.0F - MathHelper.clamp(vector216 / 100.0F, 0.1F, 0.9F)) * 10.0F;
      float[] vector218 = new float[2];
      vector218[0] = vector215[0] + (float)(-createVector28(vector215[0], vector214[0]) / vector217);
      vector218[1] = vector215[1] + -(vector215[1] - vector214[1]) / vector217;
      vector218[1] = MathHelper.clamp(vector218[1], -90.0F, 90.0F);
      return vector218;
   }

   public static double createVector28(float vector219, float vector220) {
      return ((vector219 - vector220) % 360.0 + 540.0) % 360.0 - 180.0;
   }

   public static double createVector29(float vector221, float vector222) {
      return ((vector221 - vector222) % 180.0 + 270.0) % 180.0 - 90.0;
   }

   public static Vec3d createVector30(float vector223, float vector224) {
      float vector225 = vector223 * (float) (Math.PI / 180.0);
      float vector226 = -vector224 * (float) (Math.PI / 180.0);
      float vector227 = MathHelper.cos(vector226);
      float vector228 = MathHelper.sin(vector226);
      float vector229 = MathHelper.cos(vector225);
      float vector230 = MathHelper.sin(vector225);
      return new Vec3d(vector228 * vector229, -vector230, vector227 * vector229);
   }
}
