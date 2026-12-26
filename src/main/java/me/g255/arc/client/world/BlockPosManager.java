package me.g255.arc.client.world;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import net.minecraft.util.math.BlockPos;
import me.g255.arc.client.manager.BlockPosWorldManager;
import me.g255.arc.client.utils.world.BlockPosBoxHelper;

public class BlockPosManager implements Callable {
   private final List list;
   final BlockPosWorldManager blockPosWorldManager;
   public static boolean isPosition68;

   public BlockPosManager(BlockPosWorldManager blockPosWorldManager2, List position752) {
      this.blockPosWorldManager = blockPosWorldManager2;
      this.list = position752;
   }

   public Set createPosition16() throws Exception {
      HashSet hashSet = new HashSet();
      Iterator position753 = this.list.iterator();

      while (position753.hasNext()) {
         BlockPos pos = (BlockPos)position753.next();
         BlockPosBoxHelper blockPosBoxHelper = this.blockPosWorldManager.createSurroundBlock(pos);
         if (blockPosBoxHelper != null) {
            hashSet.add(blockPosBoxHelper);
         }
      }

      return hashSet;
   }

   @Override
   public Object call() throws Exception {
      return this.createPosition16();
   }
}
