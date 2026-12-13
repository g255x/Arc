package me.g255.arc.client.event.render;

import net.minecraft.client.gui.DrawContext;
import me.g255.arc.client.api.UnidentifiedInterface2;

@UnidentifiedInterface2
public class RenderUnderwaterOverlayEvent extends DrawContextEvent {
   public RenderUnderwaterOverlayEvent(DrawContext context) {
      super(context);
   }

}
