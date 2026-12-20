package me.g255.arc.client.event.movement;

import net.minecraft.entity.Entity;
import me.g255.arc.client.api.UnidentifiedInterface2;
import me.g255.arc.client.event.Event;

@UnidentifiedInterface2
public class PushAwayFromEvent extends Event {
   private final Entity entity;
   private final Entity entity2;
   public static boolean ak;

   public PushAwayFromEvent(Entity entity3, Entity entity4) {
      this.entity = entity3;
      this.entity2 = entity4;
   }

   public Entity getEntity() {
      return this.entity;
   }

   public Entity getEntity2() {
      return this.entity2;
   }
}
