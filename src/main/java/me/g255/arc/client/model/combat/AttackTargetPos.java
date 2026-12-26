package me.g255.arc.client.model.combat;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import me.g255.arc.client.utils.world.BlockPosBlockItemHelper;

public record AttackTargetPos(Entity attackTarget, BlockPos pos, BlockPosBlockItemHelper anchorPlacement, boolean antiSurround, double damage, double selfDamage) {
   public static boolean otherIsAnchor;

   public BlockPos getPos() {
      return this.pos;
   }
}
