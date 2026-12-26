package me.g255.arc.client.event.render;

import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import me.g255.arc.client.api.CancellableEvent;

@CancellableEvent
public class RenderFirstPersonItem_2Event extends RenderFirstPersonItemEvent {
   public RenderFirstPersonItem_2Event(Hand hand, ItemStack stack, float event251, MatrixStack matrices) {
      super(hand, stack, event251, matrices);
   }
}
