package me.g255.arc.client.event.player;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import me.g255.arc.client.event.Event;

public class ConsumeItemEvent extends Event {
   private final ItemStack stack;
   public static boolean isEvent84;

   public ConsumeItemEvent(ItemStack event194) {
      this.stack = event194;
   }

   public ItemStack getStack() {
      return this.stack;
   }

   public Item computeEvent79() {
      return this.stack.getItem();
   }
}
