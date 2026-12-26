package me.g255.arc.client.module.movement;

import java.text.DecimalFormat;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.s2c.play.EntityPassengersSetS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.ServerManager;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.Stopwatch;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class EntitySpeed extends ClientModule {
   private final Stopwatch stopwatch = new StopwatchImpl();
   Setting speed = this.registerSetting(new NumberSetting("Speed", "The speed of the entity while moving", 0.1F, 0.5F, 4.0F));
   Setting antiStuck = this.registerSetting(new BooleanSetting("AntiStuck", "Prevents entities from getting stuck when moving up", false));
   Setting strict = this.registerSetting(new BooleanSetting("Strict", "The NCP-Updated bypass for speeding up entity movement", false));

   public EntitySpeed() {
      super("EntitySpeed", "Increases riding entity speeds", ModuleCategory.MOVEMENT);
   }

   @Override
   public String getModuleInfo() {
      DecimalFormat setting552 = createEvent3();
      Object setting553 = this.speed.getValue();
      return setting552.format(setting553);
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.EVENT) {
         if (client.player.isRiding() && client.player.getControllingVehicle() != null) {
            double event1123 = Math.cos(Math.toRadians(client.player.getYaw() + 90.0F));
            double event1124 = Math.sin(Math.toRadians(client.player.getYaw() + 90.0F));
            BlockPos pos = BlockPos.ofFloored(client.player.getX() + 2.0 * event1123, client.player.getY() - 1.0, client.player.getZ() + 2.0 * event1124);
            BlockPos event1125 = BlockPos.ofFloored(client.player.getX() + 2.0 * event1123, client.player.getY() - 2.0, client.player.getZ() + 2.0 * event1124);
            if ((Boolean)this.antiStuck.getValue()
               && !client.player.getControllingVehicle().isOnGround()
               && !client.world.getBlockState(pos).blocksMovement()
               && !client.world.getBlockState(event1125).blocksMovement()) {
               this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
               return;
            }

            BlockPos movement74 = BlockPos.ofFloored(client.player.getX() + 2.0 * event1123, client.player.getY(), client.player.getZ() + 2.0 * event1124);
            if ((Boolean)this.antiStuck.getValue() && client.world.getBlockState(movement74).blocksMovement()) {
               this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
               return;
            }

            BlockPos firstJump = BlockPos.ofFloored(client.player.getX() + event1123, client.player.getY() + 1.0, client.player.getZ() + event1124);
            if ((Boolean)this.antiStuck.getValue() && client.world.getBlockState(firstJump).blocksMovement()) {
               this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
               return;
            }

            if (client.player.input.jumping) {
               this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
            }

            if (this.stopwatch.hasElapsed(10000) || !(Boolean)this.antiStuck.getValue()) {
               if (!client.player.getControllingVehicle().isTouchingWater() || client.player.input.jumping || !this.stopwatch.hasElapsed(1000)) {
                  if (client.player.getControllingVehicle().isOnGround()) {
                     Entity velocity20 = client.player.getControllingVehicle();
                     ClientPlayerEntity velocity21 = client.player;
                     double velocity22 = client.player.getVelocity().x;
                     Entity velocity23 = velocity20;
                     double velocity24 = velocity21.getVelocity().z;
                     velocity23.setVelocity(velocity22, 0.4, velocity24);
                  }

                  Entity velocity25 = client.player.getControllingVehicle();
                  ClientPlayerEntity velocity26 = client.player;
                  double velocity27 = client.player.getVelocity().x;
                  Entity packet239 = velocity25;
                  double packet240 = velocity26.getVelocity().z;
                  packet239.setVelocity(velocity27, -0.4, packet240);
               }

               if ((Boolean)this.strict.getValue()) {
                  ClientPlayerEntity packet241 = client.player;
                  ServerManager serverManager2 = Managers.serverManager;
                  Entity packet242 = packet241.getControllingVehicle();
                  Hand hand = Hand.MAIN_HAND;
                  Entity event1126 = packet242;
                  serverManager2.sendPacket('\uf560', PlayerInteractEntityC2SPacket.interact(event1126, false, hand));
               }

               this.setEvent19((Float)this.speed.getValue(), event1123, event1124);
               this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
            }
         }
      }
   }

   @EventListener
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
      if (client.player != null && client.player.isRiding() && !client.options.sneakKey.isPressed() && client.player.getControllingVehicle() != null) {
         if ((Boolean)this.strict.getValue()) {
            if (channelRead0Event.getPacket() instanceof EntityPassengersSetS2CPacket) {
               channelRead0Event.cancel();
            } else if (channelRead0Event.getPacket() instanceof PlayerPositionLookS2CPacket) {
               channelRead0Event.cancel();
            }
         }
      }
   }

   private void setEvent19(float event1127, double event1128, double event1129) {
      Vec3d vec = client.player.getControllingVehicle().getVelocity();
      float event1130 = client.player.input.movementForward;
      float event1131 = client.player.input.movementSideways;
      if (event1130 == 0.0F && event1131 == 0.0F) {
         Entity velocity28 = client.player.getControllingVehicle();
         double velocity29 = vec.y;
         velocity28.setVelocity(0.0, velocity29, 0.0);
      } else {
         Entity velocity30 = client.player.getControllingVehicle();
         double velocity31 = event1130 * event1127 * event1128 + event1131 * event1127 * event1129;
         double velocity32 = event1130 * event1127 * event1129 - event1131 * event1127 * event1128;
         double velocity33 = vec.y;
         double velocity34 = velocity31;
         velocity30.setVelocity(velocity34, velocity33, velocity32);
      }
   }

   private static DecimalFormat createEvent3() {
      return new DecimalFormat("0.0");
   }
}
