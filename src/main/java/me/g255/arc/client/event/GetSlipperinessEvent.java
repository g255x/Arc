package me.g255.arc.client.event;

import net.minecraft.block.Block;
import me.g255.arc.client.api.CancellableEvent;

@CancellableEvent
public class GetSlipperinessEvent extends Event {
   private final Block block;
   private float tempEvent;

   public GetSlipperinessEvent(Block block2, float event162) {
      this.block = block2;
      this.tempEvent = event162;
   }

   public Block getBlock() {
      return this.block;
   }

   public float computeEvent80() {
      return this.tempEvent;
   }

   public void computeBlock2() {
      this.tempEvent = 0.6F;
   }
}
