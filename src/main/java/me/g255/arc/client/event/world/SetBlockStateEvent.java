package me.g255.arc.client.event.world;

import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class SetBlockStateEvent extends Event {
   private final int event85;
   private final BlockPos pos;
   private final BlockState state;

   public SetBlockStateEvent(int event296, BlockPos event297, BlockState state2) {
      this.event85 = event296;
      this.pos = event297;
      this.state = state2;
   }

   public int computeEvent61() {
      return this.event85;
   }

   public BlockPos getPos() {
      return this.pos;
   }

   public BlockState getState() {
      return this.state;
   }
}
