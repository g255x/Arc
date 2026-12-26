package me.g255.arc.client.event.render;

import net.minecraft.client.gui.DrawContext;

import me.g255.arc.client.api.CancellableEvent;

@CancellableEvent
public class RenderOverlayEvent extends DrawContextEvent {
   public RenderOverlayEvent(DrawContext context) {
      super(context);
   }

}
