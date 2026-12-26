package me.g255.arc.client.manager;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.s2c.play.BundleS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.collection.DefaultedList;
import me.g255.arc.client.Mc;
import me.g255.arc.client.event.OnGameJoinEvent;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.event.network.SendImmediatelyEvent;
import me.g255.arc.client.event.player.SyncSelectedSlotEvent;
import me.g255.arc.client.event.player.UpdateDeathEvent;
import me.g255.arc.client.event.player.UseEvent;
import me.g255.arc.client.mixin.BundlePacketMixin;
import me.g255.arc.client.module.HitResultWorldHelper;
import me.g255.arc.client.module.player.BlockPosBoxMultitask;
import me.g255.arc.client.module.player.Replenish;
import me.g255.arc.client.utils.SelectedSlotSyncEvent;
import me.g255.arc.client.utils.player.InventoryTrackerStackHelper;
import me.g255.arc.client.utils.player.StackSlotHelper;
import me.g255.arc.client.eventbus.EventBusImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class InventoryTracker {
   private final List list = new CopyOnWriteArrayList();
   private int module5 = -1;

   public InventoryTracker() {
      EventBusImpl.INSTANCE.computeEvent3(this);
   }

   @EventListener
   public void onOnGameJoin(OnGameJoinEvent onGameJoinEvent) {
      this.createEvent21();
   }

   @EventListener
   public void onSyncSelectedSlot(SyncSelectedSlotEvent syncSelectedSlotEvent) {
      if (BlockPosBoxMultitask.createSetting74().isEnabled() && BlockPosBoxMultitask.createSetting74().isEvent19()) {
         syncSelectedSlotEvent.cancel();
      }
   }

   @EventListener
   public void computeEvent22(SelectedSlotSyncEvent unidentifiedHelper) {
      if (!BlockPosBoxMultitask.createSetting74().isEnabled() || !BlockPosBoxMultitask.createSetting74().isEvent19()) {
         if (Mc.client.player != null) {
            if (this.module5 != Mc.client.player.getInventory().selectedSlot) {
               this.createPacket16(Mc.client.player.getInventory().selectedSlot);
               ClientPlayerInteractionManager event345 = Mc.client.interactionManager;
               int event346 = Mc.client.player.getInventory().selectedSlot;
               event345.lastSelectedSlot = event346;
            }
         }
      }
   }

   @EventListener(priority = -9999)
   public void onSendImmediately(SendImmediatelyEvent sendImmediatelyEvent) {
      Packet event347 = sendImmediatelyEvent.getPacket();
      if (event347 instanceof UpdateSelectedSlotC2SPacket) {
         int event348 = ((UpdateSelectedSlotC2SPacket)event347).getSelectedSlot();
         if (!PlayerInventory.isValidHotbarIndex(event348) || this.module5 == event348 && HitResultWorldHelper.getInstance().isSetting11()) {
            sendImmediatelyEvent.cancel();
            return;
         }

         this.module5 = event348;
      }
   }

   @EventListener
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
      if (!Replenish.isWidget9() && HitResultWorldHelper.getInstance().isSetting11()) {
         Packet event349 = channelRead0Event.getPacket();
         if (event349 instanceof BundleS2CPacket) {
            BundleS2CPacket bundleS2CPacket = (BundleS2CPacket)event349;
            ArrayList arrayList = new ArrayList();
            Iterator event350 = bundleS2CPacket.getPackets().iterator();

            while (event350.hasNext()) {
               Packet event351 = (Packet)event350.next();
               if (!(event351 instanceof ScreenHandlerSlotUpdateS2CPacket)) {
                  arrayList.add(event351);
               }
            }

            ((BundlePacketMixin)bundleS2CPacket).setIterable(arrayList);
         }

         if (Mc.client.player != null) {
            event349 = channelRead0Event.getPacket();
            if (event349 instanceof ScreenHandlerSlotUpdateS2CPacket
               && Mc.client.player.currentScreenHandler.syncId == Mc.client.player.playerScreenHandler.syncId) {
               int event352 = ((ScreenHandlerSlotUpdateS2CPacket)event349).getSlot() - 36;
               if (event352 < 0 || event352 > 8) {
                  return;
               }

               if (((ScreenHandlerSlotUpdateS2CPacket)event349).getStack().isEmpty()) {
                  return;
               }

               Iterator event353 = this.list.iterator();

               while (event353.hasNext()) {
                  InventoryTrackerStackHelper inventoryTrackerStackHelper = (InventoryTrackerStackHelper)event353.next();
                  if (inventoryTrackerStackHelper.getItemStack() == event352 || inventoryTrackerStackHelper.getTimestamp2() == event352) {
                     ItemStack stack = inventoryTrackerStackHelper.getTimestamp(event352);
                     if (stack.isEmpty()) {
                        if (event352 == inventoryTrackerStackHelper.getTimestamp2() && this.isSlot2(((ScreenHandlerSlotUpdateS2CPacket)event349).getStack(), inventoryTrackerStackHelper.getTimestamp(inventoryTrackerStackHelper.getItemStack()))) {
                           channelRead0Event.cancel();
                           break;
                        }
                     } else if (!this.isSlot2(stack, ((ScreenHandlerSlotUpdateS2CPacket)event349).getStack())) {
                        channelRead0Event.cancel();
                        break;
                     }
                  }
               }
            }
         }
      }
   }

   @EventListener
   public void onUse(UseEvent useEvent) {
      if (Mc.client.player != null) {
         if (this.isPacket7()) {
            ItemStack stack = this.computeSlot11();
            if (stack != null) {
               useEvent.cancel();
               useEvent.setStack(stack);
            }
         }
      }
   }

   @EventListener
   public void setEvent5(UpdateDeathEvent updateDeathEvent) {
      if (updateDeathEvent.getLiving() == Mc.client.player) {
         this.createPacket17();
      }
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      me.g255.arc.client.utils.StallWatchdog.setTimestamp();
      // 重置放置搜索的每 tick 预算，防止指数级递归把渲染线程拖死
      me.g255.arc.client.utils.world.PlacementUtils.resetTickBudget();
      List event354 = this.list;
      Predicate predicate = new Predicate() {
         @Override
         public boolean test(Object tickPreEvent) {
            return ((InventoryTrackerStackHelper)tickPreEvent).isTimestamp();
         }
      };
      event354.removeIf(predicate);
   }

   public void createEvent21() {
      this.module5 = -1;
   }

   public void createEvent22(int event355) {
      int slot4 = this.module5;
      if (slot4 != event355 && PlayerInventory.isValidHotbarIndex(event355)) {
         this.createPacket16(event355);
         ItemStack[] stacks = new ItemStack[9];
         int slot5 = 0;

         do {
            ItemStack[] slot6 = stacks;
            PlayerInventory slot7 = Mc.client.player.getInventory();
            int slot8 = slot5;
            slot6[slot5] = slot7.getStack(slot8);
         } while (++slot5 < 9);

         List slot9 = this.list;
         InventoryTrackerStackHelper inventoryTrackerStackHelper = new InventoryTrackerStackHelper(stacks, slot4, event355);
         slot9.add(inventoryTrackerStackHelper);
      }
   }

   public void createWidget4(int widget118) {
      if (PlayerInventory.isValidHotbarIndex(widget118)) {
         int packet17 = widget118 + 36;
         ClientPlayerEntity packet18 = Mc.client.player;
         SlotActionType slotActionType = SlotActionType.SWAP;
         int packet19 = this.module5;
         int packet20 = packet17;
         int packet21 = Mc.client.player.playerScreenHandler.syncId;
         Mc.client.interactionManager.clickSlot(packet21, packet20, packet19, slotActionType, (PlayerEntity)packet18);
      }
   }

   public void createPacket16(int packet22) {
      Managers.serverManager.sendPacket('\uf560', new UpdateSelectedSlotC2SPacket(packet22));
   }

   public void createPacket17() {
      if (this.isPacket7()) {
         this.createEvent22(Mc.client.player.getInventory().selectedSlot);
      }
   }

   public boolean isPacket7() {
      boolean lastIsPacket;
      if (Mc.client.player.getInventory().selectedSlot != this.module5) {
         lastIsPacket = true;
      } else {
         lastIsPacket = false;
      }

      return lastIsPacket;
   }

   public void computeSlot6(int slot10, int slot11) {
      if (slot10 < 9) {
         slot10 += 36;
      } else if (slot10 == 40) {
         slot10 = 45;
      }

      ClientPlayerEntity packet23 = Mc.client.player;
      SlotActionType slotActionType = SlotActionType.SWAP;
      Mc.client.interactionManager.clickSlot(0, slot10, slot11, slotActionType, (PlayerEntity)packet23);
   }

   public void createPacket18() {
      Managers.serverManager.sendPacket('\uf560', new CloseHandledScreenC2SPacket(Mc.client.player.currentScreenHandler.syncId));
   }

   public int createPacket19(int packet24) {
      return this.computeWidget2(packet24, SlotActionType.PICKUP);
   }

   public void createPacket20(int packet25) {
      this.computeWidget2(packet25, SlotActionType.QUICK_MOVE);
   }

   public void computeSlot7(int slot12) {
      this.computeWidget2(slot12, SlotActionType.THROW);
   }

   public int computeSlot8() {
      for (int slot13 = 9; slot13 < 36; slot13++) {
         PlayerInventory slot14 = Mc.client.player.getInventory();
         int slot15 = slot13;
         if (slot14.getStack(slot15).isEmpty()) {
            return slot13;
         }
      }

      return -1;
   }

   public int computeWidget2(int packet26, SlotActionType slotActionType) {
      if (packet26 < 0) {
         return -1;
      }

      ScreenHandler screenHandler = Mc.client.player.currentScreenHandler;
      DefaultedList defaultedList = screenHandler.slots;
      int widget119 = defaultedList.size();
      ArrayList arrayList = Lists.newArrayListWithCapacity(widget119);
      Iterator widget120 = defaultedList.iterator();

      while (widget120.hasNext()) {
         Slot widget121 = (Slot)widget120.next();
         ArrayList widget122 = arrayList;
         ItemStack stack = widget121.getStack().copy();
         widget122.add(stack);
      }

      ScreenHandler screenHandler2 = screenHandler;
      ClientPlayerEntity widget123 = Mc.client.player;
      screenHandler2.onSlotClick(packet26, 0, slotActionType, (PlayerEntity)widget123);
      Int2ObjectOpenHashMap int2ObjectOpenHashMap = new Int2ObjectOpenHashMap();

      for (int index59 = 0; index59 < widget119; index59++) {
         ArrayList widget124 = arrayList;
         int widget125 = index59;
         ItemStack packet27 = (ItemStack)widget124.get(widget125);
         DefaultedList defaultedList2 = defaultedList;
         int packet28 = index59;
         ItemStack packet29;
         ItemStack packet30 = packet29 = ((Slot)defaultedList2.get(packet28)).getStack();
         if (!ItemStack.areEqual(packet27, packet30)) {
            int2ObjectOpenHashMap.put(index59, packet29.copy());
         }
      }

      ClientPlayNetworkHandler network2 = Mc.client.player.networkHandler;
      ClickSlotC2SPacket clickSlotC2SPacket = new ClickSlotC2SPacket(screenHandler.syncId, screenHandler.getRevision(), packet26, 0, slotActionType, screenHandler.getCursorStack().copy(), int2ObjectOpenHashMap);
      network2.sendPacket((Packet)clickSlotC2SPacket);
      return screenHandler.getRevision();
   }

   public int createPacket21(int packet31, int packet32, SlotActionType slotActionType) {
      if (packet31 < 0) {
         return -1;
      }

      ScreenHandler screenHandler = Mc.client.player.currentScreenHandler;
      DefaultedList defaultedList = screenHandler.slots;
      int widget126 = defaultedList.size();
      ArrayList arrayList = Lists.newArrayListWithCapacity(widget126);
      Iterator widget127 = defaultedList.iterator();

      while (widget127.hasNext()) {
         Slot widget128 = (Slot)widget127.next();
         ArrayList widget129 = arrayList;
         ItemStack stack = widget128.getStack().copy();
         widget129.add(stack);
      }

      Int2ObjectOpenHashMap int2ObjectOpenHashMap = new Int2ObjectOpenHashMap();

      for (int index60 = 0; index60 < widget126; index60++) {
         ArrayList slot16 = arrayList;
         int slot17 = index60;
         ItemStack packet33 = (ItemStack)slot16.get(slot17);
         DefaultedList defaultedList2 = defaultedList;
         int packet34 = index60;
         ItemStack packet35;
         ItemStack packet36 = packet35 = ((Slot)defaultedList2.get(packet34)).getStack();
         if (!ItemStack.areEqual(packet33, packet36)) {
            int2ObjectOpenHashMap.put(index60, packet35.copy());
         }
      }

      ClientPlayNetworkHandler network2 = Mc.client.player.networkHandler;
      ClickSlotC2SPacket clickSlotC2SPacket = new ClickSlotC2SPacket(screenHandler.syncId, screenHandler.getRevision(), packet31, packet32, slotActionType, screenHandler.getCursorStack().copy(), int2ObjectOpenHashMap);
      network2.sendPacket((Packet)clickSlotC2SPacket);
      return screenHandler.getRevision();
   }

   public int getSelectedSlot() {
      int packet37;
      if (this.module5 != -1) {
         packet37 = this.module5;
      } else {
         packet37 = Mc.client.player.getInventory().selectedSlot;
      }

      return packet37;
   }

   public int computeSlot9() {
      return Mc.client.player.getInventory().selectedSlot;
   }

   public void computeSlot10(int slot18) {
      if (Mc.client.player.getInventory().selectedSlot != slot18 && PlayerInventory.isValidHotbarIndex(slot18)) {
         Mc.client.player.getInventory().selectedSlot = slot18;
         this.createPacket16(slot18);
      }
   }

   public ItemStack computeSlot11() {
      if (Mc.client.player != null && this.getSelectedSlot() != -1) {
         PlayerInventory slot19 = Mc.client.player.getInventory();
         int slot20 = this.getSelectedSlot();
         return slot19.getStack(slot20);
      } else {
         return null;
      }
   }

   public ItemStack computeSlot12() {
      if (Mc.client.player != null && this.getSelectedSlot() != -1) {
         PlayerInventory slot21 = Mc.client.player.getInventory();
         int slot22 = this.getSelectedSlot();
         return slot21.getStack(slot22);
      } else {
         return Mc.client.player.getMainHandStack();
      }
   }

   private boolean isSlot2(ItemStack stack, ItemStack slot23) {
      return ItemStack.areItemsAndComponentsEqual(stack, slot23);
   }
}
