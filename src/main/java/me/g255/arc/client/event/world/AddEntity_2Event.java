package me.g255.arc.client.event.world;

import net.minecraft.entity.Entity;
import me.g255.arc.client.event.Event;

public class AddEntity_2Event extends Event {
   private final Entity entity;

   public AddEntity_2Event(Entity entity2) {
      this.entity = entity2;
   }

   public Entity getEntity() {
      return this.entity;
   }
}
