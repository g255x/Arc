package me.g255.arc.client.module.movement;

import me.g255.arc.client.event.movement.TickMovementEvent;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class NoJumpDelay extends ClientModule {
   public NoJumpDelay() {
      super("NoJumpDelay", "Removes the vanilla jump delay", ModuleCategory.MOVEMENT);
   }

   @EventListener(priority = -999)
   public void onTickMovement(TickMovementEvent tickMovementEvent) {
      tickMovementEvent.cancel();
   }
}
