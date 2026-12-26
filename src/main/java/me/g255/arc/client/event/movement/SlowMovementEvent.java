package me.g255.arc.client.event.movement;

import net.minecraft.block.BlockState;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class SlowMovementEvent extends Event {
   private final BlockState state;
   private float event26;
   public static boolean isEvent66;

   public SlowMovementEvent(BlockState state2) {
      this.state = state2;
   }

   public BlockState getState() {
      return this.state;
   }

   public float computeEvent46() {
      return this.event26;
   }

   public void computeBlock(float nextBlock) {
      this.event26 = nextBlock;
   }
}
