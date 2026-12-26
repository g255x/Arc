package me.g255.arc.client.handler;

import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public interface BlockHandler {
   boolean isPosition3(BlockState position16, World position17, BlockPos position18, PlayerEntity position19);
}
