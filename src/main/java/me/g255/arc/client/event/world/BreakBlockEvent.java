package me.g255.arc.client.event.world;

import net.minecraft.util.math.BlockPos;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class BreakBlockEvent extends Event {
   private final BlockPos pos;

   public BreakBlockEvent(BlockPos newMineTarget) {
      this.pos = newMineTarget;
   }

   public BlockPos getPos() {
      return this.pos;
   }
}
