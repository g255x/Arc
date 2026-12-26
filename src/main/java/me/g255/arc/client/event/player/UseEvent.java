package me.g255.arc.client.event.player;

import net.minecraft.item.ItemStack;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class UseEvent extends Event {
   private ItemStack stack;
   public static boolean isEvent95;

   public void setStack(ItemStack event220) {
      this.stack = event220;
   }

   public ItemStack getStack() {
      return this.stack;
   }
}
