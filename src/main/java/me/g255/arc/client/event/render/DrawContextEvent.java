package me.g255.arc.client.event.render;

import net.minecraft.client.gui.DrawContext;
import me.g255.arc.client.event.Event;

public class DrawContextEvent extends Event {
   private final DrawContext context;
   public static boolean isEvent99;

   public DrawContextEvent(DrawContext context2) {
      this.context = context2;
   }

   public DrawContext getContext() {
      return this.context;
   }
}
