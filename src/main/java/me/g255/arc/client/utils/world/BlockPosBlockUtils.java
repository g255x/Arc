package me.g255.arc.client.utils.world;

import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import me.g255.arc.client.utils.world.BlockPosBlockUtils;

public class BlockPosBlockUtils {
   private static final BlockPosBlockUtils INSTANCE = new BlockPosBlockUtils();
   public BlockPos pos;
   public Block block;
   private static final long targetPosition = 0L;

   public static BlockPosBlockUtils createPosition42(BlockPos position500, Block block2) {
      INSTANCE.pos = position500;
      INSTANCE.block = block2;
      return INSTANCE;
   }
}
