package me.g255.arc.client.utils.world;

import java.util.Iterator;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import me.g255.arc.client.model.world.PosState;
import me.g255.arc.client.world.BlockPosDirectionBase;
import me.g255.arc.client.utils.world.BoxBlockPosHelper;

public class BoxBlockPosHelper extends BlockPosDirectionBase {
   public static final BoxBlockPosHelper INSTANCE = new BoxBlockPosHelper();
   private static final double position4 = 0.4;
   private static final double position6 = 1.62;
   private static final double position7 = 2.0E-4;
   private static final long position5 = 0L;

   private static boolean isPosition45(Box box, Box position568) {
      boolean isPosition114;
      if (position568.maxX - 1.0E-7 > box.minX
         && position568.minX + 1.0E-7 < box.maxX
         && position568.maxY - 1.0E-7 > box.minY
         && position568.minY + 1.0E-7 < box.maxY
         && position568.maxZ - 1.0E-7 > box.minZ
         && position568.minZ + 1.0E-7 < box.maxZ) {
         isPosition114 = true;
      } else {
         isPosition114 = false;
      }

      return isPosition114;
   }

   @Nullable
   @Override
   public Direction createDistance(BlockPos pos, PlayerEntity distance199, long distance200, ClientWorld world2) {
      if (PlacementUtils.lastIsPosition) {
         Direction direction = null;
         double distance201 = Double.MAX_VALUE;
         Direction[] directions = Direction.values();
         int distance202 = directions.length;

         for (int index298 = 0; index298 < distance202; index298++) {
            Direction distance203 = directions[index298];
            Vec3d distance204 = distance199.getEyePos();
            Vec3d vec = pos.toCenterPos().offset(distance203, 0.5);
            double distance205 = distance204.distanceTo(vec);
            if (distance205 < distance201 && this.isPosition(pos, distance203, world2, distance199)) {
               distance201 = distance205;
               direction = distance203;
            }
         }

         return direction;
      } else {
         Direction[] directions2 = Direction.values();
         int distance206 = directions2.length;

         for (int index299 = 0; index299 < distance206; index299++) {
            Direction position569 = directions2[index299];
            if (this.isPosition(pos, position569, world2, distance199)) {
               return position569;
            }
         }

         return null;
      }
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   @Override
   public boolean isPosition(BlockPos pos, Direction direction, ClientWorld world2, PlayerEntity position570) {
      Box box = this.createPosition21(pos, world2);
      Box position571 = (new Box(position570.getX(), position570.getY() + 0.4, position570.getZ(), position570.getX(), position570.getY() + 1.62, position570.getZ())).expand(2.0E-4);
      if (isPosition45(position571, box)) {
         return true;
      }

      switch (DirectionSwitchMap.index7[direction.ordinal()]) {
         case 1:
            if (position571.minZ > box.minZ) {
               return false;
            }
            break;
         case 2:
            if (position571.maxZ < box.maxZ) {
               return false;
            }
            break;
         case 3:
            if (position571.maxX < box.maxX) {
               return false;
            }
            break;
         case 4:
            if (position571.minX > box.minX) {
               return false;
            }
            break;
         case 5:
            if (position571.maxY < box.maxY) {
               return false;
            }
            break;
         case 6:
            if (position571.minY > box.minY) {
               return false;
            }
            break;
         default:
            throw createChat();
      }

      return true;
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   @Override
   public boolean isPosition2(BlockPos pos, Direction direction, ClientWorld world2, PlayerEntity position572, PosState posState) {
      Box box = this.createPosition22(pos, world2, posState);
      Box position573 = (new Box(position572.getX(), position572.getY() + 0.4, position572.getZ(), position572.getX(), position572.getY() + 1.62, position572.getZ())).expand(2.0E-4);
      if (isPosition45(position573, box)) {
         return true;
      }

      switch (DirectionSwitchMap.index7[direction.ordinal()]) {
         case 1:
            if (position573.minZ > box.minZ) {
               return false;
            }
            break;
         case 2:
            if (position573.maxZ < box.maxZ) {
               return false;
            }
            break;
         case 3:
            if (position573.maxX < box.maxX) {
               return false;
            }
            break;
         case 4:
            if (position573.minX > box.minX) {
               return false;
            }
            break;
         case 5:
            if (position573.maxY < box.maxY) {
               return false;
            }
            break;
         case 6:
            if (position573.minY > box.minY) {
               return false;
            }
            break;
         default:
            throw createChat();
      }

      return true;
   }

   private Box createPosition21(BlockPos pos, World world2) {
      VoxelShape position574 = world2.getBlockState(pos).getCollisionShape((BlockView)world2, pos);
      double position575 = pos.getX();
      double position576 = pos.getZ();
      double position577 = pos.getY();
      double position578 = position575;
      VoxelShape voxelShape = position574.offset(position578, position577, position576);
      Box box = new Box(pos);
      Iterator position579 = voxelShape.getBoundingBoxes().iterator();

      while (position579.hasNext()) {
         Box position580 = (Box)position579.next();
         double position581 = Math.max(position580.minX, box.minX);
         double position582 = Math.max(position580.minY, box.minY);
         double position583 = Math.max(position580.minZ, box.minZ);
         double position584 = Math.min(position580.maxX, box.maxX);
         double position585 = Math.min(position580.maxY, box.maxY);
         double position586 = Math.min(position580.maxZ, box.maxZ);
         box = new Box(position581, position582, position583, position584, position585, position586);
      }

      return box;
   }

   private Box createPosition22(BlockPos pos, World world2, PosState posState) {
      VoxelShape voxelShape;
      if (posState.getPos().equals(pos)) {
         VoxelShape position587 = posState.state().getCollisionShape((BlockView)world2, pos);
         double position588 = pos.getX();
         double position589 = pos.getZ();
         double position590 = pos.getY();
         double position591 = position588;
         voxelShape = position587.offset(position591, position590, position589);
      } else {
         VoxelShape voxelShape2 = world2.getBlockState(pos).getCollisionShape((BlockView)world2, pos);
         double position592 = pos.getX();
         double position593 = pos.getZ();
         double position594 = pos.getY();
         double position595 = position592;
         voxelShape = voxelShape2.offset(position595, position594, position593);
      }

      Box box = new Box(pos);
      Iterator position596 = voxelShape.getBoundingBoxes().iterator();

      while (position596.hasNext()) {
         Box position597 = (Box)position596.next();
         double position598 = Math.max(position597.minX, box.minX);
         double position599 = Math.max(position597.minY, box.minY);
         double position600 = Math.max(position597.minZ, box.minZ);
         double position601 = Math.min(position597.maxX, box.maxX);
         double position602 = Math.min(position597.maxY, box.maxY);
         double position603 = Math.min(position597.maxZ, box.maxZ);
         box = new Box(position598, position599, position600, position601, position602, position603);
      }

      return box;
   }

   private static MatchException createChat() {
      return new MatchException(null, null);
   }
}
