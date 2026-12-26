package me.g255.arc.client.event;

import net.minecraft.entity.passive.PigEntity;
import me.g255.arc.client.api.CancellableEvent;

@CancellableEvent
public class IsAiDisabledEvent extends Event {
   private final PigEntity pigEntity;
   public static boolean isEvent41;

   public IsAiDisabledEvent(PigEntity pigEntity2) {
      this.pigEntity = pigEntity2;
   }

   public PigEntity getPigEntity() {
      return this.pigEntity;
   }
}
