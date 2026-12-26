package me.g255.arc.client.module.combat;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Blocks;
import net.minecraft.block.LadderBlock;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.DeathMessageS2CPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.player.SwapMode;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.Multitask;
import me.g255.arc.client.module.exploit.Blink;
import me.g255.arc.client.module.movement.Velocity;
import me.g255.arc.client.setting.BlockListSetting;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.render.WorldUtils;
import me.g255.arc.client.utils.world.BlockPosBlockItemHelper;
import me.g255.arc.client.utils.world.CollisionUtils;
import me.g255.arc.client.utils.world.PlayerBlockPosHelper;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Flatten extends Multitask {
   private static final Set crystal29 = new HashSet();
   Setting blocks = this.registerSetting(new BlockListSetting("Blocks", "What blocks to use for surround", Blocks.OBSIDIAN));
   Setting delay = this.registerSetting(new NumberSetting("Delay", "Delay, in ticks, between placements", 0, 2, 20));
   Setting crystal30 = this.registerSetting(new NumberSetting("BPT", "in places, number of blocks", 1, 1, 8));
   Setting swapAction = this.registerSetting(new EnumSetting("SwapAction", "Decide which swap mode to use", SwapMode.Hotbar, SwapMode.values()));
   Setting cover = this.registerSetting(new BooleanSetting("Cover", "Only place covered blocks", false));
   Setting rotate = this.registerSetting(new BooleanSetting("Rotate", "Automatically faces towards the obsidian being placed", true));
   Setting placeRange = this.registerSetting(new NumberSetting("PlaceRange", "The distance of your block reach", 0.0, 4.5, 6.0));
   Setting breakCrystal = this.registerSetting(new BooleanSetting("BreakCrystal", "Break crystals when placing blocks", true));
   Setting breakRange = this.registerSetting(new NumberSetting("BreakRange", "The distance of your entity reach", 0.0, 3.0, 6.0));
   Setting assumeBreak = this.registerSetting(new BooleanSetting("AssumeBreak", "Assuming it has been broken", true));
   Setting breakTime = this.registerSetting(new NumberSetting("BreakTime", "Break time", 0.0, 0.7, 2.0, this::isBreakTimeVisible));
   Setting airPlace = this.registerSetting(new BooleanSetting("AirPlace", "Replace block exploit allow you place block at air", false));
   Setting multi = this.registerSetting(new BooleanSetting("Multi", "Not only place one block", true));
   Setting groundOnly = this.registerSetting(new BooleanSetting("GroundOnly", "Works only when you are standing on blocks", false));
   Setting phasedOnly = this.registerSetting(new BooleanSetting("PhasedOnly", "Works only when you are phasing", false));
   Setting pauseOnFlying = this.registerSetting(new BooleanSetting("PauseOnFlying", "Pauses the current process while you are flying", false));
   Setting pauseInFluid = this.registerSetting(new BooleanSetting("PauseInFluid", "Pauses the current process while you are swimming", false));
   Setting disableOnJump = this.registerSetting(new BooleanSetting("DisableOnJump", "Automatically disables when you jumping", false));
   Setting disableOnDeath = this.registerSetting(new BooleanSetting("DisableOnDeath", "Toggles off when you die", true));
   private int setting46;

   public Flatten() {
      super("Flatten", "Flatten your ground", ModuleCategory.COMBAT, 950);
   }

   @Override
   public void onDisable() {
      this.setting46 = 0;
   }

   @Override
   public void enable() {
      crystal29.clear();
   }

   @EventListener
   private void computeEvent64(TickEntitiesPreEvent tickEntitiesPreEvent) {
      crystal29.clear();
      if ((Boolean)this.disableOnJump.getValue() && client.player.input.jumping) {
         this.disable();
      } else if (this.setting46 > 0) {
         this.setting46--;
      } else {
         this.setting46 = (Integer)this.delay.getValue();
         if ((Boolean)this.groundOnly.getValue() && !client.player.isOnGround()) {
            ClientWorld setting330 = client.world;
            BlockPos pos = client.player.getBlockPos();
            if (!(setting330.getBlockState(pos).getBlock() instanceof LadderBlock)) {
               return;
            }
         }

         if (!(Boolean)this.phasedOnly.getValue() || Velocity.isVelocity2()) {
            if (!(Boolean)this.pauseOnFlying.getValue() || !client.player.isFallFlying()) {
               if (!(Boolean)this.pauseInFluid.getValue() || !client.player.isInFluid()) {
                  if ((Boolean)this.breakSetting.getValue() || !client.player.isUsingItem()) {
                     if (!Blink.isSetting41()) {
                        if ((Boolean)this.multi.getValue()) {
                           List list = WorldUtils.createPosition10(client.player.getPos());
                           Iterator setting331 = list.iterator();

                           while (setting331.hasNext()) {
                              BlockPos setting332 = (BlockPos)setting331.next();
                              List setting333 = list;
                              BlockPos setting334 = setting332.down();
                              if (!setting333.contains(setting334) && (!(Boolean)this.cover.getValue() || CollisionUtils.isBox4(client.player, new Box(setting332)))) {
                                 Set set = crystal29;
                                 BlockPos position172 = setting332.down();
                                 set.add(position172);
                              }
                           }
                        } else if (!(Boolean)this.cover.getValue() || CollisionUtils.isBox4(client.player, new Box(client.player.getBlockPos()))) {
                           Set position173 = crystal29;
                           BlockPos position174 = client.player.getBlockPos().down();
                           position173.add(position174);
                        }

                        int position175 = 0;
                        Iterator position176 = crystal29.iterator();

                        while (position176.hasNext()) {
                           BlockPos position177 = (BlockPos)position176.next();
                           if (this.isCrystal19(position177)) {
                              position175++;
                           }

                           if (position175 >= (Integer)this.crystal30.getValue()) {
                              return;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private boolean isCrystal19(BlockPos pos) {
      BlockPosBlockItemHelper blockPosBlockItemHelper = new BlockPosBlockItemHelper(pos, (List)this.blocks.getValue(), (Boolean)this.airPlace.getValue(), (SwapMode)this.swapAction.getValue());
      PlayerBlockPosHelper playerBlockPosHelper = Managers.breakManager.computeDistance6(pos);
      boolean isCrystal103;
      if (!(Boolean)this.assumeBreak.getValue() || playerBlockPosHelper == null || !playerBlockPosHelper.stopwatchImpl.hasElapsed((Double)this.breakTime.getValue() * 1000.0) && !playerBlockPosHelper.isPosition66) {
         isCrystal103 = blockPosBlockItemHelper.isSlot15((Double)this.placeRange.getValue(), (Boolean)this.rotate.getValue(), (Boolean)this.breakCrystal.getValue(), (Double)this.breakRange.getValue());
      } else {
         isCrystal103 = blockPosBlockItemHelper.isSlot16((Double)this.placeRange.getValue(), (Boolean)this.rotate.getValue(), (Boolean)this.breakCrystal.getValue(), (Double)this.breakRange.getValue());
      }

      return isCrystal103;
   }

   @EventListener
   private void onChannelRead0(ChannelRead0Event channelRead0Event) {
      Packet crystal282 = channelRead0Event.getPacket();
      if (crystal282 instanceof DeathMessageS2CPacket) {
         ClientWorld crystal283 = client.world;
         int event789 = ((DeathMessageS2CPacket)crystal282).playerId();
         if (crystal283.getEntityById(event789) == client.player && (Boolean)this.disableOnDeath.getValue()) {
            this.disable();
         }
      }
   }

   private Boolean isBreakTimeVisible() {
      return (Boolean)this.assumeBreak.getValue();
   }
}
