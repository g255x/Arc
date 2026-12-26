package me.g255.arc.client.module.player;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.screen.ingame.ShulkerBoxScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import me.g255.arc.client.event.DisconnectEvent;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.event.player.UpdateDeathEvent;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.Stopwatch;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Replenish extends ClientModule {
   private static Replenish INSTANCE;
   private final Map map = new ConcurrentHashMap();
   private final Stopwatch stopwatch = new StopwatchImpl();
   Setting percent = this.registerSetting(new NumberSetting("Percent", "The minimum percent of total stack before replenishing", 1, 25, 80));
   Setting pauseInScreen = this.registerSetting(new BooleanSetting("PauseInScreen", ":)", false));

   public Replenish() {
      super("Replenish", "Automatically replaces items in your hotbar", ModuleCategory.PLAYER);
      INSTANCE = this;
   }

   public static Replenish createSetting69() {
      return INSTANCE;
   }

   public static boolean isWidget9() {
      boolean isWidget13;
      if (!(client.currentScreen instanceof GenericContainerScreen)
         && !(client.currentScreen instanceof ShulkerBoxScreen)
         && !(client.currentScreen instanceof InventoryScreen)) {
         isWidget13 = false;
      } else {
         isWidget13 = true;
      }

      return isWidget13;
   }

   @Override
   public void enable() {
      this.map.clear();
   }

   @EventListener
   public void onDisconnect(DisconnectEvent disconnectEvent) {
      this.map.clear();
   }

   @EventListener
   public void computeEvent57(UpdateDeathEvent updateDeathEvent) {
      if (updateDeathEvent.getLiving() instanceof ClientPlayerEntity) {
         this.map.clear();
      }
   }

   @EventListener
   public void computeEvent58(TickEntitiesPreEvent tickEntitiesPreEvent) {
      if (client.options.dropKey.isPressed()) {
         this.stopwatch.resetStopwatch(29432, 5265492, (byte)40);
      }

      if (client.player.currentScreenHandler.syncId == client.player.playerScreenHandler.syncId
         && (!(client.currentScreen instanceof InventoryScreen) || !(Boolean)this.pauseInScreen.getValue())) {
         for (int index207 = 0; index207 < 9; index207++) {
            ItemStack stack = client.player.getInventory().getStack(index207);
            if (stack.isEmpty()) {
               ItemStack event1389 = (ItemStack)this.map.getOrDefault(index207, null);
               if (event1389 == null || event1389.isEmpty() || !this.isWidget10(index207, event1389)) {
                  continue;
               }
               break;
            }

            if (stack.isStackable()) {
               double widget380 = (double)stack.getCount() / (double)stack.getMaxCount() * 100.0;
               if (!(widget380 > ((Integer)this.percent.getValue()).intValue()) && this.isWidget10(index207, stack)) {
                  break;
               }
            }
         }
      }

      boolean isWidget14 = true;
      if (!(client.currentScreen instanceof InventoryScreen) && this.stopwatch.hasElapsed(100)) {
         isWidget14 = false;
      }

      for (int index208 = 0; index208 < 9; index208++) {
         ItemStack widget381 = client.player.getInventory().getStack(index208);
         if (!widget381.isEmpty() || isWidget14) {
            if (this.map.containsKey(index208)) {
               this.map.replace(index208, widget381.copy());
            } else {
               this.map.put(index208, widget381.copy());
            }
         }
      }
   }

   private boolean isWidget10(int widget382, ItemStack stack) {
      int widget383 = 9;

      int widget384;
      label83:
      while (true) {
         if (widget383 >= 36) {
            for (widget383 = 0; widget383 < 4; widget383++) {
               int widget385 = widget383;
               ItemStack widget386 = ((Slot)client.player.currentScreenHandler.slots.get(widget385)).getStack();
               if (!widget386.isEmpty() && this.isSlot12(stack, widget386) && widget386.isStackable()) {
                  widget384 = widget383++;
                  break label83;
               }
            }

            return false;
         }

         PlayerInventory widget387 = client.player.getInventory();
         int slot515 = widget383;
         ItemStack slot516 = widget387.getStack(slot515);
         if (!slot516.isEmpty() && this.isSlot12(stack, slot516) && slot516.isStackable()) {
            label77:
            while (true) {
               widget384 = widget383;

               while (++widget383 < 36) {
                  slot516 = client.player.getInventory().getStack(widget383);
                  if (!slot516.isEmpty() && this.isSlot12(stack, slot516) && slot516.isStackable()) {
                     continue label77;
                  }
               }

               widget383 = 0;
               break label83;
            }
         }

         widget383++;
      }

      while (widget383 < 4) {
         int widget388 = widget383;
         ItemStack widget389 = ((Slot)client.player.currentScreenHandler.slots.get(widget388)).getStack();
         if (!widget389.isEmpty() && this.isSlot12(stack, widget389) && widget389.isStackable()) {
            widget384 = widget383++;
         } else {
            widget383++;
         }
      }

      if (widget384 != -1) {
         ClientPlayerEntity widget390 = client.player;
         SlotActionType slotActionType = SlotActionType.PICKUP;
         int widget391 = widget384;
         client.interactionManager.clickSlot(0, widget391, 0, slotActionType, (PlayerEntity)widget390);
         int widget392 = widget382 + 36;
         ClientPlayerEntity widget393 = client.player;
         SlotActionType slotActionType2 = SlotActionType.PICKUP;
         int widget394 = widget392;
         client.interactionManager.clickSlot(0, widget394, 0, slotActionType2, (PlayerEntity)widget393);
         if (!client.player.currentScreenHandler.getCursorStack().isEmpty()) {
            ClientPlayerEntity widget395 = client.player;
            SlotActionType slotActionType3 = SlotActionType.PICKUP;
            int widget396 = widget384;
            client.interactionManager.clickSlot(0, widget396, 0, slotActionType3, (PlayerEntity)widget395);
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean isSlot12(ItemStack stack, ItemStack slot517) {
      return ItemStack.areItemsAndComponentsEqual(stack, slot517);
   }
}
