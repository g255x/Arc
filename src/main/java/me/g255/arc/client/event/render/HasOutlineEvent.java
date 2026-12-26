package me.g255.arc.client.event.render;

import net.minecraft.entity.Entity;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class HasOutlineEvent extends Event {
   private final Entity entity;
   public static boolean isEvent112;

   public HasOutlineEvent(Entity event230) {
      this.entity = event230;
   }

   public Entity getEntity() {
      return this.entity;
   }
}
