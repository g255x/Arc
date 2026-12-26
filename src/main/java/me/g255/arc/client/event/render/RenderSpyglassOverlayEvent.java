package me.g255.arc.client.event.render;

import net.minecraft.client.gui.DrawContext;
import me.g255.arc.client.api.CancellableEvent;

@CancellableEvent
public class RenderSpyglassOverlayEvent extends DrawContextEvent {
   public RenderSpyglassOverlayEvent(DrawContext context) {
      super(context);
   }

   public static boolean isEvent128;
}
