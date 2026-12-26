package me.g255.arc.client.module.combat;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.minecraft.block.LadderBlock;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.player.SwapMode;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.Multitask;
import me.g255.arc.client.module.exploit.Blink;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.player.StackSlotHelper;
import me.g255.arc.client.utils.render.WorldUtils;
import me.g255.arc.client.utils.world.BoxUtils;
import me.g255.arc.client.utils.world.PlacementUtils;
import me.g255.arc.client.utils.world.PlayerBlockPosHelper;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Blocker extends Multitask {
   private static final Set oldSurroundBlock = new HashSet();
   Setting delay = this.registerSetting(new NumberSetting("Delay", "Delay, in ticks, between placements", 0, 0, 20));
   Setting swapAction = this.registerSetting(new EnumSetting("SwapAction", "Decide which swap mode to use", SwapMode.Hotbar, SwapMode.values()));
   Setting booleanSetting1_1 = this.registerSetting(new BooleanSetting("Rotate", "Automatically faces towards the obsidian being placed", true));
   Setting numberSetting1 = this.registerSetting(new NumberSetting("Progress", "Mining progress to active blocker", 0.0, 0.9, 1.0));
   Setting booleanSetting2_1 = this.registerSetting(new BooleanSetting("GroundOnly", "Works only when you are standing on blocks", false));
   Setting pauseOnFlying = this.registerSetting(new BooleanSetting("PauseOnFlying", "Pauses the current process while you are flying", false));
   Setting pauseInFluid = this.registerSetting(new BooleanSetting("PauseInFluid", "Pauses the current process while you are swimming", false));
   Setting surroundOnly = this.registerSetting(new BooleanSetting("SurroundOnly", "Only working when surround/selftrap toggled on", true));
   private int crystal25;

   public Blocker() {
      super("Blocker", "Magic to prevents crystals", ModuleCategory.COMBAT);
   }

   @EventListener
   private void createCrystal9(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if (this.crystal25 <= 0) {
         if (!Blink.isSetting41()) {
            if ((Boolean)this.booleanSetting2_1.getValue() && !client.player.isOnGround()) {
               ClientWorld crystal275 = client.world;
               BlockPos pos = client.player.getBlockPos();
               if (!(crystal275.getBlockState(pos).getBlock() instanceof LadderBlock)) {
                  return;
               }
            }

            if ((!(Boolean)this.pauseOnFlying.getValue() || !client.player.isFallFlying())
               && (!(Boolean)this.pauseInFluid.getValue() || !client.player.isInFluid())
               && ((Boolean)this.breakSetting.getValue() || !client.player.isUsingItem())
               && (!(Boolean)this.surroundOnly.getValue() || Surround.createCrystal37().isEnabled() || SelfTrap.createCrystal13().isEnabled())) {
               StackSlotHelper stackSlotHelper = new StackSlotHelper(Items.FIREWORK_ROCKET, (SwapMode)this.swapAction.getValue()).findTargetSlot();
               if (stackSlotHelper.isSlotValid()) {
                  this.computePosition17();
                  int crystal276 = Managers.inventoryTracker.getSelectedSlot();
                  Iterator crystal277 = oldSurroundBlock.iterator();

                  label70:
                  while (crystal277.hasNext()) {
                     Object crystal278 = crystal277.next();
                     if (AutoCrystal.createCrystal23().isSurroundBlock10(((BlockPos)crystal278).down())) {
                        PlayerBlockPosHelper playerBlockPosHelper = Managers.breakManager.computeDistance6((BlockPos)crystal278);
                        if (playerBlockPosHelper != null && (playerBlockPosHelper.createTimestamp2() >= (Double)this.numberSetting1.getValue() || playerBlockPosHelper.isPosition66)) {
                           Iterator crystal279 = client.world.getEntities().iterator();

                           while (crystal279.hasNext()) {
                              Object crystal280 = crystal279.next();
                              if (crystal280 instanceof FireworkRocketEntity) {
                                 Box box = new Box(
                                    ((BlockPos)crystal278).getX(),
                                    ((BlockPos)crystal278).getY(),
                                    ((BlockPos)crystal278).getZ(),
                                    ((BlockPos)crystal278).getX() + 1,
                                    ((BlockPos)crystal278).getY() + 2,
                                    ((BlockPos)crystal278).getZ() + 1
                                 );
                                 Box setting321 = ((Entity)crystal280).getBoundingBox();
                                 if (box.intersects(setting321)) {
                                    continue label70;
                                 }
                              }
                           }

                           this.crystal25 = (Integer)this.delay.getValue();
                           stackSlotHelper.swapToSlot(crystal276);
                           PlacementUtils.isYaw2(((BlockPos)crystal278).down(), Direction.UP, (Boolean)this.booleanSetting1_1.getValue());
                           stackSlotHelper.swapToSlotWithMode(crystal276);
                        }
                     }
                  }
               }
            }
         }
      } else {
         this.crystal25--;
      }
   }

   private void computePosition17() {
      oldSurroundBlock.clear();
      List list = WorldUtils.createPosition10(client.player.getPos());
      Iterator position148 = list.iterator();
      if (position148.hasNext()) {
         BlockPos pos = (BlockPos)position148.next();
         Direction[] directions = BoxUtils.position9;
         int position149 = directions.length;
         int position150 = 0;

         while (true) {
            Direction direction = directions[position150];
            BlockPos position151 = pos.offset(direction);
            if (!list.contains(position151)) {
               oldSurroundBlock.add(position151);
            }

            position150++;

            while (position150 >= 4) {
               if (!position148.hasNext()) {
                  return;
               }

               pos = (BlockPos)position148.next();
               directions = BoxUtils.position9;
               position149 = directions.length;
               position150 = 0;
            }
         }
      }
   }

   @Override
   public void enable() {
      oldSurroundBlock.clear();
   }
}
