package me.g255.arc.client.event.world;

import net.minecraft.entity.Entity;
import me.g255.arc.client.api.UnidentifiedInterface2;
import me.g255.arc.client.event.Event;

@UnidentifiedInterface2
public class TickEntityEvent extends Event {
   private final Entity entity;
   public static boolean em;

   public TickEntityEvent(Entity entity2) {
      this.entity = entity2;
   }

   public Entity getEntity() {
      return this.entity;
   }
}
