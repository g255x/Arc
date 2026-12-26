package me.g255.arc.client.event.combat;

import net.minecraft.entity.Entity;
import me.g255.arc.client.event.Event;

public final class UpdateTargetedEntity_1Event extends Event {
   private final float event17;
   private final Entity entity;

   public UpdateTargetedEntity_1Event(float event154, Entity event155) {
      this.event17 = event154;
      this.entity = event155;
   }

   public float computeEvent25() {
      return this.event17;
   }

   public Entity getEntity() {
      return this.entity;
   }
}
