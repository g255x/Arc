package me.g255.arc.client.manager;

import java.util.Arrays;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.common.CommonPingS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.event.DisconnectEvent;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.model.world.PositionTimeMS;
import me.g255.arc.client.module.HitResultWorldHelper;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.eventbus.EventBusImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;

public final class AntiCheatManager {
   public final StopwatchImpl stopwatchImpl = new StopwatchImpl();
   private final int[] newModule = new int[4];
   private PositionTimeMS positionTimeMS;
   private int oldModule;
   private boolean newIsModule;
   private static final String event100 = "Server is running GrimAC.";

   public AntiCheatManager() {
      EventBusImpl.INSTANCE.computeEvent3(this);
      Arrays.fill(this.newModule, -1);
   }

   public boolean isEvent10() {
      return this.stopwatchImpl.hasElapsed(HitResultWorldHelper.getInstance().getSetting19() * 50.0F);
   }

   @EventListener
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
      Packet event313 = channelRead0Event.getPacket();
      if (event313 instanceof CommonPingS2CPacket) {
         if (this.oldModule > 3) {
            return;
         }

         int event314 = ((CommonPingS2CPacket)event313).getParameter();
         this.newModule[this.oldModule] = event314;
         this.oldModule++;
         if (this.oldModule == 4) {
            this.getEvent26();
         }
      } else {
         event313 = channelRead0Event.getPacket();
         if (event313 instanceof PlayerPositionLookS2CPacket) {
            Vec3d vec = new Vec3d(
               ((PlayerPositionLookS2CPacket)event313).getX(), ((PlayerPositionLookS2CPacket)event313).getY(), ((PlayerPositionLookS2CPacket)event313).getZ()
            );
            this.positionTimeMS = new PositionTimeMS(vec, System.currentTimeMillis(), ((PlayerPositionLookS2CPacket)event313).getTeleportId());
         }
      }
   }

   @EventListener
   public void onDisconnect(DisconnectEvent disconnectEvent) {
      Arrays.fill(this.newModule, -1);
      this.oldModule = 0;
      this.newIsModule = false;
   }

   private void getEvent26() {
      int event315 = 0;

      while (this.newModule[event315] == -event315) {
         if (++event315 >= 4) {
            break;
         }
      }

      this.newIsModule = true;
      Bootstrap.logInfo("Server is running GrimAC.");
   }

   public boolean isPosition29() {
      return this.newIsModule;
   }

   public boolean isPosition30(long position20) {
      boolean isPosition69;
      if (this.positionTimeMS != null && this.positionTimeMS.getPosition13() >= position20) {
         isPosition69 = true;
      } else {
         isPosition69 = false;
      }

      return isPosition69;
   }
}
