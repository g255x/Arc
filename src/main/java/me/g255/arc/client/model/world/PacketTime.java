package me.g255.arc.client.model.world;

import net.minecraft.network.packet.Packet;

public record PacketTime(Packet packet, long time) {
   public static boolean currentIsPacket;

   public long getTime() {
      return this.time;
   }
}
