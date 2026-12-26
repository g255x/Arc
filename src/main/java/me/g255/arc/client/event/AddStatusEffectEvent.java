package me.g255.arc.client.event;

import net.minecraft.entity.effect.StatusEffectInstance;

public class AddStatusEffectEvent extends StatusEffectInstanceEvent {
   public static boolean nextIsEvent;

   public AddStatusEffectEvent(StatusEffectInstance statusEffectInstance) {
      super(statusEffectInstance);
   }
}
