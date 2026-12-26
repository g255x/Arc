package me.g255.arc.client.event.movement;

import net.minecraft.entity.Entity;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class PushAwayFromEvent extends Event {
   private final Entity entity;
   private final Entity event25;
   public static boolean isEvent65;

   public PushAwayFromEvent(Entity event172, Entity event173) {
      this.entity = event172;
      this.event25 = event173;
   }

   public Entity getEntity() {
      return this.entity;
   }

   public Entity getEntity2() {
      return this.event25;
   }
}
