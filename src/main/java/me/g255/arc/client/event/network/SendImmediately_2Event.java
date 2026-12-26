package me.g255.arc.client.event.network;

import net.minecraft.network.packet.Packet;
import me.g255.arc.client.api.CancellableEvent;

@CancellableEvent
public class SendImmediately_2Event extends SendImmediatelyEvent {
   public SendImmediately_2Event(Packet event187) {
      super(event187);
   }
}
