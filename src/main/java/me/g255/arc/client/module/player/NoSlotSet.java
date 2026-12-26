package me.g255.arc.client.module.player;

import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket;
import me.g255.arc.client.event.OnGameJoinEvent;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class NoSlotSet extends ClientModule {
   private final StopwatchImpl stopwatchImpl = new StopwatchImpl();
   public static boolean isModule74;

   public NoSlotSet() {
      super("NoSlotSet", "Prevents server from forcing slot set", ModuleCategory.PLAYER);
   }

   @EventListener
   public void onOnGameJoin(OnGameJoinEvent onGameJoinEvent) {
      this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
   }

   @EventListener
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
      if (this.stopwatchImpl.hasElapsed(500) && client.player != null) {
         Packet event1381 = channelRead0Event.getPacket();
         if (event1381 instanceof UpdateSelectedSlotS2CPacket) {
            channelRead0Event.cancel();
            Managers.inventoryTracker.createEvent21();
            ClientPlayNetworkHandler event1382 = client.player.networkHandler;
            UpdateSelectedSlotC2SPacket updateSelectedSlotC2SPacket = new UpdateSelectedSlotC2SPacket(((UpdateSelectedSlotS2CPacket)event1381).getSlot());
            event1382.sendPacket((Packet)updateSelectedSlotC2SPacket);
            Managers.inventoryTracker.createEvent21();
            event1382 = client.player.networkHandler;
            UpdateSelectedSlotC2SPacket updateSelectedSlotC2SPacket2 = new UpdateSelectedSlotC2SPacket(client.player.getInventory().selectedSlot);
            event1382.sendPacket((Packet)updateSelectedSlotC2SPacket2);
         }
      }
   }
}
