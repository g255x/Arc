package me.g255.arc.client.utils.movement;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import me.g255.arc.client.utils.MutableVec3d;
import me.g255.arc.client.utils.world.BlockPosHelper;

public class FastMathUtils {
   private static final float movement31 = 0.017453292F;
   private static final float[] movement32 = new float[65536];
   private static final long movement30 = 0L;

   static {
      for (int index265 = 0; index265 < 65536; index265++) {
         movement32[index265] = (float)StrictMath.sin((double)index265 * Math.PI * 2.0 / 65536.0);
      }
   }

   @NotNull
   public static MutableVec3d createPosition19(long position414, @NotNull MutableVec3d unidentifiedHelper12, @NotNull MutableVec3d unidentifiedHelper122, @NotNull MutableVec3d unidentifiedHelper123) {
      BlockPosHelper blockPosHelper = new BlockPosHelper(unidentifiedHelper122, unidentifiedHelper123).computePosition27();
      return createPosition20(unidentifiedHelper12, 61055371958401L, blockPosHelper);
   }

   @Contract("_, _ -> new")
   @NotNull
   public static MutableVec3d createPosition20(@NotNull MutableVec3d unidentifiedHelper12, long position415, @NotNull BlockPosHelper blockPosHelper) {
      return getPosition10(unidentifiedHelper12.getAmount10(), unidentifiedHelper12.getAmount11(), 69849346800158L, unidentifiedHelper12.getAmount12(), blockPosHelper);
   }

   @NotNull
   public static MutableVec3d getPosition10(double position416, double position417, long position418, double position419, @NotNull BlockPosHelper blockPosHelper) {
      double position420 = getAmount25(position416, blockPosHelper.currentPosition, blockPosHelper.tempPosition);
      double position421 = blockPosHelper.newPosition;
      double position422 = blockPosHelper.lastPosition;
      double position423 = getAmount25(position417, position422, position421);
      position421 = blockPosHelper.oldPosition;
      position422 = blockPosHelper.firstPosition;
      return createPosition(position420, position423, getAmount25(position419, position422, position421));
   }

   public static float getPosition11(float position424) {
      return position424 * (float) (Math.PI / 180.0);
   }

   public static double getPosition12(double position425) {
      return position425 * position425;
   }

   public static float getAmount23(float amount143) {
      return movement32[(int)(amount143 * 10430.378F) & 65535];
   }

   public static float getAmount24(float amount144) {
      return movement32[(int)(amount144 * 10430.378F + 16384.0F) & 65535];
   }

   public static double getAmount25(double amount145, double amount146, double amount147) {
      return amount145 < amount146 ? amount146 : Math.min(amount145, amount147);
   }

   public static int createValue39(int value158, int value159, int value160) {
      return value158 < value159 ? value159 : Math.min(value158, value160);
   }

   public static float createAmount2(float amount148, float amount149, float amount150) {
      return amount148 < amount149 ? amount149 : Math.min(amount148, amount150);
   }

   private static MutableVec3d createPosition(double amount151, double amount152, double amount153) {
      return new MutableVec3d(amount151, amount152, amount153);
   }
}
