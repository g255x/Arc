package me.g255.arc.client.event.world;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.UnknownEvent8;

@CancellableEvent
public class BlockPosEvent extends UnknownEvent8 {
   private final BlockPos pos;
   private final Direction direction;
   public static boolean isEvent138;

   public BlockPosEvent(BlockPos event281, Direction event282) {
      this.pos = event281;
      this.direction = event282;
   }

   public BlockPos getPos() {
      return this.pos;
   }

   public Direction getDirection() {
      return this.direction;
   }
}
