package me.g255.arc.client.event.render;

import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import me.g255.arc.client.event.Event;

public class RenderFirstPersonItemEvent extends Event {
   public final Hand hand;
   public final ItemStack stack;
   public final float event70;
   public final MatrixStack matrices;

   public RenderFirstPersonItemEvent(Hand event248, ItemStack event249, float event250, MatrixStack matrices2) {
      this.hand = event248;
      this.stack = event249;
      this.event70 = event250;
      this.matrices = matrices2;
   }
}
