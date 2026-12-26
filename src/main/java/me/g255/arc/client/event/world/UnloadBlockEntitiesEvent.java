package me.g255.arc.client.event.world;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.WorldChunk;
import me.g255.arc.client.event.Event;

public class UnloadBlockEntitiesEvent extends Event {
   private final WorldChunk worldChunk;

   public UnloadBlockEntitiesEvent(WorldChunk worldChunk2) {
      this.worldChunk = worldChunk2;
   }

   public boolean isEvent37(BlockPos pos) {
      int event299 = pos.getX() >> 4;
      int event300 = pos.getZ() >> 4;
      boolean isEvent170;
      if (event299 == this.worldChunk.getPos().x && event300 == this.worldChunk.getPos().z) {
         isEvent170 = true;
      } else {
         isEvent170 = false;
      }

      return isEvent170;
   }
}
