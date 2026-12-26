package me.g255.arc.client.utils.player;

import java.util.Iterator;
import java.util.function.Predicate;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import me.g255.arc.client.Mc;
import me.g255.arc.client.model.player.SwapMode;

public class StackSlotHelper {
   public ItemStack stack;
   Item item;
   SwapMode swapMode;
   Predicate predicate;
   Slot widget4;
   int widget3 = -1;
   int currentSlot = -1;
   public static boolean prevIsSlot;

   public StackSlotHelper(Predicate predicate2, SwapMode swapMode2) {
      this.swapMode = swapMode2;
      this.predicate = predicate2;
   }

   public StackSlotHelper(Item slot605, SwapMode swapMode2) {
      this.item = slot605;
      this.swapMode = swapMode2;
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public StackSlotHelper findTargetSlot() {
      switch (PlayerSwapModeSwitchMap.widget5[this.swapMode.ordinal()]) {
         case 1:
            this.currentSlot = this.computeSlot14();
            break;
         case 2:
            this.widget3 = this.computeSlot13();
            break;
         case 3:
            this.widget4 = this.computeWidget6();
      }

      return this;
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public boolean isSlotValid() {
      switch (PlayerSwapModeSwitchMap.widget5[this.swapMode.ordinal()]) {
         case 1:
            boolean isSlot41;
            if (this.currentSlot != -1) {
               isSlot41 = true;
            } else {
               isSlot41 = false;
            }

            return isSlot41;
         case 2:
            boolean isSlot42;
            if (this.widget3 != -1) {
               isSlot42 = true;
            } else {
               isSlot42 = false;
            }

            return isSlot42;
         case 3:
            boolean isSlot43;
            if (this.widget4 != null) {
               isSlot43 = true;
            } else {
               isSlot43 = false;
            }

            return isSlot43;
         default:
            return false;
      }
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public int getSlot5() {
      return switch (PlayerSwapModeSwitchMap.widget5[this.swapMode.ordinal()]) {
         case 1 -> this.currentSlot;
         case 2 -> this.widget3;
         case 3 -> this.widget4.id;
         default -> throw createChat();
      };
   }

   public int getWidget3() {
      int widget416 = this.getSlot5();
      int widget417;
      if (widget416 < 9 && this.swapMode != SwapMode.Screen) {
         widget417 = widget416 + 36;
      } else {
         widget417 = widget416;
      }

      return widget417;
   }

   public void swapToSlot(int widget418) {
      int widget419 = this.getSlot5();
      if (widget419 != -1) {
         this.swapMode.createWidget12().canSwapSlots(widget419, widget418);
      }
   }

   public void swapToSlotWithMode(int slot606) {
      int slot607 = this.getSlot5();
      if (slot607 != -1) {
         this.swapMode.createWidget12().swapSlots(slot607, slot606);
      }
   }

   public int computeSlot13() {
      int slot608 = 0;

      do {
         PlayerInventory slot609 = Mc.client.player.getInventory();
         int slot610 = slot608;
         ItemStack slot611 = slot609.getStack(slot610);
         if (this.predicate == null) {
            if (slot611.getItem().equals(this.item)) {
               this.stack = slot611;
               return slot608;
            }
         } else if (this.predicate.test(slot611)) {
            this.stack = slot611;
            return slot608;
         }
      } while (++slot608 < 9);

      return -1;
   }

   public Slot computeWidget6() {
      Iterator widget420 = Mc.client.player.currentScreenHandler.slots.iterator();

      while (widget420.hasNext()) {
         Slot widget421 = (Slot)widget420.next();
         ItemStack widget422 = widget421.getStack();
         if (this.predicate == null) {
            if (widget422.getItem().equals(this.item)) {
               this.stack = widget422;
               return widget421;
            }
         } else if (this.predicate.test(widget422)) {
            this.stack = widget422;
            return widget421;
         }
      }

      return null;
   }

   public int computeSlot14() {
      int slot612 = 0;

      do {
         PlayerInventory slot613 = Mc.client.player.getInventory();
         int slot614 = slot612;
         ItemStack slot615 = slot613.getStack(slot614);
         if (this.predicate == null) {
            if (slot615.getItem().equals(this.item)) {
               this.stack = slot615;
               return slot612;
            }
         } else if (this.predicate.test(slot615)) {
            this.stack = slot615;
            return slot612;
         }
      } while (++slot612 < 36);

      return -1;
   }

   private static MatchException createChat() {
      return new MatchException(null, null);
   }
}
