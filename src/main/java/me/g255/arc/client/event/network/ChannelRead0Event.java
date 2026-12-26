package me.g255.arc.client.event.network;

import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.Packet;
import me.g255.arc.client.api.CancellableEvent;

@CancellableEvent
public class ChannelRead0Event extends PacketEvent {
   private final PacketListener packetListener;
   public static boolean isEvent73;

   public ChannelRead0Event(PacketListener packetListener2, Packet event184) {
      super(event184);
      this.packetListener = packetListener2;
   }

   public PacketListener getPacketListener() {
      return this.packetListener;
   }
}
