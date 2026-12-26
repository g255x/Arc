package me.g255.arc.client.module.player;

import net.minecraft.component.ComponentMap;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.util.Hand;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.event.network.SendImmediatelyEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.TickStopwatch;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class PacketEat extends ClientModule {
   private static PacketEat INSTANCE;
   Setting eatDesync = this.registerSetting(new BooleanSetting("EatDesync", "Spam send use packet", true));
   Setting delay = this.registerSetting(new NumberSetting("Delay", "The delay of packet", 0, 3, 10));
   Setting silentEat = this.registerSetting(new BooleanSetting("SilentEat", "Cancel the RELEASE_USE_ITEM Packet", false));
   TickStopwatch unidentifiedHelper22 = new TickStopwatch();
   public static boolean isModule75;

   public PacketEat() {
      super("PacketEat", "Send eat packet", ModuleCategory.PLAYER);
      INSTANCE = this;
   }

   public static PacketEat createSetting39() {
      return INSTANCE;
   }

   @EventListener
   public void computeEvent37(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if ((Boolean)this.eatDesync.getValue() && this.unidentifiedHelper22.hasElapsed((Number)this.delay.getValue())) {
         if (client.player.isUsingItem()) {
            ComponentMap event1385 = client.player.getActiveItem().getItem().getComponents();
            ComponentType componentType = DataComponentTypes.FOOD;
            if (event1385.contains(componentType)) {
               Managers.serverManager.sendSequencedPacket(PacketEat::createPacket24);
               this.unidentifiedHelper22.resetStopwatch(29432, 5265492, (byte)40);
               return;
            }
         }

         if (client.options.useKey.isPressed()) {
            ComponentMap componentMap = Managers.inventoryTracker.computeSlot12().getItem().getComponents();
            ComponentType componentType2 = DataComponentTypes.FOOD;
            if (componentMap.contains(componentType2)) {
               Managers.serverManager.sendSequencedPacket(PacketEat::createPacket23);
               this.unidentifiedHelper22.resetStopwatch(29432, 5265492, (byte)40);
            } else {
               componentMap = client.player.getOffHandStack().getItem().getComponents();
               ComponentType componentType3 = DataComponentTypes.FOOD;
               if (componentMap.contains(componentType3)) {
                  Managers.serverManager.sendSequencedPacket(PacketEat::createEvent28);
                  this.unidentifiedHelper22.resetStopwatch(29432, 5265492, (byte)40);
               }
            }
         }
      }
   }

   @EventListener
   public void onSendImmediately(SendImmediatelyEvent sendImmediatelyEvent) {
      if ((Boolean)this.silentEat.getValue()) {
         Packet event1386 = sendImmediatelyEvent.getPacket();
         if (event1386 instanceof PlayerActionC2SPacket && ((PlayerActionC2SPacket)event1386).getAction() == Action.RELEASE_USE_ITEM) {
            ComponentMap event1387 = client.player.getActiveItem().getItem().getComponents();
            ComponentType componentType = DataComponentTypes.FOOD;
            if (event1387.contains(componentType)) {
               sendImmediatelyEvent.cancel();
            }
         }
      }
   }

   public boolean isEvent8() {
      return (Boolean)this.eatDesync.getValue();
   }

   private static Packet createEvent28(int event1388) {
      return new PlayerInteractItemC2SPacket(Hand.OFF_HAND, event1388, client.player.getYaw(), client.player.getPitch());
   }

   private static Packet createPacket23(int packet353) {
      return new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, packet353, client.player.getYaw(), client.player.getPitch());
   }

   private static Packet createPacket24(int packet354) {
      return new PlayerInteractItemC2SPacket(client.player.getActiveHand(), packet354, client.player.getYaw(), client.player.getPitch());
   }
}
