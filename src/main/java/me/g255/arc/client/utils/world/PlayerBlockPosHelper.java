package me.g255.arc.client.utils.world;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import me.g255.arc.client.Mc;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.utils.player.StackStateUtils;

public class PlayerBlockPosHelper {
   public final StopwatchImpl stopwatchImpl;
   private final int position12;
   public BlockPos pos;
   public double position13;
   public boolean isPosition65;
   public boolean isPosition66;
   public static boolean oldIsPosition;

   public PlayerBlockPosHelper(BlockPos position685, int position686, boolean isPosition120) {
      this.pos = position685;
      this.position12 = position686;
      this.position13 = Math.max(StackStateUtils.getWidget15(position685, isPosition120), 50.0);
      this.stopwatchImpl = new StopwatchImpl();
   }

   public PlayerEntity createPosition7() {
      int position687 = this.position12;
      Entity position688 = Mc.client.world.getEntityById(position687);
      return (Entity)position688 instanceof PlayerEntity ? (PlayerEntity)position688 : null;
   }

   public double createTimestamp2() {
      return Math.min(this.stopwatchImpl.getElapsedTime() / this.position13, 1.0);
   }
}
