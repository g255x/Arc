package me.g255.arc.client.module.combat;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.block.BlockState;
import net.minecraft.block.FacingBlock;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientChunkManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.Items;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Property;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.WorldChunk;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.model.combat.AntiRegearBlockBreakMode;
import me.g255.arc.client.model.player.SwapMode;
import me.g255.arc.client.model.world.PosTime3;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.Multitask;
import me.g255.arc.client.module.exploit.Blink;
import me.g255.arc.client.module.player.BlockPosBoxMultitask;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.world.BlockPosBlockItemHelper;
import me.g255.arc.client.utils.world.BlockPosBlockUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class AntiRegear extends Multitask {
   private static AntiRegear INSTANCE;
   private final List list = new ArrayList();
   Setting mode = this.registerSetting(new EnumSetting("Mode", "mode", AntiRegearBlockBreakMode.Break, AntiRegearBlockBreakMode.values()));
   Setting shulkerRange = this.registerSetting(new NumberSetting("ShulkerRange", "The maximum range the shulker box can be to destory it", 0.0, 4.0, 6.0));
   Setting minePriority = this.registerSetting(new NumberSetting("MinePriority", "Priority of mining shulker", 0, 9, 10));
   Setting rotate = this.registerSetting(new BooleanSetting("Rotate", "Automatically faces towards the obsidian being placed", true, this::isRotateVisible));
   Setting placeRange = this.registerSetting(new NumberSetting("PlaceRange", "The distance of your block reach", 0.0, 4.5, 6.0, this::isPlaceRangeVisible));
   Setting breakCrystal = this.registerSetting(new BooleanSetting("BreakCrystal", "Break crystals when placing blocks", true, this::isBreakCrystalVisible));
   Setting breakRange = this.registerSetting(new NumberSetting("BreakRange", "The distance of your entity reach", 0.0, 3.0, 6.0, this::isBreakRangeVisible));
   Setting airPlace = this.registerSetting(new BooleanSetting("AirPlace", "Replace block exploit allow you place block at air", false, this::isAirPlaceVisible));
   Setting swapAction = this.registerSetting(new EnumSetting("SwapAction", "Decide which swap mode to use", SwapMode.Hotbar, SwapMode.values(), this::isSwapActionVisible));
   public static boolean currentIsCrystal;

   public AntiRegear() {
      super("AntiRegear", "Lets go to fuck enemy shulkers", ModuleCategory.COMBAT);
      INSTANCE = this;
   }

   public static AntiRegear createSetting136() {
      return INSTANCE;
   }

   @Override
   public void enable() {
      this.list.clear();
   }

   @EventListener
   public void createSetting134(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if (!Blink.isSetting41() && ((Boolean)this.breakSetting.getValue() || !client.player.isUsingItem())) {
         List setting269 = this.list;
         Predicate predicate = new Predicate() {
            @Override
            public boolean test(Object tickEntitiesPreEvent) {
               return AntiRegear.isPosition60((PosTime3)tickEntitiesPreEvent);
            }
         };
         setting269.removeIf(predicate);
         int setting270;
         if ((setting270 = ((AntiRegearBlockBreakMode)this.mode.getValue()).ordinal()) != 0) {
            if (setting270 != 1) {
               if (setting270 == 2) {
                  this.computeDistance9();
                  this.computeDistance8();
               }
            } else {
               this.computeDistance8();
            }
         } else {
            this.computeDistance9();
         }
      }
   }

   private void computeDistance8() {
      BlockPosBoxMultitask blockPosBoxMultitask = BlockPosBoxMultitask.createSetting74();
      Iterator distance59 = createEvent76().iterator();

      while (distance59.hasNext()) {
         BlockEntity blockEntity = (BlockEntity)distance59.next();
         if (blockEntity instanceof ShulkerBoxBlockEntity && !this.isDistance17(((ShulkerBoxBlockEntity)blockEntity).getPos())) {
            ClientPlayerEntity distance60 = client.player;
            Vec3d vec = ((ShulkerBoxBlockEntity)blockEntity).getPos().toCenterPos();
            if (MathHelper.sqrt((float)distance60.squaredDistanceTo(vec)) <= (Double)this.shulkerRange.getValue()
               && blockPosBoxMultitask.isSetting25(((ShulkerBoxBlockEntity)blockEntity).getPos(), (Integer)this.minePriority.getValue())) {
               return;
            }
         }
      }
   }

   private boolean isDistance17(BlockPos distance61) {
      Iterator distance62 = this.list.iterator();

      while (distance62.hasNext()) {
         if (((PosTime3)distance62.next()).getPos().equals(distance61)) {
            return true;
         }
      }

      return false;
   }

   private void computeDistance9() {
      Iterator distance63 = createEvent76().iterator();

      while (distance63.hasNext()) {
         BlockEntity blockEntity = (BlockEntity)distance63.next();
         if (blockEntity instanceof ShulkerBoxBlockEntity && !this.isDistance17(((ShulkerBoxBlockEntity)blockEntity).getPos())) {
            ClientPlayerEntity crystal148 = client.player;
            Vec3d vec = ((ShulkerBoxBlockEntity)blockEntity).getPos().toCenterPos();
            if (MathHelper.sqrt((float)crystal148.squaredDistanceTo(vec)) <= (Double)this.shulkerRange.getValue()) {
               BlockPos crystal149 = ((ShulkerBoxBlockEntity)blockEntity).getPos();
               BlockState crystal150 = ((ShulkerBoxBlockEntity)blockEntity).getCachedState();
               DirectionProperty directionProperty = FacingBlock.FACING;
               Direction direction = (Direction)crystal150.get((Property)directionProperty);
               if ((new BlockPosBlockItemHelper(crystal149.offset(direction), Items.OBSIDIAN, (Boolean)this.airPlace.getValue(), (SwapMode)this.swapAction.getValue()))
                  .isSlot15((Double)this.placeRange.getValue(), (Boolean)this.rotate.getValue(), (Boolean)this.breakCrystal.getValue(), (Double)this.breakRange.getValue())) {
                  return;
               }
            }
         }
      }
   }

   public void createCrystal36(BlockPos crystal151) {
      List crystal152 = this.list;
      PosTime3 posTime3 = new PosTime3(crystal151, System.currentTimeMillis());
      crystal152.add(posTime3);
   }

   @EventListener
   public void createEvent75(BlockPosBlockUtils blockPosBlockUtils) {
      if (blockPosBlockUtils.block instanceof ShulkerBoxBlock) {
         this.createCrystal36(blockPosBlockUtils.pos);
      }
   }

   public static List createEvent76() {
      ArrayList arrayList = new ArrayList();

      for (int event751 = -2; event751 < 2; event751++) {
         for (int position120 = -2; position120 < 2; position120++) {
            ClientChunkManager position121 = client.world.getChunkManager();
            ClientPlayerEntity position122 = client.player;
            ClientChunkManager clientChunkManager = position121;
            int entity26 = (int)position122.getX() / 16 + event751;
            int entity27 = (int)client.player.getZ() / 16 + position120;
            int entity28 = entity26;
            WorldChunk worldChunk = clientChunkManager.getWorldChunk(entity28, entity27);
            if (worldChunk != null) {
               ArrayList timestamp18 = arrayList;
               Collection collection = worldChunk.getBlockEntities().values();
               timestamp18.addAll(collection);
            }
         }
      }

      return arrayList;
   }

   static boolean isPosition60(PosTime3 posTime3) {
      if (System.currentTimeMillis() - posTime3.getTime() > 200L) {
         ClientWorld slot272 = client.world;
         BlockPos slot273 = posTime3.getPos();
         if (!(slot272.getBlockState(slot273).getBlock() instanceof ShulkerBoxBlock)) {
            return true;
         }
      }

      return false;
   }

   private Boolean isSwapActionVisible() {
      boolean oldIsSlot;
      if (this.mode.getValue() == AntiRegearBlockBreakMode.Block) {
         oldIsSlot = true;
      } else {
         oldIsSlot = false;
      }

      return oldIsSlot;
   }

   private Boolean isAirPlaceVisible() {
      boolean otherIsRange;
      if (this.mode.getValue() == AntiRegearBlockBreakMode.Block) {
         otherIsRange = true;
      } else {
         otherIsRange = false;
      }

      return otherIsRange;
   }

   private Boolean isBreakRangeVisible() {
      boolean isCrystal50;
      if (this.mode.getValue() == AntiRegearBlockBreakMode.Block) {
         isCrystal50 = true;
      } else {
         isCrystal50 = false;
      }

      return isCrystal50;
   }

   private Boolean isBreakCrystalVisible() {
      boolean isCrystal51;
      if (this.mode.getValue() == AntiRegearBlockBreakMode.Block) {
         isCrystal51 = true;
      } else {
         isCrystal51 = false;
      }

      return isCrystal51;
   }

   private Boolean isPlaceRangeVisible() {
      boolean nextIsRange;
      if (this.mode.getValue() == AntiRegearBlockBreakMode.Block) {
         nextIsRange = true;
      } else {
         nextIsRange = false;
      }

      return nextIsRange;
   }

   private Boolean isRotateVisible() {
      boolean isBlock;
      if (this.mode.getValue() == AntiRegearBlockBreakMode.Block) {
         isBlock = true;
      } else {
         isBlock = false;
      }

      return isBlock;
   }
}
