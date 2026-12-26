package me.g255.arc.client.event.movement;

import net.minecraft.entity.LivingEntity;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class GetStepHeightEvent extends Event {
   private final LivingEntity living;
   private float event20;
   public static boolean isEvent61;

   public GetStepHeightEvent(LivingEntity living2, float event169) {
      this.living = living2;
      this.event20 = event169;
   }

   public LivingEntity getLiving() {
      return this.living;
   }

   public float computeEvent13() {
      return this.event20;
   }

   public void computeEntity(float oldEntity) {
      this.event20 = oldEntity;
   }
}
