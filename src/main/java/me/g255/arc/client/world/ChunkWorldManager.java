package me.g255.arc.client.world;

import java.util.Iterator;
import java.util.concurrent.atomic.AtomicReferenceArray;
import net.minecraft.client.world.ClientChunkManager;
import net.minecraft.world.chunk.Chunk;
import me.g255.arc.client.Mc;
import me.g255.arc.client.mixin.ClientChunkManagerClientChunkMapMixin;
import me.g255.arc.client.mixin.ClientChunkManagerMixin;

public class ChunkWorldManager implements Iterator {
   private final ClientChunkManagerClientChunkMapMixin clientChunkManagerClientChunkMapMixin = (ClientChunkManagerClientChunkMapMixin)(Object)((ClientChunkManagerMixin)Mc.client
         .world
         .getChunkManager())
      .getChunks();
   private final boolean nextIsWorld;
   private int index9 = 0;
   private Chunk chunk;

   public ChunkWorldManager() {
      this.nextIsWorld = false;
      this.computeIndex6();
   }

   private Chunk computeIndex6() {
      Chunk chunk2 = this.chunk;
      this.chunk = null;

      while (this.index9 < this.clientChunkManagerClientChunkMapMixin.getChunks().length()) {
         AtomicReferenceArray index327 = this.clientChunkManagerClientChunkMapMixin.getChunks();
         int index328 = this.index9++;
         this.chunk = (Chunk)index327.get(index328);
         if (this.chunk != null && (!this.nextIsWorld || this.isWorld2(this.chunk))) {
            break;
         }
      }

      return chunk2;
   }

   private boolean isWorld2(Chunk chunk2) {
      int world28 = chunk2.getPos().x;
      int world29 = chunk2.getPos().z;
      ClientChunkManager world30 = Mc.client.world.getChunkManager();
      int world31 = world28 + 1;
      if (world30.isChunkLoaded(world31, world29)) {
         world30 = Mc.client.world.getChunkManager();
         int world32 = world28 - 1;
         if (world30.isChunkLoaded(world32, world29)) {
            world30 = Mc.client.world.getChunkManager();
            int world33 = world29 + 1;
            if (world30.isChunkLoaded(world28, world33)) {
               world30 = Mc.client.world.getChunkManager();
               int world34 = world29 - 1;
               if (world30.isChunkLoaded(world28, world34)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   @Override
   public boolean hasNext() {
      boolean isFlag154;
      if (this.chunk != null) {
         isFlag154 = true;
      } else {
         isFlag154 = false;
      }

      return isFlag154;
   }

   public Chunk getValue71() {
      return this.computeIndex6();
   }

   @Override
   public Object next() {
      return this.getValue71();
   }
}
