package me.g255.arc.client.model.render;

import me.g255.arc.client.utils.EasingAnimation;
import me.g255.arc.client.utils.world.BlockPosDirectionHelper;

public record DataAnimation(BlockPosDirectionHelper data, EasingAnimation animation) {
   public static boolean otherIsPosition;

   public BlockPosDirectionHelper getData() {
      return this.data;
   }
}
