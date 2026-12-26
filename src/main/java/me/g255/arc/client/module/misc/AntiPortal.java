package me.g255.arc.client.module.misc;

import java.util.Iterator;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.network.SequencedPacketCreator;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.AntiPortalNetherOverworldMode;
import me.g255.arc.client.model.player.SwapMode;
import me.g255.arc.client.model.player.SwingMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.Stopwatch;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.utils.player.RotationUtils;
import me.g255.arc.client.utils.player.StackSlotHelper;
import me.g255.arc.client.utils.world.BoxUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class AntiPortal extends ClientModule {
   Stopwatch stopwatch = new StopwatchImpl();
   private final Setting booleanSetting1_1 = this.registerSetting(new BooleanSetting("1.21", "No need toggle this", false));
   Setting netherOverworldMode = this.registerSetting(new EnumSetting("World", "Working in the specified world", AntiPortalNetherOverworldMode.OVERWORLD, AntiPortalNetherOverworldMode.values()));
   Setting numberSetting1 = this.registerSetting(new NumberSetting("Delay", "Delay between placements (ms)", 0, 1000, 5000));
   Setting booleanSetting2_1 = this.registerSetting(new BooleanSetting("Rotate", "Look at placement when its being placed", true));
   Setting swapMode = this.registerSetting(new EnumSetting("SwapAction", "Decide which swap mode to use", SwapMode.Hotbar, SwapMode.values()));
   Setting swingMode = this.registerSetting(new EnumSetting("Swing", "Swing side for block interaction", SwingMode.Normal, SwingMode.values()));

   public AntiPortal() {
      super("AntiPortal", "Say go fuck your self to portals", ModuleCategory.MOVEMENT25);
   }

   @EventListener
   public void createSetting78(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if (this.stopwatch.hasElapsed((Number)this.numberSetting1.getValue())) {
         if (client.player.isOnGround()) {
            switch ((AntiPortalNetherOverworldMode)this.netherOverworldMode.getValue()) {
               case NETHER:
                  if (client.world.getRegistryKey() != World.NETHER) {
                     return;
                  }
                  break;
               case OVERWORLD:
                  if (client.world.getRegistryKey() != World.OVERWORLD) {
                     return;
                  }
            }

            StackSlotHelper stackSlotHelper = new StackSlotHelper(Items.WATER_BUCKET, (SwapMode)this.swapMode.getValue()).findTargetSlot();
            if (stackSlotHelper.isSlotValid()) {
               Iterator surroundBlock102 = BoxUtils.createPosition45(client.player.getBoundingBox()).iterator();

               while (surroundBlock102.hasNext()) {
                  BlockPos pos = (BlockPos)surroundBlock102.next();
                  BlockState surroundBlock103 = client.world.getBlockState(pos);
                  Block block2 = Blocks.NETHER_PORTAL;
                  if (surroundBlock103.isOf(block2)) {
                     ClientWorld world2 = client.world;
                     BlockPos surroundBlock104 = pos.down();
                     surroundBlock103 = world2.getBlockState(surroundBlock104);
                     Block block3 = Blocks.OBSIDIAN;
                     if (surroundBlock103.isOf(block3)) {
                        int surroundBlock105 = Managers.inventoryTracker.getSelectedSlot();
                        stackSlotHelper.swapToSlot(surroundBlock105);
                        float[] surroundBlock106 = RotationUtils.createVector24(pos.toBottomCenterPos());
                        Managers.movementTracker.setMouse(surroundBlock106[0], surroundBlock106[1]);
                        if ((Boolean)this.booleanSetting1_1.getValue()) {
                           final float[] surroundBlock107 = surroundBlock106;
                           Managers.serverManager.sendSequencedPacket(new SequencedPacketCreator() {
                              public Packet predict(int tickEntitiesPreEvent) {
                                 return AntiPortal.createPacket41(surroundBlock107, tickEntitiesPreEvent);
                              }
                           });
                        } else {
                           if ((Boolean)this.booleanSetting2_1.getValue()) {
                              RotationUtils.getModule9(surroundBlock106[0], surroundBlock106[1]);
                           }

                           final float[] setting473 = surroundBlock106;
                           Managers.serverManager.sendSequencedPacket(new SequencedPacketCreator() {
                              public Packet predict(int tickEntitiesPreEvent) {
                                 return AntiPortal.createPacket40(setting473, tickEntitiesPreEvent);
                              }
                           });
                           if ((Boolean)this.booleanSetting2_1.getValue()) {
                              RotationUtils.getMovement6();
                           }
                        }

                        ((SwingMode)this.swingMode.getValue()).swingHand(Hand.MAIN_HAND);
                        client.itemUseCooldown = 4;
                        stackSlotHelper.swapToSlotWithMode(surroundBlock105);
                        this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
                        return;
                     }
                  }
               }
            }
         }
      }
   }

   static Packet createPacket40(float[] packet195, int packet196) {
      return new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, packet196, packet195[0], packet195[1]);
   }

   static Packet createPacket41(float[] packet197, int packet198) {
      return new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, packet198, packet197[0], packet197[1]);
   }
}
