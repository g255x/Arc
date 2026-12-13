package me.g255.arc.client.module.combat;

import me.g255.arc.client.event.combat.DoAttackEvent;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class NoHitDelay extends ClientModule {
   public NoHitDelay() {
      super("NoHitDelay", "Removes vanilla attack delay", ModuleCategory.COMBAT);
   }

   @EventListener
   public void onDoAttack(DoAttackEvent doAttackEvent) {
      client.attackCooldown = 0;
   }
}
