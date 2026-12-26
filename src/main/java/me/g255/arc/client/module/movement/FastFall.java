package me.g255.arc.client.module.movement;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickEvent5;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.movement.MoveEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.PlayerStateManager;
import me.g255.arc.client.model.movement.FastFallStepShiftMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.exploit.PacketFly;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.Stopwatch;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class FastFall extends ClientModule {
   private final Stopwatch stopwatch = new StopwatchImpl();
   Setting height = this.registerSetting(new NumberSetting("Height", "The maximum fall height", 1.0F, 3.0F, 10.0F));
   Setting mode = this.registerSetting(new EnumSetting("Mode", "The mode for falling down blocks", FastFallStepShiftMode.lastMOVEMENT, FastFallStepShiftMode.values()));
   Setting accelerate = this.registerSetting(new BooleanSetting("Accelerate", "Accels the fall speed", false, this::isAccelerateVisible));
   Setting shiftTicks = this.registerSetting(new NumberSetting("ShiftTicks", "Number of ticks to shift ahead", 1, 3, 5, this::isShiftTicksVisible));
   private boolean isModule51;
   private boolean isModule52;
   private int module75;

   public FastFall() {
      super("FastFall", "Falls down blocks faster", ModuleCategory.MOVEMENT);
   }

   @Override
   public void enable() {
      this.isModule52 = false;
      this.module75 = 0;
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.EVENT) {
         this.isModule51 = client.player.isOnGround();
         if (this.mode.getValue() == FastFallStepShiftMode.lastMOVEMENT) {
            if (client.player.isRiding()
               || client.player.isFallFlying()
               || client.player.isHoldingOntoLadder()
               || client.player.isInLava()
               || client.player.isTouchingWater()
               || client.player.input.jumping
               || client.player.input.sneaking
               || !Managers.antiCheatManager.isPosition30(1000L)) {
               return;
            }

            if (Speed.getSpeed3().isEnabled() || LongJump.getJump2().isEnabled() || Flight.getMovement().isEnabled() || PacketFly.getPacket4().isEnabled()) {
               return;
            }

            double packet255 = this.computeBox();
            if (packet255 > 0.01 && packet255 <= ((Float)this.height.getValue()).floatValue() && client.player.isOnGround()) {
               Managers.playerStateManager.setEvent23(client.player.getVelocity().x * 0.05, client.player.getVelocity().z * 0.05);
               PlayerStateManager packet256 = Managers.playerStateManager;
               boolean isPacket55 = (Boolean)this.accelerate.getValue();
               PlayerStateManager playerStateManager2 = packet256;
               double packet257;
               if (isPacket55) {
                  packet256 = playerStateManager2;
                  packet257 = client.player.getVelocity().y - 0.62F;
                  playerStateManager2 = packet256;
               } else {
                  packet256 = playerStateManager2;
                  packet257 = -3.0;
                  playerStateManager2 = packet256;
               }

               playerStateManager2.setEvent22(packet257);
            }
         }
      }
   }

   @EventListener
   public void onTickEvent5(TickEvent5 tickEvent5) {
      if (this.mode.getValue() == FastFallStepShiftMode.SHIFT) {
         if (client.player.isRiding()
            || client.player.isFallFlying()
            || client.player.isHoldingOntoLadder()
            || client.player.isInLava()
            || client.player.isTouchingWater()
            || client.player.input.jumping
            || client.player.input.sneaking
            || !Managers.antiCheatManager.isPosition30(1000L)) {
            return;
         }

         if (!Managers.antiCheatManager.isPosition30(1000L)
            || !this.stopwatch.hasElapsed(1000)
            || Speed.getSpeed3().isEnabled()
            || LongJump.getJump2().isEnabled()
            || Flight.getMovement().isEnabled()
            || PacketFly.getPacket4().isEnabled()) {
            return;
         }

         double event1138 = this.computeBox();
         if (event1138 > 0.01 && event1138 <= ((Float)this.height.getValue()).floatValue() + 0.01) {
            if (client.player.isOnGround()) {
               Managers.playerStateManager.setEvent23(client.player.getVelocity().x * 0.05, client.player.getVelocity().z * 0.05);
            }

            if (client.player.getVelocity().y < 0.0 && this.isModule51 && !client.player.isOnGround()) {
               this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
               tickEvent5.cancel();
               tickEvent5.getEvent45((Integer)this.shiftTicks.getValue());
               this.isModule52 = true;
               this.module75 = 0;
            }
         }
      }
   }

   @EventListener
   public void onMove(MoveEvent moveEvent) {
      if (!Flight.getMovement().isEnabled() && !PacketFly.getPacket4().isEnabled()) {
         if (this.isModule52 && this.mode.getValue() == FastFallStepShiftMode.SHIFT) {
            moveEvent.createVector42(0.0);
            moveEvent.getValue99(0.0);
            Managers.playerStateManager.setEvent23(0.0, 0.0);
            this.module75++;
            if (this.module75 > (Integer)this.shiftTicks.getValue()) {
               this.isModule52 = false;
               this.module75 = 0;
            }
         }
      }
   }

   private double computeBox() {
      Box box = client.player.getBoundingBox();

      for (double box23 = 0.0; box23 < ((Float)this.height.getValue()).floatValue() + 0.5; box23 += 0.01) {
         ClientWorld box24 = client.world;
         ClientPlayerEntity box25 = client.player;
         Box box26 = box;
         double box27 = -box23;
         Box box28 = box26.offset(0.0, box27, 0.0);
         ClientPlayerEntity box29 = box25;
         if (!box24.isSpaceEmpty((Entity)box29, box28)) {
            return box23;
         }
      }

      return -1.0;
   }

   private Boolean isShiftTicksVisible() {
      boolean isTick;
      if (this.mode.getValue() == FastFallStepShiftMode.SHIFT) {
         isTick = true;
      } else {
         isTick = false;
      }

      return isTick;
   }

   private Boolean isAccelerateVisible() {
      boolean isFlag134;
      if (this.mode.getValue() == FastFallStepShiftMode.lastMOVEMENT) {
         isFlag134 = true;
      } else {
         isFlag134 = false;
      }

      return isFlag134;
   }
}
