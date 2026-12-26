package me.g255.arc.client.module.movement;

import net.minecraft.entity.MovementType;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.event.movement.MoveEvent;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.mixin.EntityVelocityUpdateS2CPacketMixin;
import me.g255.arc.client.mixin.ExplosionS2CPacketMixin;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.movement.MovementUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Strafe extends ClientModule {
   Setting airStatic = this.registerSetting(new BooleanSetting("AirStatic", "Static when you are not moving", true));
   Setting module90 = this.registerSetting(new BooleanSetting("Air", "Removes acceleration while in the air", true));
   Setting downwards = this.registerSetting(new BooleanSetting("Downwards", "Removes acceleration while descending", true));
   Setting speed = this.registerSetting(new BooleanSetting("Speed", "Apply speed effect", true));
   Setting module92 = this.registerSetting(new BooleanSetting("Slow", "Apply slow effect", true));
   Setting motionSync = this.registerSetting(new BooleanSetting("MotionSync", "Apply motion", true));
   Setting velocitySync = this.registerSetting(new BooleanSetting("VelocitySync", "Apply velocity", true));
   Setting velocityBoost = this.registerSetting(new BooleanSetting("VelocityBoost", "Velocity Boost", false));
   Setting amplifier = this.registerSetting(new NumberSetting("Amplifier", "Amplifier for velocity", 0.0F, 1.0F, 5.0F, this.velocityBoost::getValue));
   double module91;

   public Strafe() {
      super("Strafe", "Removes sprint acceleration", ModuleCategory.MOVEMENT);
   }

   @EventListener
   public void createSetting63(TickEntitiesPreEvent tickEntitiesPreEvent) {
      Vec3d vec = client.player.getVelocity();
      this.module91 = Math.sqrt(vec.getX() * vec.getX() + vec.getZ() * vec.getZ());
   }

   @EventListener
   public void onMove(MoveEvent moveEvent) {
      if (!Speed.getSpeed3().isEnabled() && !Flight.getMovement().isEnabled() && moveEvent.getMovementType() == MovementType.SELF) {
         if (!MovementUtils.isSlot17()) {
            if ((Boolean)this.airStatic.getValue()) {
               moveEvent.cancel();
               moveEvent.createVector42(0.0);
               moveEvent.getValue99(0.0);
            }
         } else if ((client.player.isOnGround() || (Boolean)this.module90.getValue()) && (!(client.player.getVelocity().y < 0.0) || (Boolean)this.downwards.getValue())) {
            double event1279 = 1.0;
            double event1280 = 1.0;
            if ((Boolean)this.speed.getValue()) {
               RegistryEntry registryEntry = StatusEffects.SPEED;
               if (client.player.hasStatusEffect(registryEntry)) {
                  RegistryEntry registryEntry2 = StatusEffects.SPEED;
                  double event1281 = client.player.getStatusEffect(registryEntry2).getAmplifier();
                  event1279 = 1.0 + 0.2 * (event1281 + 1.0);
               }
            }

            if ((Boolean)this.module92.getValue()) {
               RegistryEntry registryEntry3 = StatusEffects.SLOWNESS;
               if (client.player.hasStatusEffect(registryEntry3)) {
                  RegistryEntry registryEntry4 = StatusEffects.SLOWNESS;
                  double event1282 = client.player.getStatusEffect(registryEntry4).getAmplifier();
                  event1280 = 1.0 + 0.2 * (event1282 + 1.0);
               }
            }

            double event1283 = 0.2873F * event1279 / event1280;
            if ((Boolean)this.motionSync.getValue()) {
               double event1284 = Math.sqrt(moveEvent.createMovement32() * moveEvent.createMovement32() + moveEvent.getAmount49() * moveEvent.getAmount49());
               event1283 = Math.max(event1283, event1284);
            }

            if ((Boolean)this.velocitySync.getValue()) {
               event1283 = Math.max(event1283, this.module91);
            }

            Vec2f vec2f = Speed.getSpeed3().createMovement24((float)event1283);
            moveEvent.cancel();
            moveEvent.createVector42(vec2f.x);
            moveEvent.getValue99(vec2f.y);
         }
      }
   }

   @EventListener
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
      if (client.player != null && client.world != null) {
         if ((Boolean)this.velocityBoost.getValue()) {
            Packet event1285 = channelRead0Event.getPacket();
            if (event1285 instanceof EntityVelocityUpdateS2CPacket) {
               if (((EntityVelocityUpdateS2CPacket)event1285).getEntityId() != client.player.getId()) {
                  return;
               }

               double event1286 = Math.sqrt(
                  ((EntityVelocityUpdateS2CPacket)event1285).getVelocityX() * ((EntityVelocityUpdateS2CPacket)event1285).getVelocityX()
                     + ((EntityVelocityUpdateS2CPacket)event1285).getVelocityZ() * ((EntityVelocityUpdateS2CPacket)event1285).getVelocityZ()
               );
               Vec2f vec2f = Speed.getSpeed3().createMovement24((float)event1286);
               ((EntityVelocityUpdateS2CPacketMixin)event1285).setVelocityX((int)(vec2f.x * (Float)this.amplifier.getValue() * 8000.0));
               ((EntityVelocityUpdateS2CPacketMixin)event1285).setVelocityZ((int)(vec2f.y * (Float)this.amplifier.getValue() * 8000.0));
            } else {
               event1285 = channelRead0Event.getPacket();
               if (event1285 instanceof ExplosionS2CPacket) {
                  double event1287 = Math.sqrt(
                     ((ExplosionS2CPacket)event1285).getPlayerVelocityX() * ((ExplosionS2CPacket)event1285).getPlayerVelocityX()
                        + ((ExplosionS2CPacket)event1285).getPlayerVelocityZ() * ((ExplosionS2CPacket)event1285).getPlayerVelocityZ()
                  );
                  Vec2f vec2f2 = Speed.getSpeed3().createMovement24((float)event1287);
                  ((ExplosionS2CPacketMixin)event1285).setPlayerVelocityX(vec2f2.x * (Float)this.amplifier.getValue());
                  ((ExplosionS2CPacketMixin)event1285).setPlayerVelocityZ(vec2f2.y * (Float)this.amplifier.getValue());
               }
            }
         }
      }
   }
}
