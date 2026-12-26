package me.g255.arc.client.event.network;

import net.minecraft.network.packet.Packet;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.manager.Managers;

@CancellableEvent
public class SendImmediatelyEvent extends PacketEvent {
   private final boolean isEvent78;
   public static boolean isEvent79;

   public SendImmediatelyEvent(Packet event186) {
      super(event186);
      this.isEvent78 = Managers.serverManager.isPacket23(event186);
   }

   public boolean isEvent21() {
      return this.isEvent78;
   }
}
