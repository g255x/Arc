package me.g255.arc.client.event.render;

import net.minecraft.entity.Entity;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class GetTeamColorValueEvent extends Event {
   private final Entity entity;
   private int event55;
   public static boolean isEvent110;

   public GetTeamColorValueEvent(Entity event229) {
      this.entity = event229;
   }

   public Entity getEntity() {
      return this.entity;
   }

   public int computeEvent86() {
      return this.event55;
   }

   public void computeEntity8(int entity3) {
      this.event55 = entity3;
   }
}
