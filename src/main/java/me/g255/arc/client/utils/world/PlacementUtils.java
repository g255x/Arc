package me.g255.arc.client.utils.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.SequencedPacketCreator;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.math.Direction.Axis;
import me.g255.arc.client.Mc;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.player.SwingMode;
import me.g255.arc.client.model.world.PosNeedPlaceSide;
import me.g255.arc.client.model.world.PosState;
import me.g255.arc.client.module.HitResultWorldHelper;
import me.g255.arc.client.module.movement.Sprint;
import me.g255.arc.client.utils.player.DirectionPlayerHelper;
import me.g255.arc.client.utils.player.RotationUtils;
import me.g255.arc.client.world.BlockPosDirectionBase;

public class PlacementUtils {
   public static final List surroundBlock7 = new ArrayList();
   private static final BlockState surroundBlock8 = Blocks.OBSIDIAN.getDefaultState();
   private static final List surroundBlock9 = new ArrayList();
   public static boolean firstIsSurroundBlock;
   public static BlockPosDirectionBase blockPosDirectionBase = DirectionPlayerHelper.INSTANCE;
   public static SwingMode swingMode = SwingMode.Normal;
   public static SwingMode swingMode2 = SwingMode.Normal;
   public static boolean tempIsSurroundBlock;
   public static boolean newIsSurroundBlock;
   public static boolean oldIsSurroundBlock;
   public static boolean isSurroundBlock12;
   public static boolean isSurroundBlock13;
   public static boolean lastIsPosition;
   public static boolean firstIsPosition;
   public static boolean tempIsPosition = true;
   public static boolean newIsPosition;
   private static final long position11 = 0L;

   public static void getPosition() {
      surroundBlock7.clear();
      blockPosDirectionBase = BlockPosDirectionBase.getPosition5(HitResultWorldHelper.getInstance().getSetting16());
      swingMode = HitResultWorldHelper.getInstance().getSetting17();
      swingMode2 = HitResultWorldHelper.getInstance().getSetting18();
      newIsSurroundBlock = HitResultWorldHelper.getInstance().getSetting12();
      oldIsSurroundBlock = HitResultWorldHelper.getInstance().isSetting15();
      isSurroundBlock12 = HitResultWorldHelper.getInstance().getSetting8();
      lastIsPosition = HitResultWorldHelper.getInstance().getSetting11();
      firstIsPosition = HitResultWorldHelper.getInstance().getSetting10();
      newIsPosition = HitResultWorldHelper.getInstance().getPacket5();
      isSurroundBlock13 = HitResultWorldHelper.getInstance().getSetting9();
      tempIsSurroundBlock = HitResultWorldHelper.getInstance().getPacket6();
      firstIsSurroundBlock = false;
   }

   public static void getPosition2(BlockPos pos, Hand hand, boolean isPosition115) {
      Direction direction = getPosition4(pos);
      if (direction != null) {
         createPacket9(pos, direction, hand, true, isPosition115);
      }
   }

   public static void getPosition3(BlockPos pos, Hand hand, boolean isPosition116, boolean isPosition117, boolean isPosition118) {
      Direction direction = getPosition4(pos);
      if (direction != null) {
         createPacket9(pos, direction, hand, isPosition116, isPosition117);
      } else if (isPosition118) {
         Direction packet402 = computeYaw2(pos);
         if (packet402 != null) {
            createPacket8(pos, packet402, hand, isPosition116, isPosition117);
         }
      }
   }

   public static void createPacket8(BlockPos pos, Direction direction, Hand hand, boolean isPacket66, boolean isPacket67) {
      if (hand == Hand.MAIN_HAND && newIsSurroundBlock) {
         hand = Hand.OFF_HAND;
         ClientPlayNetworkHandler packet403 = Mc.client.getNetworkHandler();
         PlayerActionC2SPacket playerActionC2SPacket = new PlayerActionC2SPacket(Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ORIGIN, Direction.DOWN);
         packet403.sendPacket((Packet)playerActionC2SPacket);
         placeBlock(pos, direction, hand, isPacket66, isPacket67);
         packet403 = Mc.client.getNetworkHandler();
         PlayerActionC2SPacket playerActionC2SPacket2 = new PlayerActionC2SPacket(Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ORIGIN, Direction.DOWN);
         packet403.sendPacket((Packet)playerActionC2SPacket2);
      } else {
         placeBlock(pos, direction, hand, isPacket66, isPacket67);
      }
   }

   public static void createPacket9(BlockPos pos, Direction direction, Hand hand, boolean isPacket68, boolean isPacket69) {
      ClientWorld packet404 = Mc.client.world;
      BlockPos packet405 = pos.offset(direction);
      if (BlockStateUtils.isPosition34(packet404.getBlockState(packet405), pos.offset(direction)) && !Mc.client.player.isSneaking() && oldIsSurroundBlock) {
         ClientPlayNetworkHandler network2 = Mc.client.player.networkHandler;
         ClientCommandC2SPacket clientCommandC2SPacket = new ClientCommandC2SPacket(Mc.client.player, Mode.PRESS_SHIFT_KEY);
         network2.sendPacket((Packet)clientCommandC2SPacket);
         placeBlock(pos.offset(direction), direction.getOpposite(), hand, isPacket68, isPacket69);
         ClientPlayNetworkHandler network3 = Mc.client.player.networkHandler;
         ClientCommandC2SPacket clientCommandC2SPacket2 = new ClientCommandC2SPacket(Mc.client.player, Mode.RELEASE_SHIFT_KEY);
         network3.sendPacket((Packet)clientCommandC2SPacket2);
      } else {
         placeBlock(pos.offset(direction), direction.getOpposite(), hand, isPacket68, isPacket69);
      }
   }

   public static boolean isPacket5(BlockPos pos, boolean isPacket70) {
      Direction direction = computeYaw2(pos);
      return (Direction)direction == null ? false : isYaw2(pos, direction, isPacket70);
   }

   public static boolean isYaw2(BlockPos pos, Direction direction, boolean tempIsYaw) {
      placeBlock(pos, direction, Hand.MAIN_HAND, newIsPosition, tempIsYaw);
      return true;
   }

   public static void placeBlock(BlockPos pos, Direction direction, Hand hand, boolean newIsYaw, boolean oldIsYaw) {
      Vec3d vec = computePosition4(pos, direction);
      if (oldIsYaw) {
         float[] packet406 = RotationUtils.createVector24(vec);
         RotationUtils.getModule9(packet406[0], packet406[1]);
      }

      BlockHitResult blockHitResult = new BlockHitResult(vec, direction, pos, false);
      if (!newIsYaw) {
         ClientPlayerEntity packet407 = Mc.client.player;
         Mc.client.interactionManager.interactBlock(packet407, hand, blockHitResult);
      } else {
         final BlockHitResult blockHitResult2 = blockHitResult;
         final Hand packet408 = hand;
         Managers.serverManager.sendSequencedPacket(new SequencedPacketCreator() {
            public Packet predict(int direction) {
               return PlacementUtils.createPacket10(packet408, blockHitResult2, direction);
            }
         });
         if (tempIsSurroundBlock) {
            Item event1588 = Managers.inventoryTracker.computeSlot12().getItem();
            if (event1588 instanceof BlockItem) {
               BlockSoundGroup blockSoundGroup = ((BlockItem)event1588).getBlock().getDefaultState().getSoundGroup();
               ClientWorld event1589 = Mc.client.world;
               ClientPlayerEntity event1590 = Mc.client.player;
               SoundEvent event1591 = blockSoundGroup.getPlaceSound();
               SoundCategory event1592 = SoundCategory.BLOCKS;
               float event1593 = (blockSoundGroup.getVolume() + 1.0F) / 2.0F;
               float event1594 = blockSoundGroup.getPitch() * 0.8F;
               float event1595 = event1593;
               SoundCategory soundCategory = event1592;
               SoundEvent soundEvent = event1591;
               ClientPlayerEntity event1596 = event1590;
               event1589.playSound((PlayerEntity)event1596, pos, soundEvent, soundCategory, event1595, event1594);
            }
         }
      }

      if (oldIsYaw) {
         RotationUtils.getMovement6();
      }

      swingMode2.swingHand(hand);
      Mc.client.itemUseCooldown = 4;
   }

   public static Direction computeYaw2(BlockPos pos) {
      return blockPosDirectionBase.getPosition6(pos, 57279261692486L);
   }

   public static Direction computeDistance(BlockPos pos, double distance207) {
      Direction direction = blockPosDirectionBase.getPosition6(pos, 57279261692486L);
      if (direction != null) {
         Vec3d vec = computePosition4(pos, direction);
         if (Mc.client.player.getEyePos().distanceTo(vec) <= distance207) {
            return direction;
         }
      }

      return null;
   }

   public static Direction computeDistance2(BlockPos pos, double distance208) {
      if (pos.getY() >= Mc.client.world.getBottomY() && pos.getY() < Mc.client.world.getTopY()) {
         if (lastIsPosition) {
            double position672 = distance208;
            Direction direction = null;
            Direction[] directions = Direction.values();
            int position673 = directions.length;

            for (int index317 = 0; index317 < position673; index317++) {
               Direction distance209 = directions[index317];
               BlockPos distance210 = pos.offset(distance209);
               BlockState state = Mc.client.world.getBlockState(distance210);
               if (!isPosition7(state, distance210)
                  && !state.isReplaceable()
                  && state.getFluidState().isEmpty()
                  && blockPosDirectionBase.isPosition2(distance210, distance209.getOpposite(), Mc.client.world, Mc.client.player, new PosState(pos, Blocks.AIR.getDefaultState()))) {
                  Vec3d vec = Mc.client.player.getEyePos();
                  Vec3d distance211 = computePosition4(distance210, distance209.getOpposite());
                  double distance212 = vec.distanceTo(distance211);
                  if (!(distance212 > position672)) {
                     direction = distance209;
                     position672 = distance212;
                  }
               }
            }

            return direction;
         } else {
            Direction[] directions2 = Direction.values();
            int position674 = directions2.length;

            for (int index318 = 0; index318 < position674; index318++) {
               Direction distance213 = directions2[index318];
               BlockPos distance214 = pos.offset(distance213);
               BlockState state2 = Mc.client.world.getBlockState(distance214);
               if (!isPosition7(state2, distance214)
                  && !state2.isReplaceable()
                  && state2.getFluidState().isEmpty()
                  && blockPosDirectionBase.isPosition2(distance214, distance213.getOpposite(), Mc.client.world, Mc.client.player, new PosState(pos, Blocks.AIR.getDefaultState()))) {
                  Vec3d distance215 = Mc.client.player.getEyePos();
                  Vec3d distance216 = computePosition4(distance214, distance213.getOpposite());
                  if (distance215.distanceTo(distance216) <= distance208) {
                     return distance213;
                  }
               }
            }

            return null;
         }
      } else {
         return null;
      }
   }

   public static Direction computePosition3(BlockPos pos, double distance217) {
      if (pos.getY() >= Mc.client.world.getBottomY() && pos.getY() < Mc.client.world.getTopY()) {
         if (lastIsPosition) {
            double surroundBlock129 = distance217;
            Direction direction = null;
            Direction[] directions = Direction.values();
            int surroundBlock130 = directions.length;

            for (int index319 = 0; index319 < surroundBlock130; index319++) {
               Direction surroundBlock131 = directions[index319];
               BlockPos surroundBlock132 = pos.offset(surroundBlock131);
               BlockState state = Mc.client.world.getBlockState(surroundBlock132);
               if (isSurroundBlock13 && surroundBlock7.contains(surroundBlock132)
                  ? blockPosDirectionBase.isPosition2(
                     surroundBlock132, surroundBlock131.getOpposite(), Mc.client.world, Mc.client.player, new PosState(surroundBlock132, Blocks.OBSIDIAN.getDefaultState())
                  )
                  : !isPosition7(state, surroundBlock132)
                     && !state.isReplaceable()
                     && state.getFluidState().isEmpty()
                     && blockPosDirectionBase.isPosition(surroundBlock132, surroundBlock131.getOpposite(), Mc.client.world, Mc.client.player)) {
                  Vec3d vec = Mc.client.player.getEyePos();
                  Vec3d surroundBlock133 = computePosition4(surroundBlock132, surroundBlock131.getOpposite());
                  double surroundBlock134 = vec.distanceTo(surroundBlock133);
                  if (!(surroundBlock134 > surroundBlock129)) {
                     direction = surroundBlock131;
                     surroundBlock129 = surroundBlock134;
                  }
               }
            }

            return direction;
         } else {
            Direction[] directions2 = Direction.values();
            int surroundBlock135 = directions2.length;

            for (int index320 = 0; index320 < surroundBlock135; index320++) {
               Direction surroundBlock136 = directions2[index320];
               BlockPos surroundBlock137 = pos.offset(surroundBlock136);
               BlockState state2 = Mc.client.world.getBlockState(surroundBlock137);
               if (isSurroundBlock13 && surroundBlock7.contains(surroundBlock137)
                  ? blockPosDirectionBase.isPosition2(
                     surroundBlock137, surroundBlock136.getOpposite(), Mc.client.world, Mc.client.player, new PosState(surroundBlock137, Blocks.OBSIDIAN.getDefaultState())
                  )
                  : !isPosition7(state2, surroundBlock137)
                     && !state2.isReplaceable()
                     && state2.getFluidState().isEmpty()
                     && blockPosDirectionBase.isPosition(surroundBlock137, surroundBlock136.getOpposite(), Mc.client.world, Mc.client.player)) {
                  Vec3d surroundBlock138 = Mc.client.player.getEyePos();
                  Vec3d surroundBlock139 = computePosition4(surroundBlock137, surroundBlock136.getOpposite());
                  if (surroundBlock138.distanceTo(surroundBlock139) <= distance217) {
                     return surroundBlock136;
                  }
               }
            }

            return null;
         }
      } else {
         return null;
      }
   }

   public static Direction getPosition4(BlockPos pos) {
      return computePosition3(pos, Double.MAX_VALUE);
   }

   public static boolean isPosition7(BlockState state, BlockPos pos) {
      boolean isPosition119;
      if (!oldIsSurroundBlock && BlockStateUtils.isPosition34(state, pos) && !Mc.client.player.isSneaking()) {
         isPosition119 = true;
      } else {
         isPosition119 = false;
      }

      return isPosition119;
   }

   public static Vec3d computePosition4(BlockPos pos, Direction direction) {
      return firstIsPosition ? BoxUtils.createVector23(computePosition5(pos, direction)) : pos.toCenterPos().offset(direction, 0.5);
   }

   public static Box computePosition5(BlockPos pos, Direction direction) {
      Vec3d vec = pos.toCenterPos();
      Vec3i vec3i = direction.getVector();
      double position675 = vec3i.getX();
      double position676 = vec3i.getY();
      double position677 = vec3i.getZ();
      Axis position678 = direction.getAxis();
      double position679;
      if (position678 != Axis.X) {
         position679 = 0.5;
      } else {
         position679 = 0.0;
      }

      double box92 = position679;
      if (position678 != Axis.Y) {
         position679 = 0.5;
      } else {
         position679 = 0.0;
      }

      double vector282 = position679;
      if (position678 != Axis.Z) {
         position679 = 0.5;
      } else {
         position679 = 0.0;
      }

      double distance218 = position679;
      Vec3d distance219 = new Vec3d(vec.getX() + position675 / 2.0, vec.getY() + position676 / 2.0, vec.getZ() + position677 / 2.0);
      return new Box(distance219.getX() - box92, distance219.getY() - vector282, distance219.getZ() - distance218, distance219.getX() + box92, distance219.getY() + vector282, distance219.getZ() + distance218);
   }

   public static boolean isYaw3(Entity yaw145, double yaw146, boolean isYaw6) {
      return isYaw4(yaw145, yaw146, isYaw6);
   }

   public static boolean isYaw4(Entity crystal448, double yaw147, boolean isYaw7) {
      Vec3d vec = BoxUtils.createVector23(crystal448.getBoundingBox());
      if (!(Mc.client.player.getEyePos().distanceTo(vec) > yaw147)) {
         if (isYaw7) {
            float[] packet409 = RotationUtils.createVector24(vec);
            RotationUtils.getModule9(packet409[0], packet409[1]);
         }

         if (!isSurroundBlock12) {
            ClientPlayerEntity packet410 = Mc.client.player;
            Mc.client.interactionManager.attackEntity((PlayerEntity)packet410, crystal448);
         } else {
            ClientPlayNetworkHandler packet411 = Mc.client.player.networkHandler;
            boolean isPacket71 = Mc.client.player.isSneaking();
            PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket = PlayerInteractEntityC2SPacket.attack(crystal448, isPacket71);
            packet411.sendPacket((Packet)playerInteractEntityC2SPacket);
            Mc.client.player.resetLastAttackedTicks();
         }

         Sprint.isSetting75 = true;
         swingMode.swingHand(Hand.MAIN_HAND);
         if (isYaw7) {
            RotationUtils.getMovement6();
         }

         Mc.client.player.resetLastAttackedTicks();
         Managers.antiCheatManager.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
         if (crystal448 instanceof EndCrystalEntity) {
            firstIsSurroundBlock = true;
         }

         return true;
      } else {
         return false;
      }
   }

   public static boolean isCrystal4(BlockPos pos, Direction direction) {
      BlockPos position680 = pos.offset(direction);
      return blockPosDirectionBase.isPosition2(position680, direction.getOpposite(), Mc.client.world, Mc.client.player, new PosState(position680, surroundBlock8));
   }

   public static List createPosition4(BlockPos pos, double position681, int position682) {
      List list = findSurroundBlock(pos, position681, position682, null);
      Collections.reverse(list);
      return list;
   }

   /** 递归搜索的访问节点计数（每次从 Fs 进入时清零） */
   private static final ThreadLocal<int[]> SEARCH_VISITS = ThreadLocal.withInitial(() -> new int[1]);
   /** 单次搜索允许检查的节点上限：超过就当作"找不到支撑"直接放弃 */
   private static final int SEARCH_VISIT_LIMIT = 150;
   /** 递归深度上限：6 叉搜索每加一层就是 6 倍，深度 8 已经是百万级节点 */
   private static final int SEARCH_DEPTH_LIMIT = 4;
   /**
    * 每 tick 全局搜索预算。SelfTrap 之类会对每个候选方块各做一次搜索，
    * 只压单次上限还不够——整个 tick 的总量必须有个天花板，
    * 否则在"周围完全放不了方块"的地形里渲染线程会被拖到数秒。
    */
   private static int tickBudget = 600;

   /** 每个游戏刻开头重置（由 InventoryTracker 的 tick 事件调用） */
   public static void resetTickBudget() {
      tickBudget = 600;
   }

   public static List findSurroundBlock(BlockPos pos, double surroundBlock140, int surroundBlock141, List list) {
      if (tickBudget <= 0) {
         return surroundBlock9;
      }

      tickBudget--;
      int[] visits = SEARCH_VISITS.get();
      if (list == null) {
         visits[0] = 0;
      }

      // 指数级递归必须封顶：SelfTrap/Surround 这类模块在"周围完全无法放置"的地形里
      // 会把这棵搜索树走满，单次调用能把渲染线程卡住数秒。
      if (++visits[0] > SEARCH_VISIT_LIMIT) {
         return surroundBlock9;
      }

      if (surroundBlock141 > SEARCH_DEPTH_LIMIT) {
         surroundBlock141 = SEARCH_DEPTH_LIMIT;
      }

      if (surroundBlock141 <= 0) {
         return surroundBlock9;
      }

      if (list == null) {
         list = new ArrayList();
      }

      BlockPos position683 = createMovement(pos, surroundBlock140);
      if (position683 != null) {
         list.add(new PosNeedPlaceSide(position683, false));
         return list;
      }

      if (surroundBlock141 <= 1) {
         return surroundBlock9;
      }

      // 回溯式搜索：原来每个方向都 new ArrayList(list) 拷贝一份（6 叉递归下分配爆炸），
      // 现在共用同一个 list，分支失败时把这次加的节点删回去
      Direction[] directions = BoxUtils.position8;
      for (int index321 = 0; index321 < directions.length; index321++) {
         Direction direction = directions[index321];
         BlockPos position684 = pos.offset(direction);

         boolean present = false;
         for (int index322 = 0; index322 < list.size(); index322++) {
            if (((PosNeedPlaceSide)list.get(index322)).getPos().equals(position684)) {
               present = true;
               break;
            }
         }
         if (present) {
            continue;
         }

         if (!CollisionUtils.isSurroundBlock5(position684)
            || !blockPosDirectionBase.isPosition2(position684, direction.getOpposite(), Mc.client.world, Mc.client.player, new PosState(position684, surroundBlock8))) {
            continue;
         }

         if (computePosition3(position684, surroundBlock140) != null) {
            list.add(new PosNeedPlaceSide(position684, false));
            return list;
         }

         int movement135 = list.size();
         list.add(new PosNeedPlaceSide(position684, true));
         List movement136 = findSurroundBlock(position684, surroundBlock140, surroundBlock141 - 1, list);
         if (!movement136.isEmpty() && !((PosNeedPlaceSide)movement136.getLast()).needPlaceSide()) {
            return movement136;
         }

         while (list.size() > movement135) {
            list.remove(list.size() - 1);
         }
      }

      return surroundBlock9;
   }

   public static BlockPos createMovement(BlockPos pos, double movement137) {
      Direction[] directions = Direction.values();
      int movement138 = directions.length;

      for (int index323 = 0; index323 < movement138; index323++) {
         Direction direction = directions[index323];
         BlockPos packet412 = pos.offset(direction);
         if (CollisionUtils.isSurroundBlock5(packet412)
            && blockPosDirectionBase.isPosition2(packet412, direction.getOpposite(), Mc.client.world, Mc.client.player, new PosState(packet412, surroundBlock8))
            && computePosition3(packet412, movement137) != null) {
            return packet412;
         }
      }

      return null;
   }

   static Packet createPacket10(Hand hand, BlockHitResult blockHitResult, int packet413) {
      return new PlayerInteractBlockC2SPacket(hand, blockHitResult, packet413);
   }
}
