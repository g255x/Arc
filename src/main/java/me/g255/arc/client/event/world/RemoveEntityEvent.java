package me.g255.arc.client.event.world;

import net.minecraft.entity.Entity;
import net.minecraft.entity.Entity.RemovalReason;
import me.g255.arc.client.event.Event;

public class RemoveEntityEvent extends Event {
   private final Entity entity;
   private final RemovalReason removalReason;
   public static boolean isEvent148;

   public RemoveEntityEvent(Entity event295, RemovalReason removalReason2) {
      this.entity = event295;
      this.removalReason = removalReason2;
   }

   public Entity getEntity() {
      return this.entity;
   }

   public RemovalReason getRemovalReason() {
      return this.removalReason;
   }
}
