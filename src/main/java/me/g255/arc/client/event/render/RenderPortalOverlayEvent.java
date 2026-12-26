package me.g255.arc.client.event.render;

import net.minecraft.client.gui.DrawContext;
import me.g255.arc.client.api.CancellableEvent;

@CancellableEvent
public class RenderPortalOverlayEvent extends DrawContextEvent {
   public RenderPortalOverlayEvent(DrawContext context) {
      super(context);
   }

   public static boolean isEvent126;
}
