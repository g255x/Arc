package me.g255.arc.client.event.network;

import net.minecraft.network.packet.Packet;
import me.g255.arc.client.event.Event;

public class PacketEvent extends Event {
   private final Packet packet;
   public static boolean isEvent76;

   public PacketEvent(Packet event185) {
      this.packet = event185;
   }

   public Packet getPacket() {
      return this.packet;
   }
}
