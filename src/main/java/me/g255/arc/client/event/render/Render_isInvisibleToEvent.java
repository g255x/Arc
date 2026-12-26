package me.g255.arc.client.event.render;

import net.minecraft.entity.LivingEntity;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class Render_isInvisibleToEvent extends Event {
   private final LivingEntity living;
   public static boolean isEvent133;

   public Render_isInvisibleToEvent(LivingEntity living2) {
      this.living = living2;
   }

   public LivingEntity getLiving() {
      return this.living;
   }
}
