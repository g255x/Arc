package me.g255.arc.client.module.movement;

import java.util.Iterator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.mixin.FireworkRocketEntityMixin;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.utils.movement.MovementState;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class ElytraAcclerate extends ClientModule {
   private int module74;

   public ElytraAcclerate() {
      super("ElytraAcclerate", "Grim exploit", ModuleCategory.MOVEMENT);
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.EVENT) {
         this.module74++;
      }
   }

   @EventListener
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
      Packet event1108 = channelRead0Event.getPacket();
      if (event1108 instanceof EntityVelocityUpdateS2CPacket
         && client.player != null
         && ((EntityVelocityUpdateS2CPacket)event1108).getEntityId() == client.player.getId()
         && !this.isEvent9()
         && (client.player.isFallFlying() || FakeFly.getEvent67().isEnabled() && !client.player.isOnGround() && !client.player.isTouchingWater())) {
         Vec3d vec = new Vec3d(
            ((EntityVelocityUpdateS2CPacket)event1108).getVelocityX(),
            ((EntityVelocityUpdateS2CPacket)event1108).getVelocityY(),
            ((EntityVelocityUpdateS2CPacket)event1108).getVelocityZ()
         );
         if (!(vec.horizontalLengthSquared() < 1.0E-4)) {
            Vec3d event1109 = client.player.getVelocity();
            double event1110 = computeEntity3(event1109.x, event1109.z, vec.x, vec.z);
            if (event1109.horizontalLengthSquared() > 1.0E-4 && event1110 < 0.0) {
               channelRead0Event.cancel();
            }
         } else {
            channelRead0Event.cancel();
         }
      }
   }

   @EventListener(priority = -1)
   public void computeEvent38(MovementState unidentifiedHelper20) {
      if (client.player.isFallFlying() || FakeFly.getEvent67() != null && FakeFly.getEvent67().isEnabled() && !client.player.isOnGround() && !client.player.isTouchingWater()) {
         unidentifiedHelper20.getValue67();
         unidentifiedHelper20.getValue58(unidentifiedHelper20.getAmount27() + 2.5 * (this.module74 % 3 + 1));
      }
   }

   private boolean isEvent9() {
      Iterator event1111 = client.world.getEntities().iterator();

      while (event1111.hasNext()) {
         Entity entity58 = (Entity)event1111.next();
         if (entity58 instanceof FireworkRocketEntity
            && ((FireworkRocketEntityMixin)entity58).hookWasShotByEntity()
            && ((FireworkRocketEntityMixin)entity58).hookGetShooter() == client.player) {
            return true;
         }
      }

      return false;
   }

   public static double computeEntity3(double entity59, double entity60, double entity61, double entity62) {
      return 0.0 + entity59 * entity61 + entity60 * entity62;
   }
}
