package me.g255.arc.client.event.player;

import net.minecraft.entity.LivingEntity;
import me.g255.arc.client.event.Event;

public class UpdateDeathEvent extends Event {
   private final LivingEntity living;

   public UpdateDeathEvent(LivingEntity living2) {
      this.living = living2;
   }

   public LivingEntity getLiving() {
      return this.living;
   }
}
