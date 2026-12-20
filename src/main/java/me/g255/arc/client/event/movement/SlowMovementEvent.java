package me.g255.arc.client.event.movement;

import net.minecraft.block.BlockState;
import me.g255.arc.client.api.UnidentifiedInterface2;
import me.g255.arc.client.event.Event;

@UnidentifiedInterface2
public class SlowMovementEvent extends Event {
   private final BlockState state;
   private float b;
   public static boolean gn;

   public SlowMovementEvent(BlockState state2) {
      this.state = state2;
   }

   public BlockState getState() {
      return this.state;
   }

   public float WV() {
      return this.b;
   }

   public void WW(float f) {
      this.b = f;
   }
}
