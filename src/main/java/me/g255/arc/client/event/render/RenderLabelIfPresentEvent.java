package me.g255.arc.client.event.render;

import net.minecraft.entity.Entity;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class RenderLabelIfPresentEvent extends Event {
   private final Entity entity;
   public static boolean isEvent125;

   public RenderLabelIfPresentEvent(Entity event256) {
      this.entity = event256;
   }

   public Entity getEntity() {
      return this.entity;
   }
}
