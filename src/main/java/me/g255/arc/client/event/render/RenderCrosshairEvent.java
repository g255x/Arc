package me.g255.arc.client.event.render;

import net.minecraft.client.gui.DrawContext;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class RenderCrosshairEvent extends Event {
   private final DrawContext context;
   public static boolean isEvent114;

   public RenderCrosshairEvent(DrawContext context2) {
      this.context = context2;
   }

   public DrawContext getContext() {
      return this.context;
   }
}
