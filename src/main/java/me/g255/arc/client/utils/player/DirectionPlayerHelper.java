package me.g255.arc.client.utils.player;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.model.world.PosState;
import me.g255.arc.client.utils.world.PlacementUtils;
import me.g255.arc.client.world.BlockPosDirectionBase;

public class DirectionPlayerHelper extends BlockPosDirectionBase {
   public static final DirectionPlayerHelper INSTANCE = new DirectionPlayerHelper();

   @Override
   public Direction createDistance(BlockPos pos, PlayerEntity distance164, long distance165, ClientWorld world2) {
      if (PlacementUtils.lastIsPosition) {
         Direction direction = null;
         double distance166 = Double.MAX_VALUE;
         Direction[] directions = Direction.values();
         int distance167 = directions.length;

         for (int index266 = 0; index266 < distance167; index266++) {
            Direction distance168 = directions[index266];
            Vec3d distance169 = distance164.getEyePos();
            Vec3d vec = pos.toCenterPos().offset(distance168, 0.5);
            double distance170 = distance169.distanceTo(vec);
            if (distance170 < distance166) {
               distance166 = distance170;
               direction = distance168;
            }
         }

         return direction;
      } else {
         return Direction.DOWN;
      }
   }

   @Override
   public boolean isPosition(BlockPos pos, Direction direction, ClientWorld world2, PlayerEntity position426) {
      return true;
   }

   @Override
   public boolean isPosition2(BlockPos pos, Direction direction, ClientWorld world2, PlayerEntity position427, PosState posState) {
      return this.isPosition(pos, direction, world2, position427);
   }
}
