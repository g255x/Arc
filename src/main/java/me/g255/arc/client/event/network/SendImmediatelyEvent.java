package me.g255.arc.client.event.network;

import net.minecraft.network.packet.Packet;
import me.g255.arc.client.api.UnidentifiedInterface2;
import me.g255.arc.client.manager.Managers;

@UnidentifiedInterface2
public class SendImmediatelyEvent extends PacketEvent {
   private final boolean a;
   public static boolean ag;

   public SendImmediatelyEvent(Packet packet2) {
      super(packet2);
      this.a = Managers.serverManager.jc(packet2);
   }

   public boolean apr() {
      return this.a;
   }
}
