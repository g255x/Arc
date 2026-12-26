package me.g255.arc.client.event.render;

import net.minecraft.client.gui.DrawContext;
import me.g255.arc.client.api.CancellableEvent;

@CancellableEvent
public class RenderStatusEffectOverlayEvent extends DrawContextEvent {
   public RenderStatusEffectOverlayEvent(DrawContext context) {
      super(context);
   }

   public static boolean isEvent129;
}
