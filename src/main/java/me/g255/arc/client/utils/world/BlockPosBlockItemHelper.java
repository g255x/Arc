package me.g255.arc.client.utils.world;

import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.function.BooleanBiFunction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import me.g255.arc.client.Mc;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.player.SwapMode;
import me.g255.arc.client.module.player.AirPlace;
import me.g255.arc.client.module.render.PlaceEcho;
import me.g255.arc.client.utils.player.StackSlotHelper;

public class BlockPosBlockItemHelper {
   public boolean isModule99;
   public BlockPos pos;
   public Item item;
   public List list;
   public Predicate predicate;
   public boolean isModule100;
   public SwapMode swapMode;
   public boolean currentIsSlot;
   public BlockItem blockItem;
   public StackSlotHelper stackSlotHelper;
   public Direction direction;
   public Direction firstSlot;
   public boolean lastIsSlot;
   public boolean currentIsSurroundBlock;
   public boolean lastIsSurroundBlock;
   public boolean firstIsSlot;
   private static final long lastSlot = 0L;

   public BlockPosBlockItemHelper(BlockPos slot620, Item slot621, boolean isSlot44, SwapMode swapMode2) {
      this.isModule99 = PlacementUtils.newIsPosition;
      this.pos = slot620;
      this.item = slot621;
      this.isModule100 = isSlot44;
      this.swapMode = swapMode2;
   }

   public BlockPosBlockItemHelper(BlockPos slot622, List slot623, boolean isSlot45, SwapMode swapMode2) {
      this.isModule99 = PlacementUtils.newIsPosition;
      this.pos = slot622;
      this.list = slot623;
      this.isModule100 = isSlot45;
      this.swapMode = swapMode2;
   }

   public BlockPosBlockItemHelper(BlockPos slot624, Predicate predicate2, boolean isSlot46, SwapMode swapMode2) {
      this.isModule99 = PlacementUtils.newIsPosition;
      this.pos = slot624;
      this.predicate = predicate2;
      this.isModule100 = isSlot46;
      this.swapMode = swapMode2;
   }

   public boolean isSlot13() {
      boolean isSlot47;
      if (!this.lastIsSlot || !this.currentIsSurroundBlock || !this.currentIsSlot && !this.lastIsSurroundBlock || !this.stackSlotHelper.isSlotValid() || this.firstSlot == null && this.direction == null) {
         isSlot47 = false;
      } else {
         isSlot47 = true;
      }

      return isSlot47;
   }

   public boolean isSurroundBlock8(double surroundBlock117, boolean isSurroundBlock30) {
      this.currentIsSlot = isSurroundBlock30 && Managers.antiCheatManager.isEvent10();
      this.lastIsSlot = CollisionUtils.isSurroundBlock6(this.pos, false, null);
      this.firstSlot = PlacementUtils.computePosition3(this.pos, surroundBlock117);
      this.direction = !this.isModule100 && !AirPlace.createSetting62().isEnabled() ? null : PlacementUtils.computeDistance(this.pos, surroundBlock117);
      if (this.predicate != null) {
         this.stackSlotHelper = new StackSlotHelper(this.predicate, this.swapMode).findTargetSlot();
         BlockItem blockItem2;
         if (this.stackSlotHelper.stack != null && this.stackSlotHelper.stack.getItem() instanceof BlockItem) {
            blockItem2 = (BlockItem)this.stackSlotHelper.stack.getItem();
         } else {
            blockItem2 = (BlockItem)Items.OBSIDIAN;
         }

         this.blockItem = blockItem2;
         this.currentIsSurroundBlock = this.isPosition51(this.blockItem.getBlock().getDefaultState(), this.pos, ShapeContext.absent(), false);
         this.lastIsSurroundBlock = this.isPosition51(this.blockItem.getBlock().getDefaultState(), this.pos, ShapeContext.absent(), true);
      } else if (this.list != null) {
         Iterator surroundBlock118 = this.list.iterator();

         while (surroundBlock118.hasNext()) {
            Item surroundBlock119 = ((Block)surroundBlock118.next()).asItem();
            this.stackSlotHelper = new StackSlotHelper(surroundBlock119, this.swapMode).findTargetSlot();
            if (this.stackSlotHelper.isSlotValid()) {
               BlockItem blockItem3;
               if (surroundBlock119 instanceof BlockItem) {
                  blockItem3 = (BlockItem)surroundBlock119;
               } else {
                  blockItem3 = (BlockItem)Items.OBSIDIAN;
               }

               this.blockItem = blockItem3;
               this.currentIsSurroundBlock = this.isPosition51(this.blockItem.getBlock().getDefaultState(), this.pos, ShapeContext.absent(), false);
               this.lastIsSurroundBlock = this.isPosition51(this.blockItem.getBlock().getDefaultState(), this.pos, ShapeContext.absent(), true);
               break;
            }
         }

         if (!this.stackSlotHelper.isSlotValid()) {
            this.blockItem = (BlockItem)Items.OBSIDIAN;
            this.currentIsSurroundBlock = this.isPosition51(this.blockItem.getBlock().getDefaultState(), this.pos, ShapeContext.absent(), false);
            this.lastIsSurroundBlock = this.isPosition51(this.blockItem.getBlock().getDefaultState(), this.pos, ShapeContext.absent(), true);
         }
      } else {
         this.stackSlotHelper = new StackSlotHelper(this.item, this.swapMode).findTargetSlot();
         BlockItem blockItem4;
         if (this.item instanceof BlockItem) {
            blockItem4 = (BlockItem)this.item;
         } else {
            blockItem4 = (BlockItem)Items.OBSIDIAN;
         }

         this.blockItem = blockItem4;
         this.currentIsSurroundBlock = this.isPosition51(this.blockItem.getBlock().getDefaultState(), this.pos, ShapeContext.absent(), false);
         this.lastIsSurroundBlock = this.isPosition51(this.blockItem.getBlock().getDefaultState(), this.pos, ShapeContext.absent(), true);
      }

      return this.lastIsSlot && this.currentIsSurroundBlock && (this.currentIsSlot || this.lastIsSurroundBlock) && this.stackSlotHelper.isSlotValid() && (this.firstSlot != null || this.direction != null);
   }

   public boolean isSlot14(double slot625, boolean isSlot48) {
      boolean isSlot49;
      if (isSlot48 && Managers.antiCheatManager.isEvent10()) {
         isSlot49 = true;
      } else {
         isSlot49 = false;
      }

      this.currentIsSlot = isSlot49;
      this.lastIsSlot = true;
      this.firstSlot = PlacementUtils.computeDistance2(this.pos, slot625);
      Direction slot626;
      if (!this.isModule100 && !AirPlace.createSetting62().isEnabled()) {
         slot626 = null;
      } else {
         slot626 = PlacementUtils.computeDistance(this.pos, slot625);
      }

      this.direction = slot626;
      if (this.predicate != null) {
         this.stackSlotHelper = new StackSlotHelper(this.predicate, this.swapMode).findTargetSlot();
         Item surroundBlock120 = this.item;
         BlockItem blockItem2;
         if (surroundBlock120 instanceof BlockItem) {
            blockItem2 = (BlockItem)surroundBlock120;
         } else {
            blockItem2 = (BlockItem)Items.OBSIDIAN;
         }

         this.blockItem = blockItem2;
         this.currentIsSurroundBlock = this.isPosition51(this.blockItem.getBlock().getDefaultState(), this.pos, ShapeContext.absent(), false);
         this.lastIsSurroundBlock = this.isPosition51(this.blockItem.getBlock().getDefaultState(), this.pos, ShapeContext.absent(), true);
      } else if (this.list == null) {
         this.stackSlotHelper = new StackSlotHelper(this.item, this.swapMode).findTargetSlot();
         this.blockItem = (BlockItem)Items.OBSIDIAN;
         this.currentIsSurroundBlock = this.isPosition51(this.blockItem.getBlock().getDefaultState(), this.pos, ShapeContext.absent(), false);
         this.lastIsSurroundBlock = this.isPosition51(this.blockItem.getBlock().getDefaultState(), this.pos, ShapeContext.absent(), true);
      } else {
         Iterator surroundBlock121 = this.list.iterator();

         while (surroundBlock121.hasNext()) {
            Item surroundBlock122 = ((Block)surroundBlock121.next()).asItem();
            this.stackSlotHelper = new StackSlotHelper(surroundBlock122, this.swapMode).findTargetSlot();
            if (this.stackSlotHelper.isSlotValid()) {
               BlockItem blockItem3;
               if (surroundBlock122 instanceof BlockItem) {
                  blockItem3 = (BlockItem)surroundBlock122;
               } else {
                  blockItem3 = (BlockItem)Items.OBSIDIAN;
               }

               this.blockItem = blockItem3;
               this.currentIsSurroundBlock = this.isPosition51(this.blockItem.getBlock().getDefaultState(), this.pos, ShapeContext.absent(), false);
               this.lastIsSurroundBlock = this.isPosition51(this.blockItem.getBlock().getDefaultState(), this.pos, ShapeContext.absent(), true);
               break;
            }
         }

         if (!this.stackSlotHelper.isSlotValid()) {
            this.currentIsSurroundBlock = this.isPosition51(Blocks.OBSIDIAN.getDefaultState(), this.pos, ShapeContext.absent(), false);
            this.lastIsSurroundBlock = this.isPosition51(Blocks.OBSIDIAN.getDefaultState(), this.pos, ShapeContext.absent(), true);
         }
      }

      if (!this.currentIsSurroundBlock || !this.currentIsSlot && !this.lastIsSurroundBlock || !this.stackSlotHelper.isSlotValid() || this.firstSlot == null && this.direction == null) {
         isSlot49 = false;
      } else {
         isSlot49 = true;
      }

      return isSlot49;
   }

   public boolean isSlot15(double slot627, boolean isSlot50, boolean isSlot51, double slot628) {
      if (!this.isSurroundBlock8(slot627, isSlot51)) {
         return false;
      }

      if (!this.lastIsSurroundBlock) {
         BlockState position486 = this.blockItem.getBlock().getDefaultState();
         ClientWorld position487 = Mc.client.world;
         BlockPos position488 = this.pos;
         ShapeContext shapeContext = ShapeContext.absent();
         BlockPos position489 = position488;
         ClientWorld world2 = position487;
         VoxelShape voxelShape = position486.getCollisionShape((BlockView)world2, position489, shapeContext);
         VoxelShape voxelShape2 = voxelShape;
         double slot629 = this.pos.getX();
         double slot630 = this.pos.getZ();
         double slot631 = this.pos.getY();
         double slot632 = slot629;
         Entity slot633 = this.computeBox2(voxelShape2.offset(slot632, slot631, slot630), true);
         if (slot633 != null && (!isSlot51 || !PlacementUtils.isYaw3(slot633, slot628, isSlot50))) {
            return false;
         }
      }

      int slot634 = Managers.inventoryTracker.getSelectedSlot();
      this.stackSlotHelper.swapToSlot(slot634);
      if (this.firstSlot != null) {
         PlacementUtils.createPacket9(this.pos, this.firstSlot, Hand.MAIN_HAND, this.isModule99, isSlot50);
      } else if (this.direction != null) {
         PlacementUtils.createPacket8(this.pos, this.direction, Hand.MAIN_HAND, this.isModule99, isSlot50);
      }

      this.stackSlotHelper.swapToSlotWithMode(slot634);
      this.computeSlot23();
      return true;
   }

   public void computeSlot22(boolean isSlot52, boolean isSlot53, double slot635) {
      if ((this.firstSlot != null || this.direction != null) && this.stackSlotHelper != null && this.stackSlotHelper.isSlotValid()) {
         if (!this.lastIsSurroundBlock) {
            BlockState slot636 = this.blockItem.getBlock().getDefaultState();
            ClientWorld slot637 = Mc.client.world;
            BlockPos slot638 = this.pos;
            ShapeContext shapeContext = ShapeContext.absent();
            BlockPos slot639 = slot638;
            ClientWorld world2 = slot637;
            VoxelShape voxelShape = slot636.getCollisionShape((BlockView)world2, slot639, shapeContext);
            VoxelShape voxelShape2 = voxelShape;
            double slot640 = this.pos.getX();
            double slot641 = this.pos.getZ();
            double slot642 = this.pos.getY();
            double slot643 = slot640;
            Entity slot644 = this.computeBox2(voxelShape2.offset(slot643, slot642, slot641), true);
            if (slot644 != null && (!isSlot53 || !PlacementUtils.isYaw3(slot644, slot635, isSlot52))) {
               return;
            }
         }

         int slot645 = Managers.inventoryTracker.getSelectedSlot();
         this.stackSlotHelper.swapToSlot(slot645);
         if (this.firstSlot != null) {
            PlacementUtils.createPacket9(this.pos, this.firstSlot, Hand.MAIN_HAND, this.isModule99, isSlot52);
         } else if (this.direction != null) {
            PlacementUtils.createPacket8(this.pos, this.direction, Hand.MAIN_HAND, this.isModule99, isSlot52);
         }

         this.stackSlotHelper.swapToSlotWithMode(slot645);
         this.computeSlot23();
      }
   }

   public boolean isSlot16(double slot646, boolean isSlot54, boolean isSlot55, double slot647) {
      if (!this.isSlot14(slot646, isSlot55)) {
         return false;
      }

      if (!this.lastIsSurroundBlock) {
         BlockState position490 = this.blockItem.getBlock().getDefaultState();
         ClientWorld position491 = Mc.client.world;
         BlockPos position492 = this.pos;
         ShapeContext shapeContext = ShapeContext.absent();
         BlockPos position493 = position492;
         ClientWorld world2 = position491;
         VoxelShape voxelShape = position490.getCollisionShape((BlockView)world2, position493, shapeContext);
         VoxelShape voxelShape2 = voxelShape;
         double slot648 = this.pos.getX();
         double slot649 = this.pos.getZ();
         double slot650 = this.pos.getY();
         double slot651 = slot648;
         Entity slot652 = this.computeBox2(voxelShape2.offset(slot651, slot650, slot649), true);
         if (slot652 != null && (!isSlot55 || !PlacementUtils.isYaw3(slot652, slot647, isSlot54))) {
            return false;
         }
      }

      int slot653 = Managers.inventoryTracker.getSelectedSlot();
      this.stackSlotHelper.swapToSlot(slot653);
      if (this.firstSlot != null) {
         PlacementUtils.createPacket9(this.pos, this.firstSlot, Hand.MAIN_HAND, this.isModule99, isSlot54);
      } else if (this.direction != null) {
         PlacementUtils.createPacket8(this.pos, this.direction, Hand.MAIN_HAND, this.isModule99, isSlot54);
      }

      this.stackSlotHelper.swapToSlotWithMode(slot653);
      this.computeSlot23();
      return true;
   }

   public void computeSlot23() {
      if (!PlacementUtils.isPosition7(this.blockItem.getBlock().getDefaultState(), this.pos)) {
         BlockPos slot654 = this.pos;
         PlacementUtils.surroundBlock7.add(slot654);
      }

      if (!this.firstIsSlot) {
         PlaceEcho.createSetting32().createPosition6(this.pos);
      }
   }

   boolean isPosition51(BlockState state, BlockPos position494, ShapeContext shapeContext, boolean isPosition101) {
      if (isPosition101) {
      }

      ClientWorld world2 = Mc.client.world;
      VoxelShape voxelShape = state.getCollisionShape((BlockView)world2, position494, shapeContext);
      if (!voxelShape.isEmpty()) {
         VoxelShape position495 = voxelShape;
         double position496 = position494.getX();
         double position497 = position494.getZ();
         double position498 = position494.getY();
         double offset59 = position496;
         if (this.computeBox2(position495.offset(offset59, position498, position497), isPosition101) != null) {
            return false;
         }
      }

      return true;
   }

   Entity computeBox2(VoxelShape voxelShape, boolean newIsBox) {
      if (voxelShape.isEmpty()) {
         return null;
      }

      List list = newIsBox ? this.createPosition34(voxelShape.getBoundingBox()) : this.createPosition33(voxelShape.getBoundingBox());
      Iterator box65 = list.iterator();
      while (box65.hasNext()) {
         Entity box66 = (Entity)box65.next();
         if (!box66.isRemoved() && box66.intersectionChecked && VoxelShapes.matchesAnywhere(voxelShape, VoxelShapes.cuboid(box66.getBoundingBox()), BooleanBiFunction.AND)) {
            return box66;
         }
      }

      return null;
   }

   List createPosition33(Box box) {
      ClientWorld position499 = Mc.client.world;
      Predicate predicate2 = new Predicate() {
         @Override
         public boolean test(Object box) {
            return BlockPosBlockItemHelper.isCrystal21((Entity)box);
         }
      };
      return position499.getOtherEntities((Entity)null, box, predicate2);
   }

   List createPosition34(Box box) {
      ClientWorld crystal444 = Mc.client.world;
      Predicate predicate2 = new Predicate() {
         @Override
         public boolean test(Object box) {
            return BlockPosBlockItemHelper.isCrystal20((Entity)box);
         }
      };
      return crystal444.getOtherEntities((Entity)null, box, predicate2);
   }

   static boolean isCrystal20(Entity crystal445) {
      return crystal445 instanceof EndCrystalEntity;
   }

   static boolean isCrystal21(Entity crystal446) {
      boolean isCrystal125;
      if (!crystal446.isSpectator() && !(crystal446 instanceof EndCrystalEntity)) {
         isCrystal125 = true;
      } else {
         isCrystal125 = false;
      }

      return isCrystal125;
   }
}
