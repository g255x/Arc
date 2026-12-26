package me.g255.arc.client.event.movement;

import net.minecraft.entity.LivingEntity;
import me.g255.arc.client.api.CancellableEvent;
import me.g255.arc.client.event.Event;

@CancellableEvent
public class TravelPreEvent extends Event {
   private final LivingEntity living;
   private final boolean isEvent70;
   public static boolean isEvent71;

   public TravelPreEvent(LivingEntity living2, boolean isEvent166) {
      this.living = living2;
      this.isEvent70 = isEvent166;
   }

   public LivingEntity getLiving() {
      return this.living;
   }

   public boolean isEvent3() {
      return this.isEvent70;
   }
}
