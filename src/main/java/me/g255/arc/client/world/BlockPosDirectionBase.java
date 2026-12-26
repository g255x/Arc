package me.g255.arc.client.world;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.jetbrains.annotations.Nullable;
import me.g255.arc.client.Mc;
import me.g255.arc.client.model.world.PosState;
import me.g255.arc.client.model.world.VanillaNcpMode;
import me.g255.arc.client.utils.player.DirectionPlayerHelper;
import me.g255.arc.client.utils.world.BlockPosDirectionHelper2;
import me.g255.arc.client.utils.world.BoxBlockPosHelper;

public abstract class BlockPosDirectionBase {
   public static BlockPosDirectionBase getPosition5(VanillaNcpMode vanillaNcpMode) {
      switch ((VanillaNcpMode)vanillaNcpMode) {
         case prevWORLD:
            return BlockPosDirectionHelper2.INSTANCE;
         case currentWORLD:
            return BoxBlockPosHelper.INSTANCE;
         default:
            return DirectionPlayerHelper.INSTANCE;
      }
   }

   @Nullable
   public Direction getPosition6(BlockPos pos, long position738) {
      return this.createDistance(pos, Mc.client.player, 110176316437589L, Mc.client.world);
   }

   public boolean isPosition8(BlockPos pos, Direction direction) {
      return this.isPosition(pos, direction, Mc.client.world, Mc.client.player);
   }

   @Nullable
   public abstract Direction createDistance(BlockPos position739, PlayerEntity position740, long position741, ClientWorld position742);

   public abstract boolean isPosition(BlockPos position743, Direction position744, ClientWorld position745, PlayerEntity position746);

   public abstract boolean isPosition2(BlockPos position747, Direction position748, ClientWorld position749, PlayerEntity position750, PosState position751);
}
