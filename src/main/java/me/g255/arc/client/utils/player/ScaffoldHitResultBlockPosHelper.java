package me.g255.arc.client.utils.player;

import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class ScaffoldHitResultBlockPosHelper {
   private BlockHitResult blockHitResult;
   private float[] nextPosition;
   public static boolean targetIsPosition;

   public ScaffoldHitResultBlockPosHelper(BlockHitResult blockHitResult2) {
      this.blockHitResult = blockHitResult2;
      this.nextPosition = null;
   }

   public static ScaffoldHitResultBlockPosHelper createPosition23(BlockPos pos, Direction direction) {
      return new ScaffoldHitResultBlockPosHelper(createCrystal(pos.toCenterPos(), direction, pos));
   }

   public BlockHitResult getBlockHitResult() {
      return this.blockHitResult;
   }

   public void setBlockHitResult(BlockHitResult blockHitResult2) {
      this.blockHitResult = blockHitResult2;
   }

   public BlockPos computePosition21() {
      Direction direction = this.blockHitResult.getSide();
      return this.blockHitResult.getBlockPos().offset(direction);
   }

   public float[] createPosition24() {
      return this.nextPosition;
   }

   public void createPosition25(float[] position428) {
      this.nextPosition = position428;
   }

   private static BlockHitResult createCrystal(Vec3d vec, Direction direction, BlockPos pos) {
      return new BlockHitResult(vec, direction, pos, false);
   }
}
