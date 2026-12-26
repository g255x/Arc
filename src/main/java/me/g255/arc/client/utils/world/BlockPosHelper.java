package me.g255.arc.client.utils.world;

import net.minecraft.util.math.BlockPos;
import me.g255.arc.client.utils.MutableVec3d;

public class BlockPosHelper {
   public double currentPosition;
   public double lastPosition;
   public double firstPosition;
   public double tempPosition;
   public double newPosition;
   public double oldPosition;
   public static boolean currentIsPosition;

   public BlockPosHelper(double position545, double position546, double position547, double position548, double position549, int position550, double position551) {
      if (position550 > 0) {
         this.currentPosition = Math.min(position545, position548);
         this.lastPosition = Math.min(position546, position549);
         if (position550 > 0 && position550 >= 0) {
            this.firstPosition = Math.min(position547, position551);
            if (position550 >= 0) {
               this.tempPosition = Math.max(position545, position548);
               this.newPosition = Math.max(position546, position549);
               if (position550 >= 0) {
                  this.oldPosition = Math.max(position547, position551);
                  if (position550 >= 0) {
                     return;
                  }
               }
            }
         }
      }
   }

   public BlockPosHelper(BlockPos pos, int position552, char position553, char position554) {
      this((double)pos.getX(), (double)pos.getY(), (double)pos.getZ(), (double)(pos.getX() + 1), (double)(pos.getY() + 1), 585733871, (double)(pos.getZ() + 1));
   }

   public BlockPosHelper(MutableVec3d unidentifiedHelper12, MutableVec3d unidentifiedHelper122) {
      this(unidentifiedHelper12.movement18, unidentifiedHelper12.movement20, unidentifiedHelper12.movement21, unidentifiedHelper122.movement18, unidentifiedHelper122.movement20, 585733871, unidentifiedHelper122.movement21);
   }

   public BlockPosHelper computePosition27() {
      double position555 = Math.min(this.currentPosition, this.tempPosition);
      double position556 = Math.min(this.lastPosition, this.newPosition);
      double position557 = Math.min(this.firstPosition, this.oldPosition);
      double position558 = Math.max(this.currentPosition, this.tempPosition);
      double position559 = Math.max(this.lastPosition, this.newPosition);
      double position560 = Math.max(this.firstPosition, this.oldPosition);
      this.currentPosition = position555;
      this.lastPosition = position556;
      this.firstPosition = position557;
      this.tempPosition = position558;
      this.newPosition = position559;
      this.oldPosition = position560;
      return this;
   }

   public BlockPosHelper getPosition14(double position561, double position562, double position563) {
      this.currentPosition += position561;
      this.lastPosition += position562;
      this.firstPosition += position563;
      return this;
   }

   public BlockPosHelper getPosition15(double position564, double position565, double position566) {
      this.tempPosition += position564;
      this.newPosition += position565;
      this.oldPosition += position566;
      return this;
   }

   public MutableVec3d createPosition51() {
      return createPosition(this.tempPosition, this.newPosition, this.oldPosition);
   }

   public MutableVec3d createValue65() {
      return createPosition(this.currentPosition, this.lastPosition, this.firstPosition);
   }

   private static MutableVec3d createPosition(double amount172, double amount173, double amount174) {
      return new MutableVec3d(amount172, amount173, amount174);
   }
}
