package me.g255.arc.client.model.render;

import me.g255.arc.client.utils.UnidentifiedHelper7;
import me.g255.arc.client.utils.world.BlockPosDirectionHelper;

public record DataAnimation(BlockPosDirectionHelper data, UnidentifiedHelper7 animation) {
   public static boolean q;

   public BlockPosDirectionHelper getData() {
      return this.data;
   }
}
