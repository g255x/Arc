package me.g255.arc.client.world;

import java.util.HashSet;
import net.minecraft.util.math.BlockPos;
import me.g255.arc.client.module.combat.AutoCrystal;

public class BlockPosHashSet extends HashSet {
   final BlockPos pos;
   final AutoCrystal autoCrystal;

   public BlockPosHashSet(AutoCrystal autoCrystal2, BlockPos crystal449) {
      this.pos = crystal449;
      this.autoCrystal = autoCrystal2;
      BlockPos crystal450 = this.pos.up();
      this.add(crystal450);
   }
}
