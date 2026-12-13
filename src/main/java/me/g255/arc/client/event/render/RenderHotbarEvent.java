package me.g255.arc.client.event.render;

import net.minecraft.client.gui.DrawContext;

import me.g255.arc.client.api.UnidentifiedInterface2;

@UnidentifiedInterface2
public class RenderHotbarEvent extends DrawContextEvent {
   public RenderHotbarEvent(DrawContext context) {
      super(context);
   }

}
