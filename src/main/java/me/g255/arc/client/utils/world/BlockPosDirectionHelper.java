package me.g255.arc.client.utils.world;

import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import me.g255.arc.client.config.ConfigContainer;
import me.g255.arc.client.module.player.AutoTool;

public class BlockPosDirectionHelper {
   private final BlockPos pos;
   private final Direction direction;
   private int module172;
   private float module173;
   private float module174;

   public BlockPosDirectionHelper(BlockPos module416, Direction module417) {
      this.pos = module416;
      this.direction = module417;
   }

   public static BlockPosDirectionHelper createPosition39() {
      return new BlockPosDirectionHelper(BlockPos.ORIGIN, Direction.UP);
   }

   @Override
   public boolean equals(Object position511) {
      if (position511 instanceof BlockPosDirectionHelper) {
         BlockPos position512 = ((BlockPosDirectionHelper)position511).getPos();
         BlockPos position513 = this.pos;
         if (position512.equals(position513)) {
            return true;
         }
      }

      return false;
   }

   public void computePosition23() {
      this.module172 = 0;
   }

   public void getValue72() {
      this.module172++;
   }

   public void createPosition36(float position514) {
      this.module174 = this.module173;
      this.module173 += position514;
   }

   public void createPosition37(float position515, float position516) {
      this.module173 = position515;
      this.module174 = position516;
   }

   public BlockPosDirectionHelper createPosition38() {
      BlockPosDirectionHelper blockPosDirectionHelper = new BlockPosDirectionHelper(this.pos, this.direction);
      blockPosDirectionHelper.createPosition37(this.module173, this.module174);
      return blockPosDirectionHelper;
   }

   public BlockPos getPos() {
      return this.pos;
   }

   public Direction getDirection() {
      return this.direction;
   }

   public int computePosition24() {
      return this.module172;
   }

   public float computeConfig15() {
      return this.module173;
   }

   public float computeConfig16() {
      return this.module174;
   }

   public BlockState computeConfig17() {
      BlockPos config151 = this.pos;
      return ConfigContainer.client.world.getBlockState(config151);
   }

   public int computeConfig18() {
      return AutoTool.computeMineTarget4(this.computeConfig17());
   }
}
