package me.g255.arc.client.handler;

import net.minecraft.network.packet.Packet;
import me.g255.arc.client.api.MixinAccessorMarker;

@MixinAccessorMarker
public interface PacketHandler {
   void createEvent4(Packet packet5);
}
