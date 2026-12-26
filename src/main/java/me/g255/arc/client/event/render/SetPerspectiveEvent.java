package me.g255.arc.client.event.render;

import net.minecraft.client.option.Perspective;
import me.g255.arc.client.event.Event;

public class SetPerspectiveEvent extends Event {
   private final Perspective perspective;
   public static boolean isEvent134;

   public SetPerspectiveEvent(Perspective perspective2) {
      this.perspective = perspective2;
   }

   public Perspective getPerspective() {
      return this.perspective;
   }
}
