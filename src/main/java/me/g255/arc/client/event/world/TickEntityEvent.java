package me.g255.arc.client.event.world;

import net.minecraft.entity.Entity;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class TickEntityEvent extends Event {
   private final Entity entity;
   public static boolean isEvent149;

   public TickEntityEvent(Entity event298) {
      this.entity = event298;
   }

   public Entity getEntity() {
      return this.entity;
   }
}
