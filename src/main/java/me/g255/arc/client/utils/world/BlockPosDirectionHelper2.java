package me.g255.arc.client.utils.world;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import org.jetbrains.annotations.Nullable;
import me.g255.arc.client.model.world.PosState;
import me.g255.arc.client.world.BlockPosDirectionBase;
import me.g255.arc.client.utils.world.BlockPosDirectionHelper2;

public class BlockPosDirectionHelper2 extends BlockPosDirectionBase {
   public static final BlockPosDirectionHelper2 INSTANCE = new BlockPosDirectionHelper2();
   private static final long prevPosition = 0L;

   @Nullable
   @Override
   public Direction createDistance(BlockPos pos, PlayerEntity position517, long position518, ClientWorld world2) {
      BlockPos position519 = BlockPos.ofFloored(position517.getX(), position517.getEyeY(), position517.getZ());
      if (this.isPosition9(pos, position519)) {
         return Direction.DOWN;
      }

      List list = this.computePosition6(pos, position519, true);
      if (PlacementUtils.lastIsPosition) {
         Direction direction = null;
         double distance193 = Double.MAX_VALUE;
         Iterator distance194 = list.iterator();

         while (distance194.hasNext()) {
            Direction distance195 = (Direction)distance194.next();
            Vec3d distance196 = position517.getEyePos();
            Vec3d vec = pos.toCenterPos().offset(distance195, 0.5);
            double distance197 = distance196.distanceTo(vec);
            if (distance197 < distance193 && !this.isPosition10(pos, world2, list, distance195, true)) {
               distance193 = distance197;
               direction = distance195;
            }
         }

         return direction;
      } else {
         Iterator distance198 = list.iterator();

         while (distance198.hasNext()) {
            Direction position520 = (Direction)distance198.next();
            if (!this.isPosition10(pos, world2, list, position520, true)) {
               return position520;
            }
         }

         return null;
      }
   }

   @Override
   public boolean isPosition(BlockPos pos, Direction direction, ClientWorld world2, PlayerEntity position521) {
      BlockPos position522 = BlockPos.ofFloored(position521.getX(), position521.getEyeY(), position521.getZ());
      if (this.isPosition9(pos, position522)) {
         return true;
      }

      boolean isPosition102;
      if (world2.getBlockState(pos).getOutlineShape((BlockView)world2, pos) == VoxelShapes.fullCube()) {
         isPosition102 = true;
      } else {
         isPosition102 = false;
      }

      boolean isPosition103 = isPosition102;
      List list = this.computePosition6(pos, position522, isPosition103);
      if (!list.contains(direction)) {
         return false;
      }

      if (!this.isPosition10(pos, world2, list, direction, isPosition103)) {
         isPosition102 = true;
      } else {
         isPosition102 = false;
      }

      return isPosition102;
   }

   @Override
   public boolean isPosition2(BlockPos pos, Direction direction, ClientWorld world2, PlayerEntity position523, PosState posState) {
      BlockPos position524 = BlockPos.ofFloored(position523.getX(), position523.getEyeY(), position523.getZ());
      if (this.isPosition9(pos, position524)) {
         return true;
      }

      BlockState state2;
      label29: {
         if (posState.getPos().equals(pos)) {
            BlockState state3 = posState.state();
            if (state3 != null) {
               state2 = state3;
               break label29;
            }
         }

         state2 = world2.getBlockState(pos);
      }

      boolean isPosition104;
      if (state2.getOutlineShape((BlockView)world2, pos) == VoxelShapes.fullCube()) {
         isPosition104 = true;
      } else {
         isPosition104 = false;
      }

      boolean isPosition105 = isPosition104;
      List list = this.computePosition6(pos, position524, isPosition105);
      if (!list.contains(direction)) {
         return false;
      }

      if (!this.isPosition11(pos, world2, list, direction, isPosition105, posState)) {
         isPosition104 = true;
      } else {
         isPosition104 = false;
      }

      return isPosition104;
   }

   private boolean isPosition9(BlockPos pos, BlockPos position525) {
      boolean isPosition106;
      if (position525.getX() == pos.getX() && position525.getY() == pos.getY() && position525.getZ() == pos.getZ()) {
         isPosition106 = true;
      } else {
         isPosition106 = false;
      }

      return isPosition106;
   }

   private List computePosition6(BlockPos pos, BlockPos position526, boolean isPosition107) {
      int position527 = position526.getX();
      int position528 = position526.getY();
      int position529 = position526.getZ();
      int position530 = pos.getX();
      int position531 = pos.getY();
      int position532 = pos.getZ();
      return this.computePosition7(position527 - position530, position528 - position531, position529 - position532, isPosition107);
   }

   private List computePosition7(int position533, int position534, int position535, boolean isPosition108) {
      ArrayList arrayList = createChat();
      if (!isPosition108) {
         if (position533 == 0) {
            ArrayList position536 = arrayList;
            Direction direction = Direction.EAST;
            position536.add(direction);
            position536 = arrayList;
            Direction nextDirection = Direction.WEST;
            position536.add(nextDirection);
         }

         if (position535 == 0) {
            ArrayList prevList = arrayList;
            Direction targetDirection = Direction.SOUTH;
            prevList.add(targetDirection);
            prevList = arrayList;
            Direction prevDirection = Direction.NORTH;
            prevList.add(prevDirection);
         }
      }

      if (position534 == 0) {
         ArrayList currentList = arrayList;
         Direction currentDirection = Direction.UP;
         currentList.add(currentDirection);
         currentList = arrayList;
         Direction lastDirection = Direction.DOWN;
         currentList.add(lastDirection);
      } else {
         Direction firstDirection;
         if (position534 > 0) {
            firstDirection = Direction.UP;
         } else {
            firstDirection = Direction.DOWN;
         }

         arrayList.add(firstDirection);
      }

      if (position533 != 0) {
         Direction tempDirection;
         if (position533 > 0) {
            tempDirection = Direction.EAST;
         } else {
            tempDirection = Direction.WEST;
         }

         arrayList.add(tempDirection);
      }

      if (position535 != 0) {
         Direction newDirection;
         if (position535 > 0) {
            newDirection = Direction.SOUTH;
         } else {
            newDirection = Direction.NORTH;
         }

         arrayList.add(newDirection);
      }

      return arrayList;
   }

   private boolean isPosition10(BlockPos pos, ClientWorld world2, List list, Direction direction, boolean isPosition109) {
      if (isPosition109) {
         BlockPos position537 = pos.offset(direction);
         BlockState state2 = world2.getBlockState(position537);
         boolean isPosition110;
         if (state2.getOutlineShape((BlockView)world2, position537) == VoxelShapes.fullCube() && !state2.getCollisionShape((BlockView)world2, position537).isEmpty()) {
            isPosition110 = true;
         } else {
            isPosition110 = false;
         }

         return isPosition110;
      } else {
         Iterator position538 = list.iterator();

         while (position538.hasNext()) {
            Direction position539 = (Direction)position538.next();
            BlockPos position540 = pos.offset(position539);
            BlockState state3 = world2.getBlockState(position540);
            if (state3.getOutlineShape((BlockView)world2, position540) != VoxelShapes.fullCube() || !state3.getCollisionShape((BlockView)world2, position540).isEmpty()) {
               return false;
            }
         }

         return true;
      }
   }

   private boolean isPosition11(BlockPos pos, ClientWorld world2, List list, Direction direction, boolean isPosition111, PosState posState) {
      if (isPosition111) {
         BlockPos position541;
         BlockState state2;
         label35: {
            position541 = pos.offset(direction);
            if (posState.getPos().equals(position541)) {
               BlockState state3 = posState.state();
               if (state3 != null) {
                  state2 = state3;
                  break label35;
               }
            }

            state2 = world2.getBlockState(position541);
         }

         boolean targetIsBlock;
         if (state2.getOutlineShape((BlockView)world2, position541) == VoxelShapes.fullCube() && !state2.getCollisionShape((BlockView)world2, position541).isEmpty()) {
            targetIsBlock = true;
         } else {
            targetIsBlock = false;
         }

         return targetIsBlock;
      } else {
         Iterator position542 = list.iterator();

         while (position542.hasNext()) {
            BlockPos position543;
            BlockState state4;
            label42: {
               Direction position544 = (Direction)position542.next();
               position543 = pos.offset(position544);
               if (posState.getPos().equals(position543)) {
                  BlockState state5 = posState.state();
                  if (state5 != null) {
                     state4 = state5;
                     break label42;
                  }
               }

               state4 = world2.getBlockState(position543);
            }

            if (state4.getOutlineShape((BlockView)world2, position543) != VoxelShapes.fullCube() || !state4.getCollisionShape((BlockView)world2, position543).isEmpty()) {
               return false;
            }
         }

         return true;
      }
   }

   private static ArrayList createChat() {
      return new ArrayList(6);
   }
}
