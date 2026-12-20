package me.g255.arc.client.event.world;

import net.minecraft.entity.Entity;
import me.g255.arc.client.event.Event;

public class AddEntityEvent extends Event {
   private final Entity entity;

   public AddEntityEvent(Entity entity2) {
      this.entity = entity2;
   }

   public Entity getEntity() {
      return this.entity;
   }
}
