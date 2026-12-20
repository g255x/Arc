package me.g255.arc.client.module.misc;

import me.g255.arc.client.event.network.DecodeEvent;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class NoPacketKick extends ClientModule {
   public static boolean ca;

   public NoPacketKick() {
      super("NoPacketKick", "Prevents getting kicked by packets", ModuleCategory.MISC);
   }

   @EventListener
   public void onDecode(DecodeEvent decodeEvent) {
      decodeEvent.aim();
   }
}
