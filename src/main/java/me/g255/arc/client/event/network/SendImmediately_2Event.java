package me.g255.arc.client.event.network;

import net.minecraft.network.packet.Packet;
import me.g255.arc.client.api.UnidentifiedInterface2;

@UnidentifiedInterface2
public class SendImmediately_2Event extends SendImmediatelyEvent {
   public SendImmediately_2Event(Packet packet2) {
      super(packet2);
   }
}
