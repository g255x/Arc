package me.g255.arc.client.utils.world;

import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.util.Set;
import net.minecraft.block.AirBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import me.g255.arc.client.Mc;

public class BlockUtils {
   private static final Set anchor17 = new ReferenceOpenHashSet(
      Set.of(
         Blocks.OBSIDIAN,
         Blocks.CRYING_OBSIDIAN,
         Blocks.ANCIENT_DEBRIS,
         Blocks.NETHERITE_BLOCK,
         Blocks.RESPAWN_ANCHOR,
         Blocks.ANVIL,
         Blocks.ENCHANTING_TABLE,
         Blocks.ENDER_CHEST,
         Blocks.BEACON
      )
   );
   private static final Set anchor18 = new ReferenceOpenHashSet(Set.of(Blocks.BEDROCK, Blocks.COMMAND_BLOCK, Blocks.CHAIN_COMMAND_BLOCK, Blocks.END_PORTAL_FRAME, Blocks.BARRIER));
   private static final long anchor16 = 0L;

   public static boolean isAnchor2(BlockPos pos) {
      return Mc.client.world == null ? false : isSurroundBlock2(Mc.client.world.getBlockState(pos).getBlock());
   }

   public static boolean isSurroundBlock2(Block block2) {
      boolean isSurroundBlock32;
      if (!anchor18.contains(block2)) {
         isSurroundBlock32 = true;
      } else {
         isSurroundBlock32 = false;
      }

      return isSurroundBlock32;
   }

   public static boolean isPosition23(Block block2) {
      boolean isPosition113;
      if (block2 instanceof AirBlock || block2.getHardness() != -1.0F && block2.getHardness() != 100.0F) {
         isPosition113 = false;
      } else {
         isPosition113 = true;
      }

      return isPosition113;
   }

   public static boolean isPosition24(BlockPos pos) {
      return isPosition23(Mc.client.world.getBlockState(pos).getBlock());
   }

   public static boolean isPosition25(BlockState state) {
      return isPosition23(state.getBlock());
   }

   public static boolean isPosition26(BlockPos pos) {
      return Mc.client.world == null ? false : isPosition28(Mc.client.world.getBlockState(pos).getBlock());
   }

   public static boolean isPosition27(BlockState state) {
      return isPosition28(state.getBlock());
   }

   public static boolean isPosition28(Block block2) {
      return anchor17.contains(block2);
   }
}
