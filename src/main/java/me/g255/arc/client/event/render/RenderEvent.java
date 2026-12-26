package me.g255.arc.client.event.render;

import net.minecraft.client.gui.DrawContext;

public class RenderEvent extends DrawContextEvent {
   private final float event60;

   public RenderEvent(DrawContext context, float event236) {
      super(context);
      this.event60 = event236;
   }

   public float getEvent55() {
      return this.event60;
   }
}
