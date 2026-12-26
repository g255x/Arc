package me.g255.arc.client.event.movement;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class GetVelocityMultiplierEvent extends Event {
   private final BlockState state;
   public static boolean isEvent62;

   public GetVelocityMultiplierEvent(BlockState state2) {
      this.state = state2;
   }

   public Block computeEvent62() {
      return this.state.getBlock();
   }
}
