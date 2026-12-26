package me.g255.arc.client.module.movement;

import me.g255.arc.client.event.HasStatusEffectEvent;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class AntiLevitation extends ClientModule {
   public static boolean isModule47;

   public AntiLevitation() {
      super("AntiLevitation", "Prevents the player from being levitated", ModuleCategory.MOVEMENT);
   }

   @EventListener
   public void onHasStatusEffect(HasStatusEffectEvent hasStatusEffectEvent) {
      hasStatusEffectEvent.cancel();
   }
}
