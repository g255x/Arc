package me.g255.arc.client.module.misc;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.common.CommonPongC2SPacket;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PickFromInventoryC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.VehicleMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.OnGroundOnly;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.event.DisconnectEvent;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.network.SendImmediatelyEvent;
import me.g255.arc.client.model.world.PacketTime;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class PacketLogger extends ClientModule {
   private final List list = new CopyOnWriteArrayList();
   Setting log = this.registerSetting(new BooleanSetting("Log", "Adds packets to the logs", false));
   Setting logChat = this.registerSetting(new BooleanSetting("LogChat", "Logs packets in the chats", false));
   Setting logDisconnect = this.registerSetting(new BooleanSetting("LogDisconnect", "Logs packets on client disconnect", true));
   Setting playerMoveFull = this.registerSetting(new BooleanSetting("PlayerMoveFull", "Logs PlayerMoveC2SPacket", false));
   Setting playerMoveLook = this.registerSetting(new BooleanSetting("PlayerMoveLook", "Logs PlayerMoveC2SPacket", false));
   Setting playerMovePosition = this.registerSetting(new BooleanSetting("PlayerMovePosition", "Logs PlayerMoveC2SPacket", false));
   Setting playerMoveGround = this.registerSetting(new BooleanSetting("PlayerMoveGround", "Logs PlayerMoveC2SPacket", false));
   Setting vehicleMove = this.registerSetting(new BooleanSetting("VehicleMove", "Logs VehicleMoveC2SPacket", false));
   Setting playerAction = this.registerSetting(new BooleanSetting("PlayerAction", "Logs PlayerActionC2SPacket", false));
   Setting updateSelectedSlot = this.registerSetting(new BooleanSetting("UpdateSelectedSlot", "Logs UpdateSelectedSlotC2SPacket", false));
   Setting clickSlot = this.registerSetting(new BooleanSetting("ClickSlot", "Logs ClickSlotC2SPacket", false));
   Setting pickInventory = this.registerSetting(new BooleanSetting("PickInventory", "Logs PickFromInventoryC2SPacket", false));
   Setting handSwing = this.registerSetting(new BooleanSetting("HandSwing", "Logs HandSwingC2SPacket", false));
   Setting interactEntity = this.registerSetting(new BooleanSetting("InteractEntity", "Logs PlayerInteractEntityC2SPacket", false));
   Setting interactBlock = this.registerSetting(new BooleanSetting("InteractBlock", "Logs PlayerInteractBlockC2SPacket", false));
   Setting interactItem = this.registerSetting(new BooleanSetting("InteractItem", "Logs PlayerInteractItemC2SPacket", false));
   Setting clientCommand = this.registerSetting(new BooleanSetting("ClientCommand", "Logs ClientCommandC2SPacket", false));
   Setting clientStatus = this.registerSetting(new BooleanSetting("ClientStatus", "Logs ClientStatusC2SPacket", false));
   Setting closeScreen = this.registerSetting(new BooleanSetting("CloseScreen", "Logs CloseHandledScreenC2SPacket", false));
   Setting teleportConfirm = this.registerSetting(new BooleanSetting("TeleportConfirm", "Logs TeleportConfirmC2SPacket", false));
   Setting setting59 = this.registerSetting(new BooleanSetting("Pong", "Logs CommonPongC2SPacket", false));

   public PacketLogger() {
      super("PacketLogger", "Logs client packets", ModuleCategory.MOVEMENT25);
   }

   @Override
   public void onDisable() {
      Bootstrap.logInfo("PacketLogger enabled ..");
   }

   @Override
   public void enable() {
      Bootstrap.logInfo("PacketLogger disabled ..");
   }

   private void createPacket38(Packet packet201, String str, Object... value) {
      String packet202 = String.format(str, value);
      if ((Boolean)this.log.getValue()) {
         Bootstrap.logInfo(packet202);
      }

      if ((Boolean)this.logChat.getValue()) {
         this.createModule21(packet202);
      }

      List event994 = this.list;
      PacketTime packetTime = new PacketTime(packet201, System.currentTimeMillis());
      event994.add(packetTime);
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.EVENT) {
         List event995 = this.list;
         Predicate predicate = new Predicate() {
            @Override
            public boolean test(Object tickPreEvent) {
               return PacketLogger.isEvent16((PacketTime)tickPreEvent);
            }
         };
         event995.removeIf(predicate);
      }
   }

   @EventListener
   public void onDisconnect(DisconnectEvent disconnectEvent) {
      if ((Boolean)this.logDisconnect.getValue()) {
         HashMap hashMap = new HashMap();
         Iterator event996 = this.list.iterator();

         while (event996.hasNext()) {
            Identifier event997 = ((PacketTime)event996.next()).packet().getPacketId().id();
            if (hashMap.containsKey(event997)) {
               Integer integer = (Integer)hashMap.get(event997) + 1;
               hashMap.replace(event997, integer);
            } else {
               HashMap packet203 = hashMap;
               Integer integer2 = 1;
               packet203.put(event997, integer2);
            }
         }

         ArrayList arrayList = new ArrayList();
         Iterator iterator5 = hashMap.entrySet().iterator();

         while (iterator5.hasNext()) {
            Entry entry = (Entry)iterator5.next();
            Identifier event998 = (Identifier)entry.getKey();
            ArrayList event999 = arrayList;
            String str = event998.toShortTranslationKey() + ": " + entry.getValue();
            event999.add(str);
         }

         Bootstrap.logInfo(String.join(",", arrayList));
      }
   }

   @EventListener
   public void onSendImmediately(SendImmediatelyEvent sendImmediatelyEvent) {
      Packet event1000 = sendImmediatelyEvent.getPacket();
      if (event1000 instanceof Full) {
         Full event1001 = (Full)event1000;
         if ((Boolean)this.playerMoveFull.getValue()) {
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append("PlayerMove Full - ");
            if (event1001.changesPosition()) {
               StringBuilder event1002 = stringBuilder.append("x: ");
               double event1003 = event1001.getX(0.0);
               event1002 = event1002.append(event1003).append(", y: ");
               double event1004 = event1001.getY(0.0);
               event1002 = event1002.append(event1004).append(", z: ");
               double packet204 = event1001.getZ(0.0);
               event1002.append(packet204).append(" ");
            }

            if (event1001.changesLook()) {
               StringBuilder yaw64 = stringBuilder.append("yaw: ");
               float yaw65 = event1001.getYaw(0.0F);
               yaw64 = yaw64.append(yaw65).append(", pitch: ");
               float event1005 = event1001.getPitch(0.0F);
               yaw64.append(event1005).append(" ");
            }

            StringBuilder event1006 = stringBuilder.append(" onground: ");
            boolean isEvent212 = event1001.isOnGround();
            event1006.append(isEvent212);
            this.createPacket38(event1001, stringBuilder.toString());
         }
      }

      event1000 = sendImmediatelyEvent.getPacket();
      if (event1000 instanceof PositionAndOnGround) {
         PositionAndOnGround positionAndOnGround = (PositionAndOnGround)event1000;
         if ((Boolean)this.playerMovePosition.getValue()) {
            StringBuilder event1007 = new StringBuilder();
            event1007.append("PlayerMove PosGround - ");
            if (positionAndOnGround.changesPosition()) {
               StringBuilder event1008 = event1007.append("x: ");
               double event1009 = positionAndOnGround.getX(0.0);
               event1008 = event1008.append(event1009).append(", y: ");
               double event1010 = positionAndOnGround.getY(0.0);
               event1008 = event1008.append(event1010).append(", z: ");
               double event1011 = positionAndOnGround.getZ(0.0);
               event1008.append(event1011).append(" ");
            }

            StringBuilder event1012 = event1007.append(" onground: ");
            boolean isEvent213 = positionAndOnGround.isOnGround();
            event1012.append(isEvent213);
            this.createPacket38(positionAndOnGround, event1007.toString());
         }
      }

      event1000 = sendImmediatelyEvent.getPacket();
      if (event1000 instanceof LookAndOnGround) {
         LookAndOnGround lookAndOnGround = (LookAndOnGround)event1000;
         if ((Boolean)this.playerMoveLook.getValue()) {
            StringBuilder event1013 = new StringBuilder();
            event1013.append("PlayerMove LookGround - ");
            if (lookAndOnGround.changesLook()) {
               StringBuilder event1014 = event1013.append("yaw: ");
               float event1015 = lookAndOnGround.getYaw(0.0F);
               event1014 = event1014.append(event1015).append(", pitch: ");
               float event1016 = lookAndOnGround.getPitch(0.0F);
               event1014.append(event1016).append(" ");
            }

            StringBuilder event1017 = event1013.append(" onground: ");
            boolean isEvent214 = lookAndOnGround.isOnGround();
            event1017.append(isEvent214);
            this.createPacket38(lookAndOnGround, event1013.toString());
         }
      }

      event1000 = sendImmediatelyEvent.getPacket();
      if (event1000 instanceof OnGroundOnly) {
         OnGroundOnly onGroundOnly = (OnGroundOnly)event1000;
         if ((Boolean)this.playerMoveGround.getValue()) {
            String str = "PlayerMove Ground - onground: " + ((OnGroundOnly)event1000).isOnGround();
            this.createPacket38(onGroundOnly, str);
         }
      }

      event1000 = sendImmediatelyEvent.getPacket();
      if (event1000 instanceof VehicleMoveC2SPacket && (Boolean)this.vehicleMove.getValue()) {
         this.createPacket38(
            (VehicleMoveC2SPacket)event1000,
            "VehicleMove - x: %s, y: %s, z: %s, yaw: %s, pitch: %s",
            ((VehicleMoveC2SPacket)event1000).getX(),
            ((VehicleMoveC2SPacket)event1000).getY(),
            ((VehicleMoveC2SPacket)event1000).getZ(),
            ((VehicleMoveC2SPacket)event1000).getYaw(),
            ((VehicleMoveC2SPacket)event1000).getPitch()
         );
      }

      event1000 = sendImmediatelyEvent.getPacket();
      if (event1000 instanceof PlayerActionC2SPacket && (Boolean)this.playerAction.getValue()) {
         this.createPacket38(
            (PlayerActionC2SPacket)event1000,
            "PlayerAction - action: %s, direction: %s, pos: %s",
            ((PlayerActionC2SPacket)event1000).getAction().name(),
            ((PlayerActionC2SPacket)event1000).getDirection().name(),
            ((PlayerActionC2SPacket)event1000).getPos().toShortString()
         );
      }

      event1000 = sendImmediatelyEvent.getPacket();
      if (event1000 instanceof UpdateSelectedSlotC2SPacket && (Boolean)this.updateSelectedSlot.getValue()) {
         this.createPacket38((UpdateSelectedSlotC2SPacket)event1000, "UpdateSlot - slot: %d", ((UpdateSelectedSlotC2SPacket)event1000).getSelectedSlot());
      }

      event1000 = sendImmediatelyEvent.getPacket();
      if (event1000 instanceof HandSwingC2SPacket && (Boolean)this.handSwing.getValue()) {
         this.createPacket38((HandSwingC2SPacket)event1000, "HandSwing - hand: %s", ((HandSwingC2SPacket)event1000).getHand().name());
      }

      event1000 = sendImmediatelyEvent.getPacket();
      if (event1000 instanceof CommonPongC2SPacket && (Boolean)this.setting59.getValue()) {
         this.createPacket38((CommonPongC2SPacket)event1000, "Pong - %d", ((CommonPongC2SPacket)event1000).getParameter());
      }

      event1000 = sendImmediatelyEvent.getPacket();
      if (event1000 instanceof PlayerInteractEntityC2SPacket && client.world != null && (Boolean)this.interactEntity.getValue()) {
         this.createPacket38((PlayerInteractEntityC2SPacket)event1000, "InteractEntity");
      }

      event1000 = sendImmediatelyEvent.getPacket();
      if (event1000 instanceof PlayerInteractBlockC2SPacket) {
         PlayerInteractBlockC2SPacket playerInteractBlockC2SPacket = (PlayerInteractBlockC2SPacket)event1000;
         if ((Boolean)this.interactBlock.getValue()) {
            BlockHitResult blockHitResult = ((PlayerInteractBlockC2SPacket)event1000).getBlockHitResult();
            this.createPacket38(playerInteractBlockC2SPacket, "InteractBlock - pos: %s, dir: %s, hand: %s", blockHitResult.getBlockPos().toShortString(), blockHitResult.getSide().name(), playerInteractBlockC2SPacket.getHand().name());
         }
      }

      event1000 = sendImmediatelyEvent.getPacket();
      if (event1000 instanceof PlayerInteractItemC2SPacket && (Boolean)this.interactItem.getValue()) {
         this.createPacket38((PlayerInteractItemC2SPacket)event1000, "InteractItem - hand: %s", ((PlayerInteractItemC2SPacket)event1000).getHand().name());
      }

      event1000 = sendImmediatelyEvent.getPacket();
      if (event1000 instanceof CloseHandledScreenC2SPacket && (Boolean)this.closeScreen.getValue()) {
         this.createPacket38((CloseHandledScreenC2SPacket)event1000, "CloseScreen - id: %s", ((CloseHandledScreenC2SPacket)event1000).getSyncId());
      }

      event1000 = sendImmediatelyEvent.getPacket();
      if (event1000 instanceof ClientCommandC2SPacket && (Boolean)this.clientCommand.getValue()) {
         this.createPacket38((ClientCommandC2SPacket)event1000, "ClientCommand - mode: %s", ((ClientCommandC2SPacket)event1000).getMode().name());
      }

      event1000 = sendImmediatelyEvent.getPacket();
      if (event1000 instanceof ClientStatusC2SPacket && (Boolean)this.clientStatus.getValue()) {
         this.createPacket38((ClientStatusC2SPacket)event1000, "ClientStatus - mode: %s", ((ClientStatusC2SPacket)event1000).getMode().name());
      }

      event1000 = sendImmediatelyEvent.getPacket();
      if (event1000 instanceof ClickSlotC2SPacket && (Boolean)this.clickSlot.getValue()) {
         this.createPacket38(
            (ClickSlotC2SPacket)event1000,
            "ClickSlot - type: %s, slot: %s, button: %s, id: %s",
            ((ClickSlotC2SPacket)event1000).getActionType().name(),
            ((ClickSlotC2SPacket)event1000).getSlot(),
            ((ClickSlotC2SPacket)event1000).getButton(),
            ((ClickSlotC2SPacket)event1000).getSyncId()
         );
      }

      event1000 = sendImmediatelyEvent.getPacket();
      if (event1000 instanceof PickFromInventoryC2SPacket && (Boolean)this.pickInventory.getValue()) {
         this.createPacket38((PickFromInventoryC2SPacket)event1000, "PickInventory - slot: %s", ((PickFromInventoryC2SPacket)event1000).getSlot());
      }

      event1000 = sendImmediatelyEvent.getPacket();
      if (event1000 instanceof TeleportConfirmC2SPacket && (Boolean)this.teleportConfirm.getValue()) {
         this.createPacket38((TeleportConfirmC2SPacket)event1000, "TeleportConfirm - id: %s", ((TeleportConfirmC2SPacket)event1000).getTeleportId());
      }
   }

   static boolean isEvent16(PacketTime packetTime) {
      boolean isEvent215;
      if (System.currentTimeMillis() - packetTime.getTime() > 3000L) {
         isEvent215 = true;
      } else {
         isEvent215 = false;
      }

      return isEvent215;
   }
}
