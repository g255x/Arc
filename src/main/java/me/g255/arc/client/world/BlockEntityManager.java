package me.g255.arc.client.world;

import java.util.Iterator;
import java.util.Map;
import net.minecraft.block.entity.BlockEntity;
import me.g255.arc.client.mixin.ChunkMixin;

public class BlockEntityManager implements Iterator {
   private final Iterator iterator = new ChunkWorldManager();
   private Iterator tempEntity;

   public BlockEntityManager() {
      this.createEntity3();
   }

   private void createEntity3() {
      while (this.iterator.hasNext()) {
         Map map = ((ChunkMixin)this.iterator.next()).getBlockEntities();
         if (!map.isEmpty()) {
            this.tempEntity = map.values().iterator();
            break;
         }
      }
   }

   @Override
   public boolean hasNext() {
      if (this.tempEntity == null) {
         return false;
      }

      if (this.tempEntity.hasNext()) {
         return true;
      }

      this.createEntity3();
      return this.tempEntity.hasNext();
   }

   public BlockEntity getEntity3() {
      return (BlockEntity)this.tempEntity.next();
   }

   @Override
   public Object next() {
      return this.getEntity3();
   }
}
