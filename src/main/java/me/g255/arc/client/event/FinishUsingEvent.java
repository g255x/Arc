package me.g255.arc.client.event;

import net.minecraft.item.ItemStack;

public class FinishUsingEvent extends Event {
   private final ItemStack stack;

   public FinishUsingEvent(ItemStack event160) {
      this.stack = event160;
   }

   public ItemStack getStack() {
      return this.stack;
   }
}
