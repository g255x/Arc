package me.g255.arc.client.event.render;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import me.g255.arc.client.event.Event;

public class RenderEvent9 extends Event {
   private final BlockEntity blockEntity;
   public static boolean isEvent123;

   public RenderEvent9(BlockEntity blockEntity2) {
      this.blockEntity = blockEntity2;
   }

   public BlockPos computeEvent42() {
      return this.blockEntity.getPos();
   }

   public BlockEntity getBlockEntity() {
      return this.blockEntity;
   }

   public BlockState computePosition16() {
      return this.blockEntity.getCachedState();
   }
}
