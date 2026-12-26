package me.g255.arc.client.utils;

import org.jetbrains.annotations.NotNull;
import me.g255.arc.client.utils.movement.FastMathUtils;

public class MutableVec3d {
   public double movement18;
   public double movement20;
   public double movement21;
   public static boolean targetIsMovement;
   private static final long movement19 = 0L;

   public MutableVec3d(double movement132, double movement133, double movement134) {
      this.movement18 = movement132;
      this.movement20 = movement133;
      this.movement21 = movement134;
   }

   public final double getAmount10() {
      return this.movement18;
   }

   public final double getAmount11() {
      return this.movement20;
   }

   public final double getAmount12() {
      return this.movement21;
   }

   public MutableVec3d getValue32(double amount162) {
      this.movement18 = amount162;
      return this;
   }

   public MutableVec3d getValue33() {
      this.movement20 = 0.0;
      return this;
   }

   public MutableVec3d getValue34(double amount163) {
      this.movement21 = amount163;
      return this;
   }

   @NotNull
   public MutableVec3d getValue35(@NotNull MutableVec3d unidentifiedHelper12, long timestamp76) {
      long timestamp77 = movement19 ^ timestamp76 ^ 125759440582978L;
      int value202 = (int)((movement19 ^ timestamp76 ^ 125759440582978L) >>> 48);
      int value203 = (int)((movement19 ^ timestamp76 ^ 125759440582978L) << 16 >>> 32);
      int value204 = (int)(timestamp77 << 48 >>> 48);
      return this.getValue36(unidentifiedHelper12.movement18, unidentifiedHelper12.movement20, (char)value202, value203, unidentifiedHelper12.movement21, (short)value204);
   }

   @NotNull
   public MutableVec3d getValue36(double amount164, double amount165, char character8, int value205, double amount166, short shortValue) {
      this.movement18 += amount164;
      this.movement20 += amount165;
      this.movement21 += amount166;
      return this;
   }

   @NotNull
   public MutableVec3d getValue37(@NotNull MutableVec3d unidentifiedHelper12, long timestamp78) {
      long timestamp79 = movement19 ^ timestamp78 ^ 23123024306646L;
      return this.getValue38(unidentifiedHelper12.movement18, unidentifiedHelper12.movement20, unidentifiedHelper12.movement21, timestamp79);
   }

   @NotNull
   public MutableVec3d getValue38(double amount167, double amount168, double amount169, long timestamp80) {
      this.movement18 -= amount167;
      this.movement20 -= amount168;
      this.movement21 -= amount169;
      return this;
   }

   @NotNull
   public MutableVec3d getValue39(long timestamp81) {
      return createPosition(this.movement18, this.movement20, this.movement21);
   }

   @NotNull
   public MutableVec3d getValue40(long timestamp82, @NotNull MutableVec3d unidentifiedHelper12) {
      long timestamp83 = movement19 ^ timestamp82 ^ 101500461862623L;
      return this.getValue41(timestamp83, unidentifiedHelper12.movement18, unidentifiedHelper12.movement20, unidentifiedHelper12.movement21);
   }

   @NotNull
   public MutableVec3d getValue41(long timestamp84, double distance187, double distance188, double distance189) {
      this.movement18 *= distance187;
      this.movement20 *= distance188;
      this.movement21 *= distance189;
      return this;
   }

   public double getDistance2() {
      return Math.sqrt(FastMathUtils.getPosition12(this.movement18) + FastMathUtils.getPosition12(this.movement20) + FastMathUtils.getPosition12(this.movement21));
   }

   @NotNull
   @Override
   public Object clone() throws CloneNotSupportedException {
      long timestamp85 = movement19 ^ 57613161550149L ^ 117607960721825L;
      return this.getValue39(timestamp85);
   }

   private static MutableVec3d createPosition(double distance190, double distance191, double distance192) {
      return new MutableVec3d(distance190, distance191, distance192);
   }
}
