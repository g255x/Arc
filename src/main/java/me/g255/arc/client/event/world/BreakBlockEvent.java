package me.g255.arc.client.event.world;

import net.minecraft.util.math.BlockPos;
import me.g255.arc.client.api.UnidentifiedInterface2;
import me.g255.arc.client.event.Event;

@UnidentifiedInterface2
public class BreakBlockEvent extends Event {
   private final BlockPos pos;

   public BreakBlockEvent(BlockPos pos2) {
      this.pos = pos2;
   }

   public BlockPos getPos() {
      return this.pos;
   }
}
