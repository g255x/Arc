package me.g255.arc.client.event.world;

import net.minecraft.entity.Entity;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class ChangeLookDirectionEvent extends Event {
   private final Entity entity;
   private final double event82;
   private final double event83;
   public static boolean isEvent140;

   public ChangeLookDirectionEvent(Entity event286, double event287, double event288) {
      this.entity = event286;
      this.event82 = event287;
      this.event83 = event288;
   }

   public Entity getEntity() {
      return this.entity;
   }

   public double computeEvent77() {
      return this.event82;
   }

   public double computeEntity7() {
      return this.event83;
   }
}
