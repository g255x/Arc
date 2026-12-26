package me.g255.arc.client.event.render;

import net.minecraft.client.gui.DrawContext;

import me.g255.arc.client.api.CancellableEvent;

@CancellableEvent
public class RenderEvent4 extends DrawContextEvent {
   public RenderEvent4(DrawContext context) {
      super(context);
   }

   public static boolean isEvent119;
}
