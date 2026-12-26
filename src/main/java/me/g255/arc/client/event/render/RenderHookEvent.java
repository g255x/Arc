package me.g255.arc.client.event.render;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.UnknownEvent8;

@CancellableEvent
public class RenderHookEvent extends UnknownEvent8 {
   public final DrawContext context;
   private final ItemStack stack;
   private final int event73;
   private final int event74;

   public RenderHookEvent(DrawContext context2, ItemStack event253, int event254, int event255) {
      this.context = context2;
      this.stack = event253;
      this.event73 = event254;
      this.event74 = event255;
   }

   public DrawContext getContext() {
      return this.context;
   }

   public ItemStack getStack() {
      return this.stack;
   }

   public int computeItemStack5() {
      return this.event73;
   }

   public int computeItemStack6() {
      return this.event74;
   }
}
