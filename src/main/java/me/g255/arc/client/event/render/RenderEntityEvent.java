package me.g255.arc.client.event.render;

import net.minecraft.entity.Entity;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class RenderEntityEvent extends Event {
   private final Entity entity;
   public static boolean isEvent115;

   public RenderEntityEvent(Entity event235) {
      this.entity = event235;
   }

   public Entity getEntity() {
      return this.entity;
   }
}
