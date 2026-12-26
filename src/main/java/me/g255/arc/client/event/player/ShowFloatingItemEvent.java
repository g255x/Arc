package me.g255.arc.client.event.player;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class ShowFloatingItemEvent extends Event {
   private final ItemStack stack;

   public ShowFloatingItemEvent(ItemStack event214) {
      this.stack = event214;
   }

   public Item computeEvent56() {
      return this.stack.getItem();
   }

   public ItemStack getStack() {
      return this.stack;
   }
}
