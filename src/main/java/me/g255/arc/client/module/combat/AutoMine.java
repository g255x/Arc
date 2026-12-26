package me.g255.arc.client.module.combat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import net.minecraft.block.AirBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FireBlock;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Position;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.BlockPos.Mutable;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.combat.AutoMineWhitelistBlacklistMode;
import me.g255.arc.client.model.combat.TargetPriority;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.Multitask;
import me.g255.arc.client.module.exploit.Blink;
import me.g255.arc.client.module.player.BlockPosBoxMultitask;
import me.g255.arc.client.setting.BlockListSetting;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.combat.TargetUtils;
import me.g255.arc.client.utils.render.WorldUtils;
import me.g255.arc.client.utils.world.BlockUtils;
import me.g255.arc.client.utils.world.BoxEntityUtils;
import me.g255.arc.client.utils.world.BoxUtils;
import me.g255.arc.client.utils.world.PlayerBlockPosHelper;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class AutoMine extends Multitask {
   private static AutoMine INSTANCE;
   private final List list = new ArrayList();
   private final List anchor11 = new ArrayList();
   Setting selection = this.registerSetting(new EnumSetting("Selection", "How to use the blocks setting", AutoMineWhitelistBlacklistMode.AUTOMINEWHITELISTBLACKLISTMODE, AutoMineWhitelistBlacklistMode.values()));
   Setting whitelist = this.registerSetting(
      new BlockListSetting("Whitelist", "Valid block whitelist", 
         Blocks.OBSIDIAN,
         Blocks.CRYING_OBSIDIAN,
         Blocks.ANCIENT_DEBRIS,
         Blocks.NETHERITE_BLOCK,
         Blocks.RESPAWN_ANCHOR,
         Blocks.ANVIL,
         Blocks.ENCHANTING_TABLE,
         Blocks.ENDER_CHEST,
         Blocks.BEACON
      )
   );
   Setting blacklist = this.registerSetting(new BlockListSetting("Blacklist", "Valid block blacklist", Blocks.COBWEB));
   Setting targetRange = this.registerSetting(new NumberSetting("TargetRange", "The maximum range the entity can be to attack it", 0.0, 5.0, 8.0));
   Setting mineRange = this.registerSetting(new NumberSetting("MineRange", "The maximum range the block can be to break it", 0.0, 4.0, 6.0));
   Setting sort = this.registerSetting(new EnumSetting("Sort", "How to filter targets within range", TargetPriority.ClosestAngle, TargetPriority.values()));
   Setting wait = this.registerSetting(new BooleanSetting("Wait", "Waiting for mining to finish", false));
   Setting burrow = this.registerSetting(new BooleanSetting("Burrow", "Auto mine enemy's burrow", true));
   Setting prevSurroundBlock = this.registerSetting(new BooleanSetting("Face", "Auto mine enemy's face", false));
   Setting surround = this.registerSetting(new BooleanSetting("Surround", "Auto mine enemy's surround", true));
   Setting checkSelf = this.registerSetting(new BooleanSetting("CheckSelf", "Skip your surround block", false, this::isCheckSelfVisible));
   Setting friendSync = this.registerSetting(new BooleanSetting("FriendSync", "Skip the target block when friends mine", false, AutoMine::isFriendSyncVisible));
   Setting priority = this.registerSetting(new NumberSetting("Priority", "Priority of mining", 0, 5, 10));
   BlockPos pos = null;
   private Entity entity;

   public AutoMine() {
      super("AutoMine", "Auto mine target blocks", ModuleCategory.COMBAT);
      INSTANCE = this;
   }

   public static AutoMine createMineTarget3() {
      return INSTANCE;
   }

   private static List createMineTarget4(Vec3d vec) {
      Mutable mineTarget34 = new Mutable(vec.getX() + 0.25, vec.getY(), vec.getZ() + 0.25);
      Mutable mutable = new Mutable(vec.getX() - 0.25, vec.getY(), vec.getZ() - 0.25);
      mineTarget34 = mineTarget34;
      Mutable mineTarget35 = mutable;
      mutable = new Mutable(vec.getX() + 0.25, vec.getY(), vec.getZ() - 0.25);
      Mutable mutable2 = mineTarget35;
      mineTarget34 = mineTarget34;
      mineTarget35 = mutable2;
      Mutable position127 = mutable;
      Mutable mutable3 = new Mutable(vec.getX() - 0.25, vec.getY(), vec.getZ() + 0.25);
      mutable = position127;
      mutable2 = mineTarget35;
      return List.of(mineTarget34, mutable2, mutable, mutable3);
   }

   private static List createDistance6(Vec3d vec) {
      return BoxUtils.createPosition46(new Box(vec.getX() - 0.25, vec.getY() + 1.5, vec.getZ() - 0.25, vec.getX() + 0.25, vec.getY() + 1.5, vec.getZ() + 0.25));
   }

   double createDistance7(BlockPos distance81) {
      Vec3d vec = client.player.getPos();
      return distance81.getSquaredDistance((Position)vec);
   }

   @Override
   public void enable() {
      this.entity = null;
      this.list.clear();
      this.anchor11.clear();
   }

   public Entity getEntity() {
      return this.entity;
   }

   @EventListener
   public void createMineTarget5(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if (!Blink.isSetting41()) {
         BlockPosBoxMultitask blockPosBoxMultitask = BlockPosBoxMultitask.createSetting74();
         final AutoMine autoMine = this;
         TargetUtils.createTarget7(this.anchor11, new Predicate() {
            @Override
            public boolean test(Object tickEntitiesPreEvent) {
               return autoMine.isMineTarget3((Entity)tickEntitiesPreEvent);
            }
         }, (TargetPriority)this.sort.getValue(), 1);
         if (!this.anchor11.isEmpty()) {
            this.entity = (Entity)this.anchor11.getFirst();
            if ((Boolean)this.wait.getValue() && blockPosBoxMultitask.blockPosPlayerHelper2 != null && blockPosBoxMultitask.blockPosPlayerHelper != null) {
               BlockPos mineTarget36 = blockPosBoxMultitask.blockPosPlayerHelper.pos;
               if (!blockPosBoxMultitask.blockPosPlayerHelper2.pos.equals(mineTarget36)) {
                  BlockPos mineTarget37 = blockPosBoxMultitask.blockPosPlayerHelper.pos;
                  if (!client.world.isAir(mineTarget37)) {
                     return;
                  }
               }
            }

            if ((Boolean)this.breakSetting.getValue() || !client.player.isUsingItem()) {
               if ((Boolean)this.burrow.getValue()) {
                  Iterator setting299 = createMineTarget4(this.entity.getPos()).iterator();

                  while (setting299.hasNext()) {
                     Object setting300 = setting299.next();
                     if (this.isPosition48((BlockPos)setting300)) {
                        int setting301 = (Integer)this.priority.getValue();
                        if (blockPosBoxMultitask.isSetting25((BlockPos)setting300, setting301)) {
                           return;
                        }
                     }
                  }
               }

               if ((Boolean)this.prevSurroundBlock.getValue()) {
                  Iterator position128 = createDistance6(this.entity.getPos()).iterator();

                  while (position128.hasNext()) {
                     Object surroundBlock39 = position128.next();
                     if (this.isPosition48((BlockPos)surroundBlock39)) {
                        int surroundBlock40 = (Integer)this.priority.getValue();
                        if (blockPosBoxMultitask.isSetting25((BlockPos)surroundBlock39, surroundBlock40)) {
                           return;
                        }
                     }
                  }
               }

               if ((Boolean)this.surround.getValue()
                  && (this.entity.isOnGround() || this.entity.prevY == this.entity.getY())
                  && BlockUtils.isAnchor2(this.entity.getBlockPos())) {
                  this.list.clear();
                  List surroundBlock41 = WorldUtils.createPosition10(this.entity.getPos());
                  Iterator surroundBlock42 = surroundBlock41.iterator();

                  while (surroundBlock42.hasNext()) {
                     Object surroundBlock43 = surroundBlock42.next();
                     Direction[] directions = BoxUtils.position9;
                     int surroundBlock44 = directions.length;
                     int position129 = 0;

                     do {
                        Direction direction = directions[position129];
                        BlockPos position130 = ((BlockPos)surroundBlock43).offset(direction);
                        if (!(Boolean)this.checkSelf.getValue()) {
                           if (!surroundBlock41.contains(position130) && this.isSurroundBlock7(position130, false)) {
                              this.list.add(position130);
                           }
                        } else if (!surroundBlock41.contains(position130) && this.isSurroundBlock7(position130, true)) {
                           this.list.add(position130);
                        } else if (this.list.isEmpty() && !surroundBlock41.contains(position130) && this.isSurroundBlock7(position130, false)) {
                           this.list.add(position130);
                        }
                     } while (++position129 < 4);
                  }

                  if (!this.list.isEmpty()) {
                     if (this.pos != null) {
                        BlockPos position131 = this.pos;
                        if (this.list.contains(position131)) {
                           blockPosBoxMultitask.isSetting26(this.pos, (Integer)this.priority.getValue());
                           this.pos = null;
                           return;
                        }
                     }

                     if (blockPosBoxMultitask.blockPosPlayerHelper2 != null) {
                        BlockPos mineTarget38 = blockPosBoxMultitask.blockPosPlayerHelper2.pos;
                        if (this.list.contains(mineTarget38)) {
                           return;
                        }
                     }

                     List mineTarget39 = this.list;
                     final AutoMine autoMine2 = this;
                     Comparator comparator = Comparator.comparingDouble(new ToDoubleFunction() {
                        @Override
                        public double applyAsDouble(Object tickEntitiesPreEvent) {
                           return autoMine2.createDistance7((BlockPos)tickEntitiesPreEvent);
                        }
                     });
                     mineTarget39.sort(comparator);
                     Object mineTarget40 = this.list.getFirst();
                     if (this.list.size() >= 2 && blockPosBoxMultitask.blockPosPlayerHelper == null) {
                        Object mineTarget41 = this.list.get(1);
                        int event765 = (Integer)this.priority.getValue();
                        blockPosBoxMultitask.isSetting26((BlockPos)mineTarget41, event765);
                        this.pos = (BlockPos)mineTarget40;
                     } else {
                        int position132 = (Integer)this.priority.getValue();
                        blockPosBoxMultitask.isSetting26((BlockPos)mineTarget40, position132);
                     }
                  }
               }

            }
         } else {
            this.entity = null;
         }
      }
   }

   @Override
   public String getModuleInfo() {
      return this.entity != null ? this.entity.getName().getString() : super.getModuleInfo();
   }

   private boolean isSurroundBlock7(BlockPos surroundBlock45, boolean isSurroundBlock22) {
      ClientWorld surroundBlock46 = client.world;
      BlockPos surroundBlock47 = surroundBlock45.down();
      Block block2 = surroundBlock46.getBlockState(surroundBlock47).getBlock();
      Block block3 = client.world.getBlockState(surroundBlock45).getBlock();
      if (block2 == Blocks.BEDROCK || block2 == Blocks.OBSIDIAN) {
         Vec3d vec = client.player.getEyePos();
         Vec3d surroundBlock48 = surroundBlock45.toCenterPos();
         if (vec.distanceTo(surroundBlock48) <= (Double)this.mineRange.getValue()
            && (block3 instanceof AirBlock || block3 instanceof FireBlock || this.isPosition48(surroundBlock45))
            && !this.isMineTarget2(new Box(surroundBlock45.getX(), surroundBlock45.getY(), surroundBlock45.getZ(), surroundBlock45.getX() + 1, surroundBlock45.getY() + 2, surroundBlock45.getZ() + 1))
            && (!isSurroundBlock22 || !WorldUtils.isPosition18(client.player, surroundBlock45, true, true) || this.isPosition49())) {
            return true;
         }
      }

      return false;
   }

   private boolean isPosition49() {
      BlockPos position133 = WorldUtils.createPosition8(client.player, false);
      if (BlockUtils.isPosition24(position133)) {
         return true;
      }

      boolean isPosition76;
      if (BlockUtils.isPosition26(position133) && !Managers.breakManager.isDistance9(position133)) {
         isPosition76 = true;
      } else {
         isPosition76 = false;
      }

      return isPosition76;
   }

   private boolean isMineTarget2(Box box) {
      return BoxEntityUtils.isBox8(box, new Predicate() {
         @Override
         public boolean test(Object box) {
            return AutoMine.isCrystal17((Entity)box);
         }
      });
   }

   boolean isMineTarget3(Entity mineTarget42) {
      if (mineTarget42 instanceof PlayerEntity) {
         ClientPlayerEntity mineTarget43 = client.player;
         if (!mineTarget42.equals(mineTarget43)) {
            Entity mineTarget44 = client.cameraEntity;
            if (!mineTarget42.equals(mineTarget44)) {
               if (!((PlayerEntity)mineTarget42).isDead() && mineTarget42.isAlive()) {
                  if (client.player.distanceTo(mineTarget42) > (Double)this.targetRange.getValue()) {
                     return false;
                  }

                  if (((PlayerEntity)mineTarget42).isCreative()) {
                     return false;
                  }

                  boolean prevIsFriend;
                  if (!Managers.friendManager.isColor21((PlayerEntity)mineTarget42)) {
                     prevIsFriend = true;
                  } else {
                     prevIsFriend = false;
                  }

                  return prevIsFriend;
               }

               return false;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public boolean isPosition48(BlockPos friend16) {
      Block block2 = client.world.getBlockState(friend16).getBlock();
      if (block2 instanceof AirBlock) {
         return false;
      }

      if (!block2.getDefaultState().getFluidState().isEmpty()) {
         return false;
      }

      if (this.selection.getValue() == AutoMineWhitelistBlacklistMode.Blacklist) {
         boolean otherIsBlock;
         if (!((List)this.blacklist.getValue()).contains(block2)) {
            otherIsBlock = true;
         } else {
            otherIsBlock = false;
         }

         return otherIsBlock;
      } else {
         if (this.selection.getValue() == AutoMineWhitelistBlacklistMode.Whitelist) {
            return ((List)this.whitelist.getValue()).contains(block2);
         }

         if ((Boolean)this.friendSync.getValue()) {
            Iterator friend17 = Managers.breakManager.concurrentHashMap.values().iterator();

            while (friend17.hasNext()) {
               PlayerBlockPosHelper playerBlockPosHelper = (PlayerBlockPosHelper)friend17.next();
               PlayerEntity friend18 = playerBlockPosHelper.createPosition7();
               if (friend18 != null && playerBlockPosHelper.pos.equals(friend16) && Managers.friendManager.isColor21(friend18)) {
                  return false;
               }
            }
         }

         return true;
      }
   }

   static boolean isCrystal17(Entity crystal273) {
      boolean isCrystal98;
      if (!crystal273.isSpectator() && !(crystal273 instanceof ItemEntity) && !(crystal273 instanceof EndCrystalEntity)) {
         isCrystal98 = true;
      } else {
         isCrystal98 = false;
      }

      return isCrystal98;
   }

   private static Boolean isFriendSyncVisible() {
      return true;
   }

   private Boolean isCheckSelfVisible() {
      return (Boolean)this.surround.getValue();
   }
}
