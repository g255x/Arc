package me.g255.arc.client.module;

import java.time.Instant;
import java.util.BitSet;
import net.minecraft.network.encryption.NetworkEncryptionUtils.SecureRandomUtil;
import net.minecraft.network.message.LastSeenMessageList.Acknowledgment;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.common.ResourcePackStatusC2SPacket;
import net.minecraft.network.packet.c2s.common.ResourcePackStatusC2SPacket.Status;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.network.packet.s2c.common.ResourcePackSendS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.ParticleS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.event.DisconnectEvent2;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.ServerManager;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.eventbus.annotation.EventListener;

public final class ModuleManagerExplosionS2CPacketPlayerPositionLookS2CPacketHelper extends Module3 {
   public ModuleManagerExplosionS2CPacketPlayerPositionLookS2CPacketHelper() {
      super("Server", "Prevents servers actions on player", ModuleCategory.MOVEMENT25);
   }

   Setting booleanSetting1 = this.registerSetting(new BooleanSetting("NoDemo", "Prevents servers from forcing you to a demo screen", true));
   Setting booleanSetting2 = this.registerSetting(new BooleanSetting("NoResourcePack", "Prevents server from forcing resource pack", false));
   Setting booleanSetting3 = this.registerSetting(new BooleanSetting("NoServerCrash", "Prevents server packets from crashing the client", false));
   Setting booleanSetting4 = this.registerSetting(new BooleanSetting("IllegalDisconnect", "Disconnects by getting kicked from server", false));
   public static boolean targetIsSetting;

   @EventListener
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
      Packet setting526 = channelRead0Event.getPacket();
      if (setting526 instanceof GameStateChangeS2CPacket
         && ((GameStateChangeS2CPacket)setting526).getReason() == GameStateChangeS2CPacket.DEMO_MESSAGE_SHOWN
         && !client.isDemo()
         && (Boolean)this.booleanSetting1.getValue()) {
         Bootstrap.logInfo("Server attempted to use Demo mode features on you!");
         channelRead0Event.cancel();
      }

      if (channelRead0Event.getPacket() instanceof ResourcePackSendS2CPacket && (Boolean)this.booleanSetting2.getValue()) {
         channelRead0Event.cancel();
         Managers.serverManager.sendPacket('\uf560', new ResourcePackStatusC2SPacket(client.player.getUuid(), Status.DECLINED));
      }

      if (client.world != null) {
         if ((Boolean)this.booleanSetting3.getValue()) {
            Packet setting527 = channelRead0Event.getPacket();
            if (!(setting527 instanceof PlayerPositionLookS2CPacket)
               || !(((PlayerPositionLookS2CPacket)setting527).getX() > 3.0E7)
                  && !(((PlayerPositionLookS2CPacket)setting527).getY() > client.world.getTopY())
                  && !(((PlayerPositionLookS2CPacket)setting527).getZ() > 3.0E7)
                  && !(((PlayerPositionLookS2CPacket)setting527).getX() < -3.0E7)
                  && !(((PlayerPositionLookS2CPacket)setting527).getY() < client.world.getBottomY())
                  && !(((PlayerPositionLookS2CPacket)setting527).getZ() < -3.0E7)) {
               setting527 = channelRead0Event.getPacket();
               if (!(setting527 instanceof ExplosionS2CPacket)
                  || !(((ExplosionS2CPacket)setting527).getX() > 3.0E7)
                     && !(((ExplosionS2CPacket)setting527).getY() > client.world.getTopY())
                     && !(((ExplosionS2CPacket)setting527).getZ() > 3.0E7)
                     && !(((ExplosionS2CPacket)setting527).getX() < -3.0E7)
                     && !(((ExplosionS2CPacket)setting527).getY() < client.world.getBottomY())
                     && !(((ExplosionS2CPacket)setting527).getZ() < -3.0E7)
                     && !(((ExplosionS2CPacket)setting527).getRadius() > 1000.0F)
                     && ((ExplosionS2CPacket)setting527).getAffectedBlocks().size() <= 1000
                     && !(((ExplosionS2CPacket)setting527).getPlayerVelocityX() > 1000.0F)
                     && !(((ExplosionS2CPacket)setting527).getPlayerVelocityY() > 1000.0F)
                     && !(((ExplosionS2CPacket)setting527).getPlayerVelocityZ() > 1000.0F)
                     && !(((ExplosionS2CPacket)setting527).getPlayerVelocityX() < -1000.0F)
                     && !(((ExplosionS2CPacket)setting527).getPlayerVelocityY() < -1000.0F)
                     && !(((ExplosionS2CPacket)setting527).getPlayerVelocityZ() < -1000.0F)) {
                  setting527 = channelRead0Event.getPacket();
                  if (!(setting527 instanceof EntityVelocityUpdateS2CPacket)
                     || !(((EntityVelocityUpdateS2CPacket)setting527).getVelocityX() > 1000.0)
                        && !(((EntityVelocityUpdateS2CPacket)setting527).getVelocityY() > 1000.0)
                        && !(((EntityVelocityUpdateS2CPacket)setting527).getVelocityZ() > 1000.0)
                        && !(((EntityVelocityUpdateS2CPacket)setting527).getVelocityX() < -1000.0)
                        && !(((EntityVelocityUpdateS2CPacket)setting527).getVelocityY() < -1000.0)
                        && !(((EntityVelocityUpdateS2CPacket)setting527).getVelocityZ() < -1000.0)) {
                     setting527 = channelRead0Event.getPacket();
                     if (setting527 instanceof ParticleS2CPacket && ((ParticleS2CPacket)setting527).getCount() > 500) {
                        channelRead0Event.cancel();
                     }
                  } else {
                     channelRead0Event.cancel();
                  }
               } else {
                  channelRead0Event.cancel();
               }
            } else {
               channelRead0Event.cancel();
            }
         }
      }
   }

   @EventListener
   public void onDisconnectEvent2(DisconnectEvent2 disconnectEvent2) {
      if ((Boolean)this.booleanSetting4.getValue()) {
         ServerManager setting528 = Managers.serverManager;
         Instant instant = Instant.now();
         ServerManager serverManager2 = setting528;
         ChatMessageC2SPacket chatMessageC2SPacket = createPacket49(instant, SecureRandomUtil.nextLong(), createPacket50(createSetting6()));
         serverManager2.sendPacket('\uf560', chatMessageC2SPacket);
      }
   }

   private static BitSet createSetting6() {
      return new BitSet(2);
   }

   private static ChatMessageC2SPacket createPacket49(Instant instant, long packet213, Acknowledgment acknowledgment) {
      return new ChatMessageC2SPacket("§", instant, packet213, null, acknowledgment);
   }

   private static Acknowledgment createPacket50(BitSet bitSet) {
      return new Acknowledgment(1, bitSet);
   }
}
