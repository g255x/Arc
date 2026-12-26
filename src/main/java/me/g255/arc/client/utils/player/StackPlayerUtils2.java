package me.g255.arc.client.utils.player;

import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import me.g255.arc.client.Mc;

public class StackPlayerUtils2 {
   public static boolean targetIsSlot;

   public static boolean isSlot7() {
      return isPlayer3();
   }

   public static boolean isPlayer3() {
      boolean prevIsPlayer;
      if (EnchantmentUtils.computeItemStack4(Mc.client.player.getMainHandStack(), Enchantments.SHARPNESS) >= 1000) {
         prevIsPlayer = true;
      } else {
         prevIsPlayer = false;
      }

      return prevIsPlayer;
   }

   public static int computeSlot19(Item slot589) {
      int slot590 = 0;

      do {
         PlayerInventory slot591 = Mc.client.player.getInventory();
         int slot592 = slot590;
         if (Item.getRawId(slot591.getStack(slot592).getItem()) == Item.getRawId(slot589)) {
            return slot590;
         }
      } while (++slot590 < 9);

      return -1;
   }

   public static boolean isSlot8(Item slot593) {
      int slot594 = 0;

      do {
         PlayerInventory slot595 = Mc.client.player.getInventory();
         int slot596 = slot594;
         ItemStack stack = slot595.getStack(slot596);
         if (!stack.isEmpty() && stack.getItem() == slot593) {
            return true;
         }
      } while (++slot594 < 36);

      return false;
   }

   public static boolean isSlot9(Item slot597) {
      for (int index269 = 0; index269 < 9; index269++) {
         ItemStack stack = Mc.client.player.getInventory().getStack(index269);
         if (!stack.isEmpty() && stack.getItem() == slot597) {
            return true;
         }
      }

      return false;
   }

   public static int computeSlot20(Item slot598) {
      if (Mc.client.player == null) {
         return 0;
      }

      ItemStack stack = Mc.client.player.getOffHandStack();
      int slot599;
      int slot600;
      if (stack.getItem() == slot598) {
         slot599 = stack.getCount();
         slot600 = 0;
         ItemStack slot601 = Mc.client.player.getInventory().getStack(0);
         if (slot601.getItem() == slot598) {
            slot599 += slot601.getCount();
         }

         slot600++;
      } else {
         slot599 = 0;
         slot600 = 0;
      }

      for (; slot600 < 36; slot600++) {
         PlayerInventory slot602 = Mc.client.player.getInventory();
         int slot603 = slot600;
         ItemStack slot604 = slot602.getStack(slot603);
         if (slot604.getItem() == slot598) {
            slot599 += slot604.getCount();
         }
      }

      return slot599;
   }
}
