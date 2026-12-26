package me.g255.arc.client.manager;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientLoginNetworkHandler;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.SequencedPacketCreator;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.listener.ClientLoginPacketListener;
import net.minecraft.network.packet.Packet;
import me.g255.arc.client.Mc;
import me.g255.arc.client.event.DisconnectEvent;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.event.network.ConnectEvent;
import me.g255.arc.client.event.network.SendImmediatelyEvent;
import me.g255.arc.client.handler.PacketHandler;
import me.g255.arc.client.utils.combat.AttackWindowCounter;
import me.g255.arc.client.eventbus.EventBusImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;
import net.minecraft.client.network.PendingUpdateManager;
import me.g255.arc.client.config.ConfigContainer;
import me.g255.arc.client.mixin.ClientWorldMixin2;

public class ServerManager {
   private static final Set event117 = new HashSet();
   private final AttackWindowCounter unidentifiedHelper11 = new AttackWindowCounter();
   private final AttackWindowCounter unidentifiedHelper112 = new AttackWindowCounter();
   private ServerAddress serverAddress;
   private ServerInfo serverInfo;

   public ServerManager() {
      EventBusImpl.INSTANCE.computeEvent3(this);
   }

   @EventListener
   public void onConnect(ConnectEvent connectEvent) {
      this.serverAddress = connectEvent.getServerAddress();
      this.serverInfo = connectEvent.getServerInfo();
   }

   @EventListener
   public void onDisconnect(DisconnectEvent disconnectEvent) {
      event117.clear();
   }

   @EventListener
   public void onSendImmediately(SendImmediatelyEvent sendImmediatelyEvent) {
      this.unidentifiedHelper11.createTimestamp();
   }

   @EventListener
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
      this.unidentifiedHelper112.createTimestamp();
   }

   public void computeEvent73(ServerAddress serverAddress2, ServerInfo serverInfo2) {
      if (Mc.client.getNetworkHandler() != null) {
         ClientConnection event384 = Mc.client.getNetworkHandler().getConnection();
         String event385 = serverAddress2.getAddress();
         int event386 = serverAddress2.getPort();
         MinecraftClient client2 = Mc.client;
         int event387 = event386;
         String str = event385;
         event384 = event384;
         event385 = str;
         ClientLoginNetworkHandler clientLoginNetworkHandler = createPacket31(client2.getNetworkHandler().getConnection(), Mc.client, serverInfo2);
         event387 = event387;
         str = event385;
         event384.connect(str, event387, (ClientLoginPacketListener)clientLoginNetworkHandler);
      }
   }

   public void sendPacket(char packet41, Packet packet42) {
      if (Mc.client.getNetworkHandler() != null) {
         event117.add(packet42);
         Mc.client.getNetworkHandler().sendPacket(packet42);
      }
   }

   public void computePacket7(Packet packet43) {
      if (Mc.client.getNetworkHandler() != null) {
         event117.add(packet43);
         ((PacketHandler)Mc.client.getNetworkHandler()).createEvent4(packet43);
      }
   }

   // restored with CFR (compiles, call/field/constant fingerprint equals the deobf jar)
   public void sendSequencedPacket(SequencedPacketCreator sequencedPacketCreator) {
       if (Mc.client.world == null) return;
       PendingUpdateManager pendingUpdateManager = ((ClientWorldMixin2)Mc.client.world).hookGetPendingUpdateManager().incrementSequence();
       try {
           int packet44 = pendingUpdateManager.getSequence();
           Packet packet = sequencedPacketCreator.predict(packet44);
           this.sendPacket('\uf560', packet);
           if (pendingUpdateManager == null) return;
       }
       catch (Throwable throwable) {
           throwable.printStackTrace();
           if (pendingUpdateManager == null) throw throwable;
           try {
               pendingUpdateManager.close();
           }
           catch (Throwable throwable2) {
               throwable2.printStackTrace();
               throwable.addSuppressed(throwable2);
               throw throwable;
           }
           throw throwable;
       }
       pendingUpdateManager.close();
   }

   // restored with CFR (compiles, call/field/constant fingerprint equals the deobf jar)
   public void computePacket8(SequencedPacketCreator sequencedPacketCreator) {
       if (Mc.client.world == null) return;
       PendingUpdateManager pendingUpdateManager = ((ClientWorldMixin2)Mc.client.world).hookGetPendingUpdateManager().incrementSequence();
       try {
           int packet45 = pendingUpdateManager.getSequence();
           Packet packet = sequencedPacketCreator.predict(packet45);
           this.computePacket7(packet);
           if (pendingUpdateManager == null) return;
       }
       catch (Throwable throwable) {
           throwable.printStackTrace();
           if (pendingUpdateManager == null) throw throwable;
           try {
               pendingUpdateManager.close();
           }
           catch (Throwable throwable2) {
               throwable2.printStackTrace();
               throwable.addSuppressed(throwable2);
               throw throwable;
           }
           throw throwable;
       }
       pendingUpdateManager.close();
   }

   public int computeFile() {
      if (Mc.client.getNetworkHandler() != null) {
         ClientPlayNetworkHandler file12 = Mc.client.getNetworkHandler();
         UUID file13 = Mc.client.player.getGameProfile().getId();
         PlayerListEntry playerListEntry = file12.getPlayerListEntry(file13);
         if (playerListEntry != null) {
            return playerListEntry.getLatency();
         }
      }

      return 0;
   }

   public ServerAddress getServerAddress() {
      return this.serverAddress;
   }

   public void setServerAddress(ServerAddress serverAddress2) {
      this.serverAddress = serverAddress2;
   }

   public ServerInfo getServerInfo() {
      return this.serverInfo;
   }

   public void setServerInfo(ServerInfo serverInfo2) {
      this.serverInfo = serverInfo2;
   }

   public boolean isFlag53() {
      return this.createPacket60().contains("9b9t.com");
   }

   public boolean isFlag54() {
      return this.createPacket60().contains("2b2t.org");
   }

   public int getPlayer5() {
      return this.unidentifiedHelper11.createMovement2();
   }

   public int getPacket10() {
      return this.unidentifiedHelper112.createMovement2();
   }

   public String createPacket60() {
      return this.serverInfo != null ? this.serverInfo.address : "Singleplayer";
   }

   public boolean isPacket23(Packet packet46) {
      return event117.contains(packet46);
   }

   private static ClientLoginNetworkHandler createPacket31(ClientConnection clientConnection, MinecraftClient client2, ServerInfo serverInfo2) {
      return new ClientLoginNetworkHandler(clientConnection, client2, serverInfo2, null, false, null, null, null);
   }
}
